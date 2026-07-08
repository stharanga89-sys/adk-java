## 2024-07-08 - [Avoid stream overhead on backward list traversal]
**Learning:** Using `Lists.reverse(list).stream().findFirst()` on an ArrayList creates unnecessary stream pipeline overhead. When evaluating elements in reverse order and returning early, it destroys performance benefits of lazy evaluation.
**Action:** Use a `ListIterator` directly (via `list.listIterator(list.size())`) to traverse backwards and return immediately, avoiding allocations and stream creation.
