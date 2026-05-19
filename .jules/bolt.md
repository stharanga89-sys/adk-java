## 2024-05-24 - Efficient Backward Iteration of Synchronized Collections
**Learning:** When traversing synchronized collections backwards, using `new ArrayList<>(...)` combined with `Collections.reverse()` incurs heavy O(N) overhead and allocations. Direct traversal using `ListIterator` can throw `IllegalMonitorStateException`.
**Action:** Always capture a fast array snapshot using `list.toArray(new Type[0])` and iterate the array backwards. The `toArray()` method on `SynchronizedCollection` is inherently synchronized and thread-safe without manual synchronization blocks.
