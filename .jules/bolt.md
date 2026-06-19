## 2026-06-19 - [Optimize stream on reversed lists]
**Learning:** Using Lists.reverse(list).stream() allocates memory. Instead, use a backward ListIterator with early return.
**Action:** Prioritize listIterator(list.size()) over stream pipelines when doing last-item lookups.
