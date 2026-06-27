# Java 21 (LTS) Features — A Learner's Deep Dive

> **Release:** September 2023 · **Type:** Long-Term Support (LTS) · **Successor LTS to:** Java 17
>
> Java 21 is one of the most important releases in the modern Java era. It finalized the headline
> features of **Project Loom** (virtual threads), **Project Amber** (pattern matching, record
> patterns), and shipped a pile of preview features that point at where the language is going.
> This document is written for a Java learner: every feature has a *what*, a *why*, **runnable code**,
> and **gotchas**.

---

## Table of Contents

1. [How to read this document](#how-to-read-this-document)
2. [Quick orientation: the 17 → 21 era](#quick-orientation-the-17--21-era)
3. [Virtual Threads (JEP 444)](#1-virtual-threads-jep-444)
4. [Pattern Matching for `switch` (JEP 441)](#2-pattern-matching-for-switch-jep-441)
5. [Record Patterns (JEP 440)](#3-record-patterns-jep-440)
6. [Sequenced Collections (JEP 431)](#4-sequenced-collections-jep-431)
7. [String Templates — PREVIEW (JEP 430)](#5-string-templates--preview-jep-430)
8. [Unnamed Patterns & Variables — PREVIEW (JEP 443)](#6-unnamed-patterns--variables--preview-jep-443)
9. [Unnamed Classes & Instance `main` — PREVIEW (JEP 445)](#7-unnamed-classes--instance-main-methods--preview-jep-445)
10. [Scoped Values — PREVIEW (JEP 446)](#8-scoped-values--preview-jep-446)
11. [Structured Concurrency — PREVIEW (JEP 453)](#9-structured-concurrency--preview-jep-453)
12. [Generational ZGC (JEP 439)](#10-generational-zgc-jep-439)
13. [Smaller goodies: `Math.clamp`, library additions, deprecations](#11-smaller-goodies)
14. [Summary Table](#summary-table)

---

## How to read this document

- Code blocks are runnable on a JDK 21. **Preview features** require special flags — see below.
- To compile and run a preview-feature program:

```bash
# Compile with preview enabled
javac --release 21 --enable-preview Main.java

# Run with preview enabled
java --enable-preview Main
```

- Single-file "source launcher" mode (no explicit compile step) also works:

```bash
java --source 21 --enable-preview Main.java
```

> **Callout — Preview vs Final.** A *final* feature is permanent and stable; you can use it without
> flags. A *preview* feature is complete but may change or be removed in a later release; it requires
> `--enable-preview` and ties your class files to that exact JDK version. Never ship preview features
> to production.

---

## Quick orientation: the 17 → 21 era

Java 21 is the LTS that follows Java 17 (the previous LTS). Between them (18, 19, 20) many features
incubated and "previewed." In Java 21 several of them **finalized**:

| Feature | Status in 21 |
|---|---|
| Virtual Threads | **Final** |
| Pattern Matching for `switch` | **Final** |
| Record Patterns | **Final** |
| Sequenced Collections | **Final** |
| Generational ZGC | **Final** (product) |
| String Templates | Preview |
| Unnamed Patterns & Variables | Preview |
| Unnamed Classes & instance `main` | Preview |
| Scoped Values | Preview |
| Structured Concurrency | Preview |

---

## 1. Virtual Threads (JEP 444)

### What it is

A **virtual thread** is a lightweight thread managed by the JVM, not the OS. Millions of them can run
on a small pool of OS "carrier" threads. They are the headline deliverable of **Project Loom**.

A traditional thread (`new Thread(...)`) is a *platform thread*: a thin wrapper over an OS thread.
OS threads are expensive (≈1–2 MB stack, limited count). Virtual threads are cheap (a few hundred
bytes of heap), so you can have **millions** of them.

### Why

The classic Java concurrency dilemma: blocking code (e.g. `socket.read()`) is easy to write and read,
but each blocked platform thread wastes an OS thread. To scale, people moved to async/reactive code
(`CompletableFuture`, reactive streams) which is hard to read and debug. Virtual threads let you write
**simple blocking code** that scales like async code. The JVM parks a virtual thread when it blocks and
frees the carrier thread for other work.

### Code: creating virtual threads

```java
public class VirtualThreadBasics {
    public static void main(String[] args) throws InterruptedException {
        // 1. Start a single virtual thread
        Thread vt = Thread.ofVirtual().name("worker-1").start(() ->
            System.out.println("Hello from " + Thread.currentThread()));
        vt.join();

        // 2. Unstarted virtual thread you start later
        Thread unstarted = Thread.ofVirtual().unstarted(() -> System.out.println("later"));
        unstarted.start();
        unstarted.join();

        // 3. A platform thread for comparison
        Thread pt = Thread.ofPlatform().name("os-thread").start(() ->
            System.out.println("Platform: " + Thread.currentThread()));
        pt.join();
    }
}
```

### Code: a virtual-thread-per-task executor (the idiomatic way)

```java
import java.util.concurrent.*;
import java.util.stream.*;

public class VirtualThreadExecutor {
    public static void main(String[] args) throws InterruptedException {
        // Each task gets its OWN fresh virtual thread. No pool sizing needed.
        try (ExecutorService ex = Executors.newVirtualThreadPerTaskExecutor()) {
            var futures = IntStream.range(0, 10_000)
                .mapToObj(i -> ex.submit(() -> {
                    Thread.sleep(Duration.ofMillis(100)); // blocking is fine!
                    return i;
                }))
                .toList();

            int sum = futures.stream().mapToInt(f -> {
                try { return f.get(); } catch (Exception e) { throw new RuntimeException(e); }
            }).sum();
            System.out.println("Sum = " + sum); // 49995000
        } // close() waits for all tasks to finish
    }
}
```

> 10,000 tasks each sleeping 100 ms finish in roughly ~100–300 ms total, not 1,000 seconds — because
> sleeping virtual threads do not hold an OS thread.

### Structured vs platform threads — mental model

| | Platform thread | Virtual thread |
|---|---|---|
| Backed by | OS thread | JVM-scheduled, runs on carrier |
| Cost | ~1 MB+, thousands max | ~hundreds of bytes, millions |
| Blocking | Wastes an OS thread | Parks, frees carrier |
| Use for | CPU-bound, long-running | I/O-bound, high-concurrency tasks |
| Pooling | Pool them (expensive to create) | **Never pool** — create one per task |

### Gotchas

- **Don't pool virtual threads.** They are cheap and disposable. Pooling defeats the purpose and can
  cause subtle bugs. Use `newVirtualThreadPerTaskExecutor()`.
- **Pinning.** A virtual thread can become *pinned* to its carrier (cannot unmount) when it blocks
  inside a `synchronized` block/method, or during a native (JNI) call. While pinned, it ties up the
  carrier thread, hurting scalability. **Fix:** replace `synchronized` with `java.util.concurrent.locks.ReentrantLock`.

  ```java
  // BAD: blocks while holding the monitor → pinning
  synchronized (lock) {
      callSomethingThatBlocks();
  }

  // GOOD: ReentrantLock does not pin
  lock.lock();
  try {
      callSomethingThatBlocks();
  } finally {
      lock.unlock();
  }
  ```

  You can detect pinning at runtime with `-Djdk.tracePinnedThreads=full`.
- **Thread-locals still work** but, because there can be millions of virtual threads, large
  `ThreadLocal` values can blow up memory. Prefer **Scoped Values** (below) for per-request context.
- **Not faster for CPU-bound work.** Virtual threads help *throughput of blocking I/O*, not raw CPU.

---

## 2. Pattern Matching for `switch` (JEP 441)

### What it is

`switch` (statement and expression) can now match on the **type** of a value, not just constants. This
is *type pattern matching* generalized to `switch`. Finalized in Java 21 (previewed in 17–20).

### Why

It replaces long `if (x instanceof A a) ... else if (x instanceof B b) ...` chains with a concise,
exhaustiveness-checked `switch`. Combined with **sealed types**, the compiler can verify you handled
every case.

### Code: type patterns

```java
sealed interface Shape permits Circle, Rectangle, Triangle {}
record Circle(double radius) implements Shape {}
record Rectangle(double w, double h) implements Shape {}
record Triangle(double base, double height) implements Shape {}

public class SwitchPatterns {
    static double area(Shape shape) {
        return switch (shape) {
            case Circle c     -> Math.PI * c.radius() * c.radius();
            case Rectangle r  -> r.w() * r.h();
            case Triangle t   -> 0.5 * t.base() * t.height();
            // No 'default' needed: sealed type makes this exhaustive!
        };
    }

    public static void main(String[] args) {
        System.out.println(area(new Circle(2)));       // 12.566...
        System.out.println(area(new Rectangle(3, 4))); // 12.0
    }
}
```

### Code: guarded patterns with `when`

```java
static String classify(Object obj) {
    return switch (obj) {
        case Integer i when i < 0   -> "negative int";
        case Integer i when i == 0  -> "zero";
        case Integer i              -> "positive int";
        case String s when s.isBlank() -> "blank string";
        case String s               -> "string of length " + s.length();
        default                     -> "something else";
    };
}
```

> The `when` clause adds a boolean guard to a pattern. Order matters — guarded cases must come before
> the unguarded version of the same type, or the unguarded one will catch everything first (compile error
> for dominated cases).

### Code: null handling

Historically `switch` threw `NullPointerException` on `null`. Now you can handle `null` explicitly:

```java
static String describe(String s) {
    return switch (s) {
        case null      -> "It was null";
        case "hello"   -> "A greeting";
        case String x  -> "Some other string: " + x;
    };
}
// You can also combine: case null, default -> ...;
```

### Gotchas

- Without a `case null`, a `null` selector still throws `NullPointerException` (backward compatible).
- **Exhaustiveness:** for sealed hierarchies and enums the compiler requires all cases covered (or a
  `default`). If you add a new permitted subtype later, the switch fails to compile until you handle it —
  a *feature*, not a bug.
- Dominance: a broader pattern placed before a narrower one is a compile error (`case Object o` before
  `case String s`).

---

## 3. Record Patterns (JEP 440)

### What it is

**Record patterns** let you destructure a record directly in `instanceof` and `switch`, binding its
components to variables in one step. Finalized in Java 21.

### Why

Records expose their data through accessors. Without record patterns you write `point.x()` and
`point.y()` manually. Record patterns destructure them inline and compose with type patterns and
nested records.

### Code: basic destructuring

```java
record Point(int x, int y) {}

static String describe(Object obj) {
    // Destructure in instanceof:
    if (obj instanceof Point(int x, int y)) {
        return "Point at " + x + "," + y;
    }
    return "not a point";
}
```

### Code: nested patterns

```java
record Point(int x, int y) {}
record Line(Point start, Point end) {}

static String summarize(Object obj) {
    return switch (obj) {
        // Nested record patterns destructure deeply:
        case Line(Point(var x1, var y1), Point(var x2, var y2)) ->
            "Line from (%d,%d) to (%d,%d)".formatted(x1, y1, x2, y2);
        case Point(var x, var y) -> "Point (%d,%d)".formatted(x, y);
        default -> "unknown";
    };
}
```

> `var` infers the component type. You may also write the explicit type: `Point(int x, int y)`.

### Code: combining with generics and guards

```java
record Box<T>(T content) {}

static String unwrap(Box<?> box) {
    return switch (box) {
        case Box(String s) when s.length() > 3 -> "long string: " + s;
        case Box(String s)                     -> "short string: " + s;
        case Box(Integer i)                    -> "integer: " + i;
        case Box(var other)                    -> "other: " + other;
    };
}
```

### Gotchas

- Record patterns only work with **records**, not arbitrary classes (no general "deconstruction
  pattern" yet).
- The pattern must match the record's **canonical component order and types**.
- A record component of a generic type is inferred; explicit type arguments inside patterns aren't
  allowed — use `var` or the erased/inferred type.

---

## 4. Sequenced Collections (JEP 431)

### What it is

A new set of interfaces giving collections a defined **encounter order** with uniform first/last access:

- `SequencedCollection<E>` — adds `getFirst()`, `getLast()`, `addFirst(e)`, `addLast(e)`,
  `removeFirst()`, `removeLast()`, and `reversed()`.
- `SequencedSet<E>` — a `SequencedCollection` that is also a `Set`.
- `SequencedMap<K,V>` — adds `firstEntry()`, `lastEntry()`, `putFirst`, `putLast`, `pollFirstEntry`,
  `pollLastEntry`, and `reversed()`.

### Why

Before, getting the first element of a `List` was `list.get(0)` but for a `LinkedHashSet` you had to
iterate, and a `Deque` used yet another API (`getFirst`). There was no common type that said "this has
a first and last." `SequencedCollection` unifies them.

### Position in the hierarchy

```
Collection
   └── SequencedCollection         (new)
          ├── List
          ├── Deque
          └── SequencedSet (new) ── LinkedHashSet, SortedSet/NavigableSet

Map
   └── SequencedMap (new)          LinkedHashMap, SortedMap/NavigableMap
```

### Code

```java
import java.util.*;

public class SequencedDemo {
    public static void main(String[] args) {
        SequencedCollection<String> list = new ArrayList<>(List.of("a", "b", "c"));
        System.out.println(list.getFirst()); // a
        System.out.println(list.getLast());  // c
        list.addFirst("z");                  // [z, a, b, c]
        list.addLast("d");                   // [z, a, b, c, d]
        System.out.println(list.reversed()); // [d, c, b, a, z]  (a reversed VIEW)

        SequencedMap<String, Integer> map = new LinkedHashMap<>();
        map.putLast("one", 1);
        map.putLast("two", 2);
        map.putFirst("zero", 0);
        System.out.println(map.firstEntry()); // zero=0
        System.out.println(map.lastEntry());  // two=2
        System.out.println(map.reversed());   // {two=2, one=1, zero=0}
    }
}
```

### Gotchas

- `reversed()` returns a **view**, not a copy. Mutating the view mutates the backing collection.
- `addFirst`/`addLast` on a `SortedSet`/`NavigableSet` throw `UnsupportedOperationException` because
  their order is determined by the comparator, not insertion.
- For `LinkedHashSet`, `addFirst` of an existing element re-positions it (it stays a set).

---

## 5. String Templates — PREVIEW (JEP 430)

> **PREVIEW in Java 21.** Requires `--enable-preview`.
>
> **HONESTY / VERSION-CHURN NOTE:** String Templates were previewed again in Java 22 (JEP 459) and then
> **withdrawn/removed** — the design was sent back to the drawing board. The `STR."..."` syntax shown
> here **does not exist** in later JDKs as of this writing. Learn the *concept*, but do not build
> anything on the exact syntax. See the Java 25 doc for the status update.

### What it was meant to be

String templates aimed to replace error-prone concatenation and `String.format` with safe,
**embedded expressions** processed by a *template processor* that could also validate/escape input
(e.g. preventing SQL/HTML injection).

### Code (preview-only, Java 21 syntax)

```java
// Requires: java --enable-preview --source 21 Main.java
public class StringTemplatesPreview {
    public static void main(String[] args) {
        String name = "Ada";
        int score = 95;

        // STR is a built-in template processor; \{...} embeds expressions.
        String message = STR."Hello \{name}, your score is \{score}%.";
        System.out.println(message); // Hello Ada, your score is 95%.

        // Multi-line + expressions:
        String json = STR."""
            { "name": "\{name}", "score": \{score} }
            """;
        System.out.println(json);

        // FMT processor combines formatting:
        double pi = Math.PI;
        String s = FMT."Pi is %.2f\{pi}";
        System.out.println(s); // Pi is 3.14
    }
}
```

### Gotchas

- **It is gone in modern JDKs.** Treat this section as historical.
- Even in 21, you must enable preview; class files become version-locked.
- The *idea* (custom processors that validate interpolated values) is the part worth remembering.

---

## 6. Unnamed Patterns & Variables — PREVIEW (JEP 443)

> **PREVIEW in 21** (finalized later, in the Java 22 train). Requires `--enable-preview` on 21.

### What it is

The underscore `_` as a stand-in for a variable or pattern you **must declare but never use**.

### Code

```java
// java --enable-preview --source 21 Main.java
record Point(int x, int y) {}

public class UnnamedDemo {
    public static void main(String[] args) {
        // Unnamed variable: we need the loop var but ignore it
        int count = 0;
        for (var _ : java.util.List.of("a", "b", "c")) {
            count++;
        }
        System.out.println(count); // 3

        // Unnamed pattern: ignore a component we don't need
        Object o = new Point(3, 4);
        if (o instanceof Point(int x, _)) {   // ignore y
            System.out.println("x = " + x);
        }

        // Ignore a caught exception
        try {
            Integer.parseInt("oops");
        } catch (NumberFormatException _) {
            System.out.println("bad number");
        }
    }
}
```

### Gotchas

- You can reuse `_` multiple times in the same scope (since it binds nothing) — unlike named variables.
- Improves readability and avoids "unused variable" warnings; great with try-with-resources and lambdas
  where a parameter is required but unused.

---

## 7. Unnamed Classes & Instance `main` Methods — PREVIEW (JEP 445)

> **PREVIEW in 21.** Requires `--enable-preview`. This evolved across releases and reaches its final
> form in Java 25 (see that doc — "Compact source files").

### What it is

A simplified on-ramp for beginners: you can write a `main` method that is **not** `public static void
main(String[])`, and you can omit the enclosing class entirely (an "unnamed class").

### Code (Java 21 preview form)

```java
// File: Hello.java
// Run: java --enable-preview --source 21 Hello.java
// No class declaration, instance main, no String[] args:
void main() {
    System.out.println("Hello, beginner-friendly Java!");
}
```

Compare to the traditional ceremony every beginner had to memorize:

```java
public class Hello {
    public static void main(String[] args) {
        System.out.println("Hello, World!");
    }
}
```

### Gotchas

- Preview in 21; the syntax and capabilities were refined later (e.g. auto-imports, `IO.println`).
- Intended for learning and scripting, not large applications.

---

## 8. Scoped Values — PREVIEW (JEP 446)

> **PREVIEW in 21** (continued to iterate in later releases). Requires `--enable-preview`.

### What it is

`ScopedValue<T>` is an immutable, inheritable alternative to `ThreadLocal` designed for the
virtual-thread world. You **bind** a value for the dynamic extent of a computation; it's automatically
visible to called code and cleaned up when the scope exits.

### Why

`ThreadLocal` is mutable, can leak, and is expensive when you have millions of virtual threads. Scoped
values are immutable, cheaper, and have clear lifetimes.

### Code

```java
// java --enable-preview --source 21 Main.java
public class ScopedValueDemo {
    static final ScopedValue<String> USER = ScopedValue.newInstance();

    static void handleRequest() {
        // Bind USER for the duration of the run(...) call:
        ScopedValue.where(USER, "alice").run(() -> processRequest());
    }

    static void processRequest() {
        // USER is visible here without passing it as a parameter:
        System.out.println("Handling request for: " + USER.get()); // alice
    }

    public static void main(String[] args) {
        handleRequest();
        // Outside the scope, USER.isBound() is false:
        System.out.println(USER.isBound()); // false
    }
}
```

### Gotchas

- A scoped value is only readable inside the `run`/`call` block where it's bound; reading outside throws.
- It is **immutable** within a scope — you can't reassign, only rebind in a nested scope.
- Pairs naturally with Structured Concurrency: child tasks inherit bound scoped values.

---

## 9. Structured Concurrency — PREVIEW (JEP 453)

> **PREVIEW in 21** (continued iterating afterward). Requires `--enable-preview`.

### What it is

`StructuredTaskScope` treats a group of concurrent subtasks as a **single unit of work**: if one fails
you can cancel the rest; the scope won't exit until all children finish. This brings the structure of a
`try`-block to concurrency.

### Why

With raw `ExecutorService`/`Future`, forgotten tasks leak, errors get swallowed, and cancellation is
manual. Structured concurrency makes the parent/child relationship explicit and leak-free.

### Code: fail-fast (shut down on first failure)

```java
// java --enable-preview --source 21 Main.java
import java.util.concurrent.*;
import jdk.incubator.concurrent.*; // package was jdk.incubator.concurrent in 21 preview

public class StructuredDemo {
    record User(String name) {}
    record Order(int id) {}

    static User findUser() throws InterruptedException { Thread.sleep(100); return new User("Ada"); }
    static Order fetchOrder() throws InterruptedException { Thread.sleep(120); return new Order(42); }

    static String handle() throws InterruptedException, ExecutionException {
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            Subtask<User>  user  = scope.fork(StructuredDemo::findUser);
            Subtask<Order> order = scope.fork(StructuredDemo::fetchOrder);

            scope.join();            // wait for both
            scope.throwIfFailed();   // propagate the first error, if any

            return user.get().name() + " ordered #" + order.get().id();
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println(handle()); // Ada ordered #42
    }
}
```

### Gotchas

- The exact package/class names changed across releases (`jdk.incubator.concurrent` →
  `java.util.concurrent`); see the Java 25 doc for the modern form.
- Use `ShutdownOnSuccess` when you want the *first* successful result (e.g. racing replicas).
- Subtasks run on **virtual threads** by default — the perfect pairing.

---

## 10. Generational ZGC (JEP 439)

### What it is

The **Z Garbage Collector** gains *generational* support: it maintains separate young and old
generations, collecting the short-lived young generation more frequently. Enable with:

```bash
java -XX:+UseZGC -XX:+ZGenerational MyApp        # Java 21
```

### Why

The "weak generational hypothesis" — most objects die young — lets the collector focus effort where
garbage accumulates, reducing CPU and memory overhead while keeping ZGC's sub-millisecond pause goals.

### Gotchas

- In Java 21 it's opt-in via `-XX:+ZGenerational`. In later JDKs generational mode became the default
  for ZGC and the non-generational mode was deprecated/removed.
- Tuning differs from G1; benchmark with your real workload.

---

## 11. Smaller goodies

### `Math.clamp` and friends

```java
// Constrain a value into [min, max]
int x  = Math.clamp(150, 0, 100);    // 100
int y  = Math.clamp(-5, 0, 100);     // 0
long z = Math.clamp(50L, 0L, 100L);  // 50
double d = Math.clamp(3.14, 0.0, 1.0); // 1.0
```

### `StringBuilder`/`StringBuffer` `repeat`

```java
var sb = new StringBuilder();
sb.repeat("ab", 3);     // "ababab"
sb.repeat('x', 4);      // appends "xxxx"
System.out.println(sb); // abababxxxx
```

### `Character` and Unicode

- New helpers for emoji handling: `Character.isEmoji(int)`, `isEmojiPresentation(int)`,
  `isEmojiModifier(int)`, etc.

### Collections / utility highlights

- `Collection.toArray` and stream-related improvements continue.
- `Thread.Builder` API (`Thread.ofVirtual()` / `Thread.ofPlatform()`) is new and the recommended way to
  create threads.

### Deprecations & removals to know

- **`Thread.stop()`** finally throws `UnsupportedOperationException` (degraded from earlier deprecation).
- **`Runtime.runFinalization` / `Object.finalize`** — finalization is deprecated for removal; use
  `Cleaner`/try-with-resources.
- The **Windows 32-bit x86** port is deprecated for removal.
- Various **legacy GC combinations** removed in this era.

### Other JEPs shipped in 21 (brief)

| JEP | Feature | Note |
|---|---|---|
| 449 | Deprecate Windows 32-bit x86 port | for removal |
| 451 | Prepare to disallow dynamic loading of agents | warns when agents attach at runtime |
| 452 | Key Encapsulation Mechanism (KEM) API | crypto: `javax.crypto.KEM`, for post-quantum building blocks |

---

## Summary Table

| Feature | JEP | Java 21 status | One-liner |
|---|---|---|---|
| Virtual Threads | 444 | Final | Millions of cheap JVM-scheduled threads; write blocking code that scales. |
| Pattern Matching for `switch` | 441 | Final | `switch` on types with guards, null cases, and exhaustiveness. |
| Record Patterns | 440 | Final | Destructure records (incl. nested) in `switch`/`instanceof`. |
| Sequenced Collections | 431 | Final | Uniform `getFirst`/`getLast`/`addFirst`/`reversed` across ordered collections. |
| String Templates | 430 | Preview | Embedded expressions via processors — **later withdrawn**, learn the concept only. |
| Unnamed Patterns & Variables | 443 | Preview | `_` for declared-but-unused variables and ignored record components. |
| Unnamed Classes & instance `main` | 445 | Preview | Beginner on-ramp: `void main()` with no class ceremony. |
| Scoped Values | 446 | Preview | Immutable, inheritable per-task context; a `ThreadLocal` for the Loom era. |
| Structured Concurrency | 453 | Preview | `StructuredTaskScope` treats concurrent subtasks as one unit of work. |
| Generational ZGC | 439 | Final (opt-in) | Young/old generations for ZGC; lower overhead, sub-ms pauses. |
| `Math.clamp`, `repeat`, emoji APIs | — | Final | Small but handy library additions. |

---

### Where to go next

- See **`java25-features.md`** for how the previews above evolved (some finalized, String Templates
  withdrawn, new things like Stream Gatherers, Module Imports, and Flexible Constructor Bodies).
- Practice tip: rewrite an old `if/instanceof` chain in your project using a pattern-matching `switch`,
  and swap a thread pool for `Executors.newVirtualThreadPerTaskExecutor()` — those two changes teach
  most of Java 21's value.
