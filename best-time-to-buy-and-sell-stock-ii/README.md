# Best Time to Buy and Sell Stock II

LeetCode 122 · [NeetCode solution page](https://neetcode.io/solutions/best-time-to-buy-and-sell-stock-ii)

`prices[i]` is a stock's price on day `i`. Each day you can buy one share,
sell the share you hold, or do nothing. You can hold **at most one share at a
time**, but you can trade as many times as you like. Return the maximum total
profit.

`prices = [7, 1, 5, 3, 6, 4]` gives `7`: buy at 1, sell at 5, buy at 3, sell at 6.
`prices = [1, 2, 3, 4, 5]` gives `4`: buy at 1, sell at 5.
`prices = [7, 6, 4, 3, 1]` gives `0`: never trade.

**Constraints:** `1 <= prices.length <= 3 * 10^4`, `0 <= prices[i] <= 10^4`.

Unlike [Best Time to Buy and Sell Stock](../best-time-to-buy-and-sell-stock/),
which allows one trade, this one allows any number of trades.

```
best-time-to-buy-and-sell-stock-ii/
├── java/
│   └── BestTimeToBuyAndSellStockII.java
├── python/
│   └── BestTimeToBuyAndSellStockII.py
└── README.md
```

Each file implements every approach side by side, plus a `main` that runs them
against a shared set of test cases.

## Approaches

| # | Approach | Time | Space | Idea |
|---|----------|------|-------|------|
| 1 | Recursion | O(2ⁿ) | O(n) | `rec(i, bought)`: skip day i, or buy / sell and flip `bought`. |
| 2 | Top-down DP | O(n) | O(n) | The same recursion, memoized on `(i, bought)`. |
| 3 | Bottom-up DP | O(n) | O(n) | An (n + 1) × 2 table, filled from the last day back. |
| 4 | Space-optimized DP | O(n) | O(1) | Row i only reads row i + 1, so keep two variables. |
| 5 | **Greedy** | **O(n)** | **O(1)** | Add every day-over-day rise. |

All five are NeetCode's.

**Greedy is the answer to give**, and it's three lines. It works because a
trade's profit splits into daily steps:

```
buy day 1 at 1, sell day 4 at 6:   6 - 1 = 5
the same as the daily changes:     (5 - 1) + (3 - 5) + (6 - 3) = 4 - 2 + 3 = 5
```

Any plan's profit is the sum of the daily changes on the days it holds a
share. The best you can do is hold on exactly the days the price goes up.
Selling and rebuying on the same day is free, so that's always possible:

```
prices  7   1   5   3   6   4
change     -6  +4  -2  +3  -2
take            4       3       = 7
```

**The DP is worth knowing too.** It's the state machine behind every stock
problem: "on day i, holding or not, what's the best from here?" Add a
cooldown, a fee, or a limit of k trades, and the greedy stops working, but
the DP only needs a small change. The four DP approaches are the standard
path from recursion to memo to table to O(1) space.

## The DP state machine

`dp[i][0]` is the best profit from day `i` on when you're **not** holding,
and `dp[i][1]` when you **are**. Each day you either skip, or trade and flip
the state:

```
dp[i][0] = max(dp[i+1][0],                skip
               -prices[i] + dp[i+1][1])   buy: pay today, hold from tomorrow
dp[i][1] = max(dp[i+1][1],                skip
               prices[i] + dp[i+1][0])    sell: get paid, free from tomorrow
```

Row `n` is all zeros: no days left, no profit, and a share still held at the
end is worth nothing, so the best plan never ends holding one. The answer is
`dp[0][0]`, starting on day 0 with no share.

## Recursion depth

The top-down DP recurses once per day, so `n = 3 * 10^4` means a call stack
30,000 deep. Both languages need help with that:

- **Python:** the default recursion limit is 1,000, so the file raises it to
  100,000. The memo also has to be a plain dict. With `@lru_cache`, every
  call goes through a C wrapper that uses the C stack, and at 30,000 levels
  Python 3.15 reports `RecursionError: Stack overflow` even with the limit
  raised. A dict memo runs as ordinary Python frames and is fine.
- **Java:** the default thread stack overflows (`StackOverflowError`) at
  30,000 frames when run with `java File.java`. `main` runs the tests on a
  thread with a 64 MB stack, and rethrows anything that thread throws, so a
  crash still exits non-zero.

Whether a judge's stack is big enough is out of your control. The bottom-up
and greedy versions don't recurse, which is one more reason to prefer them.

## Things that look like bugs but aren't

**Overwriting in the space-optimized loop.** The file computes `cur_buy` and
`cur_sell` from the old values, then copies them over. Writing straight into
`next_buy` and then reading it for `next_sell` *looks* wrong, but here it
gives the same answer. The new buy value only adds the option "buy today, sell
today", which nets zero. Every test still passes with the in-place version.
The temporaries are still the better habit, because they make the reasoning
unnecessary.

**Adding a negative change** *is* a real bug. The greedy has to skip falls.
Without the `if`, the Python version fails 6 of the 10 cases.

## Python

**Requires:** Python 3.6+ (f-strings, `_` in number literals). Verified on 3.15.2.

Run it from the repo root:

```bash
python3 best-time-to-buy-and-sell-stock-ii/python/BestTimeToBuyAndSellStockII.py
```

Or from inside the folder:

```bash
cd best-time-to-buy-and-sell-stock-ii/python
python3 BestTimeToBuyAndSellStockII.py
```

Expected output:

```
PASS  recursion: 10/10 cases
PASS  recursion: 2000/2000 random inputs match the O(n^2) check
PASS  top-down DP: 10/10 cases
PASS  top-down DP: 2000/2000 random inputs match the O(n^2) check
PASS  top-down DP: 3/3 cases with n = 3 * 10^4
PASS  bottom-up DP: 10/10 cases
PASS  bottom-up DP: 2000/2000 random inputs match the O(n^2) check
PASS  bottom-up DP: 3/3 cases with n = 3 * 10^4
PASS  space-optimized DP: 10/10 cases
PASS  space-optimized DP: 2000/2000 random inputs match the O(n^2) check
PASS  space-optimized DP: 3/3 cases with n = 3 * 10^4
PASS  greedy: 10/10 cases
PASS  greedy: 2000/2000 random inputs match the O(n^2) check
PASS  greedy: 3/3 cases with n = 3 * 10^4
```

## Java

**Requires:** JDK 11+ for the single-file launcher below. Verified on JDK 26.

### Option 1 — single-file source launcher (JDK 11+)

```bash
java best-time-to-buy-and-sell-stock-ii/java/BestTimeToBuyAndSellStockII.java
```

### Option 2 — compile, then run

```bash
cd best-time-to-buy-and-sell-stock-ii/java
javac BestTimeToBuyAndSellStockII.java   # produces BestTimeToBuyAndSellStockII*.class
java BestTimeToBuyAndSellStockII         # note: no .class extension
```

Expected output (either option): the same as Python's.

To clean up the compiled artifacts from option 2:

```bash
rm best-time-to-buy-and-sell-stock-ii/java/BestTimeToBuyAndSellStockII*.class
```

## Notes

- **Checked against a reference.** Each file also runs 2,000 seeded random
  inputs (1–12 days, prices 0–20) and compares them with an O(n²) DP built on
  a different model. `best[j]` is the best profit using days `0..j` and
  ending with no share: either day `j` isn't a sale, or some trade buys on
  day `i < j` and sells on day `j`. It shares no code with the five
  approaches. Every input matched.
- **The n = 3 × 10^4 cases** skip the O(2ⁿ) recursion. They cover a zigzag
  between 0 and 10^4 (the largest possible profit, 1.5 × 10^8, which fits in
  a Java `int`), a steady rise, and a steady fall.
- **Test cases** cover LeetCode's three examples, one day, flat prices, both
  price limits, a zigzag, a dip below the first buy price, and inputs where
  the best plan makes two or three trades.
- **Method naming:** LeetCode uses `maxProfit`. These files use `maxProfit*` /
  `max_profit_*` with an approach suffix, so all five can coexist. Rename to
  plain `maxProfit` when submitting.
- The Java file is named `BestTimeToBuyAndSellStockII.java` to match its
  `public class BestTimeToBuyAndSellStockII`, as `javac` requires.
