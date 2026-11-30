import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Supplier;

/**
 * Design HashMap (LeetCode 706).
 *
 * <p>Design a HashMap without using any built-in hash table libraries.
 * Implement MyHashMap with {@code put(key, value)} (insert or update),
 * {@code get(key)} (the value, or -1 if there isn't one) and
 * {@code remove(key)} (a no-op if the key isn't there).
 *
 * <p>Constraints: 0 <= key, value <= 10^6, and at most 10^4 calls in total.
 *
 * <p>The two approaches from https://neetcode.io/solutions/design-hashmap,
 * ordered as NeetCode presents them. n is the number of keys stored and k is
 * the number of buckets. (java.util.HashMap appears only in main, as the
 * reference the random tests check against.)
 */
public class DesignHashMap {

    /** The three calls every approach implements. */
    interface MyHashMap {
        void put(int key, int value);

        int get(int key);

        void remove(int key);
    }

    /**
     * One slot per possible key, holding the value or -1 for "missing".
     * Time: O(1) per call. Space: O(10^6), however few keys are stored.
     *
     * <p>A new int[] starts as zeros, and 0 is a real value, so fill with -1.
     */
    static class MyHashMapArray implements MyHashMap {
        private final int[] data = new int[1_000_001];

        MyHashMapArray() {
            Arrays.fill(data, -1);
        }

        public void put(int key, int value) {
            data[key] = value;
        }

        public int get(int key) {
            return data[key];
        }

        public void remove(int key) {
            data[key] = -1;
        }
    }

    private static class ListNode {
        int key;
        int val;
        ListNode next;

        ListNode(int key, int val) {
            this.key = key;
            this.val = val;
        }
    }

    /**
     * Separate chaining: k buckets, each a linked list behind a dummy head.
     * Time: O(n/k) per call on average. Space: O(k + n).
     *
     * <p>If the key is already in the chain, put overwrites its value instead
     * of appending a second node.
     */
    static class MyHashMapLinkedList implements MyHashMap {
        private static final int SIZE = 1000;
        private final ListNode[] buckets = new ListNode[SIZE];

        MyHashMapLinkedList() {
            for (int i = 0; i < SIZE; i++) {
                buckets[i] = new ListNode(-1, -1);
            }
        }

        private int hash(int key) {
            return key % SIZE;
        }

        public void put(int key, int value) {
            ListNode cur = buckets[hash(key)];
            while (cur.next != null) {
                if (cur.next.key == key) {
                    cur.next.val = value; // update, don't append a duplicate
                    return;
                }
                cur = cur.next;
            }
            cur.next = new ListNode(key, value);
        }

        public int get(int key) {
            for (ListNode cur = buckets[hash(key)].next; cur != null; cur = cur.next) {
                if (cur.key == key) {
                    return cur.val;
                }
            }
            return -1;
        }

        public void remove(int key) {
            ListNode cur = buckets[hash(key)];
            while (cur.next != null) {
                if (cur.next.key == key) {
                    cur.next = cur.next.next;
                    return;
                }
                cur = cur.next;
            }
        }
    }

    /** One call: "put" with a value, "get" with the expected answer, or
     *  "remove" (arg unused). */
    private static class Op {
        final String name;
        final int key;
        final int arg;

        Op(String name, int key, int arg) {
            this.name = name;
            this.key = key;
            this.arg = arg;
        }
    }

    private static Op put(int key, int value) {
        return new Op("put", key, value);
    }

    private static Op get(int key, int expected) {
        return new Op("get", key, expected);
    }

    private static Op remove(int key) {
        return new Op("remove", key, 0);
    }

    static boolean run(Supplier<MyHashMap> factory, Op[] ops) {
        MyHashMap m = factory.get();
        for (Op op : ops) {
            switch (op.name) {
                case "put":
                    m.put(op.key, op.arg);
                    break;
                case "remove":
                    m.remove(op.key);
                    break;
                default:
                    if (m.get(op.key) != op.arg) {
                        return false;
                    }
            }
        }
        return true;
    }

    /** Random calls checked against java.util.HashMap, over a small key pool
     *  that includes keys sharing a bucket. */
    static Op[] randomOps(Random rng, int count) {
        List<Integer> pool = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            pool.add(rng.nextInt(1_000_001));
        }
        for (int i = 0; i < 3; i++) {
            for (int j = 1; j <= 3; j++) {
                pool.add(pool.get(i) % 1000 + 1000 * j);
            }
        }
        Map<Integer, Integer> reference = new HashMap<>();
        Op[] ops = new Op[count];
        for (int i = 0; i < count; i++) {
            int key = pool.get(rng.nextInt(pool.size()));
            switch (rng.nextInt(3)) {
                case 0:
                    int value = rng.nextInt(1_000_001);
                    reference.put(key, value);
                    ops[i] = put(key, value);
                    break;
                case 1:
                    reference.remove(key);
                    ops[i] = remove(key);
                    break;
                default:
                    ops[i] = get(key, reference.getOrDefault(key, -1));
            }
        }
        return ops;
    }

    public static void main(String[] args) {
        Op[][] cases = {
            // LeetCode's example.
            {put(1, 1), put(2, 2), get(1, 1), get(3, -1), put(2, 1), get(2, 1), remove(2), get(2, -1)},
            // Get on an empty map, and removing a key never added.
            {get(0, -1), remove(5), get(5, -1)},
            // Value 0 is a real value, not "missing".
            {put(4, 0), get(4, 0), remove(4), get(4, -1)},
            // Key 0 and key 10^6, both ends, with the largest value.
            {put(0, 1_000_000), put(1_000_000, 0), get(0, 1_000_000), get(1_000_000, 0), remove(0),
                get(0, -1), get(1_000_000, 0)},
            // Overwrite twice, then one remove: no older value left behind.
            {put(7, 1), put(7, 2), put(7, 3), get(7, 3), remove(7), get(7, -1)},
            // Same bucket: update the middle, then remove middle, first, last.
            {put(5, 50), put(1005, 51), put(2005, 52), put(3005, 53), put(2005, 99), get(2005, 99),
                get(5, 50), remove(1005), get(1005, -1), get(2005, 99), remove(5), get(5, -1),
                get(3005, 53), remove(3005), get(3005, -1), get(2005, 99), get(4005, -1)},
            // Re-put after remove.
            {put(9, 1), remove(9), put(9, 2), get(9, 2)},
        };

        Random rng = new Random(706);
        Op[][] fuzz = new Op[50][];
        for (int i = 0; i < fuzz.length; i++) {
            fuzz[i] = randomOps(rng, 200);
        }

        Map<String, Supplier<MyHashMap>> solutions = new LinkedHashMap<>();
        solutions.put("array", MyHashMapArray::new);
        solutions.put("linked list", MyHashMapLinkedList::new);

        for (Map.Entry<String, Supplier<MyHashMap>> solution : solutions.entrySet()) {
            int passed = 0;
            for (Op[] ops : cases) {
                if (run(solution.getValue(), ops)) {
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
            for (Op[] ops : fuzz) {
                if (run(solution.getValue(), ops)) {
                    agreed++;
                }
            }
            System.out.printf(
                    "%s  %s: %d/%d random runs match HashMap%n",
                    agreed == fuzz.length ? "PASS" : "FAIL",
                    solution.getKey(),
                    agreed,
                    fuzz.length);
        }
    }
}
