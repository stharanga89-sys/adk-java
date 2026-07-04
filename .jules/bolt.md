## 2025-02-27 - Backward List Iteration Performance
**Learning:** Using `Lists.reverse(list).stream()` for backward list traversal adds unnecessary memory allocation overhead and object creation.
**Action:** Always prefer `ListIterator` iterating backwards (`list.listIterator(list.size())`) for O(1) space complexity and better performance.
