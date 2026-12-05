import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Valid Sudoku (LeetCode 36).
 *
 * <p>Given a 9 x 9 Sudoku board, return whether it's valid. Only the filled
 * cells need to follow the rules: each row, each column and each of the nine
 * 3 x 3 boxes holds the digits 1-9 at most once. The board doesn't have to
 * be solvable, just free of repeats. Empty cells are '.'.
 *
 * <p>The three approaches from https://neetcode.io/solutions/valid-sudoku,
 * ordered as NeetCode presents them. Complexities are in terms of n, the
 * side length (9).
 */
public class ValidSudoku {

    /**
     * Checks every row, then every column, then every box, each with a fresh
     * set. Time: O(n^2). Space: O(n).
     */
    static boolean isValidSudokuBruteForce(char[][] board) {
        for (int r = 0; r < 9; r++) {
            Set<Character> seen = new HashSet<>();
            for (int c = 0; c < 9; c++) {
                char d = board[r][c];
                if (d != '.' && !seen.add(d)) {
                    return false;
                }
            }
        }
        for (int c = 0; c < 9; c++) {
            Set<Character> seen = new HashSet<>();
            for (int r = 0; r < 9; r++) {
                char d = board[r][c];
                if (d != '.' && !seen.add(d)) {
                    return false;
                }
            }
        }
        for (int box = 0; box < 9; box++) {
            Set<Character> seen = new HashSet<>();
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    char d = board[(box / 3) * 3 + i][(box % 3) * 3 + j];
                    if (d != '.' && !seen.add(d)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /**
     * One pass, with a set per row, per column and per box.
     * Time: O(n^2). Space: O(n^2).
     *
     * <p>Set.add returns false when the element is already there, so the
     * check and the insert are one call.
     */
    @SuppressWarnings("unchecked")
    static boolean isValidSudokuHashSet(char[][] board) {
        Set<Character>[] rows = new Set[9];
        Set<Character>[] cols = new Set[9];
        Set<Character>[] boxes = new Set[9];
        for (int i = 0; i < 9; i++) {
            rows[i] = new HashSet<>();
            cols[i] = new HashSet<>();
            boxes[i] = new HashSet<>();
        }
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                char d = board[r][c];
                if (d == '.') {
                    continue;
                }
                int box = (r / 3) * 3 + c / 3;
                if (!rows[r].add(d) || !cols[c].add(d) || !boxes[box].add(d)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * The one-pass version with each set packed into an int: bit d means
     * digit d has been seen. Time: O(n^2). Space: O(n).
     */
    static boolean isValidSudokuBitmask(char[][] board) {
        int[] rows = new int[9];
        int[] cols = new int[9];
        int[] boxes = new int[9];
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (board[r][c] == '.') {
                    continue;
                }
                int bit = 1 << (board[r][c] - '1');
                int box = (r / 3) * 3 + c / 3;
                if ((rows[r] & bit) != 0 || (cols[c] & bit) != 0 || (boxes[box] & bit) != 0) {
                    return false;
                }
                rows[r] |= bit;
                cols[c] |= bit;
                boxes[box] |= bit;
            }
        }
        return true;
    }

    static char[][] parse(String... rows) {
        char[][] board = new char[9][];
        for (int r = 0; r < 9; r++) {
            board[r] = rows[r].toCharArray();
        }
        return board;
    }

    /** An empty board with the given {row, col, digit} cells filled. */
    static char[][] withCells(int[]... cells) {
        char[][] board = new char[9][9];
        for (char[] row : board) {
            java.util.Arrays.fill(row, '.');
        }
        for (int[] cell : cells) {
            board[cell[0]][cell[1]] = (char) ('0' + cell[2]);
        }
        return board;
    }

    static char[][] copy(char[][] board) {
        char[][] out = new char[9][];
        for (int r = 0; r < 9; r++) {
            out[r] = board[r].clone();
        }
        return out;
    }

    /** O(cells^2): compare every pair of filled cells directly. */
    static boolean reference(char[][] board) {
        List<int[]> filled = new ArrayList<>();
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (board[r][c] != '.') {
                    filled.add(new int[] {r, c, board[r][c]});
                }
            }
        }
        for (int i = 0; i < filled.size(); i++) {
            for (int j = i + 1; j < filled.size(); j++) {
                int[] a = filled.get(i);
                int[] b = filled.get(j);
                boolean sameUnit = a[0] == b[0] || a[1] == b[1] || (a[0] / 3 == b[0] / 3 && a[1] / 3 == b[1] / 3);
                if (a[2] == b[2] && sameUnit) {
                    return false;
                }
            }
        }
        return true;
    }

    public static void main(String[] args) {
        char[][] example1 = parse(
                "53..7....",
                "6..195...",
                ".98....6.",
                "8...6...3",
                "4..8.3..1",
                "7...2...6",
                ".6....28.",
                "...419..5",
                "....8..79");
        char[][] example2 = copy(example1);
        example2[0][0] = '8'; // two 8s in the top-left box
        char[][] solved = parse(
                "534678912",
                "672195348",
                "198342567",
                "859761423",
                "426853791",
                "713924856",
                "961537284",
                "287419635",
                "345286179");
        int[][] rowOneToEight = new int[9][];
        for (int c = 0; c < 8; c++) {
            rowOneToEight[c] = new int[] {0, c, c + 1};
        }
        rowOneToEight[8] = new int[] {5, 8, 9};

        Object[][] cases = {
            {example1, true},
            {example2, false}, // repeat in a box only
            {solved, true}, // every cell filled
            {withCells(), true}, // empty board
            {withCells(new int[] {4, 0, 7}, new int[] {4, 8, 7}), false}, // row only
            {withCells(new int[] {0, 5, 2}, new int[] {8, 5, 2}), false}, // column only
            {withCells(new int[] {6, 6, 9}, new int[] {8, 8, 9}), false}, // last box only
            {withCells(new int[] {0, 2, 4}, new int[] {0, 3, 4}), false}, // across a box edge, same row
            {withCells(new int[] {0, 2, 4}, new int[] {1, 3, 4}), true}, // across a box edge, no unit
            {withCells(new int[] {0, 3, 5}, new int[] {3, 0, 5}), true}, // r/3 + c/3 confuses boxes 1, 3
            {withCells(rowOneToEight), true}, // valid but unsolvable
        };

        Random rng = new Random(36);
        List<char[][]> fuzz = new ArrayList<>();
        for (int i = 0; i < 2000; i++) {
            List<Character> perm = new ArrayList<>();
            for (char d = '1'; d <= '9'; d++) {
                perm.add(d);
            }
            java.util.Collections.shuffle(perm, rng);
            char[][] board = new char[9][9];
            for (int r = 0; r < 9; r++) {
                for (int c = 0; c < 9; c++) {
                    board[r][c] = rng.nextDouble() < 0.4 ? perm.get(solved[r][c] - '1') : '.';
                }
            }
            int extra = new int[] {0, 0, 1, 2}[rng.nextInt(4)];
            for (int e = 0; e < extra; e++) {
                board[rng.nextInt(9)][rng.nextInt(9)] = (char) ('1' + rng.nextInt(9));
            }
            fuzz.add(board);
        }

        Map<String, Predicate<char[][]>> solutions = new LinkedHashMap<>();
        solutions.put("brute force", ValidSudoku::isValidSudokuBruteForce);
        solutions.put("hash set", ValidSudoku::isValidSudokuHashSet);
        solutions.put("bitmask", ValidSudoku::isValidSudokuBitmask);

        for (Map.Entry<String, Predicate<char[][]>> solution : solutions.entrySet()) {
            int passed = 0;
            for (Object[] c : cases) {
                if (solution.getValue().test(copy((char[][]) c[0])) == (Boolean) c[1]) {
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
            for (char[][] board : fuzz) {
                if (solution.getValue().test(board) == reference(board)) {
                    agreed++;
                }
            }
            System.out.printf(
                    "%s  %s: %d/%d random boards match pairwise check%n",
                    agreed == fuzz.size() ? "PASS" : "FAIL",
                    solution.getKey(),
                    agreed,
                    fuzz.size());
        }
        int invalid = 0;
        for (char[][] board : fuzz) {
            if (!reference(board)) {
                invalid++;
            }
        }
        System.out.printf("      (%d of the %d random boards are invalid)%n", invalid, fuzz.size());
    }
}
