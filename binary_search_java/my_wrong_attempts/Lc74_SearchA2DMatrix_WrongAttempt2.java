// Run: java Lc74_SearchA2DMatrix_WrongAttempt2.java

import java.util.*;

public class Lc74_SearchA2DMatrix_WrongAttempt2 {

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
    // LeetCode's failing case: matrix = [[1]], target = 1 -> output false, expected true.
    //
    // Pattern I was going for: Binary Search, done twice (the same plan as
    // binary_search_java/Lc74_SearchA2DMatrix.java).
    //  1. Binary search over the ROWS to find the only row that could hold target. (This part
    //     is correct.)
    //  2. Binary search inside that row (LeetCode 704).
    //
    // THE BUG: step 2 loops while (l < r) instead of while (l <= r).
    //   l <= r means "the range matrix[row][l..r] still has at least one value". l < r means
    //   "at least TWO values". So when the range shrinks to ONE value (l == r), the loop stops
    //   without checking it, and that value may be target.
    //
    //     matrix = [[1]], target = 1. Step 1 keeps row 0 (1 <= 1 <= 1) and breaks.
    //     Step 2: l = 0, r = cols - 1 = 0. l < r is 0 < 0 -> false, so the loop never runs.
    //     The one value matrix[0][0] = 1 is never compared with target, and false is returned.
    //     The real answer is true.
    //
    //   Two results of this:
    //   - A row with one column (any single-column matrix): l == r from the start, so step 2
    //     never runs and every target that is in the matrix is missed.
    //   - The LAST column is never read: while l < r, m = l + (r - l) / 2 is always less than r,
    //     and r starts at the last column and only moves left. So a target in the last column of
    //     its row is always missed.
    //
    //   In short: it returns false wrongly exactly when target is the last value left in the
    //   range (the pass with l == r that a correct search would still run). It never returns
    //   true wrongly: true only comes from finding target itself.
    //
    // Why many tests still pass (including both LeetCode examples):
    //   - When target is hit as matrix[row][m] while two or more values are left, true is
    //     returned before the range shrinks (LeetCode example 1: 3 is found at m = 1 with l = 0, r = 3).
    //   - When target is not in the matrix, false is right anyway (LeetCode example 2, target 13).
    //   The same LeetCode matrix with target 7 or 20 (last column) fails (Tests 5 and 6).
    //
    // THE FIX: let the loop run while one value is left:
    //     while (l <= r) {
    // Then the last value of the range is compared too, and the last column can be reached.
    // Time (fixed version): O(log m + log n) = O(log(m * n)) for m rows and n columns.
    // Space: O(1): only a few indexes are stored.
    // =================================================================================
    static class Solution {

        public boolean searchMatrix(int[][] matrix, int target) {
            System.out.println("Input: target = " + target + ", matrix:");
            printRows(matrix, -1, -1);

            int rows = matrix.length, cols = matrix[0].length;
            System.out.println("int rows = matrix.length, cols = matrix[0].length");
            System.out.println("  rows = " + rows + ", cols = " + cols);

            // ===== Step 1: binary search over the rows (correct) =====
            int top = 0, bot = rows - 1;
            System.out.println("\n*** Step 1: binary search over the rows to find the row that could hold "
                    + target + " ***");
            System.out.println("int top = 0, bot = rows - 1");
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
                        + Arrays.toString(matrix[row]) + " (first " + matrix[row][0] + ", last "
                        + matrix[row][cols - 1] + ")");

                if (target > matrix[row][cols - 1]) {
                    System.out.println("target > matrix[row][cols - 1]");
                    System.out.println("  " + target + " > " + matrix[row][cols - 1] + " (last value of row " + row
                            + ") -> target is in a lower row -> rule out rows " + top + ".." + row);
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
                    System.out.println("matrix[row][0] <= target && target <= matrix[row][cols - 1]");
                    System.out.println("  " + matrix[row][0] + " <= " + target + " <= " + matrix[row][cols - 1]
                            + " -> row " + row + " is the only row that can hold target -> stop searching rows");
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
                    System.out.println("  WRONG: returns false, but target " + target + " is at " + where);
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

            // ===== Step 2: binary search inside matrix[row] =====
            // Print-only: index-labelled view of the row so l, r and m can be read off directly
            String rowWithIndex = indexedView(matrix[row]);

            int l = 0, r = cols - 1;
            System.out.println("\n*** Step 2: binary search inside row " + row + " = " + Arrays.toString(matrix[row])
                    + " ***");
            System.out.println("int l = 0, r = cols - 1");
            System.out.println("  search range is the whole row: l = " + l + ", r = " + r);

            // BUG: l < r stops as soon as the range has only one value left (l == r), without
            // checking it. The usual form is while (l <= r) (see THE FIX above).
            while (l < r) {
                System.out.println("\n=== l = " + l + " (matrix[row][l] = " + matrix[row][l] + "), r = " + r
                        + " (matrix[row][r] = " + matrix[row][r] + ") ===");
                System.out.println("matrix[" + row + "] with index: " + rowWithIndex);
                // Java note: Arrays.copyOfRange(arr, l, r + 1) copies indexes l..r.
                System.out.println("  search range matrix[" + row + "][" + l + ".." + r + "] = "
                        + Arrays.toString(Arrays.copyOfRange(matrix[row], l, r + 1)));

                int m = l + (r - l) / 2;
                System.out.println("int m = l + (r - l) / 2");
                System.out.println("  " + l + " + (" + r + " - " + l + ") / 2 = " + l + " + " + (r - l) + " / 2 = "
                        + l + " + " + ((r - l) / 2) + " = " + m + " -> matrix[row][m] = " + matrix[row][m]
                        + "   (m < r = " + r + ": while l < r, m never reaches r)");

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

            // Print-only: explain why the column loop ended (or never started), and what it left unchecked
            System.out.println("\nl >= r");
            if (l == r) {
                System.out.println("  l = r = " + l + " -> ONE value is still in the range: matrix[" + row + "][" + l + "] = "
                        + matrix[row][l]);
                System.out.println("  BUG: l < r is false here, so the loop stops without comparing it"
                        + " (while (l <= r) would run one more pass)");
                if (matrix[row][l] == target) {
                    System.out.println("  it IS target (" + matrix[row][l] + " == " + target + ") -> this is where true is lost");
                } else {
                    System.out.println("  it is not target (" + matrix[row][l] + " != " + target + ") -> false is right anyway");
                }
            } else {
                System.out.println("  l = " + l + " > r = " + r + " -> the range is empty -> nothing was left unchecked");
            }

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
            int rows = matrix.length, cols = matrix[0].length;
            int top = 0, bot = rows - 1;
            while (top <= bot) {
                int row = top + (bot - top) / 2;
                if (target > matrix[row][cols - 1]) {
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
            int l = 0, r = cols - 1;
            while (l < r) {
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
            rows, cols = len(matrix), len(matrix[0])
            top, bot = 0, rows - 1
            while top <= bot:
                row = top + (bot - top) // 2
                if target > matrix[row][cols - 1]:
                    top = row + 1
                elif target < matrix[row][0]:
                    bot = row - 1
                else:
                    break
            if top > bot:
                return False
            row = top + (bot - top) // 2
            l, r = 0, cols - 1
            while l < r:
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
        // >>> SUGGESTED ORDER: 1 (the bug), 9, 2 (every branch), 5, 6 (last column), 7 (single column), 3, 4, 12, 8, 10, 11 <<<

        // Best test to start with: LeetCode's failing case, the smallest input there is.
        // Step 1 keeps row 0 and breaks; in step 2, l = r = 0, so l < r is false and the loop never
        // runs: matrix[0][0] = 1 is never compared with target.
        // Test 1 hits: break, top <= bot, the column loop never starting, l == r with the unchecked
        // value being target (BUG), and the final WRONG check.
        // Not reached here: the row moves and the column moves (Test 2), found (Test 3), the column
        // loop ending on l > r (Test 4), the top > bot return (Test 10), and l == r with the unchecked
        // value NOT being target (Test 12).
        int[][] matrix1 = {{1}};
        int target1 = 1;
        System.out.println("Test 1: " + solution.searchMatrix(matrix1, target1));    // false  (WRONG: correct is true, 1 is matrix[0][0])
        System.out.println("-----------------");

        // // Every branch that can lead to the bug, in the smallest such matrix (5 x 5, the same input as
        // // Test 1 of Lc74_SearchA2DMatrix.java): step 1 moves bot (row 2), then top (row 0), then breaks
        // // (row 1); step 2 moves r (m = 2), then l (m = 0), then stops at l = r = 1 with 13 unchecked.
        // // The correct solution finds 13 on exactly that skipped pass.
        // int[][] matrix2 = {
        //         {1, 3, 5, 7, 9},
        //         {11, 13, 15, 17, 19},
        //         {21, 23, 25, 27, 29},
        //         {31, 33, 35, 37, 39},
        //         {41, 43, 45, 47, 49}
        // };
        // int target2 = 13;
        // System.out.println("Test 2: " + solution.searchMatrix(matrix2, target2));    // false  (WRONG: correct is true, 13 is matrix[1][1])
        // System.out.println("-----------------");

        // // LeetCode example 1 PASSES: 3 is hit as matrix[0][m] at m = 1 while l = 0, r = 3,
        // // before the range shrinks to one value
        // int[][] matrix3 = {{1, 3, 5, 7}, {10, 11, 16, 20}, {23, 30, 34, 60}};
        // int target3 = 3;
        // System.out.println("Test 3: " + solution.searchMatrix(matrix3, target3));    // true  (correct)
        // System.out.println("-----------------");

        // // LeetCode example 2 PASSES: 13 is not in the matrix; the column loop ends on l > r, so
        // // nothing is left unchecked
        // int[][] matrix4 = {{1, 3, 5, 7}, {10, 11, 16, 20}, {23, 30, 34, 60}};
        // int target4 = 13;
        // System.out.println("Test 4: " + solution.searchMatrix(matrix4, target4));    // false  (correct)
        // System.out.println("-----------------");

        // // The LeetCode example matrix with target in the LAST column FAILS: l moves right until
        // // l = r = 3, and matrix[1][3] = 20 is never compared
        // int[][] matrix5 = {{1, 3, 5, 7}, {10, 11, 16, 20}, {23, 30, 34, 60}};
        // int target5 = 20;
        // System.out.println("Test 5: " + solution.searchMatrix(matrix5, target5));    // false  (WRONG: correct is true, 20 is matrix[1][3])
        // System.out.println("-----------------");

        // // Same in row 0: 7 is the last value of row 0
        // int[][] matrix6 = {{1, 3, 5, 7}, {10, 11, 16, 20}, {23, 30, 34, 60}};
        // int target6 = 7;
        // System.out.println("Test 6: " + solution.searchMatrix(matrix6, target6));    // false  (WRONG: correct is true, 7 is matrix[0][3])
        // System.out.println("-----------------");

        // // Single column FAILS for every target in it: l = r = 0 from the start, so step 2 never runs
        // int[][] matrix7 = {{1}, {3}, {5}};
        // int target7 = 3;
        // System.out.println("Test 7: " + solution.searchMatrix(matrix7, target7));    // false  (WRONG: correct is true, 3 is matrix[1][0])
        // System.out.println("-----------------");

        // // Two values PASSES when target is the first one: m = 0 hits it while l = 0, r = 1
        // int[][] matrix8 = {{1, 3}};
        // int target8 = 1;
        // System.out.println("Test 8: " + solution.searchMatrix(matrix8, target8));    // true  (correct)
        // System.out.println("-----------------");

        // // Two values FAILS when target is the second one: l moves to 1, then l = r = 1 stops the loop
        // int[][] matrix9 = {{1, 3}};
        // int target9 = 3;
        // System.out.println("Test 9: " + solution.searchMatrix(matrix9, target9));    // false  (WRONG: correct is true, 3 is matrix[0][1])
        // System.out.println("-----------------");

        // // Target not in the matrix PASSES: step 1 rules out the only row (top > bot return)
        // int[][] matrix10 = {{5}};
        // int target10 = 1;
        // System.out.println("Test 10: " + solution.searchMatrix(matrix10, target10));    // false  (correct)
        // System.out.println("-----------------");

        // // Longer row that FAILS: l moves right (m = 3), then r moves left (m = 5), until l = r = 4 with 9 unchecked
        // int[][] matrix11 = {{1, 3, 5, 7, 9, 11, 13}};
        // int target11 = 9;
        // System.out.println("Test 11: " + solution.searchMatrix(matrix11, target11));    // false  (WRONG: correct is true, 9 is matrix[0][4])
        // System.out.println("-----------------");

        // // The loop stops at l == r, but the unchecked value is NOT target, so false is right anyway:
        // // l moves to 1, and matrix[0][1] = 3 != 2 is left unchecked
        // int[][] matrix12 = {{1, 3}};
        // int target12 = 2;
        // System.out.println("Test 12: " + solution.searchMatrix(matrix12, target12));    // false  (correct)
        // System.out.println("-----------------");
    }
}
