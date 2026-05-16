## 2026-05-16 - [Fast array snapshot for synchronized collections]
**Learning:** Iterating through a `Collections.synchronizedList()` backwards using `new ArrayList<>(list)` and `Collections.reverse()` incurs heavy O(N) allocation overhead, whereas directly capturing a fast thread-safe snapshot via `list.toArray(new Type[0])` avoids this and is intrinsically synchronized.
**Action:** When a reversed traversal of a synchronized collection is required, convert to an array snapshot and iterate backwards from `length - 1` instead of fully cloning and reversing the list.
