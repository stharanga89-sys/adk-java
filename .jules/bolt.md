
## 2024-05-18 - Avoid calling .get(i) in a loop on SynchronizedCollection Session.events()
**Learning:** `Session.events()` is returned as a `Collections.synchronizedList`. Traversing this list backward using a classic `for` loop with `.get(i)` is an anti-pattern as it introduces severe lock contention (O(N) locking overhead) and runs the risk of `IndexOutOfBoundsException` due to concurrent modification by other threads.
**Action:** Instead, capture a fast array snapshot using `events.toArray(new Event[0])` before iterating. The `.toArray()` method is inherently synchronized and thread-safe without needing manual `synchronized` blocks.
