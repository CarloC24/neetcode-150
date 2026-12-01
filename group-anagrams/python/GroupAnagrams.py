"""Group Anagrams (LeetCode 49).

Given an array of strings `strs`, group the anagrams together. Return the
groups in any order, with the strings inside each group in any order.

Constraints: 1 <= strs.length <= 10^4, 0 <= strs[i].length <= 100, and
strs[i] is lowercase English letters.

The two approaches from https://neetcode.io/solutions/group-anagrams,
ordered as NeetCode presents them. m is the number of strings and n is the
length of the longest one.
"""

import random
from collections import Counter, defaultdict
from typing import Callable, Dict, List, Sequence, Tuple


def group_anagrams_sorting(strs: List[str]) -> List[List[str]]:
    """Key each string by its sorted letters; anagrams share the key.
    Time: O(m * n log n). Space: O(m * n).
    """
    groups: Dict[str, List[str]] = defaultdict(list)
    for s in strs:
        groups["".join(sorted(s))].append(s)
    return list(groups.values())


def group_anagrams_hash_table(strs: List[str]) -> List[List[str]]:
    """Key each string by its 26 letter counts.
    Time: O(m * n). Space: O(m) extra for the keys, O(m * n) for the output.

    Counting is O(n) where sorting is O(n log n). The key is a tuple, because
    a list can't be a dict key. Don't join the counts into a string without a
    separator: a=1, b=11 and a=11, b=1 would both become "111000...".
    """
    groups: Dict[Tuple[int, ...], List[str]] = defaultdict(list)
    for s in strs:
        count = [0] * 26
        for c in s:
            count[ord(c) - ord("a")] += 1
        groups[tuple(count)].append(s)
    return list(groups.values())


SOLUTIONS: Tuple[Tuple[str, Callable[[List[str]], List[List[str]]]], ...] = (
    ("sorting", group_anagrams_sorting),
    ("hash table", group_anagrams_hash_table),
)

CASES: Sequence[Tuple[List[str], List[List[str]]]] = (
    (
        ["eat", "tea", "tan", "ate", "nat", "bat"],
        [["bat"], ["nat", "tan"], ["ate", "eat", "tea"]],
    ),
    ([""], [[""]]),  # one empty string
    (["a"], [["a"]]),  # one letter
    (["", ""], [["", ""]]),  # empty strings are anagrams of each other
    (["", "a"], [[""], ["a"]]),  # empty vs non-empty
    (["ab", "ab", "ba"], [["ab", "ab", "ba"]]),  # duplicates stay, each counted
    (["aab", "abb"], [["aab"], ["abb"]]),  # same letters, different counts
    (["ad", "bc"], [["ad"], ["bc"]]),  # same letter sum: a+d == b+c
    (["abc", "abcd"], [["abc"], ["abcd"]]),  # one is a prefix of the other
    (
        # 'a' once and 'b' eleven times vs the reverse: a count key joined
        # without separators makes both "111000..."
        ["a" + "b" * 11, "a" * 11 + "b"],
        [["a" + "b" * 11], ["a" * 11 + "b"]],
    ),
    (["z" * 100, "y" * 100], [["y" * 100], ["z" * 100]]),  # max length
    (["abc", "def", "ghi"], [["abc"], ["def"], ["ghi"]]),  # no anagrams at all
)


def normalize(groups: List[List[str]]) -> List[List[str]]:
    """Groups and the strings inside them may come in any order."""
    return sorted(sorted(g) for g in groups)


def reference(strs: List[str]) -> List[List[str]]:
    """O(m^2) brute force: put each string in the first group whose head has
    the same letter counts. Shares no code with the two approaches."""
    groups: List[List[str]] = []
    for s in strs:
        for g in groups:
            if Counter(g[0]) == Counter(s):
                g.append(s)
                break
        else:
            groups.append([s])
    return groups


def main() -> None:
    rng = random.Random(49)
    fuzz = [
        ["".join(rng.choice("abc") for _ in range(rng.randint(0, 4))) for _ in range(rng.randint(1, 12))]
        for _ in range(2000)
    ]
    for name, solve in SOLUTIONS:
        passed = sum(normalize(solve(list(strs))) == normalize(expected) for strs, expected in CASES)
        status = "PASS" if passed == len(CASES) else "FAIL"
        print(f"{status}  {name}: {passed}/{len(CASES)} cases")
        agreed = sum(normalize(solve(list(strs))) == normalize(reference(strs)) for strs in fuzz)
        status = "PASS" if agreed == len(fuzz) else "FAIL"
        print(f"{status}  {name}: {agreed}/{len(fuzz)} random inputs match brute force")


if __name__ == "__main__":
    main()
