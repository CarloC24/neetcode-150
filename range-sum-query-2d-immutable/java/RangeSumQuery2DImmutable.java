import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;

/**
 * Range Sum Query 2D - Immutable (LeetCode 304).
 *
 * <p>Given a 2D matrix, answer many queries sumRegion(row1, col1, row2, col2):
 * the sum of the rectangle with top-left corner (row1, col1) and bottom-right
 * corner (row2, col2), both inclusive. The matrix never changes. sumRegion
 * should run in O(1).
 *
 * <p>Constraints: 1 <= m, n <= 200, -10^4 <= matrix[i][j] <= 10^4,
 * 0 <= row1 <= row2 < m, 0 <= col1 <= col2 < n, and at most 10^4 calls to
 * sumRegion. The largest possible sum is 200 * 200 * 10^4 = 4 * 10^8, which
 * fits in an int.
 *
 * <p>The three approaches from
 * https://neetcode.io/solutions/range-sum-query-2d-immutable, ordered as
 * NeetCode presents them. m is the number of rows, n the number of columns.
 */
public class RangeSumQuery2DImmutable {

    /** The one query every approach answers. */
    interface NumMatrix {
        int sumRegion(int row1, int col1, int row2, int col2);
    }

    /**
     * Adds up every cell in the rectangle on each query.
     * Build: O(1). Query: O(m * n). Space: O(1) beyond the matrix.
     */
    static class NumMatrixBruteForce implements NumMatrix {
        private final int[][] matrix;

        NumMatrixBruteForce(int[][] matrix) {
            this.matrix = matrix;
        }

        public int sumRegion(int row1, int col1, int row2, int col2) {
            int total = 0;
            for (int r = row1; r <= row2; r++) {
                for (int c = col1; c <= col2; c++) {
                    total += matrix[r][c];
                }
            }
            return total;
        }
    }

    /**
     * A 1D prefix sum for each row; a query adds one range per row.
     * Build: O(m * n). Query: O(m). Space: O(m * n).
     */
    static class NumMatrixRowPrefix implements NumMatrix {
        private final int[][] prefix;

        NumMatrixRowPrefix(int[][] matrix) {
            prefix = new int[matrix.length][matrix[0].length + 1];
            for (int r = 0; r < matrix.length; r++) {
                for (int c = 0; c < matrix[0].length; c++) {
                    prefix[r][c + 1] = prefix[r][c] + matrix[r][c];
                }
            }
        }

        public int sumRegion(int row1, int col1, int row2, int col2) {
            int total = 0;
            for (int r = row1; r <= row2; r++) {
                total += prefix[r][col2 + 1] - prefix[r][col1];
            }
            return total;
        }
    }

    /**
     * A 2D prefix sum, padded with a row and column of zeros; a query is
     * four lookups.
     * Build: O(m * n). Query: O(1). Space: O(m * n).
     *
     * <p>Take the big rectangle, cut off the strip above and the strip to
     * the left, then add back the corner they both cut.
     */
    static class NumMatrix2DPrefix implements NumMatrix {
        private final int[][] prefix;

        NumMatrix2DPrefix(int[][] matrix) {
            int rows = matrix.length;
            int cols = matrix[0].length;
            prefix = new int[rows + 1][cols + 1];
            for (int r = 0; r < rows; r++) {
                int rowSum = 0;
                for (int c = 0; c < cols; c++) {
                    rowSum += matrix[r][c];
                    prefix[r + 1][c + 1] = rowSum + prefix[r][c + 1];
                }
            }
        }

        public int sumRegion(int row1, int col1, int row2, int col2) {
            return prefix[row2 + 1][col2 + 1]
                    - prefix[row1][col2 + 1]
                    - prefix[row2 + 1][col1]
                    + prefix[row1][col1];
        }
    }

    /** A matrix and its queries, each {row1, col1, row2, col2, expected}. */
    private static class Case {
        final int[][] matrix;
        final int[][] queries;

        Case(int[][] matrix, int[]... queries) {
            this.matrix = matrix;
            this.queries = queries;
        }
    }

    /** Independent reference: sum each row's slice with streams. */
    static int reference(int[][] matrix, int r1, int c1, int r2, int c2) {
        int total = 0;
        for (int r = r1; r <= r2; r++) {
            total += Arrays.stream(matrix[r], c1, c2 + 1).sum();
        }
        return total;
    }

    public static void main(String[] args) {
        int[][] example = {
            {3, 0, 1, 4, 2},
            {5, 6, 3, 2, 1},
            {1, 2, 0, 1, 5},
            {4, 1, 0, 1, 7},
            {1, 0, 3, 0, 5},
        };
        int[][] max = new int[200][200];
        int[][] checker = new int[200][200];
        for (int r = 0; r < 200; r++) {
            Arrays.fill(max[r], 10_000);
            for (int c = 0; c < 200; c++) {
                checker[r][c] = (r + c) % 2 == 0 ? 10_000 : -10_000;
            }
        }

        Case[] cases = {
            new Case(
                    example,
                    new int[] {2, 1, 4, 3, 8}, // LeetCode's three queries
                    new int[] {1, 1, 2, 2, 11},
                    new int[] {1, 2, 2, 4, 12},
                    new int[] {0, 0, 0, 0, 3}, // top-left cell
                    new int[] {4, 4, 4, 4, 5}, // bottom-right cell
                    new int[] {0, 0, 4, 4, 58}, // the whole matrix
                    new int[] {0, 0, 0, 4, 10}, // the first row
                    new int[] {0, 0, 4, 0, 14}, // the first column
                    new int[] {0, 2, 4, 2, 7}, // one full column in the middle
                    new int[] {3, 0, 3, 4, 13}), // one full row in the middle
            new Case(new int[][] {{-4}}, new int[] {0, 0, 0, 0, -4}), // 1 x 1, negative
            new Case(new int[][] {{1, -2, 3}}, // one row
                    new int[] {0, 0, 0, 2, 2}, new int[] {0, 1, 0, 1, -2}, new int[] {0, 1, 0, 2, 1}),
            new Case(new int[][] {{1}, {-2}, {3}}, // one column
                    new int[] {0, 0, 2, 0, 2}, new int[] {1, 0, 2, 0, 1}),
            new Case(new int[][] {{-1, -1}, {-1, -1}}, // all negative
                    new int[] {0, 0, 1, 1, -4}, new int[] {1, 1, 1, 1, -1}),
            new Case(max, // 200 x 200 at 10^4: 4 * 10^8 still fits in an int
                    new int[] {0, 0, 199, 199, 400_000_000}, new int[] {199, 199, 199, 199, 10_000}),
            new Case(checker,
                    new int[] {0, 0, 199, 199, 0},
                    new int[] {0, 0, 198, 198, 10_000},
                    new int[] {1, 0, 1, 2, -10_000}),
        };

        Random rng = new Random(304);
        List<int[][]> fuzzMatrices = new ArrayList<>();
        List<int[][]> fuzzQueries = new ArrayList<>();
        for (int i = 0; i < 500; i++) {
            int rows = 1 + rng.nextInt(8);
            int cols = 1 + rng.nextInt(8);
            int[][] matrix = new int[rows][cols];
            for (int[] row : matrix) {
                for (int c = 0; c < cols; c++) {
                    row[c] = rng.nextInt(41) - 20;
                }
            }
            int[][] queries = new int[20][];
            for (int q = 0; q < queries.length; q++) {
                int ra = rng.nextInt(rows);
                int rb = rng.nextInt(rows);
                int ca = rng.nextInt(cols);
                int cb = rng.nextInt(cols);
                queries[q] = new int[] {Math.min(ra, rb), Math.min(ca, cb), Math.max(ra, rb), Math.max(ca, cb)};
            }
            fuzzMatrices.add(matrix);
            fuzzQueries.add(queries);
        }

        Map<String, Function<int[][], NumMatrix>> solutions = new LinkedHashMap<>();
        solutions.put("brute force", NumMatrixBruteForce::new);
        solutions.put("row prefix sums", NumMatrixRowPrefix::new);
        solutions.put("2D prefix sums", NumMatrix2DPrefix::new);

        for (Map.Entry<String, Function<int[][], NumMatrix>> solution : solutions.entrySet()) {
            int passed = 0;
            for (Case c : cases) {
                NumMatrix nm = solution.getValue().apply(c.matrix);
                boolean ok = true;
                for (int[] q : c.queries) {
                    ok &= nm.sumRegion(q[0], q[1], q[2], q[3]) == q[4];
                }
                if (ok) {
                    passed++;
                }
            }
            System.out.printf(
                    "%s  %s: %d/%d cases%n",
                    passed == cases.length ? "PASS" : "FAIL",
                    solution.getKey(),
                    passed,
                    cases.length);

            int agreed = 0;
            for (int i = 0; i < fuzzMatrices.size(); i++) {
                int[][] matrix = fuzzMatrices.get(i);
                NumMatrix nm = solution.getValue().apply(matrix);
                boolean ok = true;
                for (int[] q : fuzzQueries.get(i)) {
                    ok &= nm.sumRegion(q[0], q[1], q[2], q[3]) == reference(matrix, q[0], q[1], q[2], q[3]);
                }
                if (ok) {
                    agreed++;
                }
            }
            System.out.printf(
                    "%s  %s: %d/%d random matrices match the reference%n",
                    agreed == fuzzMatrices.size() ? "PASS" : "FAIL",
                    solution.getKey(),
                    agreed,
                    fuzzMatrices.size());
        }
    }
}
