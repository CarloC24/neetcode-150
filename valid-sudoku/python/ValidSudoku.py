"""Valid Sudoku (LeetCode 36).

Given a 9 x 9 Sudoku board, return whether it's valid. Only the filled cells
need to follow the rules:

- each row holds the digits 1-9 at most once,
- each column holds the digits 1-9 at most once,
- each of the nine 3 x 3 boxes holds the digits 1-9 at most once.

The board doesn't have to be solvable, just free of repeats. Empty cells are
'.'.

Constraints: board is 9 x 9, and each cell is a digit 1-9 or '.'.

The three approaches from https://neetcode.io/solutions/valid-sudoku,
ordered as NeetCode presents them. With n = 9 every approach is O(1) in
absolute terms; the complexities below are in terms of n, the side length.
"""

import random
from collections import defaultdict
from typing import Callable, List, Sequence, Set, Tuple

Board = List[List[str]]


def is_valid_sudoku_brute_force(board: Board) -> bool:
    """Check every row, then every column, then every box, each with a fresh
    set. Time: O(n^2). Space: O(n).

    Three separate passes over the board. Simple and hard to get wrong.
    """
    for r in range(9):
        seen: Set[str] = set()
        for c in range(9):
            if board[r][c] == ".":
                continue
            if board[r][c] in seen:
                return False
            seen.add(board[r][c])

    for c in range(9):
        seen = set()
        for r in range(9):
            if board[r][c] == ".":
                continue
            if board[r][c] in seen:
                return False
            seen.add(board[r][c])

    for box in range(9):
        seen = set()
        for i in range(3):
            for j in range(3):
                r = (box // 3) * 3 + i
                c = (box % 3) * 3 + j
                if board[r][c] == ".":
                    continue
                if board[r][c] in seen:
                    return False
                seen.add(board[r][c])
    return True


def is_valid_sudoku_hash_set(board: Board) -> bool:
    """One pass, with a set per row, per column and per box.
    Time: O(n^2). Space: O(n^2).

    Each cell checks its three sets, then joins them. The box is keyed by
    (r // 3, c // 3), which names one of the nine boxes.
    """
    rows = defaultdict(set)
    cols = defaultdict(set)
    boxes = defaultdict(set)
    for r in range(9):
        for c in range(9):
            d = board[r][c]
            if d == ".":
                continue
            box = (r // 3, c // 3)
            if d in rows[r] or d in cols[c] or d in boxes[box]:
                return False
            rows[r].add(d)
            cols[c].add(d)
            boxes[box].add(d)
    return True


def is_valid_sudoku_bitmask(board: Board) -> bool:
    """The one-pass version with each set packed into an int: bit d means
    digit d has been seen. Time: O(n^2). Space: O(n).

    Nine digits fit in one int, so 27 ints replace 27 sets. The box index
    is (r // 3) * 3 + c // 3, which runs 0-8 across and then down.
    """
    rows = [0] * 9
    cols = [0] * 9
    boxes = [0] * 9
    for r in range(9):
        for c in range(9):
            if board[r][c] == ".":
                continue
            bit = 1 << (int(board[r][c]) - 1)
            box = (r // 3) * 3 + c // 3
            if rows[r] & bit or cols[c] & bit or boxes[box] & bit:
                return False
            rows[r] |= bit
            cols[c] |= bit
            boxes[box] |= bit
    return True


SOLUTIONS: Tuple[Tuple[str, Callable[[Board], bool]], ...] = (
    ("brute force", is_valid_sudoku_brute_force),
    ("hash set", is_valid_sudoku_hash_set),
    ("bitmask", is_valid_sudoku_bitmask),
)


def parse(rows: Sequence[str]) -> Board:
    return [list(row) for row in rows]


def with_cells(*cells: Tuple[int, int, str]) -> Board:
    """An empty board with the given (row, col, digit) cells filled."""
    board = [["."] * 9 for _ in range(9)]
    for r, c, d in cells:
        board[r][c] = d
    return board


EXAMPLE_1 = parse([
    "53..7....",
    "6..195...",
    ".98....6.",
    "8...6...3",
    "4..8.3..1",
    "7...2...6",
    ".6....28.",
    "...419..5",
    "....8..79",
])

# Example 1 with the top-left 5 changed to 8: the top-left box has two 8s.
EXAMPLE_2 = [row[:] for row in EXAMPLE_1]
EXAMPLE_2[0][0] = "8"

SOLVED = parse([
    "534678912",
    "672195348",
    "198342567",
    "859761423",
    "426853791",
    "713924856",
    "961537284",
    "287419635",
    "345286179",
])

CASES: Sequence[Tuple[Board, bool]] = (
    (EXAMPLE_1, True),
    (EXAMPLE_2, False),  # repeat in a box only
    (SOLVED, True),  # every cell filled
    (with_cells(), True),  # empty board
    (with_cells((4, 0, "7"), (4, 8, "7")), False),  # repeat in a row only
    (with_cells((0, 5, "2"), (8, 5, "2")), False),  # repeat in a column only
    (with_cells((6, 6, "9"), (8, 8, "9")), False),  # repeat in the last box only
    (with_cells((0, 2, "4"), (0, 3, "4")), False),  # neighbours across a box edge: row repeat
    (with_cells((0, 2, "4"), (1, 3, "4")), True),  # across a box edge: different row, col, box
    # Boxes 1 and 3: r // 3 + c // 3 is 1 for both, so a box index without
    # the "* 3" sees a repeat that isn't there.
    (with_cells((0, 3, "5"), (3, 0, "5")), True),
    # Valid but unsolvable: row 0 holds 1-8, and column 8 already has a 9,
    # so nothing fits in (0, 8). Repeats are all that count.
    (
        with_cells(*[(0, c, str(c + 1)) for c in range(8)], (5, 8, "9")),
        True,
    ),
)


def reference(board: Board) -> bool:
    """O(cells^2): compare every pair of filled cells directly. Shares no
    code with the three approaches."""
    filled = [(r, c, board[r][c]) for r in range(9) for c in range(9) if board[r][c] != "."]
    for i, (r1, c1, d1) in enumerate(filled):
        for r2, c2, d2 in filled[i + 1 :]:
            same_unit = r1 == r2 or c1 == c2 or (r1 // 3 == r2 // 3 and c1 // 3 == c2 // 3)
            if d1 == d2 and same_unit:
                return False
    return True


def random_board(rng: random.Random) -> Board:
    """A relabelled solved board with most cells blanked, then sometimes a
    few random digits dropped in, so both valid and invalid boards show up."""
    perm = list("123456789")
    rng.shuffle(perm)
    board = [[perm[int(d) - 1] if rng.random() < 0.4 else "." for d in row] for row in SOLVED]
    for _ in range(rng.choice((0, 0, 1, 2))):
        board[rng.randrange(9)][rng.randrange(9)] = rng.choice("123456789")
    return board


def main() -> None:
    rng = random.Random(36)
    fuzz = [random_board(rng) for _ in range(2000)]
    for name, solve in SOLUTIONS:
        passed = sum(solve([row[:] for row in board]) == expected for board, expected in CASES)
        status = "PASS" if passed == len(CASES) else "FAIL"
        print(f"{status}  {name}: {passed}/{len(CASES)} cases")
        agreed = sum(solve(board) == reference(board) for board in fuzz)
        status = "PASS" if agreed == len(fuzz) else "FAIL"
        print(f"{status}  {name}: {agreed}/{len(fuzz)} random boards match pairwise check")
    invalid = sum(not reference(board) for board in fuzz)
    print(f"      ({invalid} of the {len(fuzz)} random boards are invalid)")


if __name__ == "__main__":
    main()
