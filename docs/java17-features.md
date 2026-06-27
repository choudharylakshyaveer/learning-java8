# Java 17 (LTS) — All Features Explained for Learners

> A practical, example-driven tour of every major language and API feature that became
> **final / standard by Java 17** (the LTS release that consolidates the Java 9 → 17 era).
> Each section answers: **What it is → Why it exists → Code example → Notes / gotchas.**

Java 17 is a **Long-Term Support (LTS)** release. It is the version most teams jumped to
after Java 8 and Java 11, because it folds in years of preview features that finally
"graduated" to standard: records, sealed classes, switch expressions, text blocks, and
pattern matching for `instanceof`. This document walks each of them with runnable code.

> All code below compiles and runs on a standard JDK 17 (`javac` / `java` 17). Where a
> feature arrived earlier (e.g. `var` in Java 10), the introducing version is noted, but
> everything here is **final and stable in 17**.

---

## Table of Contents

**Language features**
1. [`var` — Local-Variable Type Inference (Java 10)](#1-var--local-variable-type-inference-java-10)
2. [Switch Expressions (Java 14)](#2-switch-expressions-java-14)
3. [Text Blocks (Java 15)](#3-text-blocks-java-15)
4. [Records (Java 16)](#4-records-java-16)
5. [Pattern Matching for `instanceof` (Java 16)](#5-pattern-matching-for-instanceof-java-16)
6. [Sealed Classes & Interfaces (Java 17)](#6-sealed-classes--interfaces-java-17)
7. [Enhanced Pseudo-Random Number Generators (Java 17)](#7-enhanced-pseudo-random-number-generators-java-17)

**API / platform features**
8. [New `String` Methods through 17](#8-new-string-methods-through-17)
9. [`Optional` Additions](#9-optional-additions)
10. [Stream & Collector Additions](#10-stream--collector-additions)
11. [Immutable Collection Factories](#11-immutable-collection-factories)
12. [`Files` Convenience Methods](#12-files-convenience-methods)
13. [Helpful NullPointerExceptions (Java 14)](#13-helpful-nullpointerexceptions-java-14)
14. [The Standard HTTP Client (Java 11)](#14-the-standard-http-client-java-11)
15. [Modules, Nashorn Removal & Strong Encapsulation](#15-modules-nashorn-removal--strong-encapsulation)

[Java 17 at a Glance — Summary Table](#java-17-at-a-glance--summary-table)

---

## 1. `var` — Local-Variable Type Inference (Java 10)

### What it is
`var` lets you declare a **local variable** without writing its type explicitly. The
compiler infers the type from the initializer. The variable is still **statically and
strongly typed** — `var` is *not* `Object`, and it is *not* dynamic typing.

### Why it exists
To cut boilerplate where the type is obvious or painfully verbose, especially with
generics. `Map<String, List<Customer>> m = new HashMap<>();` repeats the type twice.

### Example
```java
import java.util.*;

public class VarDemo {
    public static void main(String[] args) {
        var greeting = "Hello";                 // inferred: String
        var count = 42;                         // inferred: int
        var list = new ArrayList<String>();     // inferred: ArrayList<String>
        var map = new HashMap<String, List<Integer>>(); // less repetition

        list.add("a");
        list.add("b");

        // var works in for-loops too
        for (var i = 0; i < list.size(); i++) {
            System.out.println(i + " = " + list.get(i));
        }
        for (var s : list) {
            System.out.println(s.toUpperCase());
        }

        // Great with verbose iterator/entry types:
        map.put("primes", List.of(2, 3, 5));
        for (var entry : map.entrySet()) {       // Map.Entry<String, List<Integer>>
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }
    }
}
```

### Notes / gotchas
- **Local variables only.** You cannot use `var` for fields, method parameters, return
  types, or `catch` clauses.
- **An initializer is required.** `var x;` is illegal — there's nothing to infer from.
- `var x = null;` is illegal — `null` has no type. Cast it: `var x = (String) null;`.
- It is a **reserved type name**, not a keyword — you can still have a variable, method,
  or package called `var` (though you shouldn't).
- Don't overuse it. `var result = process();` hides the type from a reader. Use it where
  the right-hand side already makes the type obvious.
- Beware "diamond + var": `var list = new ArrayList<>();` infers `ArrayList<Object>`,
  probably not what you wanted. Provide the type argument: `new ArrayList<String>()`.

---

## 2. Switch Expressions (Java 14)

### What it is
`switch` can now be an **expression** that produces a value, using **arrow labels**
(`case X -> ...`) and `yield` for block bodies. The classic colon/`break` form still works.

### Why it exists
The old `switch` was statement-only, fall-through by default (a classic bug source), and
verbose. The new form is concise, has **no fall-through** with arrows, and can be assigned
directly to a variable. It also supports **exhaustiveness** checking (especially with enums
and sealed types).

### Example — arrow labels and a value
```java
public class SwitchExprDemo {

    enum Day { MON, TUE, WED, THU, FRI, SAT, SUN }

    static String kind(Day day) {
        return switch (day) {
            case SAT, SUN -> "weekend";              // multiple labels, comma-separated
            case MON, TUE, WED, THU, FRI -> "weekday";
        }; // note the semicolon: this is an expression
    }

    public static void main(String[] args) {
        for (var d : Day.values()) {
            System.out.println(d + " is a " + kind(d));
        }
    }
}
```

### Example — `yield` from a block
When a case needs multiple statements, use a block and `yield` the result:
```java
static int score(String grade) {
    return switch (grade) {
        case "A" -> 4;
        case "B" -> 3;
        case "C" -> 2;
        default -> {
            System.out.println("Unknown grade: " + grade);
            yield 0;            // 'yield' produces the value of the block
        }
    };
}
```

### Example — still usable as a statement
```java
static void greet(int hour) {
    switch (hour / 12) {
        case 0 -> System.out.println("Good morning");
        default -> System.out.println("Good afternoon/evening");
    }
}
```

### Notes / gotchas
- **No fall-through** with `->`. Each arm runs exactly one expression/block.
- **Exhaustiveness:** a `switch` *expression* must cover all cases. For an enum that
  lists every constant, you may omit `default`; the compiler will even warn/err if a new
  constant is added later. For arbitrary types, include a `default`.
- Use `yield` only inside a `{ ... }` block arm; arrow arms with a single expression don't
  need it.
- You can mix on enums elegantly, and you'll see why exhaustiveness pairs beautifully with
  **sealed classes** (Section 6).
- Don't mix `:` and `->` styles in the same `switch` — it's a compile error.

---

## 3. Text Blocks (Java 15)

### What it is
A **text block** is a multi-line string literal delimited by triple quotes `"""`. It
preserves line breaks and lets you write HTML, JSON, SQL, etc. without `\n` and `+`.

### Why it exists
Concatenating multi-line strings with `"\n" +` is ugly and error-prone. Text blocks make
embedded snippets readable and reduce escaping.

### Example
```java
public class TextBlockDemo {
    public static void main(String[] args) {
        String json = """
            {
                "name": "Ada",
                "role": "engineer",
                "skills": ["java", "math"]
            }
            """;

        String sql = """
            SELECT id, name
            FROM   users
            WHERE  active = true
            ORDER  BY name
            """;

        System.out.println(json);
        System.out.println(sql);
    }
}
```

### Incidental whitespace
The compiler strips **incidental** (common leading) whitespace, determined by the least-
indented non-blank line **and** the position of the closing `"""`. So you can indent the
block to match your code without that indentation leaking into the string. To keep some
indentation, push the closing delimiter further left, or indent content past the baseline.

```java
String html = """
        <html>
            <body>
                <p>Hello</p>
            </body>
        </html>
        """;
// Leading spaces common to all lines are removed; the relative indent of <body>/<p> stays.
```

### Escapes: `\` (line continuation) and `\s` (significant space)
Two escapes are specific to text blocks:
- `\` at the **end of a line** suppresses the newline — useful to wrap a long single line.
- `\s` inserts a single space **and** prevents trailing whitespace from being stripped.

```java
String oneLongLine = """
    The quick brown fox \
    jumps over the lazy dog.""";
// -> "The quick brown fox jumps over the lazy dog." (no newline between the two source lines)

String padded = """
    red  \s
    green\s
    blue \s
    """;
// \s guarantees the trailing space on each line is preserved (not trimmed).
```

### Notes / gotchas
- The **opening** `"""` must be followed by a line terminator — content starts on the next
  line. `String x = """text"""` is a compile error.
- Trailing whitespace on each line is stripped unless you protect it with `\s`.
- The position of the **closing** `"""` controls how much leading indentation is removed.
  Put it on its own line aligned with where you want the left margin.
- A text block is just a `String` — same type, same methods, interned the same way.
- You can use `"` freely inside without escaping (only need `\"""` to embed three in a row).

---

## 4. Records (Java 16)

### What it is
A **record** is a transparent, immutable data carrier. You declare the *components*, and
the compiler generates: a `private final` field per component, a public accessor per
component (e.g. `name()`), a **canonical constructor**, plus `equals`, `hashCode`, and
`toString`.

### Why it exists
Java was infamous for boilerplate "data classes" — dozens of lines of fields, getters,
`equals`/`hashCode`/`toString`. Records reduce a value type to a single line of intent.

### Example — the basics
```java
public record Point(int x, int y) { }

class RecordDemo {
    public static void main(String[] args) {
        var p = new Point(3, 4);
        System.out.println(p.x());          // accessor: 3   (note: x(), not getX())
        System.out.println(p.y());          // 4
        System.out.println(p);              // toString: Point[x=3, y=4]

        var q = new Point(3, 4);
        System.out.println(p.equals(q));    // true  (value equality, auto-generated)
        System.out.println(p.hashCode() == q.hashCode()); // true
    }
}
```

### Compact constructor — validation & normalization
A **compact constructor** has no parameter list; it runs before the implicit field
assignment, so it's the place to validate or normalize.

```java
public record Range(int low, int high) {
    public Range {                          // compact canonical constructor
        if (low > high) {
            throw new IllegalArgumentException("low > high: " + low + " > " + high);
        }
        // You may reassign parameters to normalize; the (possibly changed)
        // values are then assigned to the fields automatically.
    }
}
```

### Custom canonical constructor & extra methods
```java
public record Temperature(double celsius) {

    // Custom (non-compact) canonical constructor: you assign fields yourself.
    public Temperature(double celsius) {
        this.celsius = Math.round(celsius * 100.0) / 100.0; // round to 2 dp
    }

    // Records can have extra (derived) methods and static factories.
    public double fahrenheit() {
        return celsius * 9.0 / 5.0 + 32.0;
    }

    public static Temperature ofFahrenheit(double f) {
        return new Temperature((f - 32.0) * 5.0 / 9.0);
    }
}
```

### Notes / gotchas
- Records are **final** and **immutable** (fields are `final`). You cannot extend a record,
  and a record cannot extend another class (it implicitly extends `java.lang.Record`). It
  **can** implement interfaces.
- You can override any generated method (`toString`, accessors, etc.) — but be careful that
  a custom `equals`/`hashCode` stays consistent.
- Components can't be `static`, but records **can** declare static fields and methods.
- Immutability is **shallow**: `record Holder(List<String> items)` still exposes a mutable
  list. Defensively copy in a compact constructor if you need true immutability:
  ```java
  public record Holder(List<String> items) {
      public Holder {
          items = List.copyOf(items); // unmodifiable snapshot
      }
  }
  ```
- Great as map keys, DTOs, and the data carriers in sealed hierarchies (Section 6).

---

## 5. Pattern Matching for `instanceof` (Java 16)

### What it is
`instanceof` can now **bind a variable** of the tested type in one step, eliminating the
redundant cast.

### Why it exists
The classic idiom was: test with `instanceof`, then cast to the same type on the next line.
The pattern binds and casts together, removing duplication and a class of cast bugs.

### Example
```java
public class PatternInstanceofDemo {

    static String describe(Object obj) {
        // Old way:
        //   if (obj instanceof String) {
        //       String s = (String) obj;
        //       return "string of length " + s.length();
        //   }

        // New way: 's' is bound when the test succeeds.
        if (obj instanceof String s) {
            return "string of length " + s.length();
        } else if (obj instanceof Integer i && i > 0) {  // can use 'i' in the same condition
            return "positive int " + i;
        }
        return "something else";
    }

    public static void main(String[] args) {
        System.out.println(describe("hello"));  // string of length 5
        System.out.println(describe(42));       // positive int 42
        System.out.println(describe(3.14));     // something else
    }
}
```

### Flow scoping
The bound variable is in scope **only where the compiler can prove the test passed**. This
is called *flow scoping* and it's smarter than block scoping:

```java
static void demo(Object obj) {
    if (!(obj instanceof String s)) {
        return;                 // if we get past here, obj is NOT a String
    }
    // 's' IS in scope here, because the method only continues when the test was true.
    System.out.println(s.toUpperCase());
}
```

```java
static int len(Object obj) {
    // Short-circuit && extends the binding's scope to the right operand:
    return (obj instanceof String s && s.length() > 3) ? s.length() : -1;
}
```

### Notes / gotchas
- The binding is effectively final in the matched branch; reassigning it is discouraged and
  can break flow analysis.
- With `||`, the binding generally is **not** in scope on the right side (the left being
  false says nothing about the type).
- This is the seed of full **pattern matching for switch** (a preview in 17, standardized
  later). In 17 you have it for `instanceof`; the same binding idea extends to `switch` in
  newer JDKs.

---

## 6. Sealed Classes & Interfaces (Java 17)

### What it is
A **sealed** type restricts *which* other classes or interfaces may extend/implement it,
via a `permits` clause. Each permitted subtype must itself be `final`, `sealed`, or
`non-sealed`.

### Why it exists
Sometimes you want a closed set of subtypes — e.g. `Shape` is *only* `Circle`, `Square`, or
`Triangle`. Sealing lets the compiler (and readers) know the full hierarchy, enabling
**exhaustive** handling and safer modeling of "algebraic data types".

### Example
```java
public sealed interface Shape
        permits Circle, Square, Rectangle {
}

record Circle(double radius) implements Shape { }
record Square(double side) implements Shape { }
record Rectangle(double w, double h) implements Shape { }
```

The three subtype options:
- `final` — cannot be extended further (records are implicitly final, so the above works).
- `sealed` — continues the restriction with its own `permits` clause.
- `non-sealed` — re-opens the hierarchy: anyone may extend this subtype.

```java
public sealed class Animal permits Dog, Cat, Reptile { }

final class Dog extends Animal { }                 // closed
non-sealed class Reptile extends Animal { }        // re-opened: anyone may extend Reptile
sealed class Cat extends Animal permits Lion { }   // narrows further
final class Lion extends Cat { }
```

### Exhaustiveness synergy with `switch`
Because the compiler knows every permitted subtype, a `switch` (using pattern matching in
later JDKs, or `instanceof` chains in 17) can be checked for completeness.

```java
static double area(Shape s) {
    // In Java 17 you can branch with pattern-matching instanceof:
    if (s instanceof Circle c)        return Math.PI * c.radius() * c.radius();
    else if (s instanceof Square sq)  return sq.side() * sq.side();
    else if (s instanceof Rectangle r) return r.w() * r.h();
    // Because Shape is sealed, you (and reviewers) know these are ALL the cases.
    throw new IllegalStateException("Unreachable: unknown Shape " + s);
}
```

### Notes / gotchas
- Permitted subtypes must be **accessible** to the sealed type and (by default) in the
  **same module**, or the **same package** if in the unnamed module. Typically you keep
  them in the same file or package.
- If all permitted subtypes are declared in the **same source file**, you may omit the
  `permits` clause — the compiler infers it.
- Each direct subclass *must* declare exactly one of `final` / `sealed` / `non-sealed`,
  or compilation fails.
- Sealing + records is the idiomatic Java way to model a closed set of data shapes
  (an "algebraic data type"), and pairs naturally with switch exhaustiveness.

---

## 7. Enhanced Pseudo-Random Number Generators (Java 17)

### What it is
A new interface hierarchy rooted at `java.util.random.RandomGenerator`, plus a factory
(`RandomGeneratorFactory`) and many new algorithms (e.g. the `Xoroshiro`/`Xoshiro` and
`LXM` families). Existing `Random`, `SecureRandom`, `ThreadLocalRandom`, and
`SplittableRandom` are retrofitted to implement `RandomGenerator`.

### Why it exists
The old API hard-coded a single mediocre algorithm in `Random` and had inconsistent,
duplicated methods across classes. The new uniform interface lets you swap algorithms,
discover them by name, and use streams of random values — without changing call sites.

### Example — uniform interface & streams
```java
import java.util.random.RandomGenerator;
import java.util.random.RandomGeneratorFactory;

public class RngDemo {
    public static void main(String[] args) {
        // Get a default generator (programs to the interface, not a concrete class):
        RandomGenerator rng = RandomGenerator.getDefault();

        System.out.println(rng.nextInt(100));    // 0..99
        System.out.println(rng.nextDouble());    // 0.0..1.0
        System.out.println(rng.nextBoolean());

        // Streams of random numbers:
        rng.ints(5, 1, 7)                        // 5 dice rolls in [1,7)
           .forEach(System.out::println);

        // Pick a specific algorithm by name:
        RandomGenerator x = RandomGeneratorFactory.of("Xoshiro256PlusPlus").create(42L);
        System.out.println("seeded: " + x.nextLong());

        // Discover all available algorithms:
        RandomGeneratorFactory.all()
            .map(f -> f.name())
            .sorted()
            .forEach(System.out::println);
    }
}
```

### Notes / gotchas
- For **security-sensitive** randomness (tokens, keys), still use `SecureRandom` — the new
  fast algorithms are *not* cryptographically secure.
- `RandomGenerator.getDefault()` is the easy on-ramp; name-based factories give
  reproducible, algorithm-specific streams.
- Splittable/jumpable sub-interfaces (`SplittableGenerator`, `JumpableGenerator`) support
  parallel/stream workloads better than the legacy `Random` (which is synchronized).
- Old code using `new Random()` keeps working — it now *is* a `RandomGenerator`.

---

## 8. New `String` Methods through 17

A cluster of convenience methods landed in Java 11 (and a couple in 12/15). All standard in 17.

### `isBlank()`, `strip()`, `stripLeading()`, `stripLeading()`/`stripTrailing()`
`strip` is Unicode-aware (unlike the old `trim()`, which only handles ASCII ≤ U+0020).

```java
public class StringMethodsDemo {
    public static void main(String[] args) {
        System.out.println("   ".isBlank());          // true (empty or only whitespace)
        System.out.println("  hi  ".strip());         // "hi"
        System.out.println("  hi  ".stripLeading());  // "hi  "
        System.out.println("  hi  ".stripTrailing()); // "  hi"

        // lines(): split on line terminators into a Stream<String>
        String poem = "roses\nare\nred";
        poem.lines().forEach(System.out::println);    // roses / are / red
        System.out.println("count = " + poem.lines().count());

        // repeat(n): concatenate the string n times
        System.out.println("=".repeat(20));           // ====================
        System.out.println("ab".repeat(3));           // ababab

        // formatted(...): instance form of String.format (Java 15)
        String msg = "Hello %s, you are %d".formatted("Ada", 30);
        System.out.println(msg);                      // Hello Ada, you are 30

        // chars(): IntStream of char values — handy for analysis
        long vowels = "education".chars()
                                 .filter(c -> "aeiou".indexOf(c) >= 0)
                                 .count();
        System.out.println("vowels = " + vowels);     // 5
    }
}
```

### Notes / gotchas
- Prefer `strip()` over `trim()` for modern, Unicode-correct trimming.
- `repeat(0)` returns `""`; a negative count throws `IllegalArgumentException`.
- `lines()` is lazy and does not include the line terminators themselves.
- `formatted` is just sugar over `String.format(this, args)`.
- `chars()` yields `int` code units, not `char` — cast or compare numerically as above.

---

## 9. `Optional` Additions

Java 9 added `or`, `ifPresentOrElse`, and `stream` to `Optional`.

```java
import java.util.Optional;
import java.util.List;

public class OptionalDemo {
    public static void main(String[] args) {
        Optional<String> present = Optional.of("value");
        Optional<String> empty   = Optional.empty();

        // or(...) : supply a fallback Optional if this one is empty
        String result = empty.or(() -> Optional.of("fallback")).get();
        System.out.println(result);                 // fallback

        // ifPresentOrElse : action if present, else a "empty" action
        present.ifPresentOrElse(
            v  -> System.out.println("got " + v),
            () -> System.out.println("nothing here")
        );
        empty.ifPresentOrElse(
            v  -> System.out.println("got " + v),
            () -> System.out.println("nothing here")  // this runs
        );

        // stream() : 0-or-1 element stream — great for flat-mapping out empties
        List<Optional<String>> opts = List.of(Optional.of("a"), Optional.empty(), Optional.of("c"));
        List<String> kept = opts.stream()
                                .flatMap(Optional::stream)   // drops the empties
                                .toList();
        System.out.println(kept);                   // [a, c]
    }
}
```

### Notes / gotchas
- `or` takes a `Supplier<Optional<T>>` (lazy); `orElseGet` takes a `Supplier<T>` (the value).
- `Optional.stream()` is the clean way to turn a collection of `Optional`s into the present
  values without `filter(Optional::isPresent).map(Optional::get)`.
- Don't use `Optional` for fields or method parameters; it's designed for return values.

---

## 10. Stream & Collector Additions

A grab-bag of stream powers that accumulated through Java 9–16, all standard in 17.

### `Stream.toList()` (Java 16)
A shortcut for `collect(Collectors.toList())` that returns an **unmodifiable** list.
```java
import java.util.List;
import java.util.stream.Stream;

List<Integer> squares = Stream.of(1, 2, 3, 4)
                              .map(n -> n * n)
                              .toList();           // [1, 4, 9, 16], unmodifiable
```

### `Stream.ofNullable(x)` (Java 9)
A 0-or-1 element stream depending on whether the value is null — avoids null checks.
```java
String maybe = null;
long n = Stream.ofNullable(maybe).count();          // 0  (would be 1 if non-null)
```

### `Stream.iterate(seed, hasNext, next)` (Java 9)
A "for-loop as a stream" with a built-in stop condition.
```java
import java.util.stream.IntStream;
import java.util.stream.Stream;

Stream.iterate(1, n -> n <= 100, n -> n * 2)        // 1,2,4,...,64
      .forEach(System.out::println);
```

### `takeWhile` / `dropWhile` (Java 9)
Take/drop a leading run of elements while a predicate holds (best on ordered streams).
```java
import java.util.List;
var nums = List.of(1, 2, 3, 4, 1, 2);
System.out.println(nums.stream().takeWhile(n -> n < 4).toList()); // [1, 2, 3]
System.out.println(nums.stream().dropWhile(n -> n < 4).toList()); // [4, 1, 2]
```

### `Collectors.teeing` (Java 12)
Feed the stream to **two** collectors and merge their results — one pass, two aggregates.
```java
import java.util.stream.Stream;
import static java.util.stream.Collectors.*;

double average = Stream.of(1, 2, 3, 4, 5)
    .collect(teeing(
        summingInt(i -> i),     // downstream 1: sum
        counting(),             // downstream 2: count
        (sum, count) -> sum / (double) count));   // merge -> 3.0
System.out.println(average);
```

### `mapMulti` (Java 16)
A push-style alternative to `flatMap`: instead of returning a stream per element, you
*push* zero or more outputs into a consumer. Useful when each element fans out cheaply.
```java
import java.util.List;
import java.util.stream.Stream;

List<Integer> doubled = Stream.of(1, 2, 3)
    .<Integer>mapMulti((n, downstream) -> {
        downstream.accept(n);
        downstream.accept(n * 10);
    })
    .toList();                                   // [1, 10, 2, 20, 3, 30]
System.out.println(doubled);
```

### Notes / gotchas
- `toList()` returns an **immutable** list — calling `add` throws
  `UnsupportedOperationException`. Use `collect(Collectors.toCollection(ArrayList::new))`
  if you need mutability.
- `takeWhile`/`dropWhile` are deterministic only on **ordered** streams; on unordered
  parallel streams the result is implementation-defined.
- `iterate(seed, hasNext, next)` stops as soon as `hasNext` is false — no `limit` needed.
- `mapMulti` shines when the fan-out is small and you want to avoid allocating an
  intermediate stream per element; otherwise `flatMap` is clearer.

---

## 11. Immutable Collection Factories

### `List.of`, `Set.of`, `Map.of`, `Map.entry`, `Map.ofEntries` (Java 9)
Concise, **immutable** collection literals.
```java
import java.util.*;

var list = List.of("a", "b", "c");
var set  = Set.of(1, 2, 3);
var map  = Map.of("one", 1, "two", 2);          // up to 10 key/value pairs

// For more entries (or to be explicit), use Map.entry + Map.ofEntries:
var big = Map.ofEntries(
    Map.entry("a", 1),
    Map.entry("b", 2),
    Map.entry("c", 3)
);
System.out.println(big);
```

### `Collectors.toUnmodifiableList/Set/Map` (Java 10)
Collect a stream straight into an immutable collection.
```java
import java.util.List;
import java.util.stream.Stream;
import static java.util.stream.Collectors.*;

List<String> upper = Stream.of("a", "b", "c")
    .map(String::toUpperCase)
    .collect(toUnmodifiableList());             // [A, B, C], immutable
```

### Notes / gotchas
- These collections are **truly immutable** — any mutator throws
  `UnsupportedOperationException`.
- `null` elements/keys/values are **not allowed** — `List.of("x", null)` throws NPE.
- `Set.of` and `Map.of` reject **duplicate** elements/keys at construction time
  (`IllegalArgumentException`), unlike `new HashSet<>()`.
- Iteration order of `Set.of`/`Map.of` is unspecified and may vary between runs.
- `Stream.toList()` (Section 10) and `toUnmodifiableList()` both give immutable lists; the
  former is shorter, the latter composes inside larger collector chains.

---

## 12. `Files` Convenience Methods

### `Files.readString` / `Files.writeString` (Java 11)
Read or write an entire file as a `String` in one call (UTF-8 by default).
```java
import java.nio.file.*;
import java.io.IOException;

public class FilesDemo {
    public static void main(String[] args) throws IOException {
        Path path = Path.of("greeting.txt");

        Files.writeString(path, "Hello, file!\nSecond line.");
        String content = Files.readString(path);
        System.out.println(content);
    }
}
```

### `Files.mismatch` (Java 12)
Compare two files byte-for-byte. Returns the position of the first mismatch, or `-1` if the
files are identical.
```java
import java.nio.file.*;
import java.io.IOException;

public class MismatchDemo {
    public static void main(String[] args) throws IOException {
        Path a = Files.writeString(Path.of("a.txt"), "hello world");
        Path b = Files.writeString(Path.of("b.txt"), "hello worle");

        long pos = Files.mismatch(a, b);
        System.out.println(pos == -1 ? "identical" : "first diff at byte " + pos); // 10
    }
}
```

### Notes / gotchas
- `readString` loads the whole file into memory — fine for config/small files, not for huge
  ones (use `Files.lines` / buffered streams there).
- Both default to **UTF-8**; pass a `Charset` overload if you need another encoding.
- `mismatch` returns `-1` for identical files, **including** two empty files.

---

## 13. Helpful NullPointerExceptions (Java 14)

### What it is
The JVM now describes **exactly which variable or call was null** in an NPE message,
instead of just a line number. Enabled by default since Java 15 (a flag in 14).

### Why it exists
`NullPointerException` at `a.b.c.d` used to leave you guessing which link in the chain was
null. The new messages name the culprit.

### Example
```java
public class NpeDemo {
    static class Address { String city; }
    static class User { Address address; }

    public static void main(String[] args) {
        User user = new User();          // user.address is null
        System.out.println(user.address.city.length());
    }
}
```
Running this prints a message like:
```
Exception in thread "main" java.lang.NullPointerException:
    Cannot read field "city" because "user.address" is null
        at NpeDemo.main(NpeDemo.java:9)
```

### Notes / gotchas
- The detail message pinpoints the null reference (here `user.address`), saving debugging
  time on long chains.
- It's on by default in Java 15+; in Java 14 you'd enable
  `-XX:+ShowCodeDetailsInExceptionMessages`.
- Don't rely on the exact wording in code/tests — treat it as a human-readable diagnostic.

---

## 14. The Standard HTTP Client (Java 11)

### What it is
`java.net.http.HttpClient` is a modern, built-in HTTP client supporting HTTP/2,
synchronous and asynchronous calls, and a fluent builder API. Incubated in 9/10, **standard
in 11**.

### Why it exists
The old `HttpURLConnection` was clunky and verbose. The new client is fluent, supports
HTTP/2 and WebSocket, and integrates with `CompletableFuture` for async.

### Example — a small synchronous GET
```java
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class HttpGetDemo {
    public static void main(String[] args) throws Exception {
        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create("https://httpbin.org/get"))
            .GET()
            .header("Accept", "application/json")
            .build();

        HttpResponse<String> response =
            client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("Status: " + response.statusCode());
        System.out.println("Body:\n" + response.body());
    }
}
```

### Example — asynchronous variant
```java
client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
      .thenApply(HttpResponse::body)
      .thenAccept(System.out::println)
      .join();   // wait for completion in this demo
```

### Notes / gotchas
- One `HttpClient` is reusable and thread-safe — create it once, share it.
- `BodyHandlers` decide how the body is consumed: `ofString()`, `ofByteArray()`,
  `ofFile(path)`, `ofLines()`, etc.
- `send` is blocking; `sendAsync` returns a `CompletableFuture` for non-blocking flows.
- Defaults to HTTP/2 with automatic fallback to HTTP/1.1.

---

## 15. Modules, Nashorn Removal & Strong Encapsulation

### Modules (JPMS — Java 9)
The **Java Platform Module System** lets you declare a module with a `module-info.java`,
controlling which packages are exported and which modules it requires. It enables reliable
configuration and strong encapsulation of internal packages.
```java
// module-info.java (at the source root of the module)
module com.example.app {
    requires java.net.http;            // depend on another module
    exports com.example.app.api;       // make this package visible to others
    // internal packages stay hidden unless exported
}
```
Most application developers can keep using the classpath; modules are most valuable for
libraries and for shrinking runtimes with `jlink`.

### Nashorn removed (Java 15)
The **Nashorn JavaScript engine** (added in Java 8) was deprecated in 11 and **removed in
Java 15**. If you need to run JavaScript on the JVM today, use **GraalVM's JavaScript
engine** instead. Code that imported `jdk.nashorn.*` will not compile on 17.

### Strong encapsulation by default (Java 16/17)
Through Java 9–15, internal JDK APIs (e.g. `sun.misc.Unsafe` packages) were accessible with
warnings via the `--illegal-access` flag. Starting in **Java 16** the default became
**deny**, and in **Java 17** the `--illegal-access` flag was effectively removed: internal
JDK packages are **strongly encapsulated** and cannot be reflectively accessed unless the
module explicitly opens them.

### Notes / gotchas
- If an old library reflects into JDK internals, on 17 it may fail at runtime; you can grant
  case-by-case access with `--add-opens java.base/java.lang=ALL-UNNAMED` (a migration crutch,
  not a fix).
- Removing Nashorn and tightening encapsulation are the kind of cleanups that make jumping
  *to* 17 occasionally require dependency upgrades — budget for it.

---

## Java 17 at a Glance — Summary Table

| Feature | JEP | Standard in | One-liner |
|---|---|---|---|
| `var` local-variable type inference | JEP 286 | Java 10 | Infer the type of a local variable from its initializer. |
| Switch expressions | JEP 361 | Java 14 | `switch` that returns a value, with `->` arms and `yield`. |
| Helpful NullPointerExceptions | JEP 358 | Java 14 (on by default 15) | NPE messages name the exact null variable. |
| Text blocks | JEP 378 | Java 15 | Multi-line string literals with `"""` and smart indentation. |
| Nashorn removed | JEP 372 | Java 15 | The built-in JavaScript engine is gone; use GraalVM JS. |
| Records | JEP 395 | Java 16 | One-line immutable data carriers with auto `equals`/`hashCode`/`toString`. |
| Pattern matching for `instanceof` | JEP 394 | Java 16 | Test and bind a typed variable in one step (flow-scoped). |
| `Stream.toList()` / `mapMulti` | — | Java 16 | Immutable list shortcut; push-style flat-mapping. |
| Strong encapsulation of JDK internals | JEP 396 / 403 | Java 16 / 17 | Internal packages locked down by default; `--illegal-access` removed. |
| Sealed classes & interfaces | JEP 409 | Java 17 | `sealed ... permits` restricts the subtype set (with `non-sealed`). |
| Enhanced PRNGs | JEP 356 | Java 17 | `RandomGenerator` interface, new algorithms, factory discovery. |
| New `String` methods | — | Java 11–15 | `isBlank`, `strip*`, `lines`, `repeat`, `formatted`, `chars`. |
| `Optional` additions | — | Java 9 | `or`, `ifPresentOrElse`, `stream`. |
| Stream/Collector additions | — | Java 9–12 | `ofNullable`, `iterate(3-arg)`, `takeWhile`/`dropWhile`, `teeing`. |
| Immutable collection factories | JEP 269 (streams) | Java 9–10 | `List/Set/Map.of`, `Map.entry`, `toUnmodifiable*`. |
| `Files.readString` / `writeString` / `mismatch` | — | Java 11–12 | Whole-file String I/O and byte-level file comparison. |
| Standard HTTP Client | JEP 321 | Java 11 | Fluent `java.net.http.HttpClient` with HTTP/2 and async. |
| Java Platform Module System | JEP 261 | Java 9 | `module-info.java` for explicit dependencies and encapsulation. |

---

### Putting it together — a tiny end-to-end example
This snippet uses sealed types, records, pattern matching, switch expressions, text blocks,
`var`, and `Stream.toList()` together:

```java
import java.util.List;

public sealed interface Json permits JsonString, JsonNumber, JsonArray { }
record JsonString(String value) implements Json { }
record JsonNumber(double value) implements Json { }
record JsonArray(List<Json> items) implements Json { }

class JsonRenderer {
    static String render(Json node) {
        if (node instanceof JsonString s)  return "\"" + s.value() + "\"";
        else if (node instanceof JsonNumber n) return String.valueOf(n.value());
        else if (node instanceof JsonArray a) {
            var parts = a.items().stream().map(JsonRenderer::render).toList();
            return "[" + String.join(", ", parts) + "]";
        }
        throw new IllegalStateException("Unknown Json node"); // sealed => we covered all
    }

    public static void main(String[] args) {
        Json doc = new JsonArray(List.of(
            new JsonString("hi"),
            new JsonNumber(42),
            new JsonArray(List.of(new JsonNumber(1), new JsonNumber(2)))
        ));
        System.out.println(render(doc));   // ["hi", 42.0, [1.0, 2.0]]

        String summary = """
            Rendered a Json document using:
              - sealed interface + records
              - pattern-matching instanceof
              - Stream.toList() and var
            """;
        System.out.println(summary);
    }
}
```

---

*Happy learning! Java 17 is the version where a decade of modern-language ideas finally
becomes the comfortable default. Master the seven language features above and the rest of
the platform improvements will feel natural.*
