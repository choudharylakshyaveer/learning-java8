# Java Parallel Streams — The Complete Guide

A comprehensive, practical reference covering **every** way to obtain, control, and
reason about parallel streams in modern Java (JDK 8 → JDK 25). All snippets are
runnable as-is inside `main` unless stated otherwise.

> A companion class lives at
> `src/main/java/org/example/streams/parallel/ParallelStreams.java` (package
> `org.example`). This document is self-contained; you do not need to read that
> class to follow along.

---

## Table of Contents

1. [What a Parallel Stream Is](#1-what-a-parallel-stream-is)
2. [The Common ForkJoinPool, Splitting & Joining](#2-the-common-forkjoinpool-splitting--joining)
3. [All Ways to Obtain & Control Parallelism](#3-all-ways-to-obtain--control-parallelism)
   - [3.1 `Collection.parallelStream()`](#31-collectionparallelstream)
   - [3.2 `stream().parallel()`](#32-streamparallel)
   - [3.3 `stream().sequential()` and the last-call-wins rule](#33-streamsequential-and-the-last-call-wins-rule)
   - [3.4 `BaseStream.isParallel()`](#34-basestreamisparallel)
   - [3.5 `stream().unordered()`](#35-streamunordered)
   - [3.6 Primitive & array & spliterator sources](#36-primitive--array--spliterator-sources)
4. [Correctness Rules (and a WRONG vs CORRECT example)](#4-correctness-rules)
5. [`reduce` and `collect` with a Combiner](#5-reduce-and-collect-with-a-combiner)
6. [Thread-Safety in Parallel Pipelines](#6-thread-safety-in-parallel-pipelines)
7. [Ordering: `forEach` vs `forEachOrdered`](#7-ordering-foreach-vs-foreachordered)
8. [Custom ForkJoinPool](#8-custom-forkjoinpool)
9. [Performance: When Parallel Helps vs Hurts](#9-performance-when-parallel-helps-vs-hurts)
10. [Pitfalls + "Should I Parallelize?" Checklist](#10-pitfalls--should-i-parallelize-checklist)
11. [Cheat-Sheet Table](#11-cheat-sheet-table)

---

## 1. What a Parallel Stream Is

A **stream** is a pipeline of operations over a source of elements. A **sequential**
stream processes elements on a single thread, one element at a time, in the
source's encounter order. A **parallel** stream splits the source into chunks,
processes those chunks **concurrently on multiple threads**, then combines the
partial results back into one.

The same Stream API expresses both modes. You write the pipeline once; switching
between sequential and parallel is a single method call:

```java
import java.util.List;

List<Integer> nums = List.of(1, 2, 3, 4, 5, 6, 7, 8);

// Sequential
int seq = nums.stream()
              .mapToInt(Integer::intValue)
              .map(n -> n * n)
              .sum();

// Parallel — identical pipeline, one extra call
int par = nums.parallelStream()
              .mapToInt(Integer::intValue)
              .map(n -> n * n)
              .sum();

System.out.println(seq + " == " + par); // 204 == 204
```

Parallelism is **opt-in** and only pays off when the work can be divided cheaply
and the per-element work is substantial. It is *not* free: there is overhead to
split the source, schedule tasks, and merge results.

Key mental model:

- **Split** the source into sub-ranges (via a `Spliterator`).
- **Apply** the (stateless) intermediate operations to each sub-range in parallel.
- **Combine** the partial results (via a reduction / combiner) into the final
  answer.

---

## 2. The Common ForkJoinPool, Splitting & Joining

### The common pool

By default, **all** parallel streams in a JVM run their tasks on a single shared
thread pool: `ForkJoinPool.commonPool()`. Its parallelism (number of worker
threads) defaults to:

```
Runtime.getRuntime().availableProcessors() - 1
```

So on an 8-core machine the common pool has 7 workers; together with the calling
thread (which also participates), roughly 8 threads do the work.

```java
import java.util.concurrent.ForkJoinPool;

System.out.println(ForkJoinPool.commonPool().getParallelism());
System.out.println(Runtime.getRuntime().availableProcessors());
```

You can change the common pool size globally with a system property (set before
the pool is first used, typically via JVM flag):

```
-Djava.util.concurrent.ForkJoinPool.common.parallelism=16
```

> **Caution:** the common pool is shared by your *entire* application. A long /
> blocking parallel-stream task starves every other parallel stream. For
> isolation, use a [custom ForkJoinPool](#8-custom-forkjoinpool).

### Spliterator — how splitting works

A `Spliterator` ("splittable iterator") is the engine of parallel streams. Its
core method is:

```java
Spliterator<T> trySplit();
```

`trySplit()` attempts to peel off a prefix of the elements into a *new*
spliterator, leaving the rest in the original. The framework recursively splits
until chunks are small enough to process directly, then **forks** sub-tasks for
each chunk and **joins** their results.

How well a source splits determines parallel efficiency:

| Source                         | Split quality | Why |
|--------------------------------|---------------|-----|
| `ArrayList`, arrays, `IntStream.range` | Excellent | Random access → split by index in O(1), even halves |
| `HashSet`, `TreeMap`           | Good          | Splits by internal structure |
| `LinkedList`                   | Poor          | Must traverse to split; uneven chunks |
| `Stream.iterate`, `BufferedReader.lines` | Poor | Inherently sequential / unknown size |

A spliterator also reports **characteristics** (`SIZED`, `ORDERED`, `SORTED`,
`DISTINCT`, `IMMUTABLE`, `CONCURRENT`, ...) that let the framework optimize. For
example, a `SIZED` source supports balanced splitting; an `ORDERED` source forces
encounter-order preservation (which can cost performance).

```java
import java.util.List;
import java.util.Spliterator;

Spliterator<Integer> sp = List.of(1, 2, 3, 4, 5, 6, 7, 8).spliterator();
System.out.println("size=" + sp.estimateSize());           // 8
Spliterator<Integer> prefix = sp.trySplit();               // split in half
System.out.println("prefix size=" + prefix.estimateSize()); // 4
System.out.println("remaining size=" + sp.estimateSize());  // 4
System.out.println("ORDERED? " + sp.hasCharacteristics(Spliterator.ORDERED));
```

---

## 3. All Ways to Obtain & Control Parallelism

### 3.1 `Collection.parallelStream()`

Every `Collection` exposes a shortcut that returns a stream already in parallel
mode:

```java
import java.util.List;

List<String> names = List.of("ann", "bob", "cara", "dan");

long count = names.parallelStream()
                  .filter(s -> s.length() > 3)
                  .count();
System.out.println(count); // 2
```

`parallelStream()` is exactly equivalent to `stream().parallel()` — a convenience
that produces a parallel stream in one call.

### 3.2 `stream().parallel()`

`parallel()` is an intermediate operation on `BaseStream` that returns an
equivalent stream that is parallel. It can be called on any stream, regardless of
its source:

```java
import java.util.stream.Stream;

int total = Stream.of(1, 2, 3, 4, 5)
                  .parallel()                 // switch to parallel
                  .mapToInt(Integer::intValue)
                  .sum();
System.out.println(total); // 15
```

Because parallelism is a property of the *whole pipeline* (decided at the terminal
operation), it does not matter *where* in the chain you call `parallel()` — the
entire pipeline runs in parallel:

```java
Stream.of(1, 2, 3)
      .map(x -> x + 1)
      .parallel()        // affects the whole pipeline, not just downstream ops
      .forEach(System.out::println);
```

### 3.3 `stream().sequential()` and the last-call-wins rule

`sequential()` is the inverse of `parallel()` — it returns an equivalent
sequential stream. Because mode is a single pipeline-wide flag, **the last call
wins**: if you toggle `parallel()` and `sequential()` multiple times, only the
final one before the terminal operation matters.

```java
import java.util.stream.IntStream;

boolean isParallel = IntStream.range(0, 100)
        .parallel()      // -> parallel
        .sequential()    // -> sequential
        .parallel()      // -> parallel
        .sequential()    // -> sequential   <-- LAST CALL WINS
        .boxed()
        .parallel()      // -> parallel
        .sequential()    // -> sequential   <-- this is the final state
        .isParallel();

System.out.println(isParallel); // false
```

> Toggling does **not** create separate "sequential then parallel" stages. There
> is exactly one flag for the pipeline, resolved when the terminal op runs.

### 3.4 `BaseStream.isParallel()`

`isParallel()` reports whether the stream *would* execute in parallel if a terminal
operation were invoked now. Useful for debugging and assertions:

```java
import java.util.List;
import java.util.stream.Stream;

Stream<Integer> s = List.of(1, 2, 3).stream();
System.out.println(s.isParallel());            // false

Stream<Integer> p = List.of(1, 2, 3).parallelStream();
System.out.println(p.isParallel());            // true

System.out.println(Stream.of(1).parallel().sequential().isParallel()); // false
```

Note: `isParallel()` is a query, not a terminal operation; it does not consume the
stream.

### 3.5 `stream().unordered()`

Some sources/pipelines carry an **encounter order** (e.g. `List`, arrays). Many
operations promise to respect that order, which can constrain parallel execution
and cost performance. `unordered()` returns an equivalent stream that **drops the
ordering constraint**, freeing the runtime to use cheaper strategies.

It changes the *semantics* of order-sensitive operations:

| Operation     | Ordered stream                         | After `unordered()` |
|---------------|----------------------------------------|---------------------|
| `findFirst()` | first element in encounter order       | behaves like `findAny()` |
| `findAny()`   | already allowed to return any element  | any element (often faster) |
| `limit(n)`    | first `n` in encounter order (costly in parallel) | *any* `n` (much faster in parallel) |
| `distinct()`  | keeps first occurrence in encounter order | keeps an arbitrary representative; cheaper, more parallelizable |
| `skip(n)`     | skips first `n` in encounter order     | skips an arbitrary `n` |

```java
import java.util.stream.IntStream;

// Ordered + parallel + limit: runtime must preserve order -> overhead
var ordered = IntStream.range(0, 1_000_000)
        .parallel()
        .limit(10)
        .boxed()
        .toList(); // deterministic: 0..9

// Unordered: limit may take ANY 10 -> faster, non-deterministic
var unordered = IntStream.range(0, 1_000_000)
        .parallel()
        .unordered()
        .limit(10)
        .boxed()
        .toList(); // some 10 values, order/identity not guaranteed

System.out.println(ordered);   // [0,1,...,9]
System.out.println(unordered); // e.g. [125000, 125001, ...] arbitrary
```

`findFirst()` vs `findAny()`:

```java
import java.util.List;

var list = List.of(3, 1, 4, 1, 5, 9, 2, 6);

// findFirst on an ordered parallel stream still returns the encounter-first match
int first = list.parallelStream().filter(n -> n > 2).findFirst().orElseThrow(); // 3

// findAny may return any matching element when parallel
int any = list.parallelStream().filter(n -> n > 2).findAny().orElseThrow();     // 3, 4, 5, ...
```

**Rule of thumb:** if you do not care about encounter order, call `unordered()`
before order-sensitive operations (`distinct`, `limit`, `findFirst`) to unlock
faster parallel execution.

### 3.6 Primitive & array & spliterator sources

There are several non-`Collection` ways to create a (parallel) stream:

```java
import java.util.Arrays;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

// 1) From an array — Arrays.stream(...).parallel()
int[] arr = {1, 2, 3, 4, 5, 6, 7, 8};
int sum1 = Arrays.stream(arr).parallel().sum();

// 2) IntStream.range / rangeClosed — splits perfectly (index-based)
int sum2 = IntStream.range(0, 1_000).parallel().sum();           // 0..999
int sum3 = IntStream.rangeClosed(1, 100).parallel().sum();       // 1..100 = 5050

// 3) LongStream / DoubleStream variants exist too
long sum4 = LongStream.rangeClosed(1, 1_000_000).parallel().sum();

// 4) StreamSupport.stream(spliterator, parallel) — build directly from a Spliterator
Spliterator<Integer> spliterator = java.util.List.of(10, 20, 30).spliterator();
int sum5 = StreamSupport.stream(spliterator, /* parallel = */ true)
                        .mapToInt(Integer::intValue)
                        .sum();

// 5) Stream.of(...).parallel()
String joined = Stream.of("a", "b", "c").parallel().reduce("", String::concat);

System.out.println(sum1 + " " + sum2 + " " + sum3 + " " + sum4 + " " + sum5);
```

> `IntStream.range(...).parallel()` and `Arrays.stream(primitiveArray).parallel()`
> are the **gold standard** sources for parallelism: random-access, `SIZED`, split
> in O(1), and no boxing.

---

## 4. Correctness Rules

For a parallel stream to produce the **same result** as its sequential
counterpart, your lambdas and reduction functions must obey these rules:

1. **Statelessness** — an operation's result must depend only on its input, not on
   any mutable state that could change during execution.
2. **Non-interference** — the pipeline must not modify the stream source while the
   stream is being executed.
3. **Associativity** — for reductions, `(a op b) op c` must equal `a op (b op c)`.
   Parallel reduction regroups elements arbitrarily, so a non-associative operator
   yields wrong/non-deterministic answers.
4. **Identity** — the identity value `id` of a reduction must satisfy
   `op(id, x) == x` for all `x`. (e.g. `0` for `+`, `1` for `*`, `""` for concat.)
5. **Compatible combiner** — for the 3-arg `reduce`/`collect`, the combiner must be
   associative and compatible with the accumulator:
   `combiner(identity, accumulator(identity, x)) == accumulator(identity, x)`.

### WRONG — non-associative operation

Subtraction is **not** associative, so a parallel reduction gives a *different*
answer than the sequential one (and the parallel answer is itself unstable):

```java
import java.util.stream.IntStream;

// Sequential: ((((0-1)-2)-3)-4)-5 = -15
int seq = IntStream.rangeClosed(1, 5)
        .reduce(0, (a, b) -> a - b);

// Parallel: elements are split & subtracted in arbitrary groupings, e.g.
// (0-1-2) combined with (0-3-4-5) -> wrong, and non-deterministic across runs
int par = IntStream.rangeClosed(1, 5)
        .parallel()
        .reduce(0, (a, b) -> a - b);

System.out.println("seq = " + seq);  // -15
System.out.println("par = " + par);  // e.g. 5, 3, -3 ... NOT -15
```

The root cause: `reduce(identity, op)` requires `op` to be **associative**.
Subtraction violates that.

### CORRECT — associative operation

Use an associative operator (here, addition), so grouping does not matter:

```java
import java.util.stream.IntStream;

int seq = IntStream.rangeClosed(1, 5).reduce(0, Integer::sum);            // 15
int par = IntStream.rangeClosed(1, 5).parallel().reduce(0, Integer::sum); // 15

System.out.println(seq + " == " + par); // 15 == 15 (always)
```

### WRONG — stateful lambda / interference

```java
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

List<Integer> seen = new ArrayList<>();

// BROKEN: stateful + shared mutable list mutated from many threads
IntStream.range(0, 1000).parallel()
         .filter(n -> { seen.add(n); return n % 2 == 0; }) // DATA RACE
         .count();
// `seen` may be corrupted, throw, or silently lose elements.
```

Keep lambdas pure: no shared mutable state, no side effects on the source.

---

## 5. `reduce` and `collect` with a Combiner

When a stream runs in parallel, partial results are produced **per chunk** and then
**merged**. The merge step is the *combiner*. In sequential mode the combiner is
typically never invoked — which is exactly why bugs in it hide until you go
parallel.

### `reduce(identity, accumulator, combiner)`

- `identity` — the starting/neutral value (`op(identity, x) == x`).
- `accumulator` — folds one element into a partial result: `(partial, element) -> partial`.
- `combiner` — merges two partial results: `(partial, partial) -> partial`. **Only
  used in parallel.**

```java
import java.util.List;

List<String> words = List.of("the", "quick", "brown", "fox", "jumps");

// Sum of word lengths. accumulator mixes types (int + String);
// combiner merges two int partials.
int totalLength = words.parallelStream()
    .reduce(
        0,                                  // identity
        (partialSum, word) -> partialSum + word.length(), // accumulator: (Integer, String) -> Integer
        Integer::sum                        // combiner: (Integer, Integer) -> Integer  [parallel-only]
    );

System.out.println(totalLength); // 21
```

If the combiner is wrong (e.g. not associative, or inconsistent with the
accumulator), the sequential run still looks fine but the parallel run breaks.

### `collect(supplier, accumulator, combiner)`

Mutable reduction: instead of producing new immutable partials, each chunk fills
its own **mutable container**, and the combiner **merges containers**.

- `supplier` — creates a fresh empty container per chunk (e.g. `ArrayList::new`).
- `accumulator` — adds one element to a container: `(container, element) -> void`.
- `combiner` — merges the second container into the first: `(c1, c2) -> void`.

```java
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

List<Integer> squares = IntStream.rangeClosed(1, 6)
    .boxed()
    .parallel()
    .collect(
        ArrayList::new,             // supplier: one list per chunk
        (list, n) -> list.add(n * n), // accumulator
        ArrayList::addAll           // combiner: merge chunk lists  [parallel-only]
    );

System.out.println(squares); // [1, 4, 9, 16, 25, 36]
```

Because each thread accumulates into its **own** container and only the combiner
merges them, there is no shared-state race — this is the safe pattern.

> The `Collector`-based `collect(Collector)` (e.g. `Collectors.toList()`) wraps the
> same supplier/accumulator/combiner internally and is the preferred high-level API.

---

## 6. Thread-Safety in Parallel Pipelines

### The bug: writing to a plain `ArrayList` in a parallel `forEach`

`ArrayList` is **not** thread-safe. In a parallel `forEach`, many threads call
`add()` concurrently. `add()` does an unsynchronized read-modify-write of `size`
and the backing array, so you get **lost updates, `ArrayIndexOutOfBoundsException`,
`null` holes, or a `ConcurrentModificationException`** — non-deterministically.

```java
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

List<Integer> sink = new ArrayList<>(); // NOT thread-safe

IntStream.range(0, 100_000)
         .parallel()
         .forEach(sink::add);           // DATA RACE — broken

System.out.println(sink.size());        // often != 100000; may also throw
```

### Correct alternatives

**1. Let the framework collect for you — `Collectors.toList()` (best).**

```java
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

List<Integer> safe = IntStream.range(0, 100_000)
        .parallel()
        .boxed()
        .collect(Collectors.toList()); // thread-safe by construction

System.out.println(safe.size()); // exactly 100000
```

**2. `Collectors.toConcurrentMap` for map results.**

```java
import java.util.Map;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

ConcurrentMap<String, Integer> lengths = Stream.of("a", "bb", "ccc", "dddd")
        .parallel()
        .collect(Collectors.toConcurrentMap(s -> s, String::length));

System.out.println(lengths); // {a=1, bb=2, ccc=3, dddd=4}
```

**3. A thread-safe sink — `ConcurrentLinkedQueue` (if you must use `forEach`).**

```java
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.IntStream;

ConcurrentLinkedQueue<Integer> queue = new ConcurrentLinkedQueue<>();

IntStream.range(0, 100_000)
         .parallel()
         .forEach(queue::add); // ConcurrentLinkedQueue.add is thread-safe

System.out.println(queue.size()); // exactly 100000
```

**4. `groupingByConcurrent` for grouped results (concurrent collector).**

```java
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

Map<Integer, List<String>> byLength = Stream.of("a", "bb", "cc", "ddd", "e")
        .parallel()
        .collect(Collectors.groupingByConcurrent(String::length));

System.out.println(byLength); // {1=[a, e], 2=[bb, cc], 3=[ddd]}
```

> `groupingByConcurrent` uses a single shared `ConcurrentMap` and skips the merge
> step, so it is typically faster than plain `groupingBy` in parallel — but it is
> **unordered**, so only use it when you do not need encounter order.

**Rule:** never mutate shared, non-thread-safe state from a parallel stream. Prefer
`collect(Collector)` / concurrent collectors; if you truly need side effects, use a
concurrent data structure.

---

## 7. Ordering: `forEach` vs `forEachOrdered`

`forEach` makes **no ordering guarantee**. On a parallel stream, elements are
visited in whatever order threads happen to finish — usually *not* encounter order:

```java
import java.util.stream.IntStream;

IntStream.range(0, 8)
         .parallel()
         .forEach(System.out::println); // arbitrary order, e.g. 4 5 0 1 6 7 2 3
```

`forEachOrdered` **forces encounter order**, even in parallel. The pipeline still
computes elements concurrently, but the terminal action is invoked in order:

```java
import java.util.stream.IntStream;

IntStream.range(0, 8)
         .parallel()
         .forEachOrdered(System.out::println); // always 0 1 2 3 4 5 6 7
```

**Performance cost of ordering:** `forEachOrdered` must buffer and synchronize so
results are emitted in encounter order, which serializes the terminal stage and can
erase much of the parallel benefit. Ordering also constrains operations like
`limit`, `skip`, and `distinct`.

Guidelines:

- If you do not care about order, prefer `forEach` (and consider `unordered()`).
- If you need ordered output, ask whether you actually need parallelism at all —
  `forEachOrdered` often negates it. Frequently `stream().map(...).toList()` (which
  preserves order) is clearer and just as fast.

| Terminal     | Parallel order        | Cost |
|--------------|-----------------------|------|
| `forEach`         | arbitrary        | cheapest |
| `forEachOrdered`  | encounter order  | serializes emission; can kill speedup |
| `toList()` / `collect(toList())` | encounter order preserved | moderate |

---

## 8. Custom ForkJoinPool

### Why

Every parallel stream uses `ForkJoinPool.commonPool()` *by default*. Problems:

- **Shared resource:** a heavy or blocking parallel task starves other parts of
  your app (and vice versa).
- **Blocking work:** the common pool is sized for CPU-bound work. If your stream
  does blocking I/O, it can stall every common-pool consumer.
- **Sizing:** you may want a different parallelism level for one specific workload.

The trick: a parallel-stream terminal operation submitted to a custom
`ForkJoinPool` (via `submit(...).get()`) runs its fork/join tasks on **that** pool
instead of the common pool.

### Full snippet

```java
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.LongStream;

public class CustomPoolDemo {
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        // A dedicated pool with 4 workers — isolated from the common pool.
        ForkJoinPool pool = new ForkJoinPool(4);
        try {
            long sum = pool.submit(() ->
                LongStream.rangeClosed(1, 1_000_000)
                          .parallel()
                          .map(n -> n * 2)
                          .sum()
            ).get(); // block for the result

            System.out.println("sum = " + sum);
        } finally {
            pool.shutdown(); // always release the threads
        }
    }
}
```

What happens: because the terminal `.sum()` executes *inside a task already running
on `pool`*, the ForkJoinPool machinery forks sub-tasks onto **`pool`'s** workers,
not the common pool. You get isolation and a custom parallelism level.

> Caveats: this behavior is a well-known, widely-relied-upon implementation detail
> rather than a documented contract. For Java 21+ truly blocking workloads, also
> consider virtual threads / structured concurrency instead of parallel streams.
> Always `shutdown()` the pool (try-with-resources works too, since `ForkJoinPool`
> implements `AutoCloseable` in modern JDKs).

```java
// Modern (JDK 19+) try-with-resources form:
try (ForkJoinPool pool = new ForkJoinPool(4)) {
    long sum = pool.submit(() ->
        java.util.stream.LongStream.rangeClosed(1, 1_000_000).parallel().sum()
    ).get();
    System.out.println(sum);
} // pool auto-closed
```

---

## 9. Performance: When Parallel Helps vs Hurts

Parallelism trades **coordination overhead** (splitting, task scheduling, result
merging, memory traffic) for **wall-clock speedup**. It only wins when the total
work is large enough to amortize that overhead across cores.

### Parallel tends to HELP when

- **Large N** — typically tens of thousands of elements or more.
- **CPU-bound per-element work** — non-trivial computation per element.
- **Cheaply splittable sources** — arrays, `ArrayList`, `IntStream.range`,
  `IntStream.rangeClosed` (O(1) index splits, `SIZED`).
- **No ordering / no shared mutable state** — independent, stateless operations.
- **Primitive streams** (`IntStream`/`LongStream`/`DoubleStream`) — no boxing.

### Parallel tends to HURT when

- **Small N** — overhead dominates; sequential is faster.
- **I/O-bound or blocking work** — threads block, the common pool stalls.
- **Poorly-splittable sources** — `LinkedList`, `Stream.iterate`,
  `BufferedReader.lines`, hash-based iteration on tiny sets.
- **Boxing-heavy pipelines** — `Stream<Integer>` instead of `IntStream`.
- **Order-sensitive terminals** — `forEachOrdered`, `limit` on ordered streams.
- **Cheap per-element work** — e.g. just `x -> x + 1`; merge cost exceeds compute.

### A short benchmark (illustrative)

> Microbenchmarks are easy to get wrong (JIT warmup, dead-code elimination, GC).
> For rigorous numbers use **JMH**. The snippet below is a rough demonstration only.

```java
import java.util.stream.LongStream;

public class QuickBench {

    // Deliberately CPU-heavy per element so parallelism can pay off.
    static long heavy(long n) {
        long acc = 0;
        for (int i = 0; i < 50; i++) acc += (n ^ (acc * 31 + i));
        return acc;
    }

    static long run(boolean parallel, long n) {
        LongStream s = LongStream.rangeClosed(1, n);
        if (parallel) s = s.parallel();
        return s.map(QuickBench::heavy).sum();
    }

    public static void main(String[] args) {
        long n = 20_000_000L;

        // Warm up the JIT (results discarded).
        for (int i = 0; i < 3; i++) { run(false, 1_000_00); run(true, 1_000_00); }

        long t0 = System.nanoTime();
        long seq = run(false, n);
        long t1 = System.nanoTime();
        long par = run(true, n);
        long t2 = System.nanoTime();

        System.out.printf("sequential: %6.1f ms (sum=%d)%n", (t1 - t0) / 1e6, seq);
        System.out.printf("parallel  : %6.1f ms (sum=%d)%n", (t2 - t1) / 1e6, par);
        System.out.printf("speedup   : %.2fx%n", (double) (t1 - t0) / (t2 - t1));
    }
}
```

On a multi-core machine with this CPU-heavy `heavy()` and large N, the parallel run
should be meaningfully faster. Reduce `heavy()` to a trivial `n -> n + 1` and the
parallel version typically becomes **slower** than sequential — proving the point
that per-element cost matters.

---

## 10. Pitfalls + "Should I Parallelize?" Checklist

### Common pitfalls

- **Shared mutable state.** Mutating an `ArrayList`/`HashMap`/counter from a
  parallel `forEach` is a data race. Use collectors or concurrent structures.
- **Non-associative reductions.** Subtraction, division, non-commutative string
  building with a bad combiner → wrong, non-deterministic results.
- **Assuming order.** Parallel `forEach` does not preserve order; `findFirst` is
  more expensive than `findAny` on ordered parallel streams.
- **Boxing.** `Stream<Integer>` boxes every element; prefer `IntStream`.
- **Bad sources.** `LinkedList`, `Stream.iterate`, I/O streams split poorly.
- **Blocking the common pool.** Blocking I/O inside a common-pool parallel stream
  can stall unrelated parts of the app. Use a custom pool or avoid parallel here.
- **Tiny datasets.** For small N, the overhead makes parallel slower.
- **Nested parallelism.** A parallel stream inside another parallel stream's lambda
  contends for the same common pool — usually counterproductive.
- **Side-effecting `peek`/`map`.** Lambdas with side effects misbehave under
  parallelism and reordering.

### "Should I parallelize?" checklist

Parallelize only if you can answer **yes** to most of these:

- [ ] Is N large (≈ ≥10,000) and the per-element work non-trivial (CPU-bound)?
- [ ] Is the source cheaply splittable (array, `ArrayList`, `IntStream.range`)?
- [ ] Are all operations **stateless** and **non-interfering** (no shared mutation)?
- [ ] Is the reduction **associative** with a valid **identity** and **combiner**?
- [ ] Can you tolerate non-deterministic order (or avoid order-sensitive ops)?
- [ ] Is the work **non-blocking** (no I/O), or isolated in a **custom pool**?
- [ ] Have you **measured** that parallel is actually faster for your data?

If you cannot check most boxes, **stay sequential** — it is simpler, deterministic,
and frequently faster.

---

## 11. Cheat-Sheet Table

| Method / Variant | Returns / Type | One-line meaning |
|------------------|----------------|------------------|
| `collection.parallelStream()` | parallel `Stream` | Shortcut: stream already in parallel mode |
| `stream.parallel()` | parallel stream | Switch the whole pipeline to parallel |
| `stream.sequential()` | sequential stream | Switch the whole pipeline to sequential |
| (toggling `parallel`/`sequential`) | — | **Last call before terminal op wins** |
| `stream.isParallel()` | `boolean` | Query whether the stream would run in parallel |
| `stream.unordered()` | unordered stream | Drop encounter-order constraint for speed |
| `Arrays.stream(arr)` | stream over array | Stream from an array (`.parallel()` to parallelize) |
| `IntStream.range(a, b)` | `IntStream` | `[a, b)` primitive range — splits perfectly |
| `IntStream.rangeClosed(a, b)` | `IntStream` | `[a, b]` primitive range — splits perfectly |
| `LongStream` / `DoubleStream` | primitive streams | Same idea for `long` / `double`, no boxing |
| `StreamSupport.stream(spl, true)` | parallel stream | Build a parallel stream directly from a `Spliterator` |
| `Stream.of(...).parallel()` | parallel stream | Parallelize an explicit element stream |
| `Spliterator.trySplit()` | `Spliterator<T>` | Peel off a chunk; the engine of parallel splitting |
| `ForkJoinPool.commonPool()` | `ForkJoinPool` | Default shared pool for all parallel streams |
| `new ForkJoinPool(n)` + `submit().get()` | result | Run a parallel stream on a custom isolated pool |
| `reduce(id, acc)` | `T` | Reduction; `acc` must be **associative** |
| `reduce(id, acc, combiner)` | `U` | Reduction with combiner (combiner used **only in parallel**) |
| `collect(sup, acc, combiner)` | mutable result | Mutable reduction; per-chunk container + merge |
| `collect(Collectors.toList())` | `List` | Thread-safe ordered collection |
| `Collectors.toConcurrentMap(...)` | `ConcurrentMap` | Thread-safe parallel map collection |
| `Collectors.groupingByConcurrent(...)` | `ConcurrentMap` | Thread-safe **unordered** grouping (fast in parallel) |
| `ConcurrentLinkedQueue` | queue | Thread-safe sink for parallel `forEach` |
| `forEach(action)` | `void` | Terminal action; **no order guarantee** in parallel |
| `forEachOrdered(action)` | `void` | Terminal action in **encounter order** (serializes emission) |
| `findFirst()` | `Optional` | Encounter-first match (costlier in ordered parallel) |
| `findAny()` | `Optional` | Any match (cheaper in parallel) |
| `limit(n)` / `distinct()` / `skip(n)` | stream | Order-sensitive; cheaper after `unordered()` |

---

### Quick decision summary

- **Default to sequential.** Reach for parallel only with large, CPU-bound,
  cheaply-splittable, side-effect-free workloads — and **measure**.
- **Keep lambdas pure**, reductions **associative**, and collectors **thread-safe**.
- **Isolate** blocking/independent workloads in a **custom `ForkJoinPool`**.
- **Drop ordering** (`unordered`, `forEach`, `findAny`) when you can — it unlocks
  the real parallel wins.
