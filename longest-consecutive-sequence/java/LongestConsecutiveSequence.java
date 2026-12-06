import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.ToIntFunction;

/**
 * Longest Consecutive Sequence (LeetCode 128).
 *
 * <p>Given an unsorted integer array {@code nums}, return the length of the
 * longest run of consecutive values (x, x + 1, x + 2, ...) that all appear in
 * it. The algorithm must run in O(n).
 *
 * <p>Constraints: 0 <= nums.length <= 10^5, -10^9 <= nums[i] <= 10^9. x + 1
 * is at most 10^9 + 1, so int arithmetic is safe.
 *
 * <p>The four approaches from
 * https://neetcode.io/solutions/longest-consecutive-sequence, ordered as
 * NeetCode presents them.
 */
public class LongestConsecutiveSequence {

    /**
     * From every value, counts up while the next value is in the set.
     * Time: O(n^2). Space: O(n).
     */
    static int longestConsecutiveBruteForce(int[] nums) {
        Set<Integer> store = new HashSet<>();
        for (int x : nums) {
            store.add(x);
        }
        int res = 0;
        for (int x : nums) {
            int streak = 0;
            int cur = x;
            while (store.contains(cur)) {
                streak++;
                cur++;
            }
            res = Math.max(res, streak);
        }
        return res;
    }

    /**
     * Sorts, then measures each run, skipping duplicates.
     * Time: O(n log n). Space: O(n) for the sorted copy.
     */
    static int longestConsecutiveSorting(int[] nums) {
        if (nums.length == 0) {
            return 0;
        }
        int[] s = nums.clone();
        Arrays.sort(s);
        int res = 1;
        int streak = 1;
        for (int i = 1; i < s.length; i++) {
            if (s[i] == s[i - 1]) {
                continue; // a duplicate neither extends nor breaks the run
            }
            streak = s[i] == s[i - 1] + 1 ? streak + 1 : 1;
            res = Math.max(res, streak);
        }
        return res;
    }

    /**
     * Only counts up from values that start a run: x - 1 isn't in the set.
     * Time: O(n). Space: O(n).
     *
     * <p>Loops over the set, not nums, so duplicates of a run's start don't
     * each walk the run again.
     */
    static int longestConsecutiveHashSet(int[] nums) {
        Set<Integer> store = new HashSet<>();
        for (int x : nums) {
            store.add(x);
        }
        int res = 0;
        for (int x : store) {
            if (!store.contains(x - 1)) {
                int length = 1;
                while (store.contains(x + length)) {
                    length++;
                }
                res = Math.max(res, length);
            }
        }
        return res;
    }

    /**
     * Merges runs as values arrive, storing each run's length at its two
     * ends. Time: O(n). Space: O(n).
     */
    static int longestConsecutiveHashMap(int[] nums) {
        Map<Integer, Integer> mp = new HashMap<>();
        int res = 0;
        for (int x : nums) {
            if (mp.containsKey(x)) {
                continue; // a duplicate: x is already inside a run
            }
            int left = mp.getOrDefault(x - 1, 0);
            int right = mp.getOrDefault(x + 1, 0);
            int length = left + right + 1;
            mp.put(x, length);
            mp.put(x - left, length); // the run's first value
            mp.put(x + right, length); // the run's last value
            res = Math.max(res, length);
        }
        return res;
    }

    /** O(n^3): a range lo..hi is a run if every value in it is present. */
    static int reference(int[] nums) {
        Set<Integer> values = new HashSet<>();
        for (int x : nums) {
            values.add(x);
        }
        int best = 0;
        for (int lo : values) {
            for (int hi : values) {
                if (hi < lo) {
                    continue;
                }
                boolean all = true;
                for (int v = lo; v <= hi && all; v++) {
                    all = values.contains(v);
                }
                if (all) {
                    best = Math.max(best, hi - lo + 1);
                }
            }
        }
        return best;
    }

    public static void main(String[] args) {
        Object[][] cases = {
            {new int[] {100, 4, 200, 1, 3, 2}, 4},
            {new int[] {0, 3, 7, 2, 5, 8, 4, 6, 0, 1}, 9},
            {new int[] {1, 0, 1, 2}, 3},
            {new int[] {}, 0}, // empty
            {new int[] {5}, 1}, // one value
            {new int[] {7, 7, 7}, 1}, // only duplicates
            {new int[] {1, 2, 0, 1}, 3}, // duplicate inside the run
            {new int[] {1, 3, 5, 7}, 1}, // no two consecutive
            {new int[] {5, 4, 3, 2, 1}, 5}, // descending
            {new int[] {1, 3, 2}, 3}, // 2 bridges two runs
            {new int[] {10, 1, 11, 2, 12, 3}, 3}, // two runs of equal length
            {new int[] {-2, -1, 0, 1, 2}, 5}, // run crosses zero
            {new int[] {-1_000_000_000, 1_000_000_000}, 1}, // both value limits
            {new int[] {999_999_999, 1_000_000_000}, 2}, // run ending at the upper limit
            {new int[] {9, 1, 4, 7, 3, -1, 0, 5, 8, -1, 6}, 7}, // 3..9, duplicate -1
        };

        // n = 10^5 inputs, too slow for the O(n^2) brute force.
        List<Integer> shuffledList = new ArrayList<>();
        for (int v = -50_000; v < 50_000; v++) {
            shuffledList.add(v);
        }
        Collections.shuffle(shuffledList, new Random(128));
        int[] shuffled = shuffledList.stream().mapToInt(Integer::intValue).toArray();
        int[] sevens = new int[100_000];
        Arrays.fill(sevens, 7);
        int[] runThenStarts = new int[100_000]; // 0..49999, then 50000 zeros
        for (int i = 0; i < 50_000; i++) {
            runThenStarts[i] = i;
        }
        int[] twoApart = new int[100_000];
        for (int i = 0; i < twoApart.length; i++) {
            twoApart[i] = 2 * i;
        }
        Object[][] large = {
            {shuffled, 100_000},
            {sevens, 1},
            {runThenStarts, 50_000},
            {twoApart, 1},
        };

        Random rng = new Random(128);
        int[][] fuzz = new int[2000][];
        for (int i = 0; i < fuzz.length; i++) {
            fuzz[i] = new int[rng.nextInt(13)];
            for (int j = 0; j < fuzz[i].length; j++) {
                fuzz[i][j] = rng.nextInt(17) - 8;
            }
        }

        Map<String, ToIntFunction<int[]>> solutions = new LinkedHashMap<>();
        solutions.put("brute force", LongestConsecutiveSequence::longestConsecutiveBruteForce);
        solutions.put("sorting", LongestConsecutiveSequence::longestConsecutiveSorting);
        solutions.put("hash set", LongestConsecutiveSequence::longestConsecutiveHashSet);
        solutions.put("hash map", LongestConsecutiveSequence::longestConsecutiveHashMap);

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
            for (int[] nums : fuzz) {
                if (solve.applyAsInt(nums.clone()) == reference(nums)) {
                    agreed++;
                }
            }
            System.out.printf("%s  %s: %d/%d random inputs match the O(n^3) check%n",
                    agreed == fuzz.length ? "PASS" : "FAIL", name, agreed, fuzz.length);

            if (!name.equals("brute force")) {
                int bigPassed = 0;
                for (Object[] c : large) {
                    if (solve.applyAsInt(((int[]) c[0]).clone()) == (Integer) c[1]) {
                        bigPassed++;
                    }
                }
                System.out.printf("%s  %s: %d/%d cases with n = 10^5%n",
                        bigPassed == large.length ? "PASS" : "FAIL", name, bigPassed, large.length);
            }
        }
    }
}
