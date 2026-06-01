## 2024-05-18 - Avoid O(N) allocation when traversing collections backwards
**Learning:** The pattern of `new ArrayList<>(...)` followed by `Collections.reverse()` introduces an O(N) memory allocation and copy. \n**Action:** Use `ListIterator` with `while (iter.hasPrevious())` for an O(1) memory overhead traversal.
