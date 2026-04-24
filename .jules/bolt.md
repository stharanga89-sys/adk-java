## 2024-04-24 - [Initial thoughts]
**Learning:** Checking for performance optimization opportunities.
**Action:** Investigating InstructionUtils and TypeReferences.
## 2024-04-24 - [Reusing Matcher and compiling patterns statically]
**Learning:** Checking for pattern compilation in critical paths.
**Action:** Identified that most patterns are already compiled statically (`InstructionUtils`, `ModelNameUtils`, `CodeExecutionUtils`, `BaseAgent`).
## 2024-04-24 - [InstructionUtils Regex Replacement]
**Learning:** `String.replaceAll` compiles regex on the fly on each invocation. In `InstructionUtils.java`, it is used inside a regex match loop: `placeholder.replaceAll("^\\{+", "").replaceAll("\\}+$", "").trim()`.
**Action:** Replace `replaceAll` with string parsing/substring to save multiple regex compilations per matched template parameter.
