## 2024-05-18 - Exponential Backoff in API Polling
**Learning:** Fixed delays in polling loops (like `Thread.sleep(1000)`) are a common bottleneck. Fast operations unnecessarily block for the full duration, whilst slow operations poll too frequently.
**Action:** Replace fixed `Thread.sleep` values with an exponential backoff strategy (`Math.min(backoffDelay * 2, maxBackoffDelay)`). This dramatically decreases average wait time for quick operations while preserving reasonable retry frequency for long operations.
