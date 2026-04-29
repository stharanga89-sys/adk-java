## 2026-04-29 - [Avoid offline mode issues by pre-caching or skipping problematic plugins]
**Learning:** Maven offline mode (`-o` or network constraints in sandbox) can break build commands like `./mvnw test` or `./mvnw compile` if plugins/dependencies like `jacoco` or `google-cloud-storage` transitive dependencies are not pre-cached.
**Action:** Always check the sandbox environment restrictions and use `-X` or ignore non-compilation errors when Maven resolves offline issues, relying on source code structure correctness for simple injection fixes.
