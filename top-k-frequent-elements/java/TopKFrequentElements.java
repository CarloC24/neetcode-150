import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Random;
import java.util.function.BiFunction;

/**
 * Top K Frequent Elements (LeetCode 347).
 *
 * <p>Given an integer array {@code nums} and an integer {@code k}, return the
 * {@code k} most frequent elements, in any order. The answer is guaranteed to
 * be unique.
 *
 * <p>Constraints: 1 <= nums.length <= 10^5, -10^4 <= nums[i] <= 10^4, and k
 * is between 1 and the number of distinct elements.
 *
 * <p>The three approaches from
 * https://neetcode.io/solutions/top-k-frequent-elements, ordered as NeetCode
 * presents them. All three count first in O(n); they differ in how they pick
 * the top k counts.
 */
public class TopKFrequentElements {

    static Map<Integer, Integer> countAll(int[] nums) {
        Map<Integer, Integer> count = new HashMap<>();
        for (int x : nums) {
            count.merge(x, 1, Integer::sum);
        }
        return count;
    }

    /**
     * Counts, then sorts the distinct values by count, highest first.
     * Time: O(n log n). Space: O(n).
     */
    static int[] topKFrequentSorting(int[] nums, int k) {
        Map<Integer, Integer> count = countAll(nums);
        List<Integer> ranked = new ArrayList<>(count.keySet());
        ranked.sort((a, b) -> Integer.compare(count.get(b), count.get(a)));
        int[] res = new int[k];
        for (int i = 0; i < k; i++) {
            res[i] = ranked.get(i);
        }
        return res;
    }

    /**
     * Counts, then keeps the k largest counts in a min-heap of size k.
     * Time: O(n log k). Space: O(n) for the counts, O(k) for the heap.
     *
     * <p>Compare with Integer.compare, not {@code a[0] - b[0]}. Counts can't
     * overflow here, but subtraction comparators are a habit worth breaking.
     */
    static int[] topKFrequentMinHeap(int[] nums, int k) {
        Map<Integer, Integer> count = countAll(nums);
        PriorityQueue<int[]> heap = new PriorityQueue<>((a, b) -> Integer.compare(a[0], b[0]));
        for (Map.Entry<Integer, Integer> e : count.entrySet()) {
            heap.offer(new int[] {e.getValue(), e.getKey()});
            if (heap.size() > k) {
                heap.poll();
            }
        }
        int[] res = new int[k];
        for (int i = 0; i < k; i++) {
            res[i] = heap.poll()[1];
        }
        return res;
    }

    /**
     * Counts, then puts each value in a bucket indexed by its count.
     * Time: O(n). Space: O(n).
     *
     * <p>A count is between 1 and n, so the bucket array needs n + 1 slots.
     */
    @SuppressWarnings("unchecked")
    static int[] topKFrequentBucketSort(int[] nums, int k) {
        Map<Integer, Integer> count = countAll(nums);
        List<Integer>[] buckets = new List[nums.length + 1];
        for (int i = 0; i < buckets.length; i++) {
            buckets[i] = new ArrayList<>();
        }
        for (Map.Entry<Integer, Integer> e : count.entrySet()) {
            buckets[e.getValue()].add(e.getKey());
        }
        int[] res = new int[k];
        int filled = 0;
        for (int c = buckets.length - 1; c > 0; c--) {
            for (int x : buckets[c]) {
                res[filled++] = x;
                if (filled == k) {
                    return res;
                }
            }
        }
        return res;
    }

    /** An independent reference: sort the (count, value) pairs by count and
     *  take the first k values. */
    static int[] reference(int[] nums, int k) {
        int[] sorted = nums.clone();
        Arrays.sort(sorted);
        List<int[]> runs = new ArrayList<>();
        for (int i = 0; i < sorted.length; ) {
            int j = i;
            while (j < sorted.length && sorted[j] == sorted[i]) {
                j++;
            }
            runs.add(new int[] {j - i, sorted[i]});
            i = j;
        }
        runs.sort((a, b) -> Integer.compare(b[0], a[0]));
        int[] res = new int[k];
        for (int i = 0; i < k; i++) {
            res[i] = runs.get(i)[1];
        }
        return res;
    }

    static boolean sameSet(int[] got, int[] want) {
        int[] a = got.clone();
        int[] b = want.clone();
        Arrays.sort(a);
        Arrays.sort(b);
        return Arrays.equals(a, b);
    }

    public static void main(String[] args) {
        // Every value from -10^4 to 10^4 once, then 7 three more times and 0
        // twice more: only 7 and 0 repeat.
        int[] wide = new int[20_001 + 5];
        for (int i = 0; i <= 20_000; i++) {
            wide[i] = i - 10_000;
        }
        wide[20_001] = 7;
        wide[20_002] = 7;
        wide[20_003] = 7;
        wide[20_004] = 0;
        wide[20_005] = 0;
        int[] nines = new int[100_000];
        Arrays.fill(nines, 9);

        Object[][] cases = {
            {new int[] {1, 1, 1, 2, 2, 3}, 2, new int[] {1, 2}},
            {new int[] {1}, 1, new int[] {1}}, // one element
            {new int[] {5, 5, 5, 5}, 1, new int[] {5}}, // count == n, the last bucket
            {new int[] {1, 2, 3}, 3, new int[] {1, 2, 3}}, // k = every distinct value
            {new int[] {-1, -1, 2}, 1, new int[] {-1}}, // negative values
            {new int[] {4, 1, -1, 2, -1, 2, 3}, 2, new int[] {-1, 2}}, // ties below the cut
            {new int[] {3, 0, 1, 0}, 1, new int[] {0}}, // zero is a value like any other
            {new int[] {2, 3, 3, 2, 2, 1, 3, 3}, 2, new int[] {3, 2}}, // first seen != rank
            {wide, 2, new int[] {7, 0}}, // full value range
            {nines, 1, new int[] {9}}, // n = 10^5, one value
        };

        // Random inputs whose top k is unique: the k-th count beats the next.
        Random rng = new Random(347);
        List<int[]> fuzzNums = new ArrayList<>();
        List<Integer> fuzzK = new ArrayList<>();
        while (fuzzNums.size() < 2000) {
            int[] nums = new int[1 + rng.nextInt(30)];
            for (int i = 0; i < nums.length; i++) {
                nums[i] = rng.nextInt(11) - 5;
            }
            List<Integer> counts = new ArrayList<>(countAll(nums).values());
            counts.sort((a, b) -> Integer.compare(b, a));
            int k = 1 + rng.nextInt(counts.size());
            if (k == counts.size() || counts.get(k - 1) > counts.get(k)) {
                fuzzNums.add(nums);
                fuzzK.add(k);
            }
        }

        Map<String, BiFunction<int[], Integer, int[]>> solutions = new LinkedHashMap<>();
        solutions.put("sorting", TopKFrequentElements::topKFrequentSorting);
        solutions.put("min-heap", TopKFrequentElements::topKFrequentMinHeap);
        solutions.put("bucket sort", TopKFrequentElements::topKFrequentBucketSort);

        for (Map.Entry<String, BiFunction<int[], Integer, int[]>> solution : solutions.entrySet()) {
            int passed = 0;
            for (Object[] c : cases) {
                int[] got = solution.getValue().apply(((int[]) c[0]).clone(), (Integer) c[1]);
                if (sameSet(got, (int[]) c[2])) {
                    passed++;
                }
            }
            System.out.printf(
                    "%s  %s: %d/%d cases%n",
                    passed == cases.length ? "PASS" : "FAIL",
                    solution.getKey(),
                    passed,
                    cases.length);

            int agreed = 0;
            for (int i = 0; i < fuzzNums.size(); i++) {
                int[] nums = fuzzNums.get(i);
                int k = fuzzK.get(i);
                if (sameSet(solution.getValue().apply(nums.clone(), k), reference(nums, k))) {
                    agreed++;
                }
            }
            System.out.printf(
                    "%s  %s: %d/%d random inputs match the reference%n",
                    agreed == fuzzNums.size() ? "PASS" : "FAIL",
                    solution.getKey(),
                    agreed,
                    fuzzNums.size());
        }
    }
}
