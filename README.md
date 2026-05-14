## README : Factorial 

## 1) High-Level Design (Thread Roles, Data Flow)
* Reader thread:
  * Reads `input.txt` line by line, parses integers, assigns a 1 based sequence index, and enqueues `Task(index, value)` to a shared `BlockingQueue`.
  * After finishing it records the total valid count and places a poison pill per worker.
* Worker pool (N threads):
  * Each worker takes tasks from the queue, acquires a permit from a global `RateLimiter`, computes factorial via `FactorialCalculator` (uses `BigInteger`), then stores `Result` in `ResultStore` keyed by the original index.
* Writer thread:
  * Pulls results from `ResultStore` in strict sequence (by index) and writes lines in the format `value = factorial` to `output.txt`.
* Data flow:
  * `input.txt` -> Reader -> BlockingQueue -> Worker pool -> ResultStore -> Writer -> `output.txt`
## 2) Handling Order
* Reader assigns monotonically increasing indices when enqueuing tasks.
* Workers may finish out of order; results are placed into `ResultStore` (an ordered buffer).
* `ResultStore` exposes a blocking method `takeNextOrNull()` that waits for the next index to be available.
* The Writer consumes results by index to guarantee output order matching input order.
* Completion detection: Reader sets total count and marks reading done; when next expected index exceeds total count `takeNextOrNull()` returns null and the Writer terminates.
## 3) Rate Limiting
* A global `RateLimiter` enforces a throughput cap (default 100 computations per second).
* Implementation summary: a `Semaphore` initialized with the cap and a scheduler that refills permits periodically.
* Each worker must `acquire()` a permit before computing a factorial.
* Effect: bursts up to the cap are allowed and excess requests block until permits are available.
## 4) Scalability & Precision (BigInteger, Memory Efficiency)
* Precision:
  * Factorials use `BigInteger` so results are exact and support large values limited by memory/time.
* Memory considerations:
  * Pending results are kept in memory in `ResultStore` until written.
  * For very large inputs consider:
    * Using a bounded `BlockingQueue` to apply backpressure to the Reader.
    * Streaming partial results to disk earlier.
    * Compressing or summarizing excessively large results if exact full values are not required.
* Throughput scaling:
  * Worker pool size should be tuned for CPU and memory characteristics.
  * Rate limiting is global; increasing pool size beyond the rate cap reduces latency but does not increase overall throughput above the cap.
## 5) Usage

* Prepare `input.txt` in the working directory with one integer per line (blank and invalid lines are ignored).

