🎯 **What:** The `findAgent` method in `PlanningContext` was previously untested, specifically the path where it throws an `IllegalArgumentException` if an agent is not found.
📊 **Coverage:** Added test `findAgent_throwsIllegalArgumentExceptionIfNotFound` covering the exception case and `findAgent_returnsAgentIfFound` covering the happy path.
✨ **Result:** Improved test coverage for the planning context, ensuring robustness when finding agents by name.
