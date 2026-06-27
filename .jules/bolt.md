## 2025-05-18 - [Optimize Backward Traversal of Collections]
**Learning:** In Java, performing backward traversal using `Lists.reverse(list).stream()` creates unnecessary memory overhead by allocating a new list view and adds stream pipeline overhead.
**Action:** Always prefer using `ListIterator<E> iter = list.listIterator(list.size());` with a `while(iter.hasPrevious())` loop for zero-allocation, O(N) backward traversal when searching for items.
