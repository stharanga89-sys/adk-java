## 2024-06-05 - Avoid Collection Copy and Reverse for Backward Traversal
**Learning:** Instantiating a new list (`new ArrayList<>(...)`) and calling `Collections.reverse()` to traverse a collection backwards is an anti-pattern that introduces an `O(N)` memory allocation overhead. This can be problematic for long-running lists (like session events).
**Action:** Always use a `ListIterator` initialized to the end of the list (`list.listIterator(list.size())`) with a `while (iter.hasPrevious())` loop for `O(1)` memory overhead backward traversals.
