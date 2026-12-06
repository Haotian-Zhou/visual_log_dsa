// Run: java Lc74_SearchA2DMatrix_WrongAttempt1.java

import java.util.*;

public class Lc74_SearchA2DMatrix_WrongAttempt1 {

    // Print-only helper: shows each value with its index, e.g. [0]=10  [1]=11  [2]=16,
    // so pointers such as l, r and m can be read off directly.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String indexedView(int[] arr) {
        StringBuilder view = new StringBuilder();
        for (int k = 0; k < arr.length; k++) {
            if (k > 0) {
                view.append("  ");
            }
            view.append("[" + k + "]=" + arr[k]);
        }
        return view.toString();
    }

    // Print-only helper: prints the matrix one row per line, marking top, bot and the rows that
    // are already ruled out, e.g.
    //   row 0: [1, 3, 5, 7]       (ruled out)
    //   row 1: [10, 11, 16, 20]   <- top
    //   row 2: [23, 30, 34, 60]   <- bot
    // Pass top = bot = -1 to print the matrix with no marks (before the search starts).
    // It does NOT take part in the solution logic; it only displays the state.
    private static void printRows(int[][] matrix, int top, int bot) {
        for (int i = 0; i < matrix.length; i++) {
            List<String> marks = new ArrayList<>();
            if (i == top) {
                marks.add("top");
            }
            if (i == bot) {
                marks.add("bot");
            }
            String line = "  row " + i + ": " + Arrays.toString(matrix[i]);
            if (!marks.isEmpty()) {
                line += "   <- " + String.join(", ", marks);
            } else if (top >= 0 && (i < top || i > bot)) {
                line += "   (ruled out)";
            }
            System.out.println(line);
        }
    }

    // Print-only helper: where target really is, e.g. "matrix[0][1]", or "" if it is not in the
    // matrix. It is only a check for the log, so a wrong false can be caught. The solution never
    // calls it.
    private static String positionOf(int[][] matrix, int target) {
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                if (matrix[i][j] == target) {
                    return "matrix[" + i + "][" + j + "]";
                }
            }
        }
        return "";
    }

    // LeetCode 74. Search a 2D Matrix
    // Each row is sorted, and each row's first value is greater than the previous row's last value.
    // Return true if target is in the matrix.
    //
    // ===================== MY WRONG ATTEMPT (fails on LeetCode) =====================
    // The code below is kept exactly as I wrote it. Only comments and prints were added,
    // so the trace shows where and why it goes wrong.
    // LeetCode flagged it as "Restrictions Failed": line 7 uses matrix[row][ROWS - 1] where it
    // should use matrix[row][COLS - 1].
    //
    // Pattern I was going for: Binary Search, done twice (the same plan as
    // binary_search_java/Lc74_SearchA2DMatrix.java).
    //  1. Binary search over the ROWS: compare target with a row's first and LAST value to
    //     find the only row that could hold it.
    //  2. Binary search inside that row (LeetCode 704).
    //
    // THE BUG: the row check reads matrix[row][ROWS - 1] instead of matrix[row][COLS - 1].
    //   ROWS - 1 is the last ROW index, not the last COLUMN index. It points at the row's last
    //   value only when the matrix is square (ROWS == COLS). Otherwise:
    //
    //   - More columns than rows (ROWS < COLS): matrix[row][ROWS - 1] is a value in the MIDDLE
    //     of the row. If target is bigger than that middle value but still in the row, the row
    //     is ruled out by mistake, and the answer is false.
    //
    //     matrix = [[1, 3]] (1 row, 2 columns), target = 3.
    //     row = 0: matrix[0][ROWS - 1] = matrix[0][0] = 1, but the row's last value is
    //     matrix[0][COLS - 1] = matrix[0][1] = 3. 3 > 1, so top = 1 and row 0 is ruled out.
    //     top > bot, so the code returns false. The real answer is true: 3 is matrix[0][1].
    //
    //   - More rows than columns (ROWS > COLS): ROWS - 1 is past the end of the row, so
    //     matrix[row][ROWS - 1] throws ArrayIndexOutOfBoundsException on the very first pass.
    //     matrix = [[1], [3]] crashes with "Index 1 out of bounds for length 1".
    //
    //   In short: it is right for every square matrix, crashes on every matrix with more rows
    //   than columns, and with more columns than rows it returns false wrongly exactly when
    //   target sits at column ROWS or later. It never returns true wrongly: true only comes
    //   from step 2 finding target itself.
    //
    // Why many tests still pass (including both LeetCode examples, which are 3 x 4):
    //   - Square matrices: ROWS - 1 == COLS - 1, so the check reads the real last value.
    //   - When target is not in the matrix, false is right anyway (LeetCode example 2, target 13).
    //   - When target sits at column ROWS - 1 or earlier, comparing with matrix[row][ROWS - 1]
    //     still keeps the right row (LeetCode example 1: target 3 is at column 1, and
    //     ROWS - 1 = 2). The same matrix with target 20 (column 3) fails (Test 5).
    //
    // THE FIX: compare with the row's last COLUMN:
    //     if (target > matrix[row][COLS - 1]) {
    // Then the row check always reads the row's real last value, for any matrix shape.
    // Time (fixed version): O(log m + log n) = O(log(m * n)) for m rows and n columns.
    // Space: O(1): only a few indexes are stored.
    // =================================================================================
    static class Solution {

        public boolean searchMatrix(int[][] matrix, int target) {
            System.out.println("Input: target = " + target + ", matrix:");
            printRows(matrix, -1, -1);

            // Java note: ROWS and COLS are kept as I wrote them. Java uses UPPER_SNAKE_CASE only for
            // static final constants, so local variables would usually be rows and cols.
            int ROWS = matrix.length, COLS = matrix[0].length;
            System.out.println("int ROWS = matrix.length, COLS = matrix[0].length");
            System.out.println("  ROWS = " + ROWS + ", COLS = " + COLS + " -> last row index ROWS - 1 = " + (ROWS - 1)
                    + ", last column index COLS - 1 = " + (COLS - 1));

            // ===== Step 1: binary search over the rows =====
            int top = 0, bot = ROWS - 1;
            System.out.println("\n*** Step 1: binary search over the rows to find the row that could hold "
                    + target + " ***");
            System.out.println("int top = 0, bot = ROWS - 1");
            System.out.println("  every row can still hold target: top = " + top + ", bot = " + bot);

            // Print-only: true when the row loop ends with break (a row was found), so the
            // "why the loop ended" line below prints only when the loop ended on top > bot.
            boolean brokeOut = false;

            while (top <= bot) {
                System.out.println("\n=== top = " + top + ", bot = " + bot + " ===");
                printRows(matrix, top, bot);

                int row = top + (bot - top) / 2;
                System.out.println("int row = top + (bot - top) / 2");
                System.out.println("  " + top + " + (" + bot + " - " + top + ") / 2 = " + top + " + " + (bot - top)
                        + " / 2 = " + top + " + " + ((bot - top) / 2) + " = " + row + " -> matrix[" + row + "] = "
                        + Arrays.toString(matrix[row]));

                // Print-only: what matrix[row][ROWS - 1] really reads, compared with the row's last value
                if (ROWS - 1 > COLS - 1) {
                    System.out.println("  BUG: ROWS - 1 = " + (ROWS - 1) + " is past the row's last index COLS - 1 = "
                            + (COLS - 1) + " -> matrix[row][ROWS - 1] throws ArrayIndexOutOfBoundsException");
                } else if (ROWS - 1 < COLS - 1) {
                    System.out.println("  BUG AHEAD: matrix[row][ROWS - 1] = matrix[" + row + "][" + (ROWS - 1) + "] = "
                            + matrix[row][ROWS - 1] + " is NOT the row's last value matrix[row][COLS - 1] = matrix["
                            + row + "][" + (COLS - 1) + "] = " + matrix[row][COLS - 1]);
                } else {
                    System.out.println("  OK: ROWS == COLS (square) -> matrix[row][ROWS - 1] = " + matrix[row][ROWS - 1]
                            + " is the row's last value");
                }

                // BUG: ROWS - 1 should be COLS - 1 (see THE FIX above). This reads the row's last value
                // only in a square matrix.
                if (target > matrix[row][ROWS - 1]) {
                    System.out.println("target > matrix[row][ROWS - 1]");
                    System.out.println("  " + target + " > " + matrix[row][ROWS - 1] + " (matrix[" + row + "][" + (ROWS - 1)
                            + "]) -> treated as \"target is in a lower row\" -> rule out rows " + top + ".." + row);
                    // Print-only: is ruling out this row actually right?
                    if (target <= matrix[row][COLS - 1]) {
                        System.out.println("  WRONG: " + target + " <= " + matrix[row][COLS - 1]
                                + " (the row's real last value) -> row " + row + " can still hold target, but it is ruled out");
                    } else {
                        System.out.println("  OK: " + target + " > " + matrix[row][COLS - 1]
                                + " (the row's real last value) too -> ruling out rows " + top + ".." + row + " is right");
                    }
                    // Print-only: top before the move, to show before -> after
                    int prevTop = top;
                    top = row + 1;
                    System.out.println("top = row + 1");
                    System.out.println("  top: " + prevTop + " -> " + top + ", bot = " + bot);
                } else if (target < matrix[row][0]) {
                    System.out.println("target < matrix[row][0]");
                    System.out.println("  " + target + " < " + matrix[row][0] + " (first value of row " + row
                            + ") -> target is in a higher row -> rule out rows " + row + ".." + bot);
                    // Print-only: bot before the move, to show before -> after
                    int prevBot = bot;
                    bot = row - 1;
                    System.out.println("bot = row - 1");
                    System.out.println("  bot: " + prevBot + " -> " + bot + ", top = " + top);
                } else {
                    System.out.println("matrix[row][0] <= target && target <= matrix[row][ROWS - 1]");
                    System.out.println("  " + matrix[row][0] + " <= " + target + " <= " + matrix[row][ROWS - 1]
                            + " -> row " + row + " can hold target -> stop searching rows");
                    brokeOut = true;
                    System.out.println("break");
                    System.out.println("  top = " + top + ", bot = " + bot + " stay as they are, so row "
                            + row + " can be found again from them");
                    break;
                }

                System.out.println("End of this pass: top = " + top + ", bot = " + bot);
            }

            // Print-only: explain why the row loop ended
            if (brokeOut) {
                System.out.println("\nthe row loop ended with break -> a row was found");
            } else {
                System.out.println("\ntop > bot");
                System.out.println("  top = " + top + ", bot = " + bot + " -> every row is ruled out");
            }

            if (top > bot) {
                System.out.println("top > bot");
                System.out.println("  " + top + " > " + bot + " -> no row can hold target");
                System.out.println("return false");
                // Print-only: check the answer against where target really is
                String where = positionOf(matrix, target);
                if (!where.isEmpty()) {
                    System.out.println("  WRONG: returns false, but target " + target + " is at " + where
                            + " (its row was ruled out by the matrix[row][ROWS - 1] check)");
                } else {
                    System.out.println("  OK: target " + target + " is not in the matrix");
                }
                System.out.println("\nFinal result: false (what this wrong attempt returns)");
                return false;
            } else {
                // Print-only: explain why there is no early return
                System.out.println("top <= bot");
                System.out.println("  " + top + " <= " + bot + " -> go on to search inside the row");
            }

            // Original-code quirk: row is computed again here instead of being kept from the loop.
            // This is still correct: the loop only gets here by break, and break leaves top and bot
            // unchanged, so the same formula gives the same row. (In Java the loop's row is out of
            // scope here, so this declares a new row variable.)
            // Usual interview form (keep row from the loop):
            //     int row = 0;
            //     while (top <= bot) {
            //         row = top + (bot - top) / 2;
            //         ...
            //     }
            int row = top + (bot - top) / 2;
            System.out.println("int row = top + (bot - top) / 2");
            System.out.println("  " + top + " + (" + bot + " - " + top + ") / 2 = " + top + " + " + (bot - top)
                    + " / 2 = " + top + " + " + ((bot - top) / 2) + " = " + row + " -> the same row the loop stopped at");

            // ===== Step 2: binary search inside matrix[row] (LeetCode 704) =====
            // Print-only: index-labelled view of the row so l, r and m can be read off directly
            String rowWithIndex = indexedView(matrix[row]);

            int l = 0, r = COLS - 1;
            System.out.println("\n*** Step 2: binary search inside row " + row + " = " + Arrays.toString(matrix[row])
                    + " ***");
            System.out.println("int l = 0, r = COLS - 1");
            System.out.println("  search range is the whole row: l = " + l + ", r = " + r);

            while (l <= r) {
                System.out.println("\n=== l = " + l + " (matrix[row][l] = " + matrix[row][l] + "), r = " + r
                        + " (matrix[row][r] = " + matrix[row][r] + ") ===");
                System.out.println("matrix[" + row + "] with index: " + rowWithIndex);
                // Java note: Arrays.copyOfRange(arr, l, r + 1) copies indexes l..r.
                System.out.println("  search range matrix[" + row + "][" + l + ".." + r + "] = "
                        + Arrays.toString(Arrays.copyOfRange(matrix[row], l, r + 1)));

                int m = l + (r - l) / 2;
                System.out.println("int m = l + (r - l) / 2");
                System.out.println("  " + l + " + (" + r + " - " + l + ") / 2 = " + l + " + " + (r - l) + " / 2 = "
                        + l + " + " + ((r - l) / 2) + " = " + m + " -> matrix[row][m] = " + matrix[row][m]);

                if (target > matrix[row][m]) {
                    System.out.println("target > matrix[row][m]");
                    System.out.println("  " + target + " > " + matrix[row][m]
                            + " -> target can only be right of m -> drop m and everything left of it");
                    // Print-only: l before the move, to show before -> after
                    int prevL = l;
                    l = m + 1;
                    System.out.println("l = m + 1");
                    System.out.println("  l: " + prevL + " -> " + l + ", r = " + r);
                } else if (target < matrix[row][m]) {
                    System.out.println("target < matrix[row][m]");
                    System.out.println("  " + target + " < " + matrix[row][m]
                            + " -> target can only be left of m -> drop m and everything right of it");
                    // Print-only: r before the move, to show before -> after
                    int prevR = r;
                    r = m - 1;
                    System.out.println("r = m - 1");
                    System.out.println("  r: " + prevR + " -> " + r + ", l = " + l);
                } else {
                    System.out.println("target == matrix[row][m]");
                    System.out.println("  " + target + " == matrix[" + row + "][" + m + "] -> found target");
                    System.out.println("return true");
                    System.out.println("\nFinal result: true (what this wrong attempt returns)");
                    return true;
                }

                System.out.println("End of this pass: l = " + l + ", r = " + r + ", search range = "
                        + Arrays.toString(Arrays.copyOfRange(matrix[row], l, r + 1)));
            }

            // Print-only: explain why the column loop ended
            System.out.println("\nl > r");
            System.out.println("  l = " + l + ", r = " + r + " -> the pointers crossed -> target " + target
                    + " is not in row " + row);
            System.out.println("return false");
            // Print-only: check the answer against where target really is
            String where = positionOf(matrix, target);
            if (!where.isEmpty()) {
                System.out.println("  WRONG: returns false, but target " + target + " is at " + where);
            } else {
                System.out.println("  OK: target " + target + " is not in the matrix");
            }

            System.out.println("\nFinal result: false (what this wrong attempt returns)");
            return false;
        }
    }

    /*
    // Java Solution
    class Solution {
        public boolean searchMatrix(int[][] matrix, int target) {
            int ROWS = matrix.length, COLS = matrix[0].length;
            int top = 0, bot = ROWS - 1;
            while (top <= bot) {
                int row = top + (bot - top) / 2;
                if (target > matrix[row][ROWS - 1]) {
                    top = row + 1;
                } else if (target < matrix[row][0]) {
                    bot = row - 1;
                } else {
                    break;
                }
            }
            if (top > bot) {
                return false;
            }
            int row = top + (bot - top) / 2;
            int l = 0, r = COLS - 1;
            while (l <= r) {
                int m = l + (r - l) / 2;
                if (target > matrix[row][m]) {
                    l = m + 1;
                } else if (target < matrix[row][m]) {
                    r = m - 1;
                } else {
                    return true;
                }
            }
            return false;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def searchMatrix(self, matrix: List[List[int]], target: int) -> bool:
            ROWS, COLS = len(matrix), len(matrix[0])
            top, bot = 0, ROWS - 1
            while top <= bot:
                row = top + (bot - top) // 2
                if target > matrix[row][ROWS - 1]:
                    top = row + 1
                elif target < matrix[row][0]:
                    bot = row - 1
                else:
                    break
            if top > bot:
                return False
            row = top + (bot - top) // 2
            l, r = 0, COLS - 1
            while l <= r:
                m = l + (r - l) // 2
                if target > matrix[row][m]:
                    l = m + 1
                elif target < matrix[row][m]:
                    r = m - 1
                else:
                    return True
            return False
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 1 (the bug), 2 (every step-1 branch), 5, 6 (crash), 3, 4, 10, 11, 8, 9, 7, 12 <<<

        // Best test to start with: the smallest input that gives a wrong answer (1 row, 2 columns).
        // At row 0, matrix[0][ROWS - 1] = matrix[0][0] = 1 is read instead of the last value 3, so
        // 3 > 1 rules out the only row (WRONG), top > bot, and false is returned.
        // Test 1 hits: BUG AHEAD, target > matrix[row][ROWS - 1] with a WRONG rule-out, the row loop
        // ending on top > bot, and the top > bot return with WRONG.
        // Not reached here: target < matrix[row][0] and an OK rule-out (Test 2), break and step 2
        // (Tests 3 and 4), the crash (Test 6), and the square-matrix OK line (Test 8).
        int[][] matrix1 = {{1, 3}};
        int target1 = 3;
        System.out.println("Test 1: " + solution.searchMatrix(matrix1, target1));    // false  (WRONG: correct is true, 3 is matrix[0][1])
        System.out.println("-----------------");

        // // Every step-1 branch in the smallest failing matrix (4 x 5): at row 1, 29 > matrix[1][3] = 17
        // // and also > the last value 19 (OK rule-out); at row 2, 29 > matrix[2][3] = 27 but 29 <= the last
        // // value 29 (WRONG rule-out); at row 3, 29 < 31 moves bot up; then top > bot returns false.
        // int[][] matrix2 = {
        //         {1, 3, 5, 7, 9},
        //         {11, 13, 15, 17, 19},
        //         {21, 23, 25, 27, 29},
        //         {31, 33, 35, 37, 39}
        // };
        // int target2 = 29;
        // System.out.println("Test 2: " + solution.searchMatrix(matrix2, target2));    // false  (WRONG: correct is true, 29 is matrix[2][4])
        // System.out.println("-----------------");

        // // LeetCode example 1 PASSES: 3 is at column 1, before column ROWS - 1 = 2, so the
        // // middle value matrix[row][2] still keeps the right row
        // int[][] matrix3 = {{1, 3, 5, 7}, {10, 11, 16, 20}, {23, 30, 34, 60}};
        // int target3 = 3;
        // System.out.println("Test 3: " + solution.searchMatrix(matrix3, target3));    // true  (correct)
        // System.out.println("-----------------");

        // // LeetCode example 2 PASSES: 13 is not in the matrix, so false is right; step 2 runs and
        // // its loop ends on l > r
        // int[][] matrix4 = {{1, 3, 5, 7}, {10, 11, 16, 20}, {23, 30, 34, 60}};
        // int target4 = 13;
        // System.out.println("Test 4: " + solution.searchMatrix(matrix4, target4));    // false  (correct)
        // System.out.println("-----------------");

        // // The LeetCode example matrix with a target at column 3 FAILS: at row 1, 20 > matrix[1][2] = 16,
        // // so row 1 = [10, 11, 16, 20] is ruled out even though 20 is its last value
        // int[][] matrix5 = {{1, 3, 5, 7}, {10, 11, 16, 20}, {23, 30, 34, 60}};
        // int target5 = 20;
        // System.out.println("Test 5: " + solution.searchMatrix(matrix5, target5));    // false  (WRONG: correct is true, 20 is matrix[1][3])
        // System.out.println("-----------------");

        // // More rows than columns CRASHES on the first pass: ROWS - 1 = 1, but each row has only index 0.
        // // The BUG line prints just before the exception.
        // int[][] matrix6 = {{1}, {3}};
        // int target6 = 3;
        // System.out.println("Test 6: " + solution.searchMatrix(matrix6, target6));    // throws ArrayIndexOutOfBoundsException: Index 1 out of bounds for length 1  (WRONG: correct is true)
        // System.out.println("-----------------");

        // // Crashes even when the answer is false: the bad index is read before target matters
        // int[][] matrix7 = {{1}, {3}};
        // int target7 = 2;
        // System.out.println("Test 7: " + solution.searchMatrix(matrix7, target7));    // throws ArrayIndexOutOfBoundsException: Index 1 out of bounds for length 1  (WRONG: correct is false)
        // System.out.println("-----------------");

        // // Square matrix PASSES: ROWS - 1 == COLS - 1, so the check reads the real last value
        // int[][] matrix8 = {{1, 3}, {5, 7}};
        // int target8 = 7;
        // System.out.println("Test 8: " + solution.searchMatrix(matrix8, target8));    // true  (correct)
        // System.out.println("-----------------");

        // // Single cell (1 x 1, square) PASSES
        // int[][] matrix9 = {{5}};
        // int target9 = 5;
        // System.out.println("Test 9: " + solution.searchMatrix(matrix9, target9));    // true  (correct)
        // System.out.println("-----------------");

        // // Single row FAILS for any target after the first value: ROWS - 1 = 0, so the check
        // // compares with the row's FIRST value
        // int[][] matrix10 = {{1, 3, 5, 7, 9}};
        // int target10 = 9;
        // System.out.println("Test 10: " + solution.searchMatrix(matrix10, target10));    // false  (WRONG: correct is true, 9 is matrix[0][4])
        // System.out.println("-----------------");

        // // Single row PASSES when target is the first value (column 0 = ROWS - 1)
        // int[][] matrix11 = {{1, 3, 5, 7, 9}};
        // int target11 = 1;
        // System.out.println("Test 11: " + solution.searchMatrix(matrix11, target11));    // true  (correct)
        // System.out.println("-----------------");

        // // Longer input (2 x 6) that FAILS: 15 is the last value of row 1, far past column ROWS - 1 = 1
        // int[][] matrix12 = {{1, 2, 3, 4, 5, 6}, {10, 11, 12, 13, 14, 15}};
        // int target12 = 15;
        // System.out.println("Test 12: " + solution.searchMatrix(matrix12, target12));    // false  (WRONG: correct is true, 15 is matrix[1][5])
        // System.out.println("-----------------");
    }
}
