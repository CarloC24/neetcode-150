# Design HashSet

LeetCode 705 · [NeetCode solution page](https://neetcode.io/solutions/design-hashset)

Design a HashSet **without using any built-in hash table libraries**.
Implement `MyHashSet` with:

- `add(key)`: insert `key` into the set.
- `remove(key)`: remove `key` from the set. If it isn't there, do nothing.
- `contains(key)`: return whether `key` is in the set.

```
add(1), add(2)
contains(1) -> true
contains(3) -> false
add(2)                 # already there, nothing changes
contains(2) -> true
remove(2)
contains(2) -> false
```

**Constraints:** `0 <= key <= 10^6`, and at most `10^4` calls to `add`,
`remove` and `contains` in total.

```
design-hashset/
├── java/
│   └── DesignHashSet.java
├── python/
│   └── DesignHashSet.py
└── README.md
```

Each file implements every approach side by side, plus a `main` that runs them
against a shared set of test cases.

## Approaches

n is the number of keys stored, k the number of buckets.

| # | Approach | Time per call | Space | Idea |
|---|----------|---------------|-------|------|
| 1 | Brute force | O(n) | O(n) | A plain list, scanned on every call. |
| 2 | Boolean array | O(1) | O(10^6) | `data[key]` is the flag. The key is its own index. |
| 3 | **Linked list (chaining)** | **O(n/k) avg** | **O(k + n)** | `key % k` picks a bucket; each bucket is a linked list. |
| 4 | Binary search tree | O(log(n/k)) avg, O(n/k) worst | O(k + n) | Same buckets, but each one is a BST. |
| 5 | Bit manipulation | O(1) | O(10^6 / 32) | The boolean array packed 32 flags to an int. |

All five are NeetCode's, with k = 10,000 buckets for 3 and 4.

**Chaining is the one to know.** Approaches 2 and 5 are the fastest here, but
only because keys are capped at 10^6. They'd fall apart for 64-bit keys or
strings. Chaining is how a real hash set works, and it's what an interviewer
means by "design a HashSet". Design HashMap (next on the roadmap) is the same
code with a value stored next to each key.

## Chaining with a dummy head

Every bucket starts with a dummy node that holds no key. Each walk then looks at
`cur.next`, so there's always a node *before* the one you're checking. Remove
is a single relink, even for the first real node:

```
key % 10000 == 3 for all of these

bucket[3]: dummy -> 3 -> 10003 -> 20003 -> None

remove(10003):
  cur = dummy   cur.next.key = 3      no, cur = 3
  cur = 3       cur.next.key = 10003  yes, cur.next = cur.next.next

bucket[3]: dummy -> 3 -> 20003 -> None
```

Without the dummy, removing the head needs its own `bucket[i] = head.next`
branch, and add has to handle an empty bucket separately.

`add` must walk the whole chain before it appends. A set holds each key
once, so if `add(7)` blindly appended, `add(7), add(7), remove(7)` would
leave a 7 behind. The test for exactly that is in both files.

## Why the BST buckets don't pay off here

With 10,000 buckets and at most 10,000 calls, a chain averages about one
node. A BST can't beat a list of length 1, and it costs about three times the
code, mostly in delete. When a node has two children, copy the in-order
successor's key (the smallest one in the right subtree) into it, then delete
the successor from the right subtree. The idea is real, though. Java's
`HashMap` turns a bucket into a red-black tree once it holds more than 8
entries, so a flood of colliding keys costs O(log n) per call instead of O(n).

## The bit manipulation trap

`key // 32` picks the int and `1 << (key % 32)` picks the bit inside it.
31,251 ints hold 1,000,032 bits, enough for keys 0 to 10^6.

To remove a key, clear its bit with `data[i] &= ~mask`. NeetCode uses XOR
(`data[i] ^= mask`), which **flips** the bit, so it has to check `contains`
first. Without that check, removing a key that isn't there adds it:

```
add(64), remove(65), contains(65)

&= ~mask:  bit 65 stays 0        contains(65) -> false   correct
^= mask:   bit 65 flips to 1     contains(65) -> true    wrong
```

The test `add(64), remove(65), contains(65)` catches this. Swapping the
Python version to an unchecked XOR fails that case and every random run.

In Java, bit 31 is the sign bit, so a slot can go negative. Test with `!= 0`,
never `> 0`. Key 95 (bit 31 of slot 2) is in the tests for this reason.

## Python

**Requires:** Python 3.6+ (f-strings, `_` in number literals). Verified on 3.15.2.

Run it from the repo root:

```bash
python3 design-hashset/python/DesignHashSet.py
```

Or from inside the folder:

```bash
cd design-hashset/python
python3 DesignHashSet.py
```

Expected output:

```
PASS  brute force: 9/9 cases
PASS  brute force: 50/50 random runs match set()
PASS  boolean array: 9/9 cases
PASS  boolean array: 50/50 random runs match set()
PASS  linked list: 9/9 cases
PASS  linked list: 50/50 random runs match set()
PASS  binary search tree: 9/9 cases
PASS  binary search tree: 50/50 random runs match set()
PASS  bit manipulation: 9/9 cases
PASS  bit manipulation: 50/50 random runs match set()
```

## Java

**Requires:** JDK 11+ for the single-file launcher below. Verified on JDK 26.

### Option 1 — single-file source launcher (JDK 11+)

```bash
java design-hashset/java/DesignHashSet.java
```

### Option 2 — compile, then run

```bash
cd design-hashset/java
javac DesignHashSet.java   # produces DesignHashSet*.class
java DesignHashSet         # note: no .class extension
```

Expected output (either option):

```
PASS  brute force: 9/9 cases
PASS  brute force: 50/50 random runs match HashSet
PASS  boolean array: 9/9 cases
PASS  boolean array: 50/50 random runs match HashSet
PASS  linked list: 9/9 cases
PASS  linked list: 50/50 random runs match HashSet
PASS  binary search tree: 9/9 cases
PASS  binary search tree: 50/50 random runs match HashSet
PASS  bit manipulation: 9/9 cases
PASS  bit manipulation: 50/50 random runs match HashSet
```

To clean up the compiled artifacts from option 2:

```bash
rm design-hashset/java/DesignHashSet*.class
```

## Notes

- **How the tests work.** Each case is a list of calls. A `contains` call
  carries the expected answer, and a case passes if every answer matches.
- **Checked against a reference.** Each file also runs 50 seeded random
  sequences of 200 calls and checks them against the language's own set
  (`set()` / `java.util.HashSet`). The key pool includes keys that land in the
  same bucket, so chains and trees get more than one node. The reference
  appears only in the tests, never inside a solution.
- **Test cases** cover LeetCode's example, `contains` on an empty set,
  removing a missing key, keys 0 and 10^6, a duplicate add, removing the
  first, middle and last node of a chain, deleting a BST node with two
  children, neighbouring bits in one int (including the sign bit), the XOR
  trap, and re-adding after a remove.
- **Java brute force:** `data.remove(Integer.valueOf(key))`, not
  `data.remove(key)`. With an `int` argument, `List.remove` removes by
  **index**.
- **Class naming:** LeetCode wants a class called `MyHashSet`. These files use
  `MyHashSet*` with an approach suffix, so all five can coexist. In Java they
  also share a `MyHashSet` interface. Rename the one you submit to plain
  `MyHashSet`.
- The Java file is named `DesignHashSet.java` to match its
  `public class DesignHashSet`, as `javac` requires.
