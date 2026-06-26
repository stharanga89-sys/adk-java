## 2025-02-18 - Runner Events Snapshot
**Learning:** In `Runner.java`, `session.events()` returns a synchronized collection. When traversing it backwards, avoid holding a `synchronized` lock while calling alien methods inside the loop to prevent deadlocks. Safely snapshot the events using `.toArray(new Event[0])` instead.
**Action:** Use `session.events().toArray(new Event[0])` to safely snapshot `session.events()` before reverse iteration.
