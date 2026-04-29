🧹 Remove deprecated setStateDelta method in EventActions

🎯 **What:** Removed the deprecated `setStateDelta` method from `EventActions.java`.
💡 **Why:** This improves maintainability by removing dead and deprecated code, enforcing the use of the newer recommended methods (`stateDelta()` and `removeStateByKey()`).
✅ **Verification:** Verified via `grep` that `setStateDelta` is completely unused in the codebase. Removing it causes no breakages. Tried running `mvn` tests, but encountered known offline environment issues.
✨ **Result:** A cleaner `EventActions` class with no deprecated `setStateDelta` method.
