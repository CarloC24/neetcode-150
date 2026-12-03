# Range Sum Query 2D - Immutable

LeetCode 304 · [NeetCode solution page](https://neetcode.io/solutions/range-sum-query-2d-immutable)

Given a 2D `matrix`, build a `NumMatrix` that answers many calls to
`sumRegion(row1, col1, row2, col2)`: the sum of the rectangle from top-left
`(row1, col1)` to bottom-right `(row2, col2)`, both corners included. The
matrix never changes. Each `sumRegion` should run in **O(1)**.

```
matrix = [[3, 0, 1, 4, 2],
          [5, 6, 3, 2, 1],
          [1, 2, 0, 1, 5],
          [4, 1, 0, 1, 7],
          [1, 0, 3, 0, 5]]

sumRegion(2, 1, 4, 3) -> 8     2+0+1 + 1+0+1 + 0+3+0
sumRegion(1, 1, 2, 2) -> 11    6+3 + 2+0
sumRegion(1, 2, 2, 4) -> 12    3+2+1 + 0+1+5
```

**Constraints:** `1 <= m, n <= 200`, `-10^4 <= matrix[i][j] <= 10^4`,
`0 <= row1 <= row2 < m`, `0 <= col1 <= col2 < n`, and at most `10^4` calls
to `sumRegion`.

```
range-sum-query-2d-immutable/
├── java/
│   └── RangeSumQuery2DImmutable.java
├── python/
│   └── RangeSumQuery2DImmutable.py
└── README.md
```

Each file implements every approach side by side, plus a `main` that runs them
against a shared set of test cases.

## Approaches

m is the number of rows, n the number of columns.

| # | Approach | Build | Query | Space | Idea |
|---|----------|-------|-------|-------|------|
| 1 | Brute force | O(1) | O(m · n) | O(1) | Add up every cell in the rectangle. |
| 2 | Row prefix sums | O(m · n) | O(m) | O(m · n) | A 1D prefix sum per row; add one range per row. |
| 3 | **2D prefix sums** | **O(m · n)** | **O(1)** | **O(m · n)** | Four lookups in a padded table of rectangle sums. |

All three are NeetCode's.

**2D prefix sums is the one to know.** It's the 1D prefix sum from
[Find Pivot Index](../find-pivot-index/) and
[Subarray Sum Equals K](../subarray-sum-equals-k/), extended to rectangles.
Approach 2 is the halfway step: 1D prefix sums with a loop over rows.

## The 2D prefix table

`prefix[r][c]` is the sum of everything above and to the left of
`(r, c)`: the rectangle from `(0, 0)` to `(r - 1, c - 1)`. Like the 1D version,
it has an extra row and column of zeros at the start, so a rectangle touching
row 0 or column 0 needs no special case.

**Query: inclusion-exclusion.** Take the big rectangle down to `(r2, c2)`,
cut off the strip above row `r1` and the strip left of column `c1`. The
top-left corner was in both strips, so it got cut twice. Add it back once:

```
      c1      c2
   +--+-------+
   |D |   B   |          sum = A_all - B_all - C_all + D
r1 +--+-------+
   |C |  ans  |          A_all = prefix[r2+1][c2+1]   everything
   |  |       |          B_all = prefix[r1][c2+1]     above (includes D)
r2 +--+-------+          C_all = prefix[r2+1][c1]     left  (includes D)
                         D     = prefix[r1][c1]       corner, cut twice
```

**Build: row sum plus the cell above.** Keep a running sum across the current
row, and add the prefix of the row above:

```python
row_sum += matrix[r][c]
prefix[r + 1][c + 1] = row_sum + prefix[r][c + 1]
```

The other common form is inclusion-exclusion again:
`matrix[r][c] + above + left - above_left`. Both are correct. The bug is
writing `matrix[r][c] + above + left` and forgetting the corner, which counts
the top-left block twice.

**Both formulas have a "corner" step, and both are tested.** Subtracting `D`
in the query instead of adding it fails 3 of the 7 cases in the Python
version. Dropping the corner from the build fails 4 of them. Either way,
most random matrices fail too.

## Python

**Requires:** Python 3.6+ (f-strings, `_` in number literals). Verified on 3.15.2.

Run it from the repo root:

```bash
python3 range-sum-query-2d-immutable/python/RangeSumQuery2DImmutable.py
```

Or from inside the folder:

```bash
cd range-sum-query-2d-immutable/python
python3 RangeSumQuery2DImmutable.py
```

Expected output:

```
PASS  brute force: 7/7 cases
PASS  brute force: 500/500 random matrices match slicing
PASS  row prefix sums: 7/7 cases
PASS  row prefix sums: 500/500 random matrices match slicing
PASS  2D prefix sums: 7/7 cases
PASS  2D prefix sums: 500/500 random matrices match slicing
```

## Java

**Requires:** JDK 11+ for the single-file launcher below. Verified on JDK 26.

### Option 1 — single-file source launcher (JDK 11+)

```bash
java range-sum-query-2d-immutable/java/RangeSumQuery2DImmutable.java
```

### Option 2 — compile, then run

```bash
cd range-sum-query-2d-immutable/java
javac RangeSumQuery2DImmutable.java   # produces RangeSumQuery2DImmutable*.class
java RangeSumQuery2DImmutable         # note: no .class extension
```

Expected output (either option):

```
PASS  brute force: 7/7 cases
PASS  brute force: 500/500 random matrices match the reference
PASS  row prefix sums: 7/7 cases
PASS  row prefix sums: 500/500 random matrices match the reference
PASS  2D prefix sums: 7/7 cases
PASS  2D prefix sums: 500/500 random matrices match the reference
```

To clean up the compiled artifacts from option 2:

```bash
rm range-sum-query-2d-immutable/java/RangeSumQuery2DImmutable*.class
```

## Notes

- **No overflow in Java.** The biggest possible sum is
  200 × 200 × 10^4 = 4 × 10^8, which fits in an `int` (max about 2.1 × 10^9).
  A test fills a 200 × 200 matrix with 10^4 to check it.
- **Checked against a reference.** Each file also builds 500 seeded random
  matrices (1–8 rows and columns, values -20 to 20) and runs 20 random
  queries on each. The answers are compared with a separate sum: list
  slicing in Python, `Arrays.stream(...).sum()` in Java. They all matched.
- **Test cases** cover LeetCode's three queries, the top-left and
  bottom-right cells, the whole matrix, the first row and column (where the
  padding matters), a full row and column in the middle, a 1 × 1 matrix, a
  single row, a single column, all negatives, the 200 × 200 maximum, and a
  checkerboard of ±10^4 whose sums cancel.
- **Method naming:** LeetCode wants a class `NumMatrix` with `sumRegion`.
  These files use `NumMatrix*` with an approach suffix (and `sum_region` in
  Python), so all three can coexist. Rename the one you submit.
- The Java file is named `RangeSumQuery2DImmutable.java` to match its
  `public class RangeSumQuery2DImmutable`, as `javac` requires.
