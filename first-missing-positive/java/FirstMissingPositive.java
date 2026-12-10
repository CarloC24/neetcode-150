import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.ToIntFunction;

/**
 * First Missing Positive (LeetCode 41).
 *
 * <p>Given an unsorted integer array {@code nums}, return the smallest
 * positive integer that isn't in it, in O(n) time with O(1) extra space.
 *
 * <p>Constraints: 1 <= nums.length <= 10^5, -2^31 <= nums[i] <= 2^31 - 1.
 *
 * <p>The five approaches from
 * https://neetcode.io/solutions/first-missing-positive, ordered as NeetCode
 * presents them. With n values, the answer is between 1 and n + 1.
 */
public class FirstMissingPositive {

    /**
     * Tries 1, 2, 3, ... and scans the whole array for each.
     * Time: O(n^2). Space: O(1).
     */
    static int firstMissingPositiveBruteForce(int[] nums) {
        int missing = 1;
        while (true) {
            boolean found = false;
            for (int x : nums) {
                if (x == missing) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                return missing;
            }
            missing++;
        }
    }

    /**
     * Marks which of 1..n appear, then finds the first unmarked one.
     * Time: O(n). Space: O(n).
     */
    static int firstMissingPositiveBooleanArray(int[] nums) {
        int n = nums.length;
        boolean[] seen = new boolean[n];
        for (int x : nums) {
            if (x > 0 && x <= n) {
                seen[x - 1] = true;
            }
        }
        for (int i = 0; i < n; i++) {
            if (!seen[i]) {
                return i + 1;
            }
        }
        return n + 1;
    }

    /**
     * Sorts, then walks up from 1, advancing on each exact match.
     * Time: O(n log n). Space: O(log n) for the sort.
     */
    static int firstMissingPositiveSorting(int[] nums) {
        Arrays.sort(nums);
        int missing = 1;
        for (int x : nums) {
            if (x == missing) {
                missing++;
            }
        }
        return missing;
    }

    /**
     * The boolean array, stored in the signs of nums itself.
     * Time: O(n). Space: O(1).
     *
     * <p>Negatives are cleared to 0 first. Besides freeing the sign bit for
     * marking, this keeps Math.abs safe: Math.abs(Integer.MIN_VALUE) is still
     * Integer.MIN_VALUE, a negative number.
     */
    static int firstMissingPositiveNegativeMarking(int[] nums) {
        int n = nums.length;
        for (int i = 0; i < n; i++) {
            if (nums[i] < 0) {
                nums[i] = 0;
            }
        }
        for (int i = 0; i < n; i++) {
            int v = Math.abs(nums[i]);
            if (v >= 1 && v <= n) {
                if (nums[v - 1] > 0) {
                    nums[v - 1] *= -1;
                } else if (nums[v - 1] == 0) {
                    nums[v - 1] = -(n + 1);
                }
            }
        }
        for (int i = 1; i <= n; i++) {
            if (nums[i - 1] >= 0) {
                return i;
            }
        }
        return n + 1;
    }

    /**
     * Swaps every value v in 1..n into slot v - 1, then finds the first slot
     * that doesn't hold its own value.
     * Time: O(n). Space: O(1).
     *
     * <p>Only swaps when the target doesn't already hold v; with a
     * duplicate, swapping changes nothing and the loop would never end.
     */
    static int firstMissingPositiveCycleSort(int[] nums) {
        int n = nums.length;
        int i = 0;
        while (i < n) {
            int v = nums[i];
            if (v >= 1 && v <= n && nums[v - 1] != v) {
                nums[i] = nums[v - 1];
                nums[v - 1] = v;
            } else {
                i++;
            }
        }
        for (i = 0; i < n; i++) {
            if (nums[i] != i + 1) {
                return i + 1;
            }
        }
        return n + 1;
    }

    /** Puts everything in a set and counts up from 1. */
    static int reference(int[] nums) {
        Set<Integer> present = new HashSet<>();
        for (int x : nums) {
            present.add(x);
        }
        int k = 1;
        while (present.contains(k)) {
            k++;
        }
        return k;
    }

    public static void main(String[] args) {
        int intMin = Integer.MIN_VALUE;
        int intMax = Integer.MAX_VALUE;
        Object[][] cases = {
            {new int[] {1, 2, 0}, 3},
            {new int[] {3, 4, -1, 1}, 2},
            {new int[] {7, 8, 9, 11, 12}, 1}, // nothing in range
            {new int[] {1}, 2}, // one value, present
            {new int[] {2}, 1}, // one value, too big
            {new int[] {0}, 1},
            {new int[] {-1}, 1},
            {new int[] {1, 2, 3}, 4}, // 1..n all present: n + 1
            {new int[] {3, 2, 1}, 4}, // the same, reversed
            {new int[] {1, 1}, 2}, // duplicate of a present value
            {new int[] {2, 2}, 1}, // duplicate of a value in range
            {new int[] {0, 1}, 2}, // 1 must be marked on a slot holding 0
            {new int[] {0, 0, 2, 1}, 3}, // zeros in both marked slots
            {new int[] {-5, 1, -3, 2}, 3}, // negatives cleared, then marked
            {new int[] {intMax, intMin}, 1}, // both int limits
            {new int[] {2, 3, 4, 5, 6, 1}, 7}, // a full cycle of swaps
            {new int[] {4, 3, 4, 1, 1, 4}, 2}, // several duplicates
        };

        // n = 10^5, too slow for the O(n^2) brute force.
        List<Integer> permList = new ArrayList<>();
        for (int v = 1; v <= 100_000; v++) {
            permList.add(v);
        }
        Collections.shuffle(permList, new Random(41));
        int[] perm = permList.stream().mapToInt(Integer::intValue).toArray();
        int[] hole = perm.clone();
        for (int i = 0; i < hole.length; i++) {
            if (hole[i] == 73_219) {
                hole[i] = -5;
            }
        }
        int[] ones = new int[100_000];
        Arrays.fill(ones, 1);
        int[] mins = new int[100_000];
        Arrays.fill(mins, intMin);
        Object[][] large = {
            {perm, 100_001},
            {hole, 73_219},
            {ones, 2},
            {mins, 1},
        };

        Random rng = new Random(41);
        int[][] fuzz = new int[3000][];
        for (int i = 0; i < fuzz.length; i++) {
            fuzz[i] = new int[1 + rng.nextInt(10)];
            for (int j = 0; j < fuzz[i].length; j++) {
                fuzz[i][j] = rng.nextInt(14) - 3;
            }
        }

        Map<String, ToIntFunction<int[]>> solutions = new LinkedHashMap<>();
        solutions.put("brute force", FirstMissingPositive::firstMissingPositiveBruteForce);
        solutions.put("boolean array", FirstMissingPositive::firstMissingPositiveBooleanArray);
        solutions.put("sorting", FirstMissingPositive::firstMissingPositiveSorting);
        solutions.put("negative marking", FirstMissingPositive::firstMissingPositiveNegativeMarking);
        solutions.put("cycle sort", FirstMissingPositive::firstMissingPositiveCycleSort);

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
            System.out.printf("%s  %s: %d/%d random inputs match a set%n",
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
