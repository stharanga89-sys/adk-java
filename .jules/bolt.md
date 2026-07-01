
## 2024-06-10 - Expensive List Views and Streams for Event Truncation Searches
**Learning:** Found an anti-pattern in `TailRetentionEventCompactor.java` where `Lists.reverse(events).stream()...findFirst()` was used to find the latest item matching a property. Guava's `Lists.reverse()` allocates a new list view (which still costs object creation overhead) and the Java 8 Stream introduces lambda, pipeline, and mapping allocations. For a locally scoped backwards search, this is unnecessary overhead.
**Action:** Replace `Lists.reverse(list).stream()` pipelines used for reverse element searching with a standard `ListIterator(list.size())` going backwards. This allows O(N) traversal with zero allocation and early exits.
