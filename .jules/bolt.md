## 2024-05-30 - Optimize event list backward traversals
**Learning:** Using `Lists.reverse(list).stream()` creates unnecessary list views and stream pipeline overhead for backward traversal. Additionally, applying `Collections.reverse(list)` before checking size or threshold constraints wastes compute cycles on early exit paths.
**Action:** Use a `ListIterator` (`list.listIterator(list.size())`) with early exits for simple backward traversals, and defer order-dependent list mutations until after all independent early-return conditions are validated.
