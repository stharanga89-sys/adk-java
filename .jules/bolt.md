## 2024-05-12 - Synchronized Collection Traversal Anti-Pattern
**Learning:** Reversing `Session.events()` using `new ArrayList<>(session.events())` followed by `Collections.reverse()` is a significant architectural bottleneck. It creates O(N) memory allocation and O(N) traversal overhead on a highly-contended synchronized collection used in the core agent routing loop.
**Action:** Always capture a thread-safe array snapshot using `SynchronizedCollection.toArray(new Type[0])` and iterate backwards by index to avoid deadlocks, memory overhead, and locking contention.
