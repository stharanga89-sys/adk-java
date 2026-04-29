## 2025-02-12 - [CodeExecutionUtils Regex Compilation Caching]
**Learning:** Found that recreating large regular expressions based on delimiters repeatedly was slow.
**Action:** Used a ConcurrentHashMap caching mechanism backed by ImmutableList representations of the string matrices as caching keys, yielding approximately 4x faster operations.
