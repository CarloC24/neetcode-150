"""First Missing Positive (LeetCode 41).

Given an unsorted integer array `nums`, return the smallest positive integer
that isn't in it. The algorithm must run in O(n) time with O(1) extra space.

Constraints: 1 <= nums.length <= 10^5, -2^31 <= nums[i] <= 2^31 - 1.

The five approaches from https://neetcode.io/solutions/first-missing-positive,
ordered as NeetCode presents them. They all rest on one fact: with n values,
the answer is between 1 and n + 1. The only way to have 1..n all present is
to use every slot on them.
"""

import random
from typing import Callable, List, Sequence, Tuple


def first_missing_positive_brute_force(nums: List[int]) -> int:
    """Try 1, 2, 3, ... and scan the whole array for each.
    Time: O(n^2). Space: O(1).
    """
    missing = 1
    while missing in nums:  # `in` on a list is a linear scan
        missing += 1
    return missing


def first_missing_positive_boolean_array(nums: List[int]) -> int:
    """Mark which of 1..n appear, then find the first unmarked one.
    Time: O(n). Space: O(n).

    Values outside 1..n can't be the answer and can't block it, so skip them.
    """
    n = len(nums)
    seen = [False] * n
    for x in nums:
        if 0 < x <= n:
            seen[x - 1] = True
    for i in range(n):
        if not seen[i]:
            return i + 1
    return n + 1


def first_missing_positive_sorting(nums: List[int]) -> int:
    """Sort, then walk up from 1, advancing on each exact match.
    Time: O(n log n). Space: O(1) to O(n), depending on the sort.

    Duplicates and non-positive values never match `missing`, so they're
    skipped for free.
    """
    nums.sort()
    missing = 1
    for x in nums:
        if x == missing:
            missing += 1
    return missing


def first_missing_positive_negative_marking(nums: List[int]) -> int:
    """The boolean array, stored in the signs of nums itself.
    Time: O(n). Space: O(1).

    1. Negatives can't be the answer, so set them to 0. Now a negative sign
       can only mean "marked".
    2. For each value v = |nums[i]| in 1..n, mark slot v - 1 as negative.
       If the slot is positive, negate it. If it's 0, it can't be negated,
       so set it to -(n + 1): negative, and |-(n + 1)| = n + 1 is out of
       range, so reading it later marks nothing.
    3. The first slot that isn't negative is the answer.

    Read with abs(): a slot may already have been marked when it's reached.
    """
    n = len(nums)
    for i in range(n):
        if nums[i] < 0:
            nums[i] = 0
    for i in range(n):
        v = abs(nums[i])
        if 1 <= v <= n:
            if nums[v - 1] > 0:
                nums[v - 1] *= -1
            elif nums[v - 1] == 0:
                nums[v - 1] = -(n + 1)
            # already negative: v was seen before, leave it
    for i in range(1, n + 1):
        if nums[i - 1] >= 0:
            return i
    return n + 1


def first_missing_positive_cycle_sort(nums: List[int]) -> int:
    """Swap every value v in 1..n into slot v - 1, then find the first slot
    that doesn't hold its own value.
    Time: O(n). Space: O(1).

    Each swap puts one value in its final slot, so there are at most n
    swaps in total. Only swap when the target doesn't already hold v:
    with a duplicate, nums[i] == nums[v - 1], and swapping them changes
    nothing, so the loop would spin forever.
    """
    n = len(nums)
    i = 0
    while i < n:
        v = nums[i]
        if 1 <= v <= n and nums[v - 1] != v:
            nums[i], nums[v - 1] = nums[v - 1], v  # v is saved: see the README
        else:
            i += 1
    for i in range(n):
        if nums[i] != i + 1:
            return i + 1
    return n + 1


SOLUTIONS: Tuple[Tuple[str, Callable[[List[int]], int]], ...] = (
    ("brute force", first_missing_positive_brute_force),
    ("boolean array", first_missing_positive_boolean_array),
    ("sorting", first_missing_positive_sorting),
    ("negative marking", first_missing_positive_negative_marking),
    ("cycle sort", first_missing_positive_cycle_sort),
)

INT_MIN, INT_MAX = -(2**31), 2**31 - 1

CASES: Sequence[Tuple[List[int], int]] = (
    ([1, 2, 0], 3),
    ([3, 4, -1, 1], 2),
    ([7, 8, 9, 11, 12], 1),  # nothing in range
    ([1], 2),  # one value, present
    ([2], 1),  # one value, too big
    ([0], 1),
    ([-1], 1),
    ([1, 2, 3], 4),  # 1..n all present: n + 1
    ([3, 2, 1], 4),  # the same, reversed
    ([1, 1], 2),  # duplicate of a present value
    ([2, 2], 1),  # duplicate of a value that's in range
    ([0, 1], 2),  # 1 must be marked on a slot that holds 0
    ([0, 0, 2, 1], 3),  # zeros in both marked slots
    ([-5, 1, -3, 2], 3),  # negatives clamped, then their slots are marked
    ([INT_MAX, INT_MIN], 1),  # both int limits
    ([2, 3, 4, 5, 6, 1], 7),  # a full cycle of swaps
    ([4, 3, 4, 1, 1, 4], 2),  # several duplicates
)

# n = 10^5, too slow for the O(n^2) brute force.
_rng = random.Random(41)
_PERM = list(range(1, 100_001))
_rng.shuffle(_PERM)
_HOLE = _PERM[:]
_HOLE[_HOLE.index(73_219)] = -5
LARGE: Sequence[Tuple[str, List[int], int]] = (
    ("shuffled 1..10^5", _PERM, 100_001),
    ("shuffled 1..10^5 with 73219 replaced", _HOLE, 73_219),
    ("10^5 copies of 1", [1] * 100_000, 2),
    ("10^5 copies of INT_MIN", [INT_MIN] * 100_000, 1),
)


def reference(nums: List[int]) -> int:
    """Put everything in a set and count up from 1."""
    present = set(nums)
    k = 1
    while k in present:
        k += 1
    return k


def main() -> None:
    rng = random.Random(41)
    fuzz = [[rng.randint(-3, 10) for _ in range(rng.randint(1, 10))] for _ in range(3000)]
    for idx, (name, solve) in enumerate(SOLUTIONS):
        passed = sum(solve(list(nums)) == expected for nums, expected in CASES)
        status = "PASS" if passed == len(CASES) else "FAIL"
        print(f"{status}  {name}: {passed}/{len(CASES)} cases")
        agreed = sum(solve(list(nums)) == reference(nums) for nums in fuzz)
        status = "PASS" if agreed == len(fuzz) else "FAIL"
        print(f"{status}  {name}: {agreed}/{len(fuzz)} random inputs match a set")
        if idx > 0:  # skip the O(n^2) brute force
            passed = sum(solve(list(nums)) == expected for _, nums, expected in LARGE)
            status = "PASS" if passed == len(LARGE) else "FAIL"
            print(f"{status}  {name}: {passed}/{len(LARGE)} cases with n = 10^5")


if __name__ == "__main__":
    main()
