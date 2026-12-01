# Group Anagrams

LeetCode 49 · [NeetCode solution page](https://neetcode.io/solutions/group-anagrams)

Given an array of strings `strs`, group the anagrams together. The groups can
come back in any order, and so can the strings inside each group.

`strs = ["eat", "tea", "tan", "ate", "nat", "bat"]` gives
`[["bat"], ["nat", "tan"], ["ate", "eat", "tea"]]`.
`strs = [""]` gives `[[""]]`.

**Constraints:** `1 <= strs.length <= 10^4`, `0 <= strs[i].length <= 100`,
and `strs[i]` is lowercase English letters.

```
group-anagrams/
├── java/
│   └── GroupAnagrams.java
├── python/
│   └── GroupAnagrams.py
└── README.md
```

Each file implements every approach side by side, plus a `main` that runs them
against a shared set of test cases.

## Approaches

m is the number of strings, n the length of the longest one.

| # | Approach | Time | Space | Idea |
|---|----------|------|-------|------|
| 1 | Sorting | O(m · n log n) | O(m · n) | Key each string by its sorted letters. |
| 2 | **Hash table (count key)** | **O(m · n)** | **O(m)** extra | Key each string by its 26 letter counts. |

Both are NeetCode's. Approach 2's space doesn't count the output, which is
O(m · n) either way.

This is [Valid Anagram](../valid-anagram/) turned inside out. There you
compared two strings. Here you need a **key**: something that's equal for
two strings exactly when they're anagrams. Then a hash map from key to list
does the grouping in one pass:

```
"eat" -> "aet"    "tea" -> "aet"    "tan" -> "ant"
"ate" -> "aet"    "nat" -> "ant"    "bat" -> "abt"

{"aet": [eat, tea, ate], "ant": [tan, nat], "abt": [bat]}
```

**The count key is the one to know.** Building it is O(n) per string, where
sorting is O(n log n). With n ≤ 100 the difference is small in practice, so the
sorted key is a fine first answer in an interview. Mention the count key as the
improvement.

## Making the count key hashable

The 26 counts have to become something a hash map can use as a key, and each
language has its own trap:

- **Python:** a `list` can't be a dict key (it's mutable, so it has no hash).
  Use `tuple(count)`.
- **Java:** an `int[]` *can* be a key, but arrays use identity `equals` and
  `hashCode`. Two equal count arrays land in different groups, and every
  string ends up alone. Use `Arrays.toString(count)`, or build a String.
- **Both:** if you build the key as a string, **put a separator between the
  counts**. Without one, the counts run together:

```
"abbbbbbbbbbb"  a=1,  b=11  ->  "1" + "11" + "000..."  = "111000..."
"aaaaaaaaaaab"  a=11, b=1   ->  "11" + "1" + "000..."  = "111000..."
```

Two strings that aren't anagrams get the same key and end up in one group.
`Arrays.toString` gives `"[1, 11, 0, ...]"` and the tuple keeps the counts
apart, so neither version has this problem. The test with these two strings
catches it. Switching the Python key to `"".join(map(str, count))` fails it.
The random tests use strings of at most 4 letters, so they can't reach a count
of 10 and don't catch it.

Keys that throw information away are wrong for the same reason. A set of
letters puts `"aab"` and `"abb"` together, and a sum of letter codes puts
`"ad"` and `"bc"` together. Both have a test.

## Python

**Requires:** Python 3.6+ (f-strings). Verified on 3.15.2.

Run it from the repo root:

```bash
python3 group-anagrams/python/GroupAnagrams.py
```

Or from inside the folder:

```bash
cd group-anagrams/python
python3 GroupAnagrams.py
```

Expected output:

```
PASS  sorting: 12/12 cases
PASS  sorting: 2000/2000 random inputs match brute force
PASS  hash table: 12/12 cases
PASS  hash table: 2000/2000 random inputs match brute force
```

## Java

**Requires:** JDK 11+ for the single-file launcher below (`String.repeat`,
`List.of`). Verified on JDK 26.

### Option 1 — single-file source launcher (JDK 11+)

```bash
java group-anagrams/java/GroupAnagrams.java
```

### Option 2 — compile, then run

```bash
cd group-anagrams/java
javac GroupAnagrams.java   # produces GroupAnagrams*.class
java GroupAnagrams         # note: no .class extension
```

Expected output (either option):

```
PASS  sorting: 12/12 cases
PASS  sorting: 2000/2000 random inputs match brute force
PASS  hash table: 12/12 cases
PASS  hash table: 2000/2000 random inputs match brute force
```

To clean up the compiled artifacts from option 2:

```bash
rm group-anagrams/java/GroupAnagrams*.class
```

## Notes

- **Graded like LeetCode.** Any order is allowed, so the checker sorts the
  strings inside each group, then sorts the groups, before comparing.
- **Checked against a reference.** Each file also runs 2,000 seeded random
  inputs (1–12 strings of 0–4 letters from `abc`, so anagrams are common) and
  compares them with an O(m²) brute force. The brute force compares each string's letter counts
  with the first string of each existing group, and shares no code with either
  approach. Every input matched.
- **Test cases** cover LeetCode's two examples, one letter, two empty strings
  (anagrams of each other), empty vs non-empty, duplicates (both kept), same
  letters with different counts, the same letter sum, one string a prefix of
  another, the no-separator key trap, length 100, and no anagrams at all.
- **Method naming:** LeetCode uses `groupAnagrams`. These files use
  `groupAnagrams*` / `group_anagrams_*` with an approach suffix, so both can
  coexist. Rename to plain `groupAnagrams` when submitting.
- The Java file is named `GroupAnagrams.java` to match its
  `public class GroupAnagrams`, as `javac` requires.
