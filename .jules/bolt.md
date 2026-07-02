
## 2025-02-18 - Avoid Guava Lists.reverse().stream() for backward traversal
**Learning:** Using `Lists.reverse(list).stream()...findFirst()` for backward traversal and early exit creates an unnecessary list wrapper and an expensive stream pipeline, causing unnecessary overhead.
**Action:** Use a backward `ListIterator` (`list.listIterator(list.size())`) with a `while` loop for fast, allocation-free backward traversal with early exit.
