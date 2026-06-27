# Java 25 (LTS) Features — A Learner's Deep Dive

> **Release:** September 2025 · **Type:** Long-Term Support (LTS) · **Predecessor LTS:** Java 21
>
> Java 25 is the LTS that closes out the "23–25 train" of releases (22, 23, 24, 25). Many features that
> were *previews* back in Java 21 have now **finalized**, the beginner on-ramp is fully polished, and
> there are genuinely new things like **Stream Gatherers** and **Module Import Declarations**. This
> document is written for a Java learner: each feature has a *what*, a *why*, **runnable code**, and
> **gotchas**, plus honest notes wherever a feature's status churned across releases.

---

## Table of Contents

1. [How to read this document](#how-to-read-this-document)
2. [What changed since Java 21](#what-changed-since-java-21)
3. [Compact Source Files & Instance `main` (JEP 512)](#1-compact-source-files--instance-main-jep-512)
4. [Module Import Declarations (JEP 511)](#2-module-import-declarations-jep-511)
5. [Flexible Constructor Bodies (JEP 513)](#3-flexible-constructor-bodies-jep-513)
6. [Primitive Types in Patterns, `instanceof`, `switch` — PREVIEW (JEP 507)](#4-primitive-types-in-patterns-instanceof-switch--preview-jep-507)
7. [Stream Gatherers (JEP 485)](#5-stream-gatherers-jep-485)
8. [Scoped Values (JEP 506, final)](#6-scoped-values-jep-506-final)
9. [Structured Concurrency — still PREVIEW (JEP 505)](#7-structured-concurrency--still-preview-jep-505)
10. [Stable Values — PREVIEW (JEP 502)](#8-stable-values--preview-jep-502)
11. [GC, performance & Project Leyden / AOT](#9-gc-performance--project-leyden--aot)
12. [String Templates status update (honesty note)](#10-string-templates-status-update)
13. [Other notable JEPs in the 22–25 train](#11-other-notable-jeps-in-the-2225-train)
14. [Summary Table](#summary-table)

---

## How to read this document

- Code is for a JDK 25. **Final** features need no flags. **Preview** features need `--enable-preview`:

```bash
javac --release 25 --enable-preview Main.java
java  --enable-preview Main
# or single-file:
java  --enable-preview --source 25 Main.java
```

> **Honesty callout.** Across the 21→25 train, several features changed JEP numbers, package names, and
> even got withdrawn. Where I'm not 100% certain a JEP finalized in *exactly* 25, I say "finalized/
> standardized in the 23–25 train." Treat **preview** markers seriously and verify against the official
> JDK 25 release notes before relying on syntax.

---

## What changed since Java 21

| Feature | Java 21 | Java 25 |
|---|---|---|
| Virtual Threads | Final | Final (improved; less pinning on `synchronized`) |
| Pattern Matching for `switch` / Record Patterns | Final | Final |
| Scoped Values | Preview | **Final** (JEP 506) |
| Structured Concurrency | Preview | **Still preview**, redesigned API (JEP 505) |
| Unnamed Classes / instance `main` | Preview | **Final** as *Compact Source Files* (JEP 512) |
| Unnamed Variables `_` | Preview | Final (landed in the 22 train) |
| String Templates | Preview | **Withdrawn** — not in the language |
| Module Import Declarations | — | **Final** (JEP 511) |
| Flexible Constructor Bodies | — | **Final** (JEP 513) |
| Stream Gatherers | — | **Final** (JEP 485) |
| Primitive types in patterns | — | **Preview** (JEP 507) |
| Stable Values | — | **Preview** (JEP 502) |

---

## 1. Compact Source Files & Instance `main` (JEP 512)

### What it is

The **final, polished** form of the beginner on-ramp that started as "unnamed classes & instance main
methods" (preview JEP 445 in Java 21). In Java 25 a **compact source file** can:

- omit the class declaration entirely,
- declare `main` as an **instance** method, non-`public`, with **no `String[] args`**,
- use new console helpers via an automatically available `IO` class,
- automatically import the most common APIs.

### Why

The classic `public static void main(String[] args)` forces a beginner to confront classes, `static`,
arrays, visibility, and `System.out` before printing one line. Compact source files remove all of that
ceremony for learning and scripting, while remaining ordinary Java that scales up later.

### Code: the new "Hello World"

```java
// File: Hello.java   — run with:  java Hello.java   (no --enable-preview needed in 25)
void main() {
    IO.println("Hello, World!");
}
```

That is the **entire file**. Compare with the Java 8 ceremony:

```java
public class Hello {
    public static void main(String[] args) {
        System.out.println("Hello, World!");
    }
}
```

### Code: reading input and using fields/methods

```java
// File: Greeter.java   ->   java Greeter.java
String greeting = "Hello";   // an instance field — allowed in a compact source file

void main() {
    String name = IO.readln("What is your name? ");
    IO.println(greeting + ", " + name + "!");
    IO.println("2 + 2 = " + add(2, 2));
}

int add(int a, int b) {   // ordinary instance method
    return a + b;
}
```

> `IO.println` / `IO.print` / `IO.readln` come from `java.lang.IO`, auto-available in compact files.

### Gotchas

- A compact source file is implicitly a class with a generated name; you can't reference that name and
  it isn't `public`. When you outgrow it, wrap your code in a normal `public class`.
- `main` resolution order: an instance `void main()` is found if there's no classic
  `static void main(String[])`. The launcher constructs an instance with the no-arg constructor.
- It's real Java — you can add fields, methods, even nested classes — but keep it small. For libraries
  and apps, use full classes.
- **Evolution note:** what shipped is the merger of JEPs 445 → 463 → 477 → 495 → **512 (final)**. The
  Java 21 preview syntax (`--enable-preview`, `--source 21`) is obsolete; in 25 it just works.

---

## 2. Module Import Declarations (JEP 511)

### What it is

A new import form, `import module M;`, that imports **all public top-level packages exported by module
`M`** in one line — so every public type those packages export becomes available unqualified.

### Why

Beginners (and scripts) often need many `java.util.*`, `java.util.stream.*`, `java.util.function.*`
imports. `import module java.base;` brings the whole standard library surface into scope without listing
dozens of package imports. It pairs beautifully with compact source files.

### Code

```java
// Bring in everything exported by java.base (List, Map, Stream, Path, ...):
import module java.base;

void main() {
    var nums = List.of(1, 2, 3, 4);                 // java.util.List
    var doubled = nums.stream()                     // java.util.stream
                      .map(n -> n * 2)
                      .toList();
    IO.println(doubled);                            // [2, 4, 6, 8]
}
```

You can mix module imports with ordinary imports, and a single-type import wins on conflicts:

```java
import module java.base;     // exports java.util.List AND java.awt.List indirectly? -> ambiguous
import java.util.List;       // resolve the ambiguity explicitly
```

### Gotchas

- **Ambiguity:** if two imported modules export a same-named type (classic example: `java.util.List`
  vs `java.awt.List`), the name is ambiguous and you must add an explicit single-type import to
  disambiguate.
- It imports a *module's exported packages*, transitively for `requires transitive`. Importing
  `java.base` covers the core library; other modules (e.g. `java.sql`) must be imported by their own
  names and be on the module path/observable.
- Great for learning and scripts; in large codebases explicit imports are still clearer for tooling and
  readers. Use judiciously.

---

## 3. Flexible Constructor Bodies (JEP 513)

### What it is

A constructor may now contain **statements before** the explicit `super(...)` or `this(...)` call.
Previously the chained constructor call had to be the very first statement. (This finalized after the
preview JEPs 482/447 in the 22–24 train.)

### Why

Two long-standing pain points:
1. **Validate arguments before** running the superclass constructor (fail fast, avoid wasted work or
   exposing a partially constructed object to the superclass).
2. **Prepare/normalize values** used in the `super(...)` arguments.

Before, you had to smuggle logic into static helper methods. Now you write it plainly.

### Code: validate before `super(...)`

```java
class PositiveAmount {
    PositiveAmount(int amount) {
        if (amount < 0) {                          // runs BEFORE super()
            throw new IllegalArgumentException("amount must be >= 0");
        }
        // (implicit super() call happens here, after validation)
    }
}

class Account extends PositiveAmount {
    private final int balance;

    Account(int initial) {
        if (initial < 100) {                       // pre-super validation
            throw new IllegalArgumentException("minimum opening balance is 100");
        }
        int adjusted = Math.max(initial, 100);     // prepare a value
        super(adjusted);                            // explicit super, no longer first!
        this.balance = adjusted;                    // normal field init after
    }
}
```

### Gotchas

- **Before** the `super(...)`/`this(...)` call you are in the "prologue": you **cannot** reference
  `this` (read fields, call instance methods, or leak `this`). You can use parameters, locals, and
  `static` members. The compiler enforces this.
- You still cannot *skip* the chained call — you can only put code *before* it.
- Exactly one `super(...)` or `this(...)` must execute on every path.

---

## 4. Primitive Types in Patterns, `instanceof`, `switch` — PREVIEW (JEP 507)

> **PREVIEW in Java 25** (continuing JEPs 455 → 488 → 507). Requires `--enable-preview`.

### What it is

Extends pattern matching to **primitive types** everywhere patterns appear: `instanceof` checks,
type patterns in `switch`, and record-deconstruction patterns. It also lets `switch` work on `long`,
`float`, `double`, and `boolean`, and supports safe "does this value fit?" tests.

### Why

Today, narrowing a primitive (e.g. `int` → `byte`) is unchecked and can silently overflow. Primitive
patterns make conversions **explicit and safe**: `x instanceof byte b` is true only if `x` actually
fits in a `byte`. It also unifies the pattern story so records with primitive components destructure
cleanly.

### Code: safe range checks with `instanceof`

```java
// java --enable-preview --source 25 Main.java
void main() {
    int big = 1000;
    int small = 42;

    if (big instanceof byte b) {            // false: 1000 doesn't fit in a byte
        IO.println("fits in byte: " + b);
    } else {
        IO.println(big + " does NOT fit in a byte");
    }

    if (small instanceof byte b) {          // true: 42 fits
        IO.println(small + " fits in a byte as " + b);
    }
}
```

### Code: `switch` over primitives and patterns

```java
// java --enable-preview --source 25 Main.java
String describe(double d) {
    return switch (d) {
        case 0.0            -> "zero";
        case double x when x < 0 -> "negative " + x;
        case double x       -> "positive " + x;
    };
}

record Pixel(int x, int y, double brightness) {}

String classify(Object o) {
    return switch (o) {
        // primitive component patterns inside a record pattern:
        case Pixel(int x, int y, double b) when b > 0.5 -> "bright pixel at " + x + "," + y;
        case Pixel(int x, int y, double b)              -> "dim pixel at " + x + "," + y;
        default -> "not a pixel";
    };
}
```

### Gotchas

- **Preview** — syntax may still shift; do not ship.
- The semantics of `instanceof <primitive>` are about *exact representability*, not just type identity —
  this is the safety win, but read it as "fits in" rather than "is a."
- Mixing reference and primitive cases in one `switch` follows specific exhaustiveness rules; lean on
  the compiler's errors to guide you.

---

## 5. Stream Gatherers (JEP 485)

### What it is

`Stream.gather(Gatherer)` — a **final** API (previewed as JEPs 461/473) that lets you write **custom
intermediate operations**, the way `Collector` lets you write custom terminal operations. A `Gatherer`
can be stateful, can emit zero/one/many elements per input, can short-circuit, and can run in parallel.

### Why

The built-in intermediate ops (`map`, `filter`, `flatMap`, `limit`…) can't express things like sliding
windows, running de-duplication by key, or "take while a running sum stays under N." Before gatherers
you dropped out of the stream pipeline into loops. Now you stay declarative.

### Built-in gatherers (`java.util.stream.Gatherers`)

```java
import java.util.List;
import java.util.stream.*;

void main() {
    var nums = Stream.of(1, 2, 3, 4, 5, 6, 7);

    // Fixed-size windows:
    List<List<Integer>> fixed = nums.gather(Gatherers.windowFixed(3)).toList();
    // [[1,2,3],[4,5,6],[7]]
    IO.println(fixed);

    // Sliding windows of size 2:
    var sliding = Stream.of(1, 2, 3, 4).gather(Gatherers.windowSliding(2)).toList();
    // [[1,2],[2,3],[3,4]]
    IO.println(sliding);

    // Running fold (scan): emit each intermediate accumulation
    var scan = Stream.of(1, 2, 3, 4)
        .gather(Gatherers.scan(() -> 0, Integer::sum))
        .toList();                        // [1, 3, 6, 10]
    IO.println(scan);

    // foldUntil-style with mapConcurrent for parallel mapping:
    var mapped = Stream.of("a", "bb", "ccc")
        .gather(Gatherers.mapConcurrent(4, s -> s.length()))
        .toList();                        // [1, 2, 3]
    IO.println(mapped);
}
```

### Code: a custom `distinctBy` gatherer

`Stream.distinct()` uses `equals`. Often you want "distinct by a key." Let's build it.

```java
import java.util.*;
import java.util.function.*;
import java.util.stream.*;

class Gatherers2 {
    // Keep the first element for each distinct key produced by keyFn.
    static <T, K> Gatherer<T, ?, T> distinctBy(Function<? super T, ? extends K> keyFn) {
        return Gatherer.ofSequential(
            HashSet::new,                                  // initializer: state = seen keys
            (Set<K> seen, T element, Gatherer.Downstream<? super T> downstream) -> {
                if (seen.add(keyFn.apply(element))) {      // first time we see this key
                    return downstream.push(element);       // emit; false means stop
                }
                return true;                               // skip duplicates, keep going
            }
        );
    }
}

record Person(String name, String city) {}

void main() {
    var people = Stream.of(
        new Person("Ada", "London"),
        new Person("Alan", "London"),
        new Person("Grace", "NYC"),
        new Person("Linus", "Helsinki"),
        new Person("Edsger", "NYC")
    );

    var onePerCity = people.gather(Gatherers2.distinctBy(Person::city)).toList();
    // [Ada/London, Grace/NYC, Linus/Helsinki]
    onePerCity.forEach(p -> System.out.println(p.name() + " - " + p.city()));
}
```

### Code: a custom sliding-window gatherer (showing the full integrator shape)

```java
import java.util.*;
import java.util.stream.*;

class WindowGatherer {
    static <T> Gatherer<T, ?, List<T>> sliding(int size) {
        if (size < 1) throw new IllegalArgumentException("size >= 1");
        return Gatherer.ofSequential(
            () -> new ArrayDeque<T>(size),                       // state: a window buffer
            (ArrayDeque<T> window, T el, Gatherer.Downstream<? super List<T>> down) -> {
                window.addLast(el);
                if (window.size() > size) window.removeFirst();
                if (window.size() == size) {
                    return down.push(new ArrayList<>(window));   // emit a snapshot
                }
                return true;                                     // not enough yet
            }
        );
    }
}

void main() {
    var windows = Stream.of(1, 2, 3, 4, 5)
        .gather(WindowGatherer.sliding(3))
        .toList();
    System.out.println(windows); // [[1,2,3],[2,3,4],[3,4,5]]
}
```

### The four parts of a `Gatherer`

| Part | Purpose | Optional? |
|---|---|---|
| `initializer` | Create per-stream mutable state | Yes (stateless gatherers) |
| `integrator` | Per-element: read state, `push` results, return `false` to short-circuit | **Required** |
| `combiner` | Merge state from parallel sub-streams | Yes (sequential-only if omitted) |
| `finisher` | Emit any buffered/trailing results at end of input | Yes |

### Gotchas

- Return `false` from the integrator (or `downstream.push` returning `false`) to **short-circuit** —
  honor it so `limit`-style pipelines stop early.
- Provide a **combiner** only if your gatherer is safe to parallelize; `ofSequential` opts out of
  parallelism and is the safe default for stateful logic like sliding windows.
- Use a `finisher` when elements are buffered and must be flushed at the end (e.g. the last partial
  window if you choose to emit it).
- Gatherers compose: `stream.gather(a).gather(b)` chains custom ops just like built-ins.

---

## 6. Scoped Values (JEP 506, final)

### What it is

`ScopedValue<T>` — now **final** in Java 25 (previewed in 21–24). An immutable, inheritable, cheap
alternative to `ThreadLocal`, designed for the virtual-thread era. You bind a value for the *dynamic
extent* of a call; it's visible to all code called within, then automatically unbound.

### Why

`ThreadLocal` is mutable, leak-prone, and costly with millions of virtual threads. Scoped values are
immutable, have a clear lifetime, and child tasks (e.g. via structured concurrency) inherit them
efficiently.

### Code

```java
public class Request {
    static final ScopedValue<String> USER = ScopedValue.newInstance();

    static void handle() {
        ScopedValue.where(USER, "alice").run(Request::process);
    }

    static void process() {
        // No parameter passing: USER is visible down the call stack.
        System.out.println("Processing for " + USER.get());  // alice
        logSomething();
    }

    static void logSomething() {
        if (USER.isBound()) System.out.println("audit: " + USER.get());
    }

    public static void main(String[] args) {
        handle();
        System.out.println(USER.isBound()); // false — unbound outside the scope
    }
}
```

> **Final in 25**, so no `--enable-preview` needed. There's also `ScopedValue.where(...).call(...)`
> for code that returns a value or throws checked exceptions.

### Gotchas

- Reading a scoped value **outside** any binding throws `NoSuchElementException` — guard with
  `isBound()` or use `orElse(...)`.
- It's immutable per scope: to "change" it, open a **nested** binding (`where(...).run(...)`), which
  shadows the outer value only within that nested extent.
- Bindings are inherited by child tasks in a `StructuredTaskScope`, which is the intended pairing.

---

## 7. Structured Concurrency — still PREVIEW (JEP 505)

> **STILL PREVIEW in Java 25.** Requires `--enable-preview`. **Version-churn note:** this is one of the
> features that has *not* settled — the API was redesigned again (JEPs 453 → 462 → 480 → 499 → **505**).
> The Java 21 form (`ShutdownOnFailure` constructor, `jdk.incubator.concurrent`) is **outdated**.

### What it is

`StructuredTaskScope` still treats concurrent subtasks as a single unit of work, but the JDK 25 preview
moves to a **factory + joiner** style: you `open` a scope (optionally with a `Joiner` policy), `fork`
subtasks, then `join`.

### Code (JDK 25 preview shape)

```java
// java --enable-preview --source 25 Main.java
import java.util.concurrent.*;

public class StructuredDemo {
    record User(String name) {}
    record Order(int id) {}

    static User  findUser()   throws InterruptedException { Thread.sleep(100); return new User("Ada"); }
    static Order fetchOrder() throws InterruptedException { Thread.sleep(120); return new Order(42); }

    static String handle() throws Exception {
        // Joiner.allSuccessfulOrThrow(): wait for all; throw on first failure.
        try (var scope = StructuredTaskScope.open(
                 StructuredTaskScope.Joiner.<Object>allSuccessfulOrThrow())) {

            var user  = scope.fork(StructuredDemo::findUser);
            var order = scope.fork(StructuredDemo::fetchOrder);

            scope.join();   // waits; propagates failure per the joiner policy

            return user.get().name() + " ordered #" + order.get().id();
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println(handle()); // Ada ordered #42
    }
}
```

> Exact method names (`open`, `Joiner.allSuccessfulOrThrow`, `anySuccessfulResultOrThrow`) reflect the
> 25 preview iteration. **Check the JDK 25 javadoc** — because it's still preview, treat the spelling as
> provisional.

### Gotchas

- It needs `--enable-preview` in 25; do not ship it.
- Subtasks run on **virtual threads** and inherit bound **scoped values** — the three Loom features are
  designed to work together.
- The "shutdown on first success / first failure" choices are now expressed via **Joiner** policies
  instead of named subclasses.

---

## 8. Stable Values — PREVIEW (JEP 502)

> **PREVIEW in Java 25.** Requires `--enable-preview`.

### What it is

`StableValue<T>` is a holder for a value that is set **at most once** and then treated by the JVM as
effectively **final** for optimization (constant-folding), while still allowing **lazy** initialization.
Think "a `final` field you're allowed to initialize later, exactly once."

### Why

`final` fields must be set in the constructor. Lazy initialization usually means `volatile` +
double-checked locking or holder-class idioms — verbose and not as optimizable. Stable values give you
**deferred, thread-safe, once-only** initialization with constant-fold performance.

### Code

```java
// java --enable-preview --source 25 Main.java
public class Config {
    // Declared like a field, but initialized lazily and at most once:
    private final StableValue<String> greeting = StableValue.of();

    String greeting() {
        // orElseSet computes-and-caches on first call; returns cached value after.
        return greeting.orElseSet(() -> {
            System.out.println("(computing once...)");
            return "Hello, " + System.getProperty("user.name", "world");
        });
    }

    public static void main(String[] args) {
        var c = new Config();
        System.out.println(c.greeting());  // computes
        System.out.println(c.greeting());  // cached, no recompute
    }
}
```

### Gotchas

- **Preview** — the API (`StableValue.of`, `orElseSet`, list/map "stable" factories) may change.
- Set-once semantics: a second attempt to set is rejected; reads after set are stable and cheap.
- Aimed at replacing ad-hoc lazy-init singletons and memoization with something the JIT can fold.

---

## 9. GC, performance & Project Leyden / AOT

### Generational GC is the norm

By Java 25, **Generational ZGC** is the default ZGC mode (the non-generational mode was deprecated and
removed during the 23–24 train). **G1** remains the overall default collector. You still opt into ZGC:

```bash
java -XX:+UseZGC MyApp        # generational by default in 25
```

### Ahead-of-Time / Project Leyden direction

Project **Leyden** aims to improve startup, warmup, and footprint via **ahead-of-time (AOT)** caching of
the work the JVM normally does at runtime (class loading, linking, profiling). In the 24–25 train this
shipped as **AOT class loading & linking** building on **CDS** (Class Data Sharing), driven by a
training run:

```bash
# 1. Record an AOT configuration from a representative run:
java -XX:AOTMode=record -XX:AOTConfiguration=app.aotconf -cp app.jar App

# 2. Create the AOT cache:
java -XX:AOTMode=create -XX:AOTConfiguration=app.aotconf -XX:AOTCache=app.aot -cp app.jar App

# 3. Run with the cache for faster startup:
java -XX:AOTCache=app.aot -cp app.jar App
```

> **Honesty note:** exact flag names and which sub-JEP landed in which release evolved quickly. The
> *direction* — cache startup/warmup work ahead of time — is the durable takeaway; confirm flags in the
> JDK 25 docs.

### Other performance notes

- **Virtual thread pinning on `synchronized`** was largely eliminated during the 24 train (JEP 491), so
  blocking inside `synchronized` no longer pins a carrier in most cases — a big real-world win for Loom.
- Compact object headers and other footprint work continued through this train (experimental/opt-in).

---

## 10. String Templates status update

> **HONESTY / VERSION-CHURN CALLOUT.** String Templates were **previewed in Java 21 (JEP 430)**,
> **previewed again in Java 22 (JEP 459)**, then the feature was **withdrawn** — the language designers
> were not satisfied with the `STR."..."` processor design and pulled it to rethink.
>
> **Bottom line for Java 25:** there is **no string-template language feature**. The `STR."..."` /
> `FMT."..."` syntax you may have seen in Java 21 tutorials **does not compile** in 25. For now, use:

```java
String name = "Ada"; int score = 95;

// Concatenation:
String a = "Hello " + name + ", score " + score;
// Formatted:
String b = "Hello %s, score %d".formatted(name, score);   // String.formatted
String c = String.format("Hello %s, score %d", name, score);
// Multi-line text block + formatted:
String json = """
    { "name": "%s", "score": %d }
    """.formatted(name, score);
```

A redesigned interpolation feature may return in a future release, but **do not assume any specific
syntax** today. This is a good lesson in why you don't build on preview features.

---

## 11. Other notable JEPs in the 22–25 train

| JEP | Feature | Status note |
|---|---|---|
| 466/484 | Class-File API | Standard library API to parse/generate `.class` files (finalized in the train). |
| 474 | ZGC: Generational by default | Non-generational ZGC deprecated/removed. |
| 491 | Synchronize virtual threads without pinning | Removes most `synchronized` pinning. |
| 478 | Key Derivation Function (KDF) API | Preview crypto API; post-quantum-adjacent building blocks. |
| 496/497 | Quantum-resistant ML-KEM / ML-DSA | Post-quantum cryptography algorithms added. |
| 470/ later | PEM encodings of crypto objects | Convenience for keys/certs (preview in the train). |
| 471 | Deprecate `sun.misc.Unsafe` memory-access methods | Migrate to VarHandles / FFM API. |
| 454 | Foreign Function & Memory (FFM) API | **Final** earlier in the train — call native code & manage off-heap memory without JNI. |

### Quick FFM taste (final since the 22 train, usable in 25)

```java
import java.lang.foreign.*;
import java.lang.invoke.MethodHandle;

void main() throws Throwable {
    Linker linker = Linker.nativeLinker();
    SymbolLookup stdlib = linker.defaultLookup();
    // Bind to C's strlen(const char*) -> long
    MethodHandle strlen = linker.downcallHandle(
        stdlib.find("strlen").orElseThrow(),
        FunctionDescriptor.of(ValueLayout.JAVA_LONG, ValueLayout.ADDRESS));

    try (Arena arena = Arena.ofConfined()) {
        MemorySegment cString = arena.allocateUtf8String("hello");
        long len = (long) strlen.invoke(cString);
        System.out.println("C strlen = " + len); // 5
    }
}
```

> FFM replaces JNI for most native-interop needs. (`allocateUtf8String` is named `allocateFrom` in some
> JDKs of this train — verify the exact method name in your JDK 25 javadoc.)

---

## Summary Table

| Feature | JEP | Java 25 status | One-liner |
|---|---|---|---|
| Compact Source Files & instance `main` | 512 | Final | `void main()` with no class, `IO.println`, auto-imports — the polished beginner on-ramp. |
| Module Import Declarations | 511 | Final | `import module java.base;` pulls in a whole module's exported packages. |
| Flexible Constructor Bodies | 513 | Final | Run validation/prep statements before `super(...)`/`this(...)`. |
| Primitive Types in Patterns | 507 | Preview | `instanceof`/`switch` on primitives with safe "fits-in" semantics. |
| Stream Gatherers | 485 | Final | `Stream.gather(...)` for custom intermediate ops (windows, scan, distinctBy). |
| Scoped Values | 506 | **Final** | Immutable, inheritable per-task context; the Loom-era `ThreadLocal`. |
| Structured Concurrency | 505 | Preview (redesigned) | `StructuredTaskScope.open(Joiner...)` treats subtasks as one unit. |
| Stable Values | 502 | Preview | Set-once, lazily-initialized, constant-foldable holder. |
| Generational ZGC default | 474 | Final | ZGC is generational by default; lower overhead, sub-ms pauses. |
| AOT (Project Leyden) | (train) | Shipping/iterating | Cache class-loading/linking/warmup ahead of time for faster startup. |
| FFM API | 454 | Final | Call native code & manage off-heap memory without JNI. |
| String Templates | 430/459 | **Withdrawn** | No interpolation feature in 25 — use `String.formatted`. |

---

### Honesty recap (read this!)

- **Final & safe to use in 25:** Compact Source Files, Module Imports, Flexible Constructor Bodies,
  Stream Gatherers, Scoped Values, FFM API.
- **Still preview (need `--enable-preview`, may change):** Primitive Patterns, Structured Concurrency,
  Stable Values.
- **Gone:** String Templates (`STR."..."`) — withdrawn after the Java 21/22 previews.
- Where a JEP's *exact* landing release or method/flag spelling matters, I flagged it and you should
  confirm against the official **JDK 25 release notes and javadoc**. The concepts are accurate; some
  preview-API spellings churn between releases by design.

### Where to go next

- Re-read **`java21-features.md`** to see these features in their preview infancy — the contrast makes
  the design decisions click.
- Practice: rewrite a manual loop as a **custom Gatherer**, convert a `ThreadLocal` to a **ScopedValue**,
  and turn a verbose `Main` class into a **compact source file**.
