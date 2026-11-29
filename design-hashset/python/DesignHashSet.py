"""Design HashSet (LeetCode 705).

Design a HashSet without using any built-in hash table libraries. Implement
MyHashSet with:

- add(key): insert `key` into the set.
- remove(key): remove `key` from the set. Do nothing if it isn't there.
- contains(key): return whether `key` is in the set.

Constraints: 0 <= key <= 10^6, and at most 10^4 calls in total.

The five approaches from https://neetcode.io/solutions/design-hashset,
ordered as NeetCode presents them. n is the number of keys stored and k is
the number of buckets.
"""

import random
from typing import List, Optional, Sequence, Tuple, Type, Union


class MyHashSetBruteForce:
    """A plain list, scanned on every call.
    Time: O(n) per call. Space: O(n).

    Correct, but it isn't a hash set at all: nothing maps a key to where it
    lives, so every call has to look at everything.
    """

    def __init__(self) -> None:
        self.data: List[int] = []

    def add(self, key: int) -> None:
        if key not in self.data:
            self.data.append(key)

    def remove(self, key: int) -> None:
        if key in self.data:
            self.data.remove(key)

    def contains(self, key: int) -> bool:
        return key in self.data


class MyHashSetBooleanArray:
    """One flag per possible key, with the key itself as the index.
    Time: O(1) per call. Space: O(10^6), however few keys are stored.

    This only works because keys are bounded by 10^6. It's the "hash
    function is the identity" extreme: no collisions, but a slot for every
    key that could ever show up.
    """

    def __init__(self) -> None:
        self.data = [False] * 1_000_001

    def add(self, key: int) -> None:
        self.data[key] = True

    def remove(self, key: int) -> None:
        self.data[key] = False

    def contains(self, key: int) -> bool:
        return self.data[key]


class ListNode:
    def __init__(self, key: int) -> None:
        self.key = key
        self.next: Optional["ListNode"] = None


class MyHashSetLinkedList:
    """Separate chaining: k buckets, each a linked list behind a dummy head.
    Time: O(n/k) per call on average. Space: O(k + n).

    key % k picks the bucket. The dummy head means add and remove never have
    to special-case an empty bucket or removing the first node: there's
    always a node before the one you care about.
    """

    SIZE = 10_000

    def __init__(self) -> None:
        self.buckets = [ListNode(0) for _ in range(self.SIZE)]

    def _hash(self, key: int) -> int:
        return key % self.SIZE

    def add(self, key: int) -> None:
        cur = self.buckets[self._hash(key)]
        while cur.next:
            if cur.next.key == key:
                return  # already there; a set holds each key once
            cur = cur.next
        cur.next = ListNode(key)

    def remove(self, key: int) -> None:
        cur = self.buckets[self._hash(key)]
        while cur.next:
            if cur.next.key == key:
                cur.next = cur.next.next
                return
            cur = cur.next

    def contains(self, key: int) -> bool:
        cur = self.buckets[self._hash(key)].next
        while cur:
            if cur.key == key:
                return True
            cur = cur.next
        return False


class TreeNode:
    def __init__(self, key: int) -> None:
        self.key = key
        self.left: Optional["TreeNode"] = None
        self.right: Optional["TreeNode"] = None


class BST:
    """An unbalanced binary search tree of distinct keys."""

    def __init__(self) -> None:
        self.root: Optional[TreeNode] = None

    def search(self, key: int) -> bool:
        node = self.root
        while node:
            if key == node.key:
                return True
            node = node.left if key < node.key else node.right
        return False

    def insert(self, key: int) -> None:
        self.root = self._insert(self.root, key)

    def _insert(self, node: Optional[TreeNode], key: int) -> TreeNode:
        if not node:
            return TreeNode(key)
        if key < node.key:
            node.left = self._insert(node.left, key)
        elif key > node.key:
            node.right = self._insert(node.right, key)
        return node

    def delete(self, key: int) -> None:
        self.root = self._delete(self.root, key)

    def _delete(self, node: Optional[TreeNode], key: int) -> Optional[TreeNode]:
        if not node:
            return None
        if key < node.key:
            node.left = self._delete(node.left, key)
        elif key > node.key:
            node.right = self._delete(node.right, key)
        else:
            if not node.left:
                return node.right
            if not node.right:
                return node.left
            # Two children: take the in-order successor's key (the smallest
            # in the right subtree), then delete that successor instead.
            succ = node.right
            while succ.left:
                succ = succ.left
            node.key = succ.key
            node.right = self._delete(node.right, succ.key)
        return node


class MyHashSetBST:
    """Separate chaining again, but each bucket is a BST instead of a list.
    Time: O(log(n/k)) per call on average, O(n/k) worst case. Space: O(k + n).

    Only helps when buckets get long. With 10^4 buckets and at most 10^4
    keys, chains average one node, so this is more code for no real gain
    here. Java's HashMap does the same trick for real, turning a bucket into
    a balanced tree once it passes 8 entries.
    """

    SIZE = 10_000

    def __init__(self) -> None:
        self.buckets = [BST() for _ in range(self.SIZE)]

    def _hash(self, key: int) -> int:
        return key % self.SIZE

    def add(self, key: int) -> None:
        bucket = self.buckets[self._hash(key)]
        if not bucket.search(key):
            bucket.insert(key)

    def remove(self, key: int) -> None:
        self.buckets[self._hash(key)].delete(key)

    def contains(self, key: int) -> bool:
        return self.buckets[self._hash(key)].search(key)


class MyHashSetBitManipulation:
    """The boolean array again, packed 32 keys to an int.
    Time: O(1) per call. Space: O(10^6 / 32), 31,251 ints.

    key // 32 picks the int and 1 << (key % 32) picks the bit inside it.
    31,251 * 32 = 1,000,032 bits, enough for keys 0..10^6.

    remove clears the bit with AND NOT. NeetCode XORs it out instead, which
    flips the bit, so it has to check contains first or removing a missing
    key would add it.
    """

    SIZE = 31_251

    def __init__(self) -> None:
        self.data = [0] * self.SIZE

    def add(self, key: int) -> None:
        self.data[key // 32] |= 1 << (key % 32)

    def remove(self, key: int) -> None:
        self.data[key // 32] &= ~(1 << (key % 32))

    def contains(self, key: int) -> bool:
        return self.data[key // 32] & (1 << (key % 32)) != 0


HashSetClass = Type[
    Union[
        MyHashSetBruteForce,
        MyHashSetBooleanArray,
        MyHashSetLinkedList,
        MyHashSetBST,
        MyHashSetBitManipulation,
    ]
]

SOLUTIONS: Tuple[Tuple[str, HashSetClass], ...] = (
    ("brute force", MyHashSetBruteForce),
    ("boolean array", MyHashSetBooleanArray),
    ("linked list", MyHashSetLinkedList),
    ("binary search tree", MyHashSetBST),
    ("bit manipulation", MyHashSetBitManipulation),
)

# Each case is a list of (operation, key, expected). Expected is the result
# of contains, and None for add and remove.
Op = Tuple[str, int, Optional[bool]]

CASES: Sequence[List[Op]] = (
    # LeetCode's example.
    [
        ("add", 1, None),
        ("add", 2, None),
        ("contains", 1, True),
        ("contains", 3, False),
        ("add", 2, None),
        ("contains", 2, True),
        ("remove", 2, None),
        ("contains", 2, False),
    ],
    # Contains on an empty set, and removing a key that was never added.
    [("contains", 0, False), ("remove", 5, None), ("contains", 5, False)],
    # Key 0 and key 10^6, both ends of the range.
    [
        ("add", 0, None),
        ("add", 1_000_000, None),
        ("contains", 0, True),
        ("contains", 1_000_000, True),
        ("remove", 0, None),
        ("contains", 0, False),
        ("contains", 1_000_000, True),
    ],
    # A duplicate add, then one remove: the key must be gone.
    [("add", 7, None), ("add", 7, None), ("remove", 7, None), ("contains", 7, False)],
    # Same bucket (key % 10000): 3, 10003, 20003. Remove the first, the
    # middle and the last node of the chain.
    [
        ("add", 3, None),
        ("add", 10_003, None),
        ("add", 20_003, None),
        ("add", 30_003, None),
        ("remove", 10_003, None),
        ("contains", 3, True),
        ("contains", 10_003, False),
        ("contains", 20_003, True),
        ("remove", 3, None),
        ("contains", 3, False),
        ("contains", 20_003, True),
        ("remove", 30_003, None),
        ("contains", 30_003, False),
        ("contains", 20_003, True),
        ("contains", 40_003, False),  # same bucket, never added
    ],
    # BST: delete a node with two children. In bucket 5 the tree is
    # 50005 -> left 20005 (left 5, right 30005), right 70005.
    [
        ("add", 50_005, None),
        ("add", 20_005, None),
        ("add", 70_005, None),
        ("add", 5, None),
        ("add", 30_005, None),
        ("remove", 50_005, None),  # the root, two children
        ("contains", 50_005, False),
        ("remove", 20_005, None),  # two children again
        ("contains", 20_005, False),
        ("contains", 5, True),
        ("contains", 30_005, True),
        ("contains", 70_005, True),
    ],
    # Same int in the bitset (key // 32): 64..95 share one. Clearing one bit
    # must leave its neighbours alone; 95 is bit 31, the sign bit in Java.
    [
        ("add", 64, None),
        ("add", 65, None),
        ("add", 95, None),
        ("remove", 65, None),
        ("contains", 64, True),
        ("contains", 65, False),
        ("contains", 95, True),
        ("contains", 96, False),
    ],
    # Remove a missing key next to a present one: the XOR trap.
    [("add", 64, None), ("remove", 65, None), ("contains", 65, False), ("contains", 64, True)],
    # Re-add after remove.
    [("add", 9, None), ("remove", 9, None), ("add", 9, None), ("contains", 9, True)],
)


def run(cls: HashSetClass, ops: List[Op]) -> bool:
    s = cls()
    for op, key, expected in ops:
        result = getattr(s, op)(key)
        if result != expected:
            return False
    return True


def random_ops(rng: random.Random, count: int) -> List[Op]:
    """Random calls checked against Python's own set. Keys come from a small
    pool so adds, removes and contains keep hitting the same keys, plus some
    that collide in the linked list / BST buckets."""
    pool = [rng.randrange(0, 1_000_001) for _ in range(20)]
    pool += [p % 10_000 + 10_000 * j for p in pool[:3] for j in range(1, 4)]
    reference = set()
    ops: List[Op] = []
    for _ in range(count):
        op = rng.choice(("add", "remove", "contains"))
        key = rng.choice(pool)
        if op == "add":
            reference.add(key)
            ops.append((op, key, None))
        elif op == "remove":
            reference.discard(key)
            ops.append((op, key, None))
        else:
            ops.append((op, key, key in reference))
    return ops


def main() -> None:
    rng = random.Random(705)
    fuzz = [random_ops(rng, 200) for _ in range(50)]
    for name, cls in SOLUTIONS:
        passed = sum(run(cls, ops) for ops in CASES)
        status = "PASS" if passed == len(CASES) else "FAIL"
        print(f"{status}  {name}: {passed}/{len(CASES)} cases")
        agreed = sum(run(cls, ops) for ops in fuzz)
        status = "PASS" if agreed == len(fuzz) else "FAIL"
        print(f"{status}  {name}: {agreed}/{len(fuzz)} random runs match set()")


if __name__ == "__main__":
    main()
