"""Best Time to Buy and Sell Stock II (LeetCode 122).

prices[i] is a stock's price on day i. Each day you can buy one share, sell
the share you hold, or do nothing, and you can hold at most one share at a
time. You may sell and buy again on the same day. Return the maximum total
profit.

Constraints: 1 <= prices.length <= 3 * 10^4, 0 <= prices[i] <= 10^4.

The five approaches from
https://neetcode.io/solutions/best-time-to-buy-and-sell-stock-ii, ordered as
NeetCode presents them. They all model the same choice, "on day i, holding or
not, what's the best profit from here on?", and differ in how they compute it.
"""

import random
import sys
from typing import Callable, Dict, List, Sequence, Tuple

# The top-down version recurses once per day, so n = 3 * 10^4 days means a
# call stack 3 * 10^4 deep. Python's default limit is 1,000.
sys.setrecursionlimit(100_000)


def max_profit_recursion(prices: List[int]) -> int:
    """Try every buy / sell / skip choice.
    Time: O(2^n). Space: O(n) for the call stack.

    rec(i, bought): the best profit from day i on, holding a share or not.
    Each day either skips, or flips `bought` by buying or selling.
    """

    def rec(i: int, bought: bool) -> int:
        if i == len(prices):
            return 0
        res = rec(i + 1, bought)  # do nothing today
        if bought:
            res = max(res, prices[i] + rec(i + 1, False))  # sell
        else:
            res = max(res, -prices[i] + rec(i + 1, True))  # buy
        return res

    return rec(0, False)


def max_profit_top_down(prices: List[int]) -> int:
    """The same recursion, memoized on (i, bought).
    Time: O(n). Space: O(n).

    Only 2n distinct states, so each is computed once. The memo is a plain
    dict, not functools.lru_cache: lru_cache's C wrapper uses the C stack on
    every call, and at 3 * 10^4 nested calls that overflows even with the
    recursion limit raised.
    """
    memo: Dict[Tuple[int, bool], int] = {}

    def rec(i: int, bought: bool) -> int:
        if i == len(prices):
            return 0
        if (i, bought) in memo:
            return memo[(i, bought)]
        res = rec(i + 1, bought)
        if bought:
            res = max(res, prices[i] + rec(i + 1, False))
        else:
            res = max(res, -prices[i] + rec(i + 1, True))
        memo[(i, bought)] = res
        return res

    return rec(0, False)


def max_profit_bottom_up(prices: List[int]) -> int:
    """Fill the (n + 1) x 2 table from the last day back.
    Time: O(n). Space: O(n).

    dp[i][0]: best from day i, not holding (can buy).
    dp[i][1]: best from day i, holding (can sell).
    Row n is all zeros: no days left, no profit.
    """
    n = len(prices)
    dp = [[0, 0] for _ in range(n + 1)]
    for i in range(n - 1, -1, -1):
        dp[i][0] = max(dp[i + 1][0], -prices[i] + dp[i + 1][1])
        dp[i][1] = max(dp[i + 1][1], prices[i] + dp[i + 1][0])
    return dp[0][0]


def max_profit_space_optimized(prices: List[int]) -> int:
    """Row i only reads row i + 1, so keep just that row.
    Time: O(n). Space: O(1).

    The temporaries keep both updates reading day i + 1. Here, overwriting
    in place happens to give the same answer: cur_sell would read day i's
    buy value, which only adds "buy and sell on the same day", and that
    nets zero. The temporaries make that argument unnecessary.
    """
    next_buy = next_sell = 0
    for i in range(len(prices) - 1, -1, -1):
        cur_buy = max(next_buy, -prices[i] + next_sell)
        cur_sell = max(next_sell, prices[i] + next_buy)
        next_buy, next_sell = cur_buy, cur_sell
    return next_buy


def max_profit_greedy(prices: List[int]) -> int:
    """Add every day-over-day rise.
    Time: O(n). Space: O(1).

    Holding from day a to day b earns prices[b] - prices[a], which is the
    sum of the daily changes in between. So the best plan collects every
    positive daily change and skips every negative one.
    """
    profit = 0
    for i in range(1, len(prices)):
        if prices[i] > prices[i - 1]:
            profit += prices[i] - prices[i - 1]
    return profit


SOLUTIONS: Tuple[Tuple[str, Callable[[List[int]], int]], ...] = (
    ("recursion", max_profit_recursion),
    ("top-down DP", max_profit_top_down),
    ("bottom-up DP", max_profit_bottom_up),
    ("space-optimized DP", max_profit_space_optimized),
    ("greedy", max_profit_greedy),
)

CASES: Sequence[Tuple[List[int], int]] = (
    ([7, 1, 5, 3, 6, 4], 7),  # buy 1 sell 5, buy 3 sell 6
    ([1, 2, 3, 4, 5], 4),  # one long rise
    ([7, 6, 4, 3, 1], 0),  # only falls: never trade
    ([5], 0),  # one day
    ([1, 1, 1, 1], 0),  # flat
    ([0, 10_000], 10_000),  # both price limits
    ([3, 3, 5, 0, 0, 3, 1, 4], 8),  # 2 + 3 + 3
    ([1, 5, 1, 5, 1, 5], 12),  # zigzag
    ([2, 1, 2, 0, 1], 2),  # dips below the first buy
    ([6, 1, 3, 2, 4, 7], 7),  # 2 + 5
)

# n = 3 * 10^4: too slow for the O(2^n) recursion.
_rng = random.Random(122)
LARGE: Sequence[Tuple[str, List[int], int]] = (
    ("zigzag 0, 10^4", [0, 10_000] * 15_000, 15_000 * 10_000),
    ("rising", list(range(30_000)), 29_999),
    ("falling", list(range(30_000, 0, -1)), 0),
)


def reference(prices: List[int]) -> int:
    """O(n^2), a different model: best[j] is the best profit using days
    0..j and holding nothing at the end. Either day j isn't a sale
    (best[j - 1]), or some trade buys on day i < j and sells on day j
    (best[i] + prices[j] - prices[i])."""
    best = [0] * len(prices)
    for j in range(1, len(prices)):
        best[j] = best[j - 1]
        for i in range(j):
            best[j] = max(best[j], best[i] + prices[j] - prices[i])
    return best[-1]


def main() -> None:
    rng = random.Random(122)
    fuzz = [[rng.randint(0, 20) for _ in range(rng.randint(1, 12))] for _ in range(2000)]
    for i, (name, solve) in enumerate(SOLUTIONS):
        passed = sum(solve(list(p)) == expected for p, expected in CASES)
        status = "PASS" if passed == len(CASES) else "FAIL"
        print(f"{status}  {name}: {passed}/{len(CASES)} cases")
        agreed = sum(solve(list(p)) == reference(p) for p in fuzz)
        status = "PASS" if agreed == len(fuzz) else "FAIL"
        print(f"{status}  {name}: {agreed}/{len(fuzz)} random inputs match the O(n^2) check")
        if i > 0:  # skip the O(2^n) recursion
            passed = sum(solve(list(p)) == expected for _, p, expected in LARGE)
            status = "PASS" if passed == len(LARGE) else "FAIL"
            print(f"{status}  {name}: {passed}/{len(LARGE)} cases with n = 3 * 10^4")


if __name__ == "__main__":
    main()
