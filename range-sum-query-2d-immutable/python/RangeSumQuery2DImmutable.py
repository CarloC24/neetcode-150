"""Range Sum Query 2D - Immutable (LeetCode 304).

Given a 2D matrix, answer many queries sumRegion(row1, col1, row2, col2):
the sum of the rectangle with top-left corner (row1, col1) and bottom-right
corner (row2, col2), both inclusive. The matrix never changes. sumRegion
should run in O(1).

Constraints: 1 <= m, n <= 200, -10^4 <= matrix[i][j] <= 10^4,
0 <= row1 <= row2 < m, 0 <= col1 <= col2 < n, and at most 10^4 calls to
sumRegion.

The three approaches from
https://neetcode.io/solutions/range-sum-query-2d-immutable, ordered as
NeetCode presents them. m is the number of rows, n the number of columns.
"""

import random
from typing import List, Sequence, Tuple, Type, Union

Query = Tuple[int, int, int, int]


class NumMatrixBruteForce:
    """Add up every cell in the rectangle on each query.
    Build: O(1). Query: O(m * n). Space: O(1) beyond the matrix.
    """

    def __init__(self, matrix: List[List[int]]) -> None:
        self.matrix = matrix

    def sum_region(self, row1: int, col1: int, row2: int, col2: int) -> int:
        total = 0
        for r in range(row1, row2 + 1):
            for c in range(col1, col2 + 1):
                total += self.matrix[r][c]
        return total


class NumMatrixRowPrefix:
    """A 1D prefix sum for each row; a query adds one range per row.
    Build: O(m * n). Query: O(m). Space: O(m * n).

    prefix[r][c] is the sum of matrix[r][:c], with a leading 0 so a range
    that starts at column 0 needs no special case.
    """

    def __init__(self, matrix: List[List[int]]) -> None:
        self.prefix = []
        for row in matrix:
            p = [0] * (len(row) + 1)
            for c, x in enumerate(row):
                p[c + 1] = p[c] + x
            self.prefix.append(p)

    def sum_region(self, row1: int, col1: int, row2: int, col2: int) -> int:
        return sum(self.prefix[r][col2 + 1] - self.prefix[r][col1] for r in range(row1, row2 + 1))


class NumMatrix2DPrefix:
    """A 2D prefix sum; a query is four lookups.
    Build: O(m * n). Query: O(1). Space: O(m * n).

    prefix[r][c] is the sum of the rectangle from (0, 0) to (r - 1, c - 1),
    padded with a row and column of zeros. Built as "row so far" plus the
    cell above:

        prefix[r + 1][c + 1] = row_sum + prefix[r][c + 1]

    A query takes the big rectangle, cuts off the strip above and the strip
    to the left, then adds back the corner they both cut:

        prefix[r2+1][c2+1] - prefix[r1][c2+1] - prefix[r2+1][c1] + prefix[r1][c1]
    """

    def __init__(self, matrix: List[List[int]]) -> None:
        rows, cols = len(matrix), len(matrix[0])
        self.prefix = [[0] * (cols + 1) for _ in range(rows + 1)]
        for r in range(rows):
            row_sum = 0
            for c in range(cols):
                row_sum += matrix[r][c]
                self.prefix[r + 1][c + 1] = row_sum + self.prefix[r][c + 1]

    def sum_region(self, row1: int, col1: int, row2: int, col2: int) -> int:
        p = self.prefix
        return p[row2 + 1][col2 + 1] - p[row1][col2 + 1] - p[row2 + 1][col1] + p[row1][col1]


NumMatrixClass = Type[Union[NumMatrixBruteForce, NumMatrixRowPrefix, NumMatrix2DPrefix]]

SOLUTIONS: Tuple[Tuple[str, NumMatrixClass], ...] = (
    ("brute force", NumMatrixBruteForce),
    ("row prefix sums", NumMatrixRowPrefix),
    ("2D prefix sums", NumMatrix2DPrefix),
)

EXAMPLE = [
    [3, 0, 1, 4, 2],
    [5, 6, 3, 2, 1],
    [1, 2, 0, 1, 5],
    [4, 1, 0, 1, 7],
    [1, 0, 3, 0, 5],
]

MAX = [[10_000] * 200 for _ in range(200)]
CHECKER = [[10_000 if (r + c) % 2 == 0 else -10_000 for c in range(200)] for r in range(200)]

# Each case is a matrix and a list of (query, expected sum).
CASES: Sequence[Tuple[List[List[int]], List[Tuple[Query, int]]]] = (
    (
        EXAMPLE,
        [
            ((2, 1, 4, 3), 8),  # LeetCode's three queries
            ((1, 1, 2, 2), 11),
            ((1, 2, 2, 4), 12),
            ((0, 0, 0, 0), 3),  # top-left cell: every term but one is padding
            ((4, 4, 4, 4), 5),  # bottom-right cell
            ((0, 0, 4, 4), 58),  # the whole matrix
            ((0, 0, 0, 4), 10),  # the first row
            ((0, 0, 4, 0), 14),  # the first column
            ((0, 2, 4, 2), 7),  # one full column in the middle
            ((3, 0, 3, 4), 13),  # one full row in the middle
        ],
    ),
    ([[-4]], [((0, 0, 0, 0), -4)]),  # 1 x 1, negative
    ([[1, -2, 3]], [((0, 0, 0, 2), 2), ((0, 1, 0, 1), -2), ((0, 1, 0, 2), 1)]),  # one row
    ([[1], [-2], [3]], [((0, 0, 2, 0), 2), ((1, 0, 2, 0), 1)]),  # one column
    ([[-1, -1], [-1, -1]], [((0, 0, 1, 1), -4), ((1, 1, 1, 1), -1)]),  # all negative
    (MAX, [((0, 0, 199, 199), 400_000_000), ((199, 199, 199, 199), 10_000)]),  # 200 x 200 at 10^4
    (CHECKER, [((0, 0, 199, 199), 0), ((0, 0, 198, 198), 10_000), ((1, 0, 1, 2), -10_000)]),
)


def reference(matrix: List[List[int]], q: Query) -> int:
    r1, c1, r2, c2 = q
    return sum(sum(row[c1 : c2 + 1]) for row in matrix[r1 : r2 + 1])


def random_case(rng: random.Random) -> Tuple[List[List[int]], List[Query]]:
    rows, cols = rng.randint(1, 8), rng.randint(1, 8)
    matrix = [[rng.randint(-20, 20) for _ in range(cols)] for _ in range(rows)]
    queries = []
    for _ in range(20):
        r1, r2 = sorted((rng.randrange(rows), rng.randrange(rows)))
        c1, c2 = sorted((rng.randrange(cols), rng.randrange(cols)))
        queries.append((r1, c1, r2, c2))
    return matrix, queries


def main() -> None:
    rng = random.Random(304)
    fuzz = [random_case(rng) for _ in range(500)]
    for name, cls in SOLUTIONS:
        passed = 0
        for matrix, queries in CASES:
            nm = cls(matrix)
            passed += all(nm.sum_region(*q) == expected for q, expected in queries)
        status = "PASS" if passed == len(CASES) else "FAIL"
        print(f"{status}  {name}: {passed}/{len(CASES)} cases")

        agreed = 0
        for matrix, queries in fuzz:
            nm = cls(matrix)
            agreed += all(nm.sum_region(*q) == reference(matrix, q) for q in queries)
        status = "PASS" if agreed == len(fuzz) else "FAIL"
        print(f"{status}  {name}: {agreed}/{len(fuzz)} random matrices match slicing")


if __name__ == "__main__":
    main()
