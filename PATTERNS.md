# Patterns Cheat Sheet

The patterns from the problems solved so far, condensed for quick review. Each pattern covers:
- **When to use it:** the clues in a problem statement that point to it
- **Template:** a minimal code shape in Python
- **Common bugs:** the mistakes worth remembering

Add a section whenever a new problem introduces a new pattern.

---

## Reading the constraints

The input size tells you roughly how fast the solution has to be. A judge handles about 10^7–10^8 simple operations per second.

| Max `n` | Target complexity | Usually means |
|---|---|---|
| ≤ 12 | O(n!) | Permutations |
| ≤ 25 | O(2^n) | Subsets, backtracking |
| ≤ 500 | O(n³) | Triple loops, interval DP |
| ≤ 5,000 | O(n²) | Nested loops, 2-D DP |
| ≤ 10^5–10^6 | O(n log n) or O(n) | Sorting, heap, hashing, two pointers, sliding window |
| > 10^8, or "follow-up: O(log n)" | O(log n) or O(1) | Binary search, math |

**Check this before coding.** If `n` is up to 10^5, an O(n²) solution will time out, however clean it is.

---

## 1. Hash set / hash map: "have I seen this before?"

**Solved:** [Contains Duplicate](contains-duplicate-array/), [Two Sum](two-sum/), [Valid Anagram](valid-anagram/), [Group Anagrams](group-anagrams/), [Top K Frequent Elements](top-k-frequent-elements/), [Valid Sudoku](valid-sudoku/), [Longest Consecutive Sequence](longest-consecutive-sequence/), [Isomorphic Strings](isomorphic-strings/), [Find All Numbers Disappeared in an Array](find-all-numbers-disappeared-in-an-array/), [First Missing Positive](first-missing-positive/), [Divide Array Into Equal Pairs](divide-array-into-equal-pairs/), [Majority Element](majority-element/), [Majority Element II](majority-element-ii/), [Encode and Decode TinyURL](encode-and-decode-tinyurl/), [Design HashSet](design-hashset/), [Design HashMap](design-hashmap/) (extra practice)

**When to use it:** you need to check for duplicates, find a pair that adds up to a target, count things, or match two collections against each other. It trades O(n) memory for O(1) lookups, which turns an O(n²) nested loop into O(n).

```python
seen = {}                       # value -> index (or a set, if you only need membership)
for i, x in enumerate(nums):
    if target - x in seen:      # look before you insert...
        return [seen[target - x], i]
    seen[x] = i                 # ...so x can't pair with itself
```

**Counting variant:** if the keys are only 26 lowercase letters, use a fixed `[0] * 26` array instead of a dict. It's O(1) space, and checking for "all zeros" compares the counts in one step. The same works for any small value range (values `1..500` fit in `[False] * 501`). If you only need to know whether each count is even, store the parity: toggle a flag, or add and remove from a set.

**Grouping variant** ([Group Anagrams](group-anagrams/)): to group things that are "the same" in some sense, find a key that's equal exactly when they are, and map key -> list. For anagrams, use the sorted string or the 26 letter counts. Make the key hashable: `tuple(count)` in Python, and `Arrays.toString(count)` in Java, since an `int[]` key compares by identity.

```python
groups = defaultdict(list)
for s in strs:
    count = [0] * 26
    for c in s:
        count[ord(c) - ord("a")] += 1
    groups[tuple(count)].append(s)     # not a list: lists can't be dict keys
return list(groups.values())
```

**Top-k variant** ([Top K Frequent Elements](top-k-frequent-elements/)): count, then pick the k biggest counts. A count is between 1 and n, so it can index an array: bucket sort is O(n), and beats sorting (O(n log n)) and a size-k min-heap (O(n log k)).

```python
buckets = [[] for _ in range(len(nums) + 1)]   # n + 1: a count can be n
for x, c in count.items():
    buckets[c].append(x)
res = []
for c in range(len(nums), 0, -1):
    for x in buckets[c]:
        res.append(x)
        if len(res) == k:
            return res
```

**Many sets at once** ([Valid Sudoku](valid-sudoku/)): when a value must be unique within several groups, keep one seen-set per group and check every group a cell belongs to before adding it. For a 9 × 9 grid, the box is `(r // 3, c // 3)`, or `(r // 3) * 3 + c // 3` as one number.

```python
rows, cols, boxes = defaultdict(set), defaultdict(set), defaultdict(set)
for r in range(9):
    for c in range(9):
        d = board[r][c]
        if d == ".":
            continue
        if d in rows[r] or d in cols[c] or d in boxes[(r // 3, c // 3)]:
            return False
        rows[r].add(d); cols[c].add(d); boxes[(r // 3, c // 3)].add(d)
return True
```

**Run starts** ([Longest Consecutive Sequence](longest-consecutive-sequence/)): to find runs of consecutive values in O(n) without sorting, put everything in a set and walk up only from values whose predecessor is missing. Each run is walked once, from its start.

```python
store = set(nums)
for x in store:                      # the set, not nums: duplicates would re-walk
    if x - 1 not in store:           # x starts a run
        length = 1
        while x + length in store:
            length += 1
        res = max(res, length)
```

**In-place variant** ([Find All Numbers Disappeared in an Array](find-all-numbers-disappeared-in-an-array/)): when the values are exactly `1..n`, the array can be its own lookup table, because value `v` has a home at index `v - 1`. Mark "seen `v`" by making `nums[v - 1]` negative. That's O(1) space instead of a set.

```python
for x in nums:
    i = abs(x) - 1                  # abs: this slot may already be negated
    nums[i] = -abs(nums[i])         # -abs, not negation: duplicates must not flip it back
missing = [i + 1 for i, x in enumerate(nums) if x > 0]
```

When the values are arbitrary ([First Missing Positive](first-missing-positive/)), only `1..n` can matter, since the answer is at most `n + 1`. Either clear negatives to 0 first and mark a 0 slot as `-(n + 1)`, or skip signs and cycle sort each `v` in `1..n` into slot `v - 1`:

```python
i = 0
while i < n:
    v = nums[i]
    if 1 <= v <= n and nums[v - 1] != v:   # target check: a duplicate would swap forever
        nums[i], nums[v - 1] = nums[v - 1], v
    else:
        i += 1
```

**Voting variant** ([Majority Element](majority-element/)): if you only need the value that appears more than half the time, you don't need the counts at all. Boyer-Moore keeps one candidate and a count, and cancels it against each different value. The majority outnumbers everything else, so it survives. That's O(1) space instead of a map.

```python
res = count = 0
for x in nums:
    if count == 0:
        res = x                     # nothing left to cancel: new candidate
    count += 1 if x == res else -1
return res                          # only correct if a majority is guaranteed
```

**More than `n / 3`** ([Majority Element II](majority-element-ii/)): at most two values can qualify, so keep two candidates. Check both candidates *before* looking for an empty slot, cancel one vote from each when neither matches, then count both candidates again: a leftover candidate isn't necessarily an answer. For `n / k`, keep `k - 1` candidates.

```python
num1 = num2 = -1; cnt1 = cnt2 = 0
for x in nums:
    if x == num1:   cnt1 += 1
    elif x == num2: cnt2 += 1
    elif cnt1 == 0: num1, cnt1 = x, 1
    elif cnt2 == 0: num2, cnt2 = x, 1
    else:           cnt1 -= 1; cnt2 -= 1     # cancels three different values
return [c for c in {num1, num2} if nums.count(c) > len(nums) // 3]   # second pass
```

**Bijection variant** ([Isomorphic Strings](isomorphic-strings/)): to check that two sequences map one-to-one, check **both** directions. A single `s -> t` map accepts `"ab" -> "aa"`. For ASCII, two `[0] * 128` arrays of "last seen at position + 1" do both checks in one comparison.

**Two-way map variant** ([Encode and Decode TinyURL](encode-and-decode-tinyurl/)): to hand out a key for each value and look it up either way, keep a map in each direction. The forward map catches repeats, so a value seen before gets its old key back.

```python
def encode(self, long_url):
    if long_url not in self.encode_map:              # a repeat reuses its key
        short_url = BASE + str(len(self.encode_map) + 1)
        self.encode_map[long_url] = short_url
        self.decode_map[short_url] = long_url
    return self.encode_map[long_url]
```

**Building one yourself** ([Design HashSet](design-hashset/), [Design HashMap](design-hashmap/)): hash the key to one of k buckets and keep a short linked list in each. That's *separate chaining*. A dummy head in every bucket means remove is always `cur.next = cur.next.next`, even for the first node. If keys are small bounded integers, a flag array (or a bitset, 32 flags per int) skips hashing entirely. For a map, store a value in each node, and have `put` overwrite the value in place when the key is already in the chain.

```python
def add(self, key):
    cur = self.buckets[key % SIZE]      # dummy head, never None
    while cur.next:
        if cur.next.key == key:
            return                      # already there: a set holds each key once
        cur = cur.next
    cur.next = ListNode(key)
```

**Common bugs:**
- Inserting before looking up, so an element pairs with itself (in Two Sum, `[3]` with target 6).
- Checking a mapping in only one direction when it must be one-to-one.
- Using "XOR everything and check for 0" to test that every count is even. Unrelated values can cancel: `1 ^ 2 ^ 4 ^ 7 == 0`. XOR only works when the counts are already known, as in Single Number.
- In Python, swapping with `nums[i], nums[nums[i] - 1] = ...`. The targets are assigned left to right, so the second index is computed from the new `nums[i]`. Save `j = nums[i] - 1` first.
- Trusting Boyer-Moore without the majority guarantee. `[1, 2, 3]` returns `3`. If the problem doesn't promise a majority, count the candidate in a second pass.
- Two-candidate voting that looks for an empty slot first. `[1, 1]` puts 1 in both slots, and `[1, 1, 2, 2, 2]` loses the 1.
- Forgetting the quick length check when comparing two strings.
- Walking runs from every value instead of only run starts (O(n²)), or looping over `nums` instead of the set, so a duplicated start walks its run again and again.
- A flat box index of `r // 3 + c // 3`: boxes 1 and 3 both get 1. It needs the `* 3`, or use the tuple.
- Top k with a heap: it must be a *min*-heap of size k, so the weakest of the top k is the one popped. Bucket sort needs n + 1 buckets, not n.
- A grouping key that loses information: joining counts without a separator (a=1, b=11 and a=11, b=1 both give `"111000..."`), a set of letters, or a sum of letter codes.
- In a hand-built set, appending on `add` without checking the chain first, so `add(7), add(7), remove(7)` leaves a 7 behind. In a map, `put` appending instead of updating, so `get` returns the old value. In a bitset, removing with XOR without checking `contains`, which adds a missing key.

---

## 2. Two pointers: close in from both ends

**Solved:** [Valid Palindrome](valid-palindrome/), [Is Subsequence](is-subsequence/), [Sort Colors](sort-colors/) (extra practice)

**When to use it:** the input is sorted, or you're comparing symmetric positions (palindromes, reversing in place). Each step lets you rule out one end of the range.

```python
l, r = 0, len(s) - 1
while l < r:
    if not s[l].isalnum():
        l += 1
    elif not s[r].isalnum():
        r -= 1
    else:
        if s[l].lower() != s[r].lower():
            return False
        l, r = l + 1, r - 1
return True
```

**Common bugs:**
- Using `<=` instead of `<`. It compares the middle element with itself, which is harmless here but wrong in pair-sum problems.
- Skipping characters with an inner `while` loop that doesn't also check `l < r`.

**Same-direction variant** ([Is Subsequence](is-subsequence/)): one pointer per sequence, both moving forward. The "fast" pointer moves every step, and the other moves only on a match.

```python
i = 0
for c in t:                      # j is implicit: walk t once
    if i < len(s) and s[i] == c:
        i += 1                   # earliest match is always safe
return i == len(s)
```

**Three-way partition** ([Sort Colors](sort-colors/)): split an array into "less than", "equal to" and "greater than" in one pass. `[0, l)` holds the low values, `[l, i)` the middle ones, `[i, r]` is unread and `(r, n)` holds the high ones.

```python
l, i, r = 0, 0, len(nums) - 1
while i <= r:                    # <=: index r is still unread
    if nums[i] == 0:
        nums[l], nums[i] = nums[i], nums[l]
        l, i = l + 1, i + 1      # what came back from l was already checked
    elif nums[i] == 2:
        nums[i], nums[r] = nums[r], nums[i]
        r -= 1                   # i stays: what came back from r is unread
    else:
        i += 1
```

Getting either comment wrong breaks it: `while i < r` leaves `[1, 0]` unsorted, and moving `i` after the swap with `r` turns `[1, 2, 0]` into `[1, 0, 2]`.

**Next up:** Two Sum II and 3Sum. 3Sum is "sort, then run two pointers for each element."

---

## 3. One pass / sliding window: track the best so far

**Solved:** [Best Time to Buy and Sell Stock](best-time-to-buy-and-sell-stock/), [Longest Strictly Increasing or Strictly Decreasing Subarray](longest-strictly-increasing-or-strictly-decreasing-subarray/), [Monotonic Array](monotonic-array/) (extra practice)

**When to use it:** you're looking for the best contiguous subarray or substring, or the best pair `(i < j)`. Instead of checking every pair, carry what you need from the left side as you go.

```python
best, lowest = 0, float("inf")
for price in prices:
    lowest = min(lowest, price)          # best "left side" so far
    best = max(best, price - lowest)     # best answer ending here
return best
```

**Run-length variant** ([Longest Strictly Increasing or Strictly Decreasing Subarray](longest-strictly-increasing-or-strictly-decreasing-subarray/)): for "the longest contiguous run with property X", keep the length of the run ending at the current element. Extend it while the property holds, and reset it when it breaks.

```python
inc = dec = best = 1
for i in range(1, len(nums)):
    if nums[i] > nums[i - 1]:
        inc, dec = inc + 1, 1
    elif nums[i] < nums[i - 1]:
        inc, dec = 1, dec + 1
    else:
        inc = dec = 1                    # equal pair breaks both
    best = max(best, inc, dec)
```

**Variable-size window**, for the next problems in this category:

```python
l = 0
for r in range(len(s)):
    # add s[r] to the window
    while window_is_invalid():
        # remove s[l] from the window
        l += 1
    best = max(best, r - l + 1)
```

**Common bugs:**
- Answering `max(prices) - min(prices)`, which ignores order. On `[7, 1, 5, 3, 6, 4]` it happens to work, but on `[7, 6, 4, 3, 1]` it returns 6 instead of 0, because you can't sell before you buy.
- Off-by-one errors in the window length: it's `r - l + 1`.
- Mixing up strict and non-strict order. In [Monotonic Array](monotonic-array/), equal neighbours are allowed (`<=`). In the strictly increasing subarray problem, they break the run (`<`). Check which one the problem says.

---

## 4. Stack: most recent unmatched thing

**Solved:** [Valid Parentheses](valid-parentheses/), [Next Greater Element I](next-greater-element-i/) (extra practice)

**When to use it:** the problem involves nesting, matching pairs, undo, or "the most recent thing that hasn't been resolved yet." Anything last-in-first-out.

```python
pairs = {")": "(", "]": "[", "}": "{"}
stack = []
for c in s:
    if c in pairs:
        if not stack or stack.pop() != pairs[c]:
            return False
    else:
        stack.append(c)
return not stack            # leftover openers mean it's unbalanced
```

**Common bugs:**
- Popping from an empty stack. Check it first.
- Returning `True` at the end without checking that the stack is empty, so `"(("` passes.
- In Java, using `java.util.Stack` instead of `ArrayDeque`. `Stack` works but synchronizes every method for no benefit.

**Monotonic stack variant** ([Next Greater Element I](next-greater-element-i/)): for "the next larger value to the right", keep a stack of values still waiting for an answer. It stays decreasing from bottom to top. Each new value pops and answers everything smaller than it. Every value is pushed and popped at most once, so it's O(n) overall despite the nested loop.

```python
answer = {}
stack = []                       # waiting values, decreasing bottom to top
for x in nums:
    while stack and stack[-1] < x:
        answer[stack.pop()] = x  # x is the first larger value after it
    stack.append(x)
# anything left on the stack has no larger value: -1
```

For "next smaller", flip the comparison. To answer by position instead of value (Daily Temperatures), push indices.

**Next up:** Min Stack, and Daily Temperatures (the same monotonic stack, storing indices).

---

## 5. Binary search: halve the search range

**Solved:** [Binary Search](binary-search/)

**When to use it:** the input is sorted, the problem asks for O(log n), or you can phrase the question as "the smallest x where some condition becomes true." That last one covers Koko Eating Bananas and many others.

```python
l, r = 0, len(nums) - 1
while l <= r:
    m = l + (r - l) // 2        # avoids overflow in Java
    if nums[m] == target:
        return m
    if nums[m] < target:
        l = m + 1
    else:
        r = m - 1
return -1
```

**Common bugs:**
- Writing `l = m` or `r = m` with `l <= r`. The range stops shrinking and the loop never ends.
- Writing `(l + r) / 2` in Java. It can overflow `int` on large indices.
- Mixing up the range conventions. Pick one: inclusive `[l, r]` with `l <= r`, or half-open `[l, r)` with `l < r`. Don't mix them.

---

## 6. Linked list: rewire pointers carefully

**Solved:** [Reverse Linked List](reverse-linked-list/), [Merge Two Sorted Lists](merge-two-sorted-lists/)

**When to use it:** any linked-list problem. There are three tools to keep ready.

**Reverse in place.** Save `next` before you overwrite it:

```python
prev, curr = None, head
while curr:
    nxt = curr.next
    curr.next = prev
    prev, curr = curr, nxt
return prev                     # not curr, which is None by now
```

**Dummy head.** Use one whenever you're building a new chain, so the first node isn't a special case:

```python
dummy = tail = ListNode()
while l1 and l2:
    if l1.val <= l2.val:
        tail.next, l1 = l1, l1.next
    else:
        tail.next, l2 = l2, l2.next
    tail = tail.next
tail.next = l1 or l2            # attach the leftover in one step
return dummy.next
```

**Fast and slow pointers.** For finding the middle of a list or detecting a cycle. Coming up next in Linked List Cycle:

```python
slow = fast = head
while fast and fast.next:
    slow, fast = slow.next, fast.next.next
    if slow is fast:
        return True             # cycle
return False
```

**Common bugs:**
- Losing the rest of the list by overwriting `.next` before saving it.
- Forgetting `head.next = None` in the recursive reverse, which creates a cycle.
- Returning the wrong pointer at the end.
- Recursing too deep in Python. The default limit is 1000 frames, so a long list can raise `RecursionError`.

---

## 7. Greedy: take the best local choice, and prove it's safe

**Solved:** [Can Place Flowers](can-place-flowers/), [Best Time to Buy and Sell Stock II](best-time-to-buy-and-sell-stock-ii/) (extra practice)

**When to use it:** you're placing, picking or scheduling items one at a time, and taking the earliest (or largest, or cheapest) option never blocks a better answer later. The work is in convincing yourself of that, usually by an exchange argument: take any best answer, swap its first choice for the greedy one, and show it stays valid.

```python
i = 0
while i < len(bed) and n > 0:
    if bed[i] == 1:
        i += 2                       # next plot touches this flower
    elif i + 1 < len(bed) and bed[i + 1] == 1:
        i += 3                       # this plot touches the next flower
    else:
        n -= 1                       # plant at the leftmost free plot
        i += 2                       # skipping ahead replaces writing it down
return n <= 0
```

**Sum of steps** ([Best Time to Buy and Sell Stock II](best-time-to-buy-and-sell-stock-ii/)): when a long move's value is the sum of its single steps, and you're free to take any set of steps, take every step that helps. With unlimited trades, profit is the sum of every day-over-day rise. The DP behind it, `dp[i][holding]` with skip / buy / sell, is the one to keep for the variants with a cooldown, a fee or a trade limit, where the greedy breaks.

```python
profit = 0
for i in range(1, len(prices)):
    profit += max(0, prices[i] - prices[i - 1])   # skip the falls
```

**Common bugs:**
- Using greedy without checking that it's safe. It often isn't (coin change with arbitrary coins), and then the problem needs DP.
- Fixing local conflicts as you scan when the answer is one of a few fixed targets. In [Minimum Changes To Make Alternating Binary String](minimum-changes-to-make-alternating-binary-string/), flipping each clash left to right turns `"00101"` into `"01010"` (4 flips), when flipping `s[0]` gives `"10101"` (1 flip). If the valid answers can be listed, count the cost of each one instead.
- Deep top-down recursion: 3 × 10^4 nested calls passes Python's raised recursion limit with a dict memo, but overflows the C stack through `@lru_cache`, and overflows Java's default thread stack. Prefer the bottom-up table.
- Python's `//` rounds down, not toward zero: `(0 - 1) // 2` is `-1`, while Java's `(0 - 1) / 2` is `0`. Formulas that count capacity can go negative at the edges.

**Next up:** the Greedy category in the plan (Maximum Subarray, Jump Game).

---

## 8. Prefix sums: range sums in O(1)

**Solved:** [Product of Array Except Self](product-of-array-except-self/), [Find Pivot Index](find-pivot-index/), [Brick Wall](brick-wall/), [Subarray Sum Equals K](subarray-sum-equals-k/), [Range Sum Query 2D - Immutable](range-sum-query-2d-immutable/) (extra practice)

**When to use it:** you need the sum of a range, or of everything before or after an index, many times over. Precompute running totals once, and any range sum becomes a subtraction instead of a loop.

```python
prefix = [0] * (len(nums) + 1)       # prefix[i] = sum(nums[:i]); prefix[0] = 0 is the empty sum
for i, x in enumerate(nums):
    prefix[i + 1] = prefix[i] + x
range_sum = prefix[r + 1] - prefix[l] # sum(nums[l : r + 1])
```

**2D variant** ([Range Sum Query 2D - Immutable](range-sum-query-2d-immutable/)): `prefix[r][c]` is the sum of the rectangle above and to the left of `(r, c)`, padded with a zero row and column. A rectangle sum is inclusion-exclusion: everything, minus the strip above, minus the strip to the left, plus the corner both strips removed.

```python
for r in range(rows):
    row_sum = 0
    for c in range(cols):
        row_sum += matrix[r][c]
        prefix[r + 1][c + 1] = row_sum + prefix[r][c + 1]   # this row so far + all rows above
p = prefix
p[r2+1][c2+1] - p[r1][c2+1] - p[r2+1][c1] + p[r1][c1]       # + the corner: it was cut twice
```

**Running variant:** if you only ever look at the sum before the current index, one variable replaces the array. For "left vs right" questions, the right side is `total - left - nums[i]`.

```python
total, left = sum(nums), 0
for i, x in enumerate(nums):
    if left == total - left - x:     # compare first...
        return i
    left += x                        # ...then move x to the left side
return -1
```

**Products, no division** ([Product of Array Except Self](product-of-array-except-self/)): "everything except `nums[i]`" is the prefix before `i` times the suffix after it. Products can't be undone by subtraction, and division breaks on zeros, so build both sides instead. Write the prefixes into the output, then fold in a running suffix from the right.

```python
res, prefix = [1] * len(nums), 1
for i in range(len(nums)):
    res[i] = prefix                  # use first...
    prefix *= nums[i]                # ...then fold nums[i] in
suffix = 1
for i in range(len(nums) - 1, -1, -1):
    res[i] *= suffix
    suffix *= nums[i]
```

**Prefix sums + hash map** ([Subarray Sum Equals K](subarray-sum-equals-k/)): to count subarrays with sum `k`, count earlier prefix sums equal to `prefix - k`. This works with negative values, where a sliding window doesn't.

```python
res = prefix = 0
seen = {0: 1}                        # the empty prefix
for x in nums:
    prefix += x
    res += seen.get(prefix - k, 0)   # look up first...
    seen[prefix] = seen.get(prefix, 0) + 1   # ...then record
```

**Counting variant** ([Brick Wall](brick-wall/)): a row's running widths are where its edges are. Count each running total in a hash map, and the most common one is where the most rows line up. Only positions that actually occur can be the answer, so you never loop over the width itself.

```python
count = defaultdict(int)
for row in wall:
    pos = 0
    for brick in row[:-1]:           # the last edge is the wall's: skip it
        pos += brick
        count[pos] += 1
return len(wall) - max(count.values(), default=0)
```

**Common bugs:**
- Adding `nums[i]` to the running sum before using it, which puts an element on its own left side.
- In 2D, subtracting the corner in the query instead of adding it back, or building with `cell + above + left` and forgetting `- above_left`.
- Dropping the leading 0 from the prefix array, so index 0 needs a special case and every range is off by one.
- Stopping early because one side "has passed" the other. With negative values, neither sum is monotone.
- Starting the prefix map empty instead of `{0: 1}`, so subarrays that start at index 0 are missed. Or recording `prefix` before looking up `prefix - k`, so with `k = 0` each point matches itself.
- Running sums of large values in a Java `int`. Brick Wall's widths reach 2^31 - 1 each; keep the sums in a `long`.
- Dividing a total product by `nums[i]`. A single zero makes the total 0; count zeros and multiply only the non-zero values, or avoid division altogether.

**Next up:** Continuous Subarray Sum (not in the 150), the same map keyed by `prefix % k`. In the plan, Trapping Rain Water uses the same left/right split with running maxima.

---

## 9. Simulation: find out what actually decides the answer

**Solved:** [Time Needed to Buy Tickets](time-needed-to-buy-tickets/), [Number of Students Unable to Eat Lunch](number-of-students-unable-to-eat-lunch/) (extra practice)

**When to use it:** the problem describes a process step by step (a queue rotating, people taking turns) and asks for the outcome. Simulating it is a correct first answer. Then ask which details the outcome really depends on. Often the order or the timing drops out, and a count or a formula is all that's left.

```python
cnt = [0, 0]                         # the queue only matters through these counts
for s in students:
    cnt[s] += 1
for i, sandwich in enumerate(sandwiches):
    if cnt[sandwich] == 0:           # the stack's order does matter: nobody skips the top
        return len(sandwiches) - i
    cnt[sandwich] -= 1
return 0
```

**Common bugs:**
- A simulation with no stopping rule for "stuck". Rotating a queue of `k` people `k` times without progress means nothing will change.
- A circular-index simulation that marks finished people in the caller's array. It's faster, but a second call sees a different input.

---

## 10. Serialization: carry the boundaries, don't guess them

**Solved:** [Encode and Decode Strings](encode-and-decode-strings/)

**When to use it:** you have to pack several values into one string (or byte stream) and get them back exactly. If the values can contain any character, no separator is safe on its own: `"#".join(["a#b"])` and `"#".join(["a", "b"])` are both `"a#b"`. Write each value's length in front of it instead.

```python
def encode(strs):
    return "".join(f"{len(s)}#{s}" for s in strs)

def decode(s):
    res, i = [], 0
    while i < len(s):
        j = s.index("#", i)          # lengths are digits, so this '#' is the delimiter
        length = int(s[i:j])
        res.append(s[j + 1 : j + 1 + length])
        i = j + 1 + length           # jump over the value: never search inside it
    return res
```

**Escaping variant:** keep a separator, but make it impossible inside a value. Double every `#`, and end each value with `#!`. It works, but the decoder has to read every character.

**Common bugs:**
- Splitting the encoding on the delimiter. `["#"]` encodes to `1##`, and `"1##".split("#")` is `["1", "", ""]`.
- Reading a one-digit length. Lengths can be 10 or more; read up to the delimiter.
- Encoding `[]` and `[""]` the same way. Check both in your tests.

**Next up:** Serialize and Deserialize Binary Tree (Trees), the same problem for a tree.

---

## 11. Sorting: know the trade-offs, write one from scratch

**Solved:** [Sort an Array](sort-an-array/) (extra practice)

**When to use it:** an interviewer asks you to implement a sort, or a problem needs one with a property the library doesn't promise: O(1) extra space, stability, or linear time on small integers.

| Sort | Time | Extra space | Stable |
|---|---|---|---|
| Quick | O(n log n) avg, O(n²) worst | O(log n) | No |
| Merge | O(n log n) | O(n) | Yes |
| Heap | O(n log n) | O(1) | No |
| Counting | O(n + k), k = value range | O(k) | — |

Merge sort is the one to write from memory; the merge is the same as Merge Two Sorted Lists.

```python
def merge_sort(nums, lo, hi):
    if lo >= hi:
        return
    mid = (lo + hi) // 2
    merge_sort(nums, lo, mid)
    merge_sort(nums, mid + 1, hi)
    left, right = nums[lo : mid + 1], nums[mid + 1 : hi + 1]
    i, j, k = lo, 0, 0
    while j < len(left) or k < len(right):
        if k == len(right) or (j < len(left) and left[j] <= right[k]):  # <=: stable
            nums[i] = left[j]
            j += 1
        else:
            nums[i] = right[k]
            k += 1
        i += 1
```

**Common bugs:**
- Quick sort with the first or last element as pivot: O(n²) on sorted input. Use median-of-three or a random pivot.
- Quick sort scans that skip values equal to the pivot: O(n²) when every value is the same. Stop on equal values.
- Recursing into both sides of a bad quick sort split: n stack frames. Recurse into the smaller side, loop on the larger.
- Radix sort on negative numbers. Sort the negatives' absolute values separately, then reverse and negate them.
- Heap sort building the heap from the root down. Sift down from the last parent, `n // 2 - 1`, back to 0.

**Next up:** Kth Largest Element in an Array (Heap), where quickselect is quick sort that recurses into one side only.

---

## Before you submit

- [ ] Empty input, a single element, all elements the same
- [ ] Negative numbers, zero, and the minimum and maximum values from the constraints
- [ ] Does the time complexity fit `n`? (see the table at the top)
- [ ] Did you modify an input the caller still needs?
- [ ] Java: could anything overflow `int`?
