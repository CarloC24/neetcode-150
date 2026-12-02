"""Top K Frequent Elements (LeetCode 347).

Given an integer array `nums` and an integer `k`, return the `k` most
frequent elements, in any order. The answer is guaranteed to be unique.

Constraints: 1 <= nums.length <= 10^5, -10^4 <= nums[i] <= 10^4, and k is
between 1 and the number of distinct elements.

The three approaches from https://neetcode.io/solutions/top-k-frequent-elements,
ordered as NeetCode presents them. All three count first in O(n); they
differ in how they pick the top k counts.
"""

import heapq
import random
from collections import Counter
from typing import Callable, Dict, List, Sequence, Tuple


def count_all(nums: List[int]) -> Dict[int, int]:
    count: Dict[int, int] = {}
    for x in nums:
        count[x] = count.get(x, 0) + 1
    return count


def top_k_frequent_sorting(nums: List[int], k: int) -> List[int]:
    """Count, then sort the distinct values by count, highest first.
    Time: O(n log n). Space: O(n).
    """
    count = count_all(nums)
    ranked = sorted(count, key=lambda x: count[x], reverse=True)
    return ranked[:k]


def top_k_frequent_min_heap(nums: List[int], k: int) -> List[int]:
    """Count, then keep the k largest counts in a min-heap of size k.
    Time: O(n log k). Space: O(n) for the counts, O(k) for the heap.

    A *min*-heap, so the root is the weakest of the current top k. Each new
    count goes in, and if the heap grows past k the weakest comes out.
    """
    count = count_all(nums)
    heap: List[Tuple[int, int]] = []
    for x, c in count.items():
        heapq.heappush(heap, (c, x))
        if len(heap) > k:
            heapq.heappop(heap)
    return [x for _, x in heap]


def top_k_frequent_bucket_sort(nums: List[int], k: int) -> List[int]:
    """Count, then put each value in a bucket indexed by its count.
    Time: O(n). Space: O(n).

    A count is between 1 and n, so n + 1 buckets cover every possible
    count. Walk the buckets from n down and stop once k values are taken.
    """
    count = count_all(nums)
    buckets: List[List[int]] = [[] for _ in range(len(nums) + 1)]
    for x, c in count.items():
        buckets[c].append(x)
    res: List[int] = []
    for c in range(len(buckets) - 1, 0, -1):
        for x in buckets[c]:
            res.append(x)
            if len(res) == k:
                return res
    return res


SOLUTIONS: Tuple[Tuple[str, Callable[[List[int], int], List[int]]], ...] = (
    ("sorting", top_k_frequent_sorting),
    ("min-heap", top_k_frequent_min_heap),
    ("bucket sort", top_k_frequent_bucket_sort),
)

# Every value from -10^4 to 10^4 once, then 7 three more times and 0 twice
# more: n = 20,006, with only 7 and 0 repeated.
_WIDE = list(range(-10_000, 10_001)) + [7, 7, 7, 0, 0]

CASES: Sequence[Tuple[List[int], int, List[int]]] = (
    ([1, 1, 1, 2, 2, 3], 2, [1, 2]),
    ([1], 1, [1]),  # one element
    ([5, 5, 5, 5], 1, [5]),  # count == n, the last bucket
    ([1, 2, 3], 3, [1, 2, 3]),  # k = every distinct value
    ([-1, -1, 2], 1, [-1]),  # negative values
    ([4, 1, -1, 2, -1, 2, 3], 2, [-1, 2]),  # ties below the cut don't matter
    ([3, 0, 1, 0], 1, [0]),  # zero is a value like any other
    ([2, 3, 3, 2, 2, 1, 3, 3], 2, [3, 2]),  # order of first appearance != rank
    (_WIDE, 2, [7, 0]),  # full value range
    ([9] * 100_000, 1, [9]),  # n = 10^5, one value
)


def reference(nums: List[int], k: int) -> List[int]:
    return [x for x, _ in Counter(nums).most_common(k)]


def random_case(rng: random.Random) -> Tuple[List[int], int]:
    """A random input whose top k is unique: the k-th count must beat the
    (k+1)-th, or the problem has no single answer."""
    while True:
        nums = [rng.randint(-5, 5) for _ in range(rng.randint(1, 30))]
        counts = sorted(Counter(nums).values(), reverse=True)
        k = rng.randint(1, len(counts))
        if k == len(counts) or counts[k - 1] > counts[k]:
            return nums, k


def main() -> None:
    rng = random.Random(347)
    fuzz = [random_case(rng) for _ in range(2000)]
    for name, solve in SOLUTIONS:
        passed = sum(sorted(solve(list(nums), k)) == sorted(expected) for nums, k, expected in CASES)
        status = "PASS" if passed == len(CASES) else "FAIL"
        print(f"{status}  {name}: {passed}/{len(CASES)} cases")
        agreed = sum(sorted(solve(list(nums), k)) == sorted(reference(nums, k)) for nums, k in fuzz)
        status = "PASS" if agreed == len(fuzz) else "FAIL"
        print(f"{status}  {name}: {agreed}/{len(fuzz)} random inputs match Counter.most_common")


if __name__ == "__main__":
    main()
