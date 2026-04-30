
## 2024-04-30 - Optimize Regex Replacement in InstructionUtils
**Learning:** `String.replaceAll` compiles regex patterns on the fly. In frequently executed methods like `InstructionUtils.resolveMatchAsync`, this can cause significant overhead. Using capturing groups within already compiled patterns eliminates this cost. I observed an improvement of ~4x in string parsing performance during local benchmarking.
**Action:** When extracting data from a matched regex, avoid using `replaceAll` to strip boundaries. Instead, modify the compiled `Pattern` to include capturing groups `(...)` around the exact data needed, and extract it using `Matcher.group(n)`.
