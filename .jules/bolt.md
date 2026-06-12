## 2024-06-12 - Backward Iteration Over Synchronized Collections
**Learning:** When traversing `session.events()` (a synchronized collection) backwards, using `new ArrayList<>(...)` combined with `Collections.reverse()` creates unnecessary list views, stream wrappers, and CPU/memory overhead. Furthermore, doing this or a standard iteration inside a `synchronized` block while calling alien methods risks deadlocks.
**Action:** Safely snapshot the collection to an array (`list.toArray(new Type[0])`) and iterate backwards over the array (`for (int i = arr.length - 1; i >= 0; i--)`).
