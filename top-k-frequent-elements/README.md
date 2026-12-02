# Top K Frequent Elements

LeetCode 347 · [NeetCode solution page](https://neetcode.io/solutions/top-k-frequent-elements)

Given an integer array `nums` and an integer `k`, return the `k` most frequent
elements, in any order. The answer is guaranteed to be unique.

`nums = [1, 1, 1, 2, 2, 3], k = 2` gives `[1, 2]`.
`nums = [1], k = 1` gives `[1]`.

**Constraints:** `1 <= nums.length <= 10^5`, `-10^4 <= nums[i] <= 10^4`, and
`k` is between 1 and the number of distinct elements.

```
top-k-frequent-elements/
├── java/
│   └── TopKFrequentElements.java
├── python/
│   └── TopKFrequentElements.py
└── README.md
```

Each file implements every approach side by side, plus a `main` that runs them
against a shared set of test cases.

## Approaches

All three start the same way, by counting every value in a hash map in O(n).
They differ in how they pick the k biggest counts.

| # | Approach | Time | Space | Idea |
|---|----------|------|-------|------|
| 1 | Sorting | O(n log n) | O(n) | Sort the distinct values by count, take the first k. |
| 2 | Min-heap | O(n log k) | O(n + k) | Keep the k biggest counts in a heap of size k. |
| 3 | **Bucket sort** | **O(n)** | **O(n)** | `buckets[c]` lists the values seen exactly c times. Walk from n down. |

All three are NeetCode's.

**Bucket sort is the one to know**, and it's the answer to the follow-up
"better than O(n log n)". It works because a count can only be between 1 and
n, so the counts can index an array directly:

```
nums = [1, 1, 1, 2, 2, 3], n = 6
count   = {1: 3, 2: 2, 3: 1}

buckets   0   1    2    3    4   5   6
         []  [3]  [2]  [1]  []  []  []

walk 6, 5, 4: empty
walk 3: take 1          res = [1]
walk 2: take 2          res = [1, 2]   k = 2, stop
```

**The heap is worth knowing too.** It's the general tool for "top k" when the
values can't index an array, and it comes back in the Heap category
(Kth Largest Element in an Array, K Closest Points to Origin).

## Two bugs that are easy to write

**n buckets instead of n + 1.** A value can appear n times (`[5, 5, 5, 5]`),
and its count n needs index n. With `n` buckets, that's an
`IndexError` / `ArrayIndexOutOfBoundsException`. The tests `[5, 5, 5, 5]` and
`[9] * 100000` hit the last bucket. Cutting the Python version to `len(nums)`
buckets crashes on them.

**A max-heap where a min-heap belongs.** It feels backwards: you want the
*biggest* counts, but you keep a *min*-heap. The root has to be the weakest of
the current top k, because that's the one to throw out when something better
comes along. Push `-count` into Python's `heapq` (a max-heap) and each pop
throws out the strongest instead. The Python version then fails 6 of the 10
cases and more than half the random inputs.

```
count = {1: 3, 2: 2, 3: 1}, k = 2       (count, value) min-heap

push (3, 1)  [(3,1)]
push (2, 2)  [(2,2), (3,1)]
push (1, 3)  [(1,3), (3,1), (2,2)]  size 3 > k, pop (1,3)
left:        [(2,2), (3,1)]  ->  [2, 1]
```

## Python

**Requires:** Python 3.6+ (f-strings). Verified on 3.15.2.

Run it from the repo root:

```bash
python3 top-k-frequent-elements/python/TopKFrequentElements.py
```

Or from inside the folder:

```bash
cd top-k-frequent-elements/python
python3 TopKFrequentElements.py
```

Expected output:

```
PASS  sorting: 10/10 cases
PASS  sorting: 2000/2000 random inputs match Counter.most_common
PASS  min-heap: 10/10 cases
PASS  min-heap: 2000/2000 random inputs match Counter.most_common
PASS  bucket sort: 10/10 cases
PASS  bucket sort: 2000/2000 random inputs match Counter.most_common
```

## Java

**Requires:** JDK 11+ for the single-file launcher below. Verified on JDK 26.

### Option 1 — single-file source launcher (JDK 11+)

```bash
java top-k-frequent-elements/java/TopKFrequentElements.java
```

### Option 2 — compile, then run

```bash
cd top-k-frequent-elements/java
javac TopKFrequentElements.java   # produces TopKFrequentElements*.class
java TopKFrequentElements         # note: no .class extension
```

Expected output (either option):

```
PASS  sorting: 10/10 cases
PASS  sorting: 2000/2000 random inputs match the reference
PASS  min-heap: 10/10 cases
PASS  min-heap: 2000/2000 random inputs match the reference
PASS  bucket sort: 10/10 cases
PASS  bucket sort: 2000/2000 random inputs match the reference
```

To clean up the compiled artifacts from option 2:

```bash
rm top-k-frequent-elements/java/TopKFrequentElements*.class
```

## Notes

- **Graded like LeetCode.** Any order is allowed, so the checker sorts the
  result and the expected answer before comparing.
- **Checked against a reference.** Each file also runs 2,000 seeded random
  inputs (1–30 values from -5 to 5) and compares them with an independent
  reference: `Counter.most_common` in Python, and sort-then-count runs in
  Java. Inputs whose top k isn't unique are skipped, since the problem
  promises a unique answer. Every input matched.
- **Test cases** cover LeetCode's examples, one value repeated n times (the
  last bucket), k equal to the number of distinct values, negatives, zero,
  ties below the cut, a value seen first that doesn't rank first, every value
  from -10^4 to 10^4, and n = 10^5.
- **Java bucket array:** `new List[n + 1]` gives an unchecked warning,
  because Java can't create a generic array. `@SuppressWarnings("unchecked")`
  on the method silences it. `List<List<Integer>>` works too.
- **Method naming:** LeetCode uses `topKFrequent`. These files use
  `topKFrequent*` / `top_k_frequent_*` with an approach suffix, so all three
  can coexist. Rename to plain `topKFrequent` when submitting.
- The Java file is named `TopKFrequentElements.java` to match its
  `public class TopKFrequentElements`, as `javac` requires.
