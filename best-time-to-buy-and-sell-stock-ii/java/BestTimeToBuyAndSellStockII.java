import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.function.ToIntFunction;

/**
 * Best Time to Buy and Sell Stock II (LeetCode 122).
 *
 * <p>prices[i] is a stock's price on day i. Each day you can buy one share,
 * sell the share you hold, or do nothing, holding at most one share at a
 * time. Return the maximum total profit.
 *
 * <p>Constraints: 1 <= prices.length <= 3 * 10^4, 0 <= prices[i] <= 10^4.
 * The largest possible profit is about 1.5 * 10^8, which fits in an int.
 *
 * <p>The five approaches from
 * https://neetcode.io/solutions/best-time-to-buy-and-sell-stock-ii, ordered as
 * NeetCode presents them.
 */
public class BestTimeToBuyAndSellStockII {

    /**
     * Tries every buy / sell / skip choice.
     * Time: O(2^n). Space: O(n) for the call stack.
     */
    static int maxProfitRecursion(int[] prices) {
        return rec(prices, 0, false);
    }

    private static int rec(int[] prices, int i, boolean bought) {
        if (i == prices.length) {
            return 0;
        }
        int res = rec(prices, i + 1, bought); // do nothing today
        if (bought) {
            res = Math.max(res, prices[i] + rec(prices, i + 1, false)); // sell
        } else {
            res = Math.max(res, -prices[i] + rec(prices, i + 1, true)); // buy
        }
        return res;
    }

    /**
     * The same recursion, memoized in an n x 2 table (-1 = not computed).
     * Time: O(n). Space: O(n).
     *
     * <p>bought is an int (1 = holding) so it can index the table. The
     * recursion is n frames deep, which overflows the default Java stack at
     * n = 3 * 10^4; main runs the tests on a thread with a bigger stack.
     */
    static int maxProfitTopDown(int[] prices) {
        int[][] dp = new int[prices.length][2];
        for (int[] row : dp) {
            Arrays.fill(row, -1);
        }
        return rec(prices, 0, 0, dp);
    }

    private static int rec(int[] prices, int i, int bought, int[][] dp) {
        if (i == prices.length) {
            return 0;
        }
        if (dp[i][bought] != -1) {
            return dp[i][bought];
        }
        int res = rec(prices, i + 1, bought, dp);
        if (bought == 1) {
            res = Math.max(res, prices[i] + rec(prices, i + 1, 0, dp));
        } else {
            res = Math.max(res, -prices[i] + rec(prices, i + 1, 1, dp));
        }
        return dp[i][bought] = res;
    }

    /**
     * Fills the (n + 1) x 2 table from the last day back.
     * Time: O(n). Space: O(n).
     *
     * <p>dp[i][0]: best from day i, not holding. dp[i][1]: holding.
     */
    static int maxProfitBottomUp(int[] prices) {
        int n = prices.length;
        int[][] dp = new int[n + 1][2];
        for (int i = n - 1; i >= 0; i--) {
            dp[i][0] = Math.max(dp[i + 1][0], -prices[i] + dp[i + 1][1]);
            dp[i][1] = Math.max(dp[i + 1][1], prices[i] + dp[i + 1][0]);
        }
        return dp[0][0];
    }

    /**
     * Row i only reads row i + 1, so keeps just that row.
     * Time: O(n). Space: O(1).
     */
    static int maxProfitSpaceOptimized(int[] prices) {
        int nextBuy = 0;
        int nextSell = 0;
        for (int i = prices.length - 1; i >= 0; i--) {
            int curBuy = Math.max(nextBuy, -prices[i] + nextSell);
            int curSell = Math.max(nextSell, prices[i] + nextBuy);
            nextBuy = curBuy;
            nextSell = curSell;
        }
        return nextBuy;
    }

    /**
     * Adds every day-over-day rise.
     * Time: O(n). Space: O(1).
     */
    static int maxProfitGreedy(int[] prices) {
        int profit = 0;
        for (int i = 1; i < prices.length; i++) {
            if (prices[i] > prices[i - 1]) {
                profit += prices[i] - prices[i - 1];
            }
        }
        return profit;
    }

    /** O(n^2), a different model: best[j] is the best profit from days
     *  0..j, holding nothing at the end. */
    static int reference(int[] prices) {
        int[] best = new int[prices.length];
        for (int j = 1; j < prices.length; j++) {
            best[j] = best[j - 1];
            for (int i = 0; i < j; i++) {
                best[j] = Math.max(best[j], best[i] + prices[j] - prices[i]);
            }
        }
        return best[prices.length - 1];
    }

    public static void main(String[] args) throws InterruptedException {
        // The top-down DP recurses once per day: 3 * 10^4 frames deep. The
        // default thread stack overflows, so run the tests on a thread with
        // a 64 MB stack.
        Thread t = new Thread(null, BestTimeToBuyAndSellStockII::runTests, "tests", 64L << 20);
        Throwable[] failure = new Throwable[1];
        t.setUncaughtExceptionHandler((thread, e) -> failure[0] = e);
        t.start();
        t.join();
        if (failure[0] != null) {
            // Rethrow on the main thread, so a crash still exits non-zero.
            throw new RuntimeException("tests crashed", failure[0]);
        }
    }

    static void runTests() {
        Object[][] cases = {
            {new int[] {7, 1, 5, 3, 6, 4}, 7}, // buy 1 sell 5, buy 3 sell 6
            {new int[] {1, 2, 3, 4, 5}, 4}, // one long rise
            {new int[] {7, 6, 4, 3, 1}, 0}, // only falls
            {new int[] {5}, 0}, // one day
            {new int[] {1, 1, 1, 1}, 0}, // flat
            {new int[] {0, 10_000}, 10_000}, // both price limits
            {new int[] {3, 3, 5, 0, 0, 3, 1, 4}, 8}, // 2 + 3 + 3
            {new int[] {1, 5, 1, 5, 1, 5}, 12}, // zigzag
            {new int[] {2, 1, 2, 0, 1}, 2}, // dips below the first buy
            {new int[] {6, 1, 3, 2, 4, 7}, 7}, // 2 + 5
        };

        // n = 3 * 10^4: too slow for the O(2^n) recursion.
        int[] zigzag = new int[30_000];
        int[] rising = new int[30_000];
        int[] falling = new int[30_000];
        for (int i = 0; i < 30_000; i++) {
            zigzag[i] = i % 2 == 0 ? 0 : 10_000;
            rising[i] = i;
            falling[i] = 30_000 - i;
        }
        Object[][] large = {
            {zigzag, 15_000 * 10_000},
            {rising, 29_999},
            {falling, 0},
        };

        Random rng = new Random(122);
        int[][] fuzz = new int[2000][];
        for (int i = 0; i < fuzz.length; i++) {
            fuzz[i] = new int[1 + rng.nextInt(12)];
            for (int j = 0; j < fuzz[i].length; j++) {
                fuzz[i][j] = rng.nextInt(21);
            }
        }

        Map<String, ToIntFunction<int[]>> solutions = new LinkedHashMap<>();
        solutions.put("recursion", BestTimeToBuyAndSellStockII::maxProfitRecursion);
        solutions.put("top-down DP", BestTimeToBuyAndSellStockII::maxProfitTopDown);
        solutions.put("bottom-up DP", BestTimeToBuyAndSellStockII::maxProfitBottomUp);
        solutions.put("space-optimized DP", BestTimeToBuyAndSellStockII::maxProfitSpaceOptimized);
        solutions.put("greedy", BestTimeToBuyAndSellStockII::maxProfitGreedy);

        for (Map.Entry<String, ToIntFunction<int[]>> solution : solutions.entrySet()) {
            String name = solution.getKey();
            ToIntFunction<int[]> solve = solution.getValue();

            int passed = 0;
            for (Object[] c : cases) {
                if (solve.applyAsInt(((int[]) c[0]).clone()) == (Integer) c[1]) {
                    passed++;
                }
            }
            System.out.printf("%s  %s: %d/%d cases%n",
                    passed == cases.length ? "PASS" : "FAIL", name, passed, cases.length);

            int agreed = 0;
            for (int[] prices : fuzz) {
                if (solve.applyAsInt(prices.clone()) == reference(prices)) {
                    agreed++;
                }
            }
            System.out.printf("%s  %s: %d/%d random inputs match the O(n^2) check%n",
                    agreed == fuzz.length ? "PASS" : "FAIL", name, agreed, fuzz.length);

            if (!name.equals("recursion")) {
                int bigPassed = 0;
                for (Object[] c : large) {
                    if (solve.applyAsInt(((int[]) c[0]).clone()) == (Integer) c[1]) {
                        bigPassed++;
                    }
                }
                System.out.printf("%s  %s: %d/%d cases with n = 3 * 10^4%n",
                        bigPassed == large.length ? "PASS" : "FAIL", name, bigPassed, large.length);
            }
        }
    }
}
