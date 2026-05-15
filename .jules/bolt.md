
## 2026-05-15 - [Optimize synchronized collections reverse iteration]
**Learning:** `Session.events()` uses `Collections.synchronizedList`, which suffers heavy O(N) overhead when copied via `new ArrayList<>(...)` and reversed via `Collections.reverse(...)`, and can throw `IllegalMonitorStateException` when traversed directly using `ListIterator`.
**Action:** Always capture a fast snapshot using `events.toArray(new Type[0])` and iterate backwards over the array to ensure both top performance and thread-safety without explicit synchronization blocks.
