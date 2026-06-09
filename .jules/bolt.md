## 2024-05-30 - [Reverse Iteration Overhead]
**Learning:** Traversing synchronized collections backward by copying them (`new ArrayList<>(list)`) and reversing (`Collections.reverse()`) introduces measurable memory and CPU overhead in tight loops or frequent method calls.
**Action:** Instead of eagerly allocating an ArrayList and reversing it, perform reverse iteration by safely snapshotting to an array (`toArray(new Type[0])`) and iterating backward. This is especially useful for `session.events()` where `synchronized` blocks inside iterations can cause deadlocks if we call alien methods.
