import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Design HashSet (LeetCode 705).
 *
 * <p>Design a HashSet without using any built-in hash table libraries.
 * Implement MyHashSet with {@code add(key)}, {@code remove(key)} (a no-op if
 * the key isn't there) and {@code contains(key)}.
 *
 * <p>Constraints: 0 <= key <= 10^6, and at most 10^4 calls in total.
 *
 * <p>The five approaches from https://neetcode.io/solutions/design-hashset,
 * ordered as NeetCode presents them. n is the number of keys stored and k is
 * the number of buckets. (java.util.HashSet appears only in main, as the
 * reference the random tests check against.)
 */
public class DesignHashSet {

    /** The three calls every approach implements. */
    interface MyHashSet {
        void add(int key);

        void remove(int key);

        boolean contains(int key);
    }

    /**
     * A plain list, scanned on every call.
     * Time: O(n) per call. Space: O(n).
     */
    static class MyHashSetBruteForce implements MyHashSet {
        private final List<Integer> data = new ArrayList<>();

        public void add(int key) {
            if (!data.contains(key)) {
                data.add(key);
            }
        }

        public void remove(int key) {
            data.remove(Integer.valueOf(key)); // the object, not the index
        }

        public boolean contains(int key) {
            return data.contains(key);
        }
    }

    /**
     * One flag per possible key, with the key itself as the index.
     * Time: O(1) per call. Space: O(10^6), however few keys are stored.
     */
    static class MyHashSetBooleanArray implements MyHashSet {
        private final boolean[] data = new boolean[1_000_001];

        public void add(int key) {
            data[key] = true;
        }

        public void remove(int key) {
            data[key] = false;
        }

        public boolean contains(int key) {
            return data[key];
        }
    }

    private static class ListNode {
        int key;
        ListNode next;

        ListNode(int key) {
            this.key = key;
        }
    }

    /**
     * Separate chaining: k buckets, each a linked list behind a dummy head.
     * Time: O(n/k) per call on average. Space: O(k + n).
     *
     * <p>The dummy head means add and remove never special-case an empty
     * bucket or the first node: there's always a node before the one you
     * care about.
     */
    static class MyHashSetLinkedList implements MyHashSet {
        private static final int SIZE = 10_000;
        private final ListNode[] buckets = new ListNode[SIZE];

        MyHashSetLinkedList() {
            for (int i = 0; i < SIZE; i++) {
                buckets[i] = new ListNode(0);
            }
        }

        private int hash(int key) {
            return key % SIZE;
        }

        public void add(int key) {
            ListNode cur = buckets[hash(key)];
            while (cur.next != null) {
                if (cur.next.key == key) {
                    return; // already there
                }
                cur = cur.next;
            }
            cur.next = new ListNode(key);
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

        public boolean contains(int key) {
            for (ListNode cur = buckets[hash(key)].next; cur != null; cur = cur.next) {
                if (cur.key == key) {
                    return true;
                }
            }
            return false;
        }
    }

    private static class TreeNode {
        int key;
        TreeNode left;
        TreeNode right;

        TreeNode(int key) {
            this.key = key;
        }
    }

    /** An unbalanced binary search tree of distinct keys. */
    private static class BST {
        private TreeNode root;

        boolean search(int key) {
            TreeNode node = root;
            while (node != null) {
                if (key == node.key) {
                    return true;
                }
                node = key < node.key ? node.left : node.right;
            }
            return false;
        }

        void insert(int key) {
            root = insert(root, key);
        }

        private TreeNode insert(TreeNode node, int key) {
            if (node == null) {
                return new TreeNode(key);
            }
            if (key < node.key) {
                node.left = insert(node.left, key);
            } else if (key > node.key) {
                node.right = insert(node.right, key);
            }
            return node;
        }

        void delete(int key) {
            root = delete(root, key);
        }

        private TreeNode delete(TreeNode node, int key) {
            if (node == null) {
                return null;
            }
            if (key < node.key) {
                node.left = delete(node.left, key);
            } else if (key > node.key) {
                node.right = delete(node.right, key);
            } else {
                if (node.left == null) {
                    return node.right;
                }
                if (node.right == null) {
                    return node.left;
                }
                // Two children: take the in-order successor's key, then
                // delete that successor from the right subtree.
                TreeNode succ = node.right;
                while (succ.left != null) {
                    succ = succ.left;
                }
                node.key = succ.key;
                node.right = delete(node.right, succ.key);
            }
            return node;
        }
    }

    /**
     * Separate chaining with a BST in each bucket.
     * Time: O(log(n/k)) per call on average, O(n/k) worst case.
     * Space: O(k + n).
     */
    static class MyHashSetBST implements MyHashSet {
        private static final int SIZE = 10_000;
        private final BST[] buckets = new BST[SIZE];

        MyHashSetBST() {
            for (int i = 0; i < SIZE; i++) {
                buckets[i] = new BST();
            }
        }

        private int hash(int key) {
            return key % SIZE;
        }

        public void add(int key) {
            BST bucket = buckets[hash(key)];
            if (!bucket.search(key)) {
                bucket.insert(key);
            }
        }

        public void remove(int key) {
            buckets[hash(key)].delete(key);
        }

        public boolean contains(int key) {
            return buckets[hash(key)].search(key);
        }
    }

    /**
     * The boolean array packed 32 keys to an int.
     * Time: O(1) per call. Space: O(10^6 / 32), 31,251 ints.
     *
     * <p>Bit 31 is the sign bit, so a slot can go negative. That's fine: the
     * test is {@code != 0}, never {@code > 0}.
     */
    static class MyHashSetBitManipulation implements MyHashSet {
        private final int[] data = new int[31_251];

        public void add(int key) {
            data[key / 32] |= 1 << (key % 32);
        }

        public void remove(int key) {
            data[key / 32] &= ~(1 << (key % 32));
        }

        public boolean contains(int key) {
            return (data[key / 32] & (1 << (key % 32))) != 0;
        }
    }

    /** One call: "add", "remove" or "contains", its key, and for contains
     *  the expected answer (null for add and remove). */
    private static class Op {
        final String name;
        final int key;
        final Boolean expected;

        Op(String name, int key, Boolean expected) {
            this.name = name;
            this.key = key;
            this.expected = expected;
        }
    }

    private static Op add(int key) {
        return new Op("add", key, null);
    }

    private static Op remove(int key) {
        return new Op("remove", key, null);
    }

    private static Op has(int key, boolean expected) {
        return new Op("contains", key, expected);
    }

    static boolean run(Supplier<MyHashSet> factory, Op[] ops) {
        MyHashSet s = factory.get();
        for (Op op : ops) {
            switch (op.name) {
                case "add":
                    s.add(op.key);
                    break;
                case "remove":
                    s.remove(op.key);
                    break;
                default:
                    if (s.contains(op.key) != op.expected) {
                        return false;
                    }
            }
        }
        return true;
    }

    /** Random calls checked against java.util.HashSet, over a small key pool
     *  that includes keys colliding in the same bucket. */
    static Op[] randomOps(Random rng, int count) {
        List<Integer> pool = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            pool.add(rng.nextInt(1_000_001));
        }
        for (int i = 0; i < 3; i++) {
            for (int j = 1; j <= 3; j++) {
                pool.add(pool.get(i) % 10_000 + 10_000 * j);
            }
        }
        Set<Integer> reference = new HashSet<>();
        Op[] ops = new Op[count];
        for (int i = 0; i < count; i++) {
            int key = pool.get(rng.nextInt(pool.size()));
            switch (rng.nextInt(3)) {
                case 0:
                    reference.add(key);
                    ops[i] = add(key);
                    break;
                case 1:
                    reference.remove(key);
                    ops[i] = remove(key);
                    break;
                default:
                    ops[i] = has(key, reference.contains(key));
            }
        }
        return ops;
    }

    public static void main(String[] args) {
        Op[][] cases = {
            // LeetCode's example.
            {add(1), add(2), has(1, true), has(3, false), add(2), has(2, true), remove(2), has(2, false)},
            // Contains on an empty set, and removing a key never added.
            {has(0, false), remove(5), has(5, false)},
            // Key 0 and key 10^6, both ends of the range.
            {add(0), add(1_000_000), has(0, true), has(1_000_000, true), remove(0), has(0, false),
                has(1_000_000, true)},
            // A duplicate add, then one remove: the key must be gone.
            {add(7), add(7), remove(7), has(7, false)},
            // Same bucket: remove the middle, first and last node of a chain.
            {add(3), add(10_003), add(20_003), add(30_003), remove(10_003), has(3, true),
                has(10_003, false), has(20_003, true), remove(3), has(3, false), has(20_003, true),
                remove(30_003), has(30_003, false), has(20_003, true), has(40_003, false)},
            // BST: delete nodes with two children (the root, then 20005).
            {add(50_005), add(20_005), add(70_005), add(5), add(30_005), remove(50_005),
                has(50_005, false), remove(20_005), has(20_005, false), has(5, true),
                has(30_005, true), has(70_005, true)},
            // Same int in the bitset; 95 is bit 31, the sign bit.
            {add(64), add(65), add(95), remove(65), has(64, true), has(65, false), has(95, true),
                has(96, false)},
            // Remove a missing key next to a present one: the XOR trap.
            {add(64), remove(65), has(65, false), has(64, true)},
            // Re-add after remove.
            {add(9), remove(9), add(9), has(9, true)},
        };

        Random rng = new Random(705);
        Op[][] fuzz = new Op[50][];
        for (int i = 0; i < fuzz.length; i++) {
            fuzz[i] = randomOps(rng, 200);
        }

        Map<String, Supplier<MyHashSet>> solutions = new LinkedHashMap<>();
        solutions.put("brute force", MyHashSetBruteForce::new);
        solutions.put("boolean array", MyHashSetBooleanArray::new);
        solutions.put("linked list", MyHashSetLinkedList::new);
        solutions.put("binary search tree", MyHashSetBST::new);
        solutions.put("bit manipulation", MyHashSetBitManipulation::new);

        for (Map.Entry<String, Supplier<MyHashSet>> solution : solutions.entrySet()) {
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
                    "%s  %s: %d/%d random runs match HashSet%n",
                    agreed == fuzz.length ? "PASS" : "FAIL",
                    solution.getKey(),
                    agreed,
                    fuzz.length);
        }
    }
}
