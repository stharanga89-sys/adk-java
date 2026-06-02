
## 2024-06-02 - ListIterator backward traversal is faster and leaner than Collections.reverse()
**Learning:** In Java, when needing to iterate a list backwards (like in `Runner.java` to traverse history events), using `new ArrayList<>(list)` followed by `Collections.reverse()` introduces a heavy O(N) memory allocation and O(N) array copying.
**Action:** Always prefer `ListIterator` using `list.listIterator(list.size())` and `while (iter.hasPrevious())` for a zero-allocation, O(1) memory overhead traversal when processing items backwards.
