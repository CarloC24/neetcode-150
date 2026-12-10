# First Missing Positive

LeetCode 41 · [NeetCode solution page](https://neetcode.io/solutions/first-missing-positive)

Given an unsorted integer array `nums`, return the smallest positive integer
that isn't in it. **The algorithm must run in O(n) time and use O(1) extra
space.**

`nums = [1, 2, 0]` gives `3`.
`nums = [3, 4, -1, 1]` gives `2`.
`nums = [7, 8, 9, 11, 12]` gives `1`.

**Constraints:** `1 <= nums.length <= 10^5`, `-2^31 <= nums[i] <= 2^31 - 1`.

```
first-missing-positive/
├── java/
│   └── FirstMissingPositive.java
├── python/
│   └── FirstMissingPositive.py
└── README.md
```

Each file implements every approach side by side, plus a `main` that runs them
against a shared set of test cases.

## The fact everything rests on

**With n values, the answer is between 1 and n + 1.** For the answer to be
bigger than n, all of 1..n would have to be present, and that uses up all n
slots. So values that are ≤ 0 or > n can never be the answer and never block
it. Only 1..n matter, and there are exactly n slots to record them in.

## Approaches

| # | Approach | Time | Space | Idea |
|---|----------|------|-------|------|
| 1 | Brute force | O(n²) | O(1) | Try 1, 2, 3, ... and scan the array for each. |
| 2 | Boolean array | O(n) | O(n) | `seen[v - 1]` for each v in 1..n, then find the first gap. |
| 3 | Sorting | O(n log n) | O(1)–O(n) | Sort, then walk `missing` up on each exact match. |
| 4 | Negative marking | O(n) | O(1) | The boolean array, stored in the signs of `nums`. |
| 5 | **Cycle sort** | **O(n)** | **O(1)** | Swap each v in 1..n into slot v - 1. The first slot without its own value is the answer. |

All five are NeetCode's. Only 4 and 5 meet both requirements.

**Cycle sort is the one to know.** It's the most direct version of "slot
`v - 1` is v's home", and there's no sign trickery to get wrong. Negative
marking is the same idea as
[Find All Numbers Disappeared in an Array](../find-all-numbers-disappeared-in-an-array/),
with two extra problems: zeros and negatives.

```
nums = [3, 4, -1, 1]

i=0  3 -> slot 2   swap   [-1, 4, 3, 1]
i=0  -1 out of range, i++
i=1  4 -> slot 3   swap   [-1, 1, 3, 4]
i=1  1 -> slot 0   swap   [1, -1, 3, 4]
i=1  -1 out of range, i++
i=2  3 already home, i++
i=3  4 already home, i++

scan: slot 1 holds -1, not 2  ->  answer 2
```

Every swap puts one value in its final slot, and a value that's home never
moves again. That's at most n swaps, plus n steps of `i`, so O(n) total.

## Cycle sort: two ways to loop forever

**Swap only if the target doesn't already hold v.** The check is
`nums[v - 1] != v`, not `nums[i] != i + 1`. With `[1, 1]`, the second 1 isn't
home (slot 1 should hold 2), but its target slot 0 already holds a 1.
Swapping them changes nothing, and `i` never moves.

**In Python, don't write the swap as
`nums[i], nums[nums[i] - 1] = nums[nums[i] - 1], nums[i]`.** The right side
is evaluated first, but the targets are assigned left to right. `nums[i]` is
assigned first, so `nums[nums[i] - 1]` then uses the **new** `nums[i]` and
writes to the wrong slot. The file saves `v = nums[i]` first. With the
one-line version, this file runs past a 10-second timeout instead of finishing in
0.3 seconds. This is the same bug listed in [PATTERNS.md](../PATTERNS.md)
from Find All Numbers Disappeared.

## Negative marking: zeros, negatives and duplicates

The sign of slot `v - 1` means "v is present". That needs three fixes:

1. **Negatives already have a minus sign.** Set every negative to 0 first, so
   after that a minus sign can only mean "marked".
2. **0 can't be negated.** If slot `v - 1` holds 0, set it to `-(n + 1)`.
   That's negative (marked), and its absolute value `n + 1` is out of range,
   so reading it later marks nothing. Without this, `[0, 1]` returns 1. In
   the Python version that fails 3 of the 17 cases.
3. **A duplicate would flip the mark back.** Negate only if the slot is
   positive. Negating whenever it's non-zero lets `[1, 1]` unmark 1, which fails 2
   of the 17 cases.

Read each value with `abs()`, since its slot may already be marked when the
loop reaches it.

**In Java, step 1 matters for one more reason.** `Math.abs(Integer.MIN_VALUE)`
is still `Integer.MIN_VALUE`, because `+2^31` doesn't fit in an `int`. Clearing
negatives first means `abs` never sees it. A test includes both int limits.

## Python

**Requires:** Python 3.6+ (f-strings, `_` in number literals). Verified on 3.15.2.

Run it from the repo root:

```bash
python3 first-missing-positive/python/FirstMissingPositive.py
```

Or from inside the folder:

```bash
cd first-missing-positive/python
python3 FirstMissingPositive.py
```

Expected output:

```
PASS  brute force: 17/17 cases
PASS  brute force: 3000/3000 random inputs match a set
PASS  boolean array: 17/17 cases
PASS  boolean array: 3000/3000 random inputs match a set
PASS  boolean array: 4/4 cases with n = 10^5
PASS  sorting: 17/17 cases
PASS  sorting: 3000/3000 random inputs match a set
PASS  sorting: 4/4 cases with n = 10^5
PASS  negative marking: 17/17 cases
PASS  negative marking: 3000/3000 random inputs match a set
PASS  negative marking: 4/4 cases with n = 10^5
PASS  cycle sort: 17/17 cases
PASS  cycle sort: 3000/3000 random inputs match a set
PASS  cycle sort: 4/4 cases with n = 10^5
```

## Java

**Requires:** JDK 11+ for the single-file launcher below. Verified on JDK 26.

### Option 1 — single-file source launcher (JDK 11+)

```bash
java first-missing-positive/java/FirstMissingPositive.java
```

### Option 2 — compile, then run

```bash
cd first-missing-positive/java
javac FirstMissingPositive.java   # produces FirstMissingPositive*.class
java FirstMissingPositive         # note: no .class extension
```

Expected output (either option): the same as Python's.

To clean up the compiled artifacts from option 2:

```bash
rm first-missing-positive/java/FirstMissingPositive*.class
```

## Notes

- **Checked against a reference.** Each file also runs 3,000 seeded random
  inputs (1–10 values from -3 to 10, so zeros, negatives, duplicates and
  out-of-range values are all common) and compares them with a set-based
  answer. Every input matched.
- **The n = 10^5 cases** skip the O(n²) brute force. They cover a shuffled
  1..n (answer n + 1), the same with one value replaced, 10^5 copies of 1, and
  10^5 copies of `INT_MIN`.
- **Test cases** cover LeetCode's three examples, a single value (present, too
  big, 0, negative), 1..n in order and reversed, duplicates of present and
  missing values, a 0 in a slot that must be marked, negatives, both int
  limits, one long swap cycle, and many duplicates.
- **The approaches modify `nums`.** The tests pass each one a copy.
- **Method naming:** LeetCode uses `firstMissingPositive`. These files use
  `firstMissingPositive*` / `first_missing_positive_*` with an approach suffix,
  so all five can coexist. Rename to plain `firstMissingPositive` when
  submitting.
- The Java file is named `FirstMissingPositive.java` to match its
  `public class FirstMissingPositive`, as `javac` requires.
