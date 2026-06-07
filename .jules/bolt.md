## 2024-06-07 - Optimize backward list traversal memory allocation
**Learning:** `new ArrayList<>(list)` combined with `Collections.reverse(list)` creates an unnecessary O(N) memory allocation regression when parsing agent invocation histories in memory (e.g., `Runner.java`, `TailRetentionEventCompactor.java`).
**Action:** Always use `ListIterator<T> iter = list.listIterator(list.size()); while(iter.hasPrevious())` when traversing collections backward. This provides O(1) memory overhead and is significantly faster for larger context histories.
