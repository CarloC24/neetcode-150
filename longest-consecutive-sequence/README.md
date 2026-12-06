# Longest Consecutive Sequence

LeetCode 128 · [NeetCode solution page](https://neetcode.io/solutions/longest-consecutive-sequence)

Given an unsorted integer array `nums`, return the length of the longest run
of consecutive values (`x, x + 1, x + 2, ...`) that all appear in it. The
values can be anywhere in the array. **The algorithm must run in O(n).**

`nums = [100, 4, 200, 1, 3, 2]` gives `4` (the run `1, 2, 3, 4`).
`nums = [0, 3, 7, 2, 5, 8, 4, 6, 0, 1]` gives `9` (`0` to `8`).

**Constraints:** `0 <= nums.length <= 10^5`, `-10^9 <= nums[i] <= 10^9`.

```
longest-consecutive-sequence/
├── java/
│   └── LongestConsecutiveSequence.java
├── python/
│   └── LongestConsecutiveSequence.py
└── README.md
```

Each file implements every approach side by side, plus a `main` that runs them
against a shared set of test cases.

## Approaches

| # | Approach | Time | Space | Idea |
|---|----------|------|-------|------|
| 1 | Brute force | O(n²) | O(n) | From every value, count up while the next value is in a set. |
| 2 | Sorting | O(n log n) | O(n) | Sort, then measure each run, skipping duplicates. |
| 3 | **Hash set** | **O(n)** | **O(n)** | Count up only from values that *start* a run (`x - 1` isn't there). |
| 4 | Hash map | O(n) | O(n) | Merge runs as values arrive, with each run's length stored at its two ends. |

All four are NeetCode's.

**The hash set is the one to know.** It's the brute force with one extra
check. The brute force walks a run of length L from each of its L values,
which is O(n²). Most of those walks are wasted. Only the walk from the run's
first value matters, and a value is first exactly when `x - 1` isn't in the
set:

```
nums = [100, 4, 200, 1, 3, 2]     set = {1, 2, 3, 4, 100, 200}

x = 1    0 not in set: start      1, 2, 3, 4      length 4
x = 2    1 in set: skip
x = 3    2 in set: skip
x = 4    3 in set: skip
x = 100  99 not in set: start     100             length 1
x = 200  199 not in set: start    200             length 1
```

Each value is stepped on at most twice: once by the outer loop and once by a
walk. That's O(n) even though there's a loop inside a loop.

## Loop over the set, not `nums`

The O(n) argument needs each run to be walked **once**. If the outer loop
goes over `nums` and the start value is duplicated, every copy walks the whole
run again:

```
nums = [0, 1, 2, ..., 49999] + [0] * 50000

for x in nums:   50,001 copies of 0, each walks 50,000 values  ->  2.5 * 10^9 steps
for x in store:  0 once, walks 50,000 values                   ->  10^5 steps
```

The answer is still right, so a correctness test can't catch it. The
n = 10^5 cases include exactly this input. Changing the Python version to
`for x in nums` makes the whole file go from under half a second to more
than 20 seconds.

## The hash map version

This one never walks. When `x` arrives, `mp[x - 1]` is the length of the run
ending just left of `x`, and `mp[x + 1]` is the length of the run starting
just right of it. `x` joins them into one run, and only the two **ends** of
the merged run get the new length:

```
nums = [1, 3, 2]

x = 1   left 0, right 0   -> length 1   mp[1] = 1
x = 3   left 0, right 0   -> length 1   mp[3] = 1
x = 2   left 1, right 1   -> length 3   mp[2] = 3, mp[2 - 1] = 3, mp[2 + 1] = 3
```

The values in the middle of a run keep stale lengths, and that's fine. A new
value can only touch a run at its ends, because everything inside has
already arrived. Leave out either end update and the next merge reads a
stale length. Without `mp[x - left]`, the Python version fails 3 of the 15
cases.

Duplicates must be skipped (`if mp[x]: continue`). Merging the same value
twice would count it twice.

## Sorting and duplicates

In the sorted version, a duplicate must be **skipped**, not treated as a
break. `[0, 1, 1, 2]` is one run of 3. If the repeated 1 resets the count,
you get 2. If the repeated 1 bumps the count, you get 4. Resetting on the
duplicate makes the Python version fail 2 of the 15 cases.

## Python

**Requires:** Python 3.6+ (f-strings, `_` in number literals). Verified on 3.15.2.

Run it from the repo root:

```bash
python3 longest-consecutive-sequence/python/LongestConsecutiveSequence.py
```

Or from inside the folder:

```bash
cd longest-consecutive-sequence/python
python3 LongestConsecutiveSequence.py
```

Expected output:

```
PASS  brute force: 15/15 cases
PASS  brute force: 2000/2000 random inputs match the O(n^3) check
PASS  sorting: 15/15 cases
PASS  sorting: 2000/2000 random inputs match the O(n^3) check
PASS  sorting: 4/4 cases with n = 10^5
PASS  hash set: 15/15 cases
PASS  hash set: 2000/2000 random inputs match the O(n^3) check
PASS  hash set: 4/4 cases with n = 10^5
PASS  hash map: 15/15 cases
PASS  hash map: 2000/2000 random inputs match the O(n^3) check
PASS  hash map: 4/4 cases with n = 10^5
```

## Java

**Requires:** JDK 11+ for the single-file launcher below. Verified on JDK 26.

### Option 1 — single-file source launcher (JDK 11+)

```bash
java longest-consecutive-sequence/java/LongestConsecutiveSequence.java
```

### Option 2 — compile, then run

```bash
cd longest-consecutive-sequence/java
javac LongestConsecutiveSequence.java   # produces LongestConsecutiveSequence*.class
java LongestConsecutiveSequence         # note: no .class extension
```

Expected output (either option): the same as Python's.

To clean up the compiled artifacts from option 2:

```bash
rm longest-consecutive-sequence/java/LongestConsecutiveSequence*.class
```

## Notes

- **Checked against a reference.** Each file also runs 2,000 seeded random
  inputs (0–12 values from -8 to 8, so duplicates and runs are common) and
  compares them with an O(n³) check. It tries every range `lo..hi` and
  keeps the longest one with every value present. It shares no code with the
  approaches. Every input matched.
- **The n = 10^5 cases** skip the O(n²) brute force. They cover a shuffled
  run of 10^5 values, 10^5 copies of one value, the duplicated-start input
  above, and 10^5 values with no two consecutive.
- **Test cases** cover LeetCode's three examples, an empty array, one value,
  only duplicates, a duplicate inside a run, no two consecutive values,
  descending input, a value that bridges two runs, two runs of equal length,
  a run that crosses zero, both value limits, and a run that ends at 10^9.
- **No overflow in Java.** The biggest value looked up is `10^9 + 1`, well
  under `Integer.MAX_VALUE` (about 2.1 × 10^9).
- **Method naming:** LeetCode uses `longestConsecutive`. These files use
  `longestConsecutive*` / `longest_consecutive_*` with an approach suffix, so
  all four can coexist. Rename to plain `longestConsecutive` when submitting.
- The Java file is named `LongestConsecutiveSequence.java` to match its
  `public class LongestConsecutiveSequence`, as `javac` requires.
