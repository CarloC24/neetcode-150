"""Design HashMap (LeetCode 706).

Design a HashMap without using any built-in hash table libraries. Implement
MyHashMap with:

- put(key, value): insert the pair, or update the value if `key` is there.
- get(key): return the value mapped to `key`, or -1 if there isn't one.
- remove(key): remove `key` and its value. Do nothing if it isn't there.

Constraints: 0 <= key, value <= 10^6, and at most 10^4 calls in total.

The two approaches from https://neetcode.io/solutions/design-hashmap,
ordered as NeetCode presents them. n is the number of keys stored and k is
the number of buckets.
"""

import random
from typing import List, Optional, Sequence, Tuple, Type, Union


class MyHashMapArray:
    """One slot per possible key, holding the value or -1 for "missing".
    Time: O(1) per call. Space: O(10^6), however few keys are stored.

    -1 works as the sentinel only because values are never negative. Note
    that 0 is a real value, so the array can't start out as zeros.
    """

    def __init__(self) -> None:
        self.data = [-1] * 1_000_001

    def put(self, key: int, value: int) -> None:
        self.data[key] = value

    def get(self, key: int) -> int:
        return self.data[key]

    def remove(self, key: int) -> None:
        self.data[key] = -1


class ListNode:
    def __init__(self, key: int = -1, val: int = -1) -> None:
        self.key = key
        self.val = val
        self.next: Optional["ListNode"] = None


class MyHashMapLinkedList:
    """Separate chaining: k buckets, each a linked list behind a dummy head.
    Time: O(n/k) per call on average. Space: O(k + n).

    Design HashSet's chaining with a value stored next to each key. The one
    real difference is put: if the key is already in the chain, overwrite
    its value instead of appending a second node.
    """

    SIZE = 1000

    def __init__(self) -> None:
        self.buckets = [ListNode() for _ in range(self.SIZE)]

    def _hash(self, key: int) -> int:
        return key % self.SIZE

    def put(self, key: int, value: int) -> None:
        cur = self.buckets[self._hash(key)]
        while cur.next:
            if cur.next.key == key:
                cur.next.val = value  # update, don't append a duplicate
                return
            cur = cur.next
        cur.next = ListNode(key, value)

    def get(self, key: int) -> int:
        cur = self.buckets[self._hash(key)].next  # skip the dummy head
        while cur:
            if cur.key == key:
                return cur.val
            cur = cur.next
        return -1

    def remove(self, key: int) -> None:
        cur = self.buckets[self._hash(key)]
        while cur.next:
            if cur.next.key == key:
                cur.next = cur.next.next
                return
            cur = cur.next


HashMapClass = Type[Union[MyHashMapArray, MyHashMapLinkedList]]

SOLUTIONS: Tuple[Tuple[str, HashMapClass], ...] = (
    ("array", MyHashMapArray),
    ("linked list", MyHashMapLinkedList),
)

# Each case is a list of calls: ("put", key, value), ("get", key, expected)
# or ("remove", key, None).
Op = Tuple[str, int, Optional[int]]

CASES: Sequence[List[Op]] = (
    # LeetCode's example.
    [
        ("put", 1, 1),
        ("put", 2, 2),
        ("get", 1, 1),
        ("get", 3, -1),
        ("put", 2, 1),
        ("get", 2, 1),
        ("remove", 2, None),
        ("get", 2, -1),
    ],
    # Get on an empty map, and removing a key never added.
    [("get", 0, -1), ("remove", 5, None), ("get", 5, -1)],
    # Value 0 is a real value, not "missing".
    [("put", 4, 0), ("get", 4, 0), ("remove", 4, None), ("get", 4, -1)],
    # Key 0 and key 10^6, both ends, with the largest value.
    [
        ("put", 0, 1_000_000),
        ("put", 1_000_000, 0),
        ("get", 0, 1_000_000),
        ("get", 1_000_000, 0),
        ("remove", 0, None),
        ("get", 0, -1),
        ("get", 1_000_000, 0),
    ],
    # Overwrite twice, then one remove: the key must be gone, not show an
    # older value from a duplicate node.
    [("put", 7, 1), ("put", 7, 2), ("put", 7, 3), ("get", 7, 3), ("remove", 7, None), ("get", 7, -1)],
    # Same bucket (key % 1000): 5, 1005, 2005, 3005. Update one in the
    # middle, then remove the middle, first and last node of the chain.
    [
        ("put", 5, 50),
        ("put", 1005, 51),
        ("put", 2005, 52),
        ("put", 3005, 53),
        ("put", 2005, 99),
        ("get", 2005, 99),
        ("get", 5, 50),
        ("remove", 1005, None),
        ("get", 1005, -1),
        ("get", 2005, 99),
        ("remove", 5, None),
        ("get", 5, -1),
        ("get", 3005, 53),
        ("remove", 3005, None),
        ("get", 3005, -1),
        ("get", 2005, 99),
        ("get", 4005, -1),  # same bucket, never added
    ],
    # Re-put after remove.
    [("put", 9, 1), ("remove", 9, None), ("put", 9, 2), ("get", 9, 2)],
)


def run(cls: HashMapClass, ops: List[Op]) -> bool:
    m = cls()
    for op, key, arg in ops:
        if op == "put":
            m.put(key, arg)
        elif op == "remove":
            m.remove(key)
        elif m.get(key) != arg:
            return False
    return True


def random_ops(rng: random.Random, count: int) -> List[Op]:
    """Random calls checked against Python's own dict. Keys come from a small
    pool, including keys that share a bucket, so calls keep hitting the same
    keys and chains get more than one node."""
    pool = [rng.randrange(0, 1_000_001) for _ in range(20)]
    pool += [p % 1000 + 1000 * j for p in pool[:3] for j in range(1, 4)]
    reference = {}
    ops: List[Op] = []
    for _ in range(count):
        op = rng.choice(("put", "get", "remove"))
        key = rng.choice(pool)
        if op == "put":
            value = rng.randrange(0, 1_000_001)
            reference[key] = value
            ops.append((op, key, value))
        elif op == "remove":
            reference.pop(key, None)
            ops.append((op, key, None))
        else:
            ops.append((op, key, reference.get(key, -1)))
    return ops


def main() -> None:
    rng = random.Random(706)
    fuzz = [random_ops(rng, 200) for _ in range(50)]
    for name, cls in SOLUTIONS:
        passed = sum(run(cls, ops) for ops in CASES)
        status = "PASS" if passed == len(CASES) else "FAIL"
        print(f"{status}  {name}: {passed}/{len(CASES)} cases")
        agreed = sum(run(cls, ops) for ops in fuzz)
        status = "PASS" if agreed == len(fuzz) else "FAIL"
        print(f"{status}  {name}: {agreed}/{len(fuzz)} random runs match dict")


if __name__ == "__main__":
    main()
