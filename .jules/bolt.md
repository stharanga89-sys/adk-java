## 2024-05-18 - Avoid ArrayList allocation for backward traversal of synchronized collections
**Learning:** In Runner.java, finding the last event used a new ArrayList and Collections.reverse on a synchronized collection. This allocates a new List and runs a linear time reverse.
**Action:** Take an array snapshot (`toArray(new Event[0])`) and use a backward for loop. This provides O(N) backward traversal with lower CPU/memory overhead and avoids deadlocks by not holding a lock while traversing.
