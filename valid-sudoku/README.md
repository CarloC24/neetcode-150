# Valid Sudoku

LeetCode 36 · [NeetCode solution page](https://neetcode.io/solutions/valid-sudoku)

Given a 9 × 9 Sudoku board, return whether it's valid. Only the **filled**
cells have to follow the rules:

1. Each row holds the digits 1–9 at most once.
2. Each column holds the digits 1–9 at most once.
3. Each of the nine 3 × 3 boxes holds the digits 1–9 at most once.

The board doesn't have to be solvable. It just can't have a repeat. Empty
cells are `'.'`.

```
5 3 . | . 7 . | . . .
6 . . | 1 9 5 | . . .
. 9 8 | . . . | . 6 .
------+-------+------
8 . . | . 6 . | . . 3        valid
4 . . | 8 . 3 | . . 1
7 . . | . 2 . | . . 6        Change the top-left 5 to 8 and it's invalid:
------+-------+------        the top-left box then has two 8s, even though
. 6 . | . . . | 2 8 .        no row or column repeats.
. . . | 4 1 9 | . . 5
. . . | . 8 . | . 7 9
```

**Constraints:** `board` is 9 × 9, and each cell is a digit `1`–`9` or `'.'`.

```
valid-sudoku/
├── java/
│   └── ValidSudoku.java
├── python/
│   └── ValidSudoku.py
└── README.md
```

Each file implements every approach side by side, plus a `main` that runs them
against a shared set of test cases.

## Approaches

n is the side length, 9. The board is a fixed size, so every approach is
really O(1). The table uses n to compare them.

| # | Approach | Time | Space | Idea |
|---|----------|------|-------|------|
| 1 | Brute force | O(n²) | O(n) | Three passes (rows, then columns, then boxes), each unit with a fresh set. |
| 2 | **Hash set (one pass)** | **O(n²)** | **O(n²)** | A set per row, column and box. Each cell checks all three, then joins them. |
| 3 | Bitmask | O(n²) | O(n) | The one-pass version with each set packed into an int, one bit per digit. |

All three are NeetCode's.

**The one-pass hash set is the one to know.** It's the "have I seen this
before?" pattern from [Contains Duplicate](../contains-duplicate-array/),
run 27 times at once: one set for each row, column and box. The only new
idea is figuring out which box a cell is in.

## The box index

`(r // 3, c // 3)` names the box: the box row and the box column, each 0–2.
As a single number 0–8, it's `(r // 3) * 3 + c // 3`:

```
           c // 3:  0   1   2
r // 3 = 0         0   1   2
r // 3 = 1         3   4   5
r // 3 = 2         6   7   8
```

**Don't drop the `* 3`.** `r // 3 + c // 3` gives the same number to
different boxes: box 1 (top middle) and box 3 (middle left) both get 1. A 5 at
`(0, 3)` and a 5 at `(3, 0)` share no row, column or box, but with the bad
index they look like a repeat. The test with exactly those two cells catches
it. Changing the Python bitmask to `r // 3 + c // 3` fails 3 of the 11 cases
and every random board that should be valid.

The tuple key in the hash set version can't make this mistake, which is a
good reason to use it in an interview.

## "Valid" doesn't mean "solvable"

Only repeats count. One test fills row 0 with 1–8 and puts a 9 in column 8
lower down. Nothing can go in `(0, 8)`, so the puzzle can't be solved, but
there's no repeat, so it's valid. Don't try to solve the board.

## Python

**Requires:** Python 3.6+ (f-strings). Verified on 3.15.2.

Run it from the repo root:

```bash
python3 valid-sudoku/python/ValidSudoku.py
```

Or from inside the folder:

```bash
cd valid-sudoku/python
python3 ValidSudoku.py
```

Expected output:

```
PASS  brute force: 11/11 cases
PASS  brute force: 2000/2000 random boards match pairwise check
PASS  hash set: 11/11 cases
PASS  hash set: 2000/2000 random boards match pairwise check
PASS  bitmask: 11/11 cases
PASS  bitmask: 2000/2000 random boards match pairwise check
      (746 of the 2000 random boards are invalid)
```

## Java

**Requires:** JDK 11+ for the single-file launcher below. Verified on JDK 26.

### Option 1 — single-file source launcher (JDK 11+)

```bash
java valid-sudoku/java/ValidSudoku.java
```

### Option 2 — compile, then run

```bash
cd valid-sudoku/java
javac ValidSudoku.java   # produces ValidSudoku*.class
java ValidSudoku         # note: no .class extension
```

Expected output (either option):

```
PASS  brute force: 11/11 cases
PASS  brute force: 2000/2000 random boards match pairwise check
PASS  hash set: 11/11 cases
PASS  hash set: 2000/2000 random boards match pairwise check
PASS  bitmask: 11/11 cases
PASS  bitmask: 2000/2000 random boards match pairwise check
      (753 of the 2000 random boards are invalid)
```

The invalid count differs from Python's because the two languages' random
generators produce different boards from the same seed.

To clean up the compiled artifacts from option 2:

```bash
rm valid-sudoku/java/ValidSudoku*.class
```

## Notes

- **Checked against a reference.** Each file also checks 2,000 seeded random
  boards against an O(cells²) pairwise check that compares every two filled
  cells directly and shares no code with the approaches. Each board is a solved
  grid with its digits relabelled and about 60% of the cells blanked, plus
  sometimes one or two random digits dropped in. That makes about 37% of them
  invalid, so both answers get plenty of testing. Every board matched.
- **Test cases** cover LeetCode's two examples (the second has a repeat in
  a box only), a fully solved board, an empty board, a repeat in only a row,
  only a column, or only the last box, two cells on either side of a box
  edge (in the same row, and in no shared unit), the box-index trap above,
  and a valid but unsolvable board.
- **Java:** `Set.add` returns `false` when the element was already there, so
  the check and the insert are one call: `if (!rows[r].add(d)) return false;`.
- **Method naming:** LeetCode uses `isValidSudoku`. These files use
  `isValidSudoku*` / `is_valid_sudoku_*` with an approach suffix, so all three
  can coexist. Rename to plain `isValidSudoku` when submitting.
- The Java file is named `ValidSudoku.java` to match its
  `public class ValidSudoku`, as `javac` requires.
