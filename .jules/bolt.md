## 2025-02-12 - Backward List Iteration Anti-Pattern
**Learning:** Using `Lists.reverse(list).stream()...findFirst()` to find the most recent matching item in a list causes an unnecessary memory allocation of a reversed list view and adds stream initialization overhead.
**Action:** When finding the last matching item in a list, strictly prefer using a backward `ListIterator` (`list.listIterator(list.size())`) with a standard `while(iter.hasPrevious())` loop and early return. This ensures O(1) memory overhead and is consistently faster.
