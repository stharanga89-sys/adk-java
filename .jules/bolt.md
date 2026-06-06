## 2026-06-06 - [Avoid O(N) memory allocations when traversing backward]
**Learning:** In com.google.adk.runner.Runner, backward list traversal was unnecessarily allocating an O(N) array copy and performing an O(N) array reversal (`new ArrayList<>(list); Collections.reverse(list);`).
**Action:** Always prefer using a `ListIterator` (`list.listIterator(list.size())`) with a `while (iter.hasPrevious())` loop for backwards traversal, to eliminate O(N) memory overhead and keep operations functionally equivalent but at O(1) memory complexity.
