# Design HashMap

LeetCode 706 · [NeetCode solution page](https://neetcode.io/solutions/design-hashmap)

Design a HashMap **without using any built-in hash table libraries**.
Implement `MyHashMap` with:

- `put(key, value)`: insert the pair. If `key` is already there, update its value.
- `get(key)`: return the value mapped to `key`, or `-1` if there isn't one.
- `remove(key)`: remove `key` and its value. If it isn't there, do nothing.

```
put(1, 1), put(2, 2)
get(1) -> 1
get(3) -> -1
put(2, 1)              # 2 is already there: update its value
get(2) -> 1
remove(2)
get(2) -> -1
```

**Constraints:** `0 <= key, value <= 10^6`, and at most `10^4` calls to
`put`, `get` and `remove` in total.

```
design-hashmap/
├── java/
│   └── DesignHashMap.java
├── python/
│   └── DesignHashMap.py
└── README.md
```

Each file implements every approach side by side, plus a `main` that runs them
against a shared set of test cases.

## Approaches

n is the number of keys stored, k the number of buckets.

| # | Approach | Time per call | Space | Idea |
|---|----------|---------------|-------|------|
| 1 | Array | O(1) | O(10^6) | `data[key]` holds the value, or `-1` for "missing". |
| 2 | **Linked list (chaining)** | **O(n/k) avg** | **O(k + n)** | `key % 1000` picks a bucket. Each bucket is a list of `(key, val)` nodes. |

Both are NeetCode's.

**Chaining is the one to know.** It's [Design HashSet](../design-hashset/)'s
linked list approach with a `val` field added to each node, and the same
reasoning applies. The array only works because keys are capped at 10^6.

## What's different from the HashSet: put updates

In the set, `add` on a key that's already there does nothing. In the map,
`put` has to **overwrite the value in the node that's already there**. If it
appends a second node instead, `get` still looks right, because it returns the
first match, which is the old value. Then `remove` deletes only that first
node, and the stale one shows up:

```
put(7, 1), put(7, 2)

update:  dummy -> (7,2)             get(7) -> 2
append:  dummy -> (7,1) -> (7,2)    get(7) -> 1   wrong already

remove(7)
append:  dummy -> (7,2)             get(7) -> 2   should be -1
```

The test `put(7, 1), put(7, 2), put(7, 3), get(7), remove(7), get(7)` catches
this. If the update branch is deleted from the Python version, the linked list
fails 3 of the 7 cases and every random run.

## The -1 sentinel, and 0 being a real value

`get` returns `-1` for a missing key, so the array approach stores `-1` in
every empty slot. That only works because values are never negative. **0 is
a valid value**, so the array can't be left at its default:

- Python: `[-1] * 1_000_001`, not `[0] * ...`.
- Java: `new int[1_000_001]` is all zeros, so `Arrays.fill(data, -1)` in the
  constructor. Without it, `get` of a key that was never added returns 0.

The test `put(4, 0), get(4) -> 0` checks the value side, and `get(0)` on an
empty map checks the default.

The dummy heads in the linked list use key `-1`. No real key is negative, so a
dummy can never match. `get` also starts at `.next` and never looks at the
dummy at all.

## Python

**Requires:** Python 3.6+ (f-strings, `_` in number literals). Verified on 3.15.2.

Run it from the repo root:

```bash
python3 design-hashmap/python/DesignHashMap.py
```

Or from inside the folder:

```bash
cd design-hashmap/python
python3 DesignHashMap.py
```

Expected output:

```
PASS  array: 7/7 cases
PASS  array: 50/50 random runs match dict
PASS  linked list: 7/7 cases
PASS  linked list: 50/50 random runs match dict
```

## Java

**Requires:** JDK 11+ for the single-file launcher below. Verified on JDK 26.

### Option 1 — single-file source launcher (JDK 11+)

```bash
java design-hashmap/java/DesignHashMap.java
```

### Option 2 — compile, then run

```bash
cd design-hashmap/java
javac DesignHashMap.java   # produces DesignHashMap*.class
java DesignHashMap         # note: no .class extension
```

Expected output (either option):

```
PASS  array: 7/7 cases
PASS  array: 50/50 random runs match HashMap
PASS  linked list: 7/7 cases
PASS  linked list: 50/50 random runs match HashMap
```

To clean up the compiled artifacts from option 2:

```bash
rm design-hashmap/java/DesignHashMap*.class
```

## Notes

- **How the tests work.** Each case is a list of calls. A `get` call carries
  the expected answer, and a case passes if every answer matches.
- **Checked against a reference.** Each file also runs 50 seeded random
  sequences of 200 calls and checks them against the language's own map
  (`dict` / `java.util.HashMap`). The key pool includes keys that share a
  bucket, so chains get more than one node. The reference appears only in
  the tests, never inside a solution.
- **Test cases** cover LeetCode's example, `get` on an empty map, removing a
  missing key, value 0, keys 0 and 10^6 with value 10^6, overwriting a key
  twice and then removing it, updating and removing the first, middle and
  last node of a chain, and putting a key again after removing it.
- **Bucket count:** NeetCode uses 1,000 buckets here, against 10,000 in
  Design HashSet. With at most 10^4 calls, chains average about 10 nodes at
  worst. That's still fast, and it makes collisions easy to test
  (5, 1005, 2005, ...).
- **Class naming:** LeetCode wants a class called `MyHashMap`. These files use
  `MyHashMap*` with an approach suffix, so both can coexist. In Java they
  also share a `MyHashMap` interface. Rename the one you submit to plain
  `MyHashMap`.
- The Java file is named `DesignHashMap.java` to match its
  `public class DesignHashMap`, as `javac` requires.
