"""Longest Consecutive Sequence (LeetCode 128).

Given an unsorted integer array `nums`, return the length of the longest run
of consecutive values (x, x + 1, x + 2, ...) that all appear in it. The
values can be anywhere in the array. The algorithm must run in O(n).

Constraints: 0 <= nums.length <= 10^5, -10^9 <= nums[i] <= 10^9.

The four approaches from
https://neetcode.io/solutions/longest-consecutive-sequence, ordered as
NeetCode presents them.
"""

import random
from collections import defaultdict
from typing import Callable, Dict, List, Sequence, Tuple


def longest_consecutive_brute_force(nums: List[int]) -> int:
    """From every value, count up while the next value is in the set.
    Time: O(n^2). Space: O(n).

    The set makes each step O(1), but a run of length L is walked from each
    of its L values, so [1..n] costs n + (n - 1) + ... + 1.
    """
    store = set(nums)
    res = 0
    for x in nums:
        streak, cur = 0, x
        while cur in store:
            streak += 1
            cur += 1
        res = max(res, streak)
    return res


def longest_consecutive_sorting(nums: List[int]) -> int:
    """Sort, then measure each run, skipping duplicates.
    Time: O(n log n). Space: O(n) for the sorted copy (O(1) or O(log n) if
    sorting in place is allowed).

    Doesn't meet the O(n) requirement, but it's the obvious first answer.
    """
    if not nums:
        return 0
    s = sorted(nums)
    res = streak = 1
    for i in range(1, len(s)):
        if s[i] == s[i - 1]:
            continue  # a duplicate neither extends nor breaks the run
        if s[i] == s[i - 1] + 1:
            streak += 1
        else:
            streak = 1
        res = max(res, streak)
    return res


def longest_consecutive_hash_set(nums: List[int]) -> int:
    """Only count up from values that start a run: x - 1 isn't in the set.
    Time: O(n). Space: O(n).

    Each run is walked once, from its start, so the total walking is n.
    Loop over the set, not nums: with [1..k] followed by many copies of 1,
    looping over nums walks the run from every copy.
    """
    store = set(nums)
    res = 0
    for x in store:
        if x - 1 not in store:
            length = 1
            while x + length in store:
                length += 1
            res = max(res, length)
    return res


def longest_consecutive_hash_map(nums: List[int]) -> int:
    """Merge runs as values arrive, storing each run's length at its two
    ends. Time: O(n). Space: O(n).

    When x arrives, the run ending at x - 1 has length left = mp[x - 1], and
    the run starting at x + 1 has length right = mp[x + 1]. x joins them
    into one run of left + right + 1, and only its two ends need the new
    length: nothing will ever look inside a run again, because every value
    inside it has already arrived.
    """
    mp: Dict[int, int] = defaultdict(int)
    res = 0
    for x in nums:
        if mp[x]:
            continue  # a duplicate: x is already inside a run
        left, right = mp[x - 1], mp[x + 1]
        length = left + right + 1
        mp[x] = length
        mp[x - left] = length  # the run's first value
        mp[x + right] = length  # the run's last value
        res = max(res, length)
    return res


SOLUTIONS: Tuple[Tuple[str, Callable[[List[int]], int]], ...] = (
    ("brute force", longest_consecutive_brute_force),
    ("sorting", longest_consecutive_sorting),
    ("hash set", longest_consecutive_hash_set),
    ("hash map", longest_consecutive_hash_map),
)

CASES: Sequence[Tuple[List[int], int]] = (
    ([100, 4, 200, 1, 3, 2], 4),
    ([0, 3, 7, 2, 5, 8, 4, 6, 0, 1], 9),
    ([1, 0, 1, 2], 3),
    ([], 0),  # empty
    ([5], 1),  # one value
    ([7, 7, 7], 1),  # only duplicates
    ([1, 2, 0, 1], 3),  # duplicate inside the run
    ([1, 3, 5, 7], 1),  # no two consecutive
    ([5, 4, 3, 2, 1], 5),  # descending: each value joins on the left
    ([1, 3, 2], 3),  # 2 bridges two runs
    ([10, 1, 11, 2, 12, 3], 3),  # two runs of equal length
    ([-2, -1, 0, 1, 2], 5),  # run crosses zero
    ([-1_000_000_000, 1_000_000_000], 1),  # both value limits
    ([999_999_999, 1_000_000_000], 2),  # run ending at the upper limit
    ([9, 1, 4, 7, 3, -1, 0, 5, 8, -1, 6], 7),  # 3..9, with a duplicate -1
)

# n = 10^5 inputs, too slow for the O(n^2) brute force.
_rng = random.Random(128)
_SHUFFLED = list(range(-50_000, 50_000))
_rng.shuffle(_SHUFFLED)
LARGE: Sequence[Tuple[str, List[int], int]] = (
    ("shuffled run of 10^5", _SHUFFLED, 100_000),
    ("10^5 copies of one value", [7] * 100_000, 1),
    ("run of 5 * 10^4 then 5 * 10^4 copies of its start", list(range(50_000)) + [0] * 50_000, 50_000),
    ("10^5 values two apart", list(range(0, 200_000, 2)), 1),
)


def reference(nums: List[int]) -> int:
    """O(n^3): a range lo..hi is a run if every value in it is present.
    Shares no code with the four approaches."""
    values = set(nums)
    best = 0
    for lo in values:
        for hi in values:
            if hi >= lo and all(v in values for v in range(lo, hi + 1)):
                best = max(best, hi - lo + 1)
    return best


def main() -> None:
    rng = random.Random(128)
    fuzz = [[rng.randint(-8, 8) for _ in range(rng.randint(0, 12))] for _ in range(2000)]
    for i, (name, solve) in enumerate(SOLUTIONS):
        passed = sum(solve(list(nums)) == expected for nums, expected in CASES)
        status = "PASS" if passed == len(CASES) else "FAIL"
        print(f"{status}  {name}: {passed}/{len(CASES)} cases")
        agreed = sum(solve(list(nums)) == reference(nums) for nums in fuzz)
        status = "PASS" if agreed == len(fuzz) else "FAIL"
        print(f"{status}  {name}: {agreed}/{len(fuzz)} random inputs match the O(n^3) check")
        if i > 0:  # skip the O(n^2) brute force
            passed = sum(solve(list(nums)) == expected for _, nums, expected in LARGE)
            status = "PASS" if passed == len(LARGE) else "FAIL"
            print(f"{status}  {name}: {passed}/{len(LARGE)} cases with n = 10^5")


if __name__ == "__main__":
    main()
