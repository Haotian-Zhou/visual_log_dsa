// Run: java Lc74_SearchA2DMatrix.java

import java.util.*;

public class Lc74_SearchA2DMatrix {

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

    // Print-only helper: prints the matrix one row per line, marking top, bot and row, and the
    // rows that are already ruled out, e.g.
    //   row 0: [1, 3, 5, 7]       (ruled out)
    //   row 1: [10, 11, 16, 20]   <- top, row
    //   row 2: [23, 30, 34, 60]   <- bot
    // Pass row = -1 when no middle row has been picked yet, and top = bot = row = -1 to print the
    // matrix with no marks (before the search starts).
    // It does NOT take part in the solution logic; it only displays the state.
    private static void printRows(int[][] matrix, int top, int bot, int row) {
        for (int i = 0; i < matrix.length; i++) {
            List<String> marks = new ArrayList<>();
            if (i == top) {
                marks.add("top");
            }
            if (i == bot) {
                marks.add("bot");
            }
            if (i == row) {
                marks.add("row");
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

    // LeetCode 74. Search a 2D Matrix
    // Each row is sorted, and each row's first value is greater than the previous row's last value.
    // Return true if target is in the matrix.
    static class Solution {

        // Classic algorithm: Binary Search, done twice.
        // Main idea: read row by row, the matrix is one long sorted list. So:
        //  1. Binary search over the ROWS to find the only row whose range
        //     matrix[row][0] .. matrix[row][cols - 1] could hold target.
        //     - target > the row's last value  -> target is in a lower row  -> top = row + 1
        //     - target < the row's first value -> target is in a higher row -> bot = row - 1
        //     - otherwise the row's range holds target's value -> stop (break)
        //  2. Binary search inside that ROW, exactly like LeetCode 704 (Binary Search).
        // Why it works: the rows are in order (each row starts after the previous one ends), so
        // comparing target with one row's first and last values rules out half of the rows.
        // This problem is LeetCode 704 used twice: once on the rows, once on the found row.
        // Time: O(log m + log n) = O(log(m * n)) for m rows and n columns: each search halves its range.
        // Space: O(1): only a few indexes are stored.
        public boolean searchMatrix(int[][] matrix, int target) {
            System.out.println("Input: target = " + target + ", matrix:");
            printRows(matrix, -1, -1, -1);

            // Python: ROWS, COLS = len(matrix), len(matrix[0])
            // Java note: Java uses UPPER_SNAKE_CASE only for static final constants, so the local
            // variables ROWS and COLS become rows and cols.
            int rows = matrix.length;
            int cols = matrix[0].length;
            System.out.println("int rows = matrix.length, int cols = matrix[0].length");
            System.out.println("  rows = " + rows + ", cols = " + cols);

            // ===== Step 1: binary search over the rows =====
            // Python: top, bot = 0, ROWS - 1
            int top = 0;
            int bot = rows - 1;
            System.out.println("\n*** Step 1: binary search over the rows to find the row that could hold "
                    + target + " ***");
            System.out.println("int top = 0, int bot = rows - 1");
            System.out.println("  every row can still hold target: top = " + top + ", bot = " + bot);

            // Print-only: true when the row loop ends with break (a row was found), so the
            // "why the loop ended" line below prints only when the loop ended on top > bot.
            boolean brokeOut = false;

            while (top <= bot) {
                System.out.println("\n=== top = " + top + ", bot = " + bot + " ===");
                printRows(matrix, top, bot, -1);

                // Python: row = (top + bot) // 2
                // Java note: written in the overflow-safe form top + (bot - top) / 2 (the usual Java
                // habit; see LeetCode 704). It gives the same row as (top + bot) / 2 here: the
                // matrix has at most 100 rows, so top + bot cannot overflow anyway.
                int row = top + (bot - top) / 2;
                System.out.println("int row = top + (bot - top) / 2");
                System.out.println("  " + top + " + (" + bot + " - " + top + ") / 2 = " + top + " + " + (bot - top)
                        + " / 2 = " + top + " + " + ((bot - top) / 2) + " = " + row + " -> matrix[" + row + "] = "
                        + Arrays.toString(matrix[row]) + " (first " + matrix[row][0] + ", last "
                        + matrix[row][cols - 1] + ")");

                // Python: if target > matrix[row][-1]:
                // Java note: Java has no negative indexes; matrix[row][cols - 1] is the row's last value
                // (matrix[row].length - 1 also works, since every row has cols values).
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
                System.out.println("  top = " + top + ", bot = " + bot + " -> every row is ruled out -> target " + target
                        + " falls between two rows (or outside the whole matrix)");
            }

            // No row's range holds target's value, so target is not in the matrix.
            // Python: if not (top <= bot):
            // (Same as top > bot; kept in the original's form.)
            if (!(top <= bot)) {
                System.out.println("!(top <= bot)");
                System.out.println("  " + top + " > " + bot + " -> no row can hold target");
                System.out.println("return false");
                System.out.println("\nFinal result: false (target " + target + " is not in the matrix)");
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
            // Python: row = (top + bot) // 2
            int row = top + (bot - top) / 2;
            System.out.println("int row = top + (bot - top) / 2");
            System.out.println("  " + top + " + (" + bot + " - " + top + ") / 2 = " + top + " + " + (bot - top)
                    + " / 2 = " + top + " + " + ((bot - top) / 2) + " = " + row + " -> the same row the loop stopped at");

            // ===== Step 2: binary search inside matrix[row] (LeetCode 704) =====
            // Print-only: index-labelled view of the row so l, r and m can be read off directly
            String rowWithIndex = indexedView(matrix[row]);

            // Python: l, r = 0, COLS - 1
            int l = 0;
            int r = cols - 1;
            System.out.println("\n*** Step 2: binary search inside row " + row + " = " + Arrays.toString(matrix[row])
                    + " ***");
            System.out.println("int l = 0, int r = cols - 1");
            System.out.println("  search range is the whole row: l = " + l + ", r = " + r);

            while (l <= r) {
                System.out.println("\n=== l = " + l + " (matrix[row][l] = " + matrix[row][l] + "), r = " + r
                        + " (matrix[row][r] = " + matrix[row][r] + ") ===");
                System.out.println("matrix[" + row + "] with index: " + rowWithIndex);
                // Python: matrix[row][l:r + 1]
                // Java note: Arrays.copyOfRange(arr, l, r + 1) copies indexes l..r, like Python's slice.
                System.out.println("  search range matrix[" + row + "][" + l + ".." + r + "] = "
                        + Arrays.toString(Arrays.copyOfRange(matrix[row], l, r + 1)));

                // Python: m = (l + r) // 2
                // Java note: written in the overflow-safe form l + (r - l) / 2, as in LeetCode 704.
                // / runs before +, so no extra parentheses are needed.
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
                    System.out.println("\nFinal result: true (target " + target + " is at matrix[" + row + "][" + m + "])");
                    return true;
                }

                // Python: matrix[row][l:r + 1]
                System.out.println("End of this pass: l = " + l + ", r = " + r + ", search range = "
                        + Arrays.toString(Arrays.copyOfRange(matrix[row], l, r + 1)));
            }

            // Print-only: explain why the column loop ended
            System.out.println("\nl > r");
            System.out.println("  l = " + l + ", r = " + r + " -> the pointers crossed -> target " + target
                    + " is not in row " + row);

            System.out.println("\nFinal result: false (target " + target + " is not in the matrix)");
            return false;
        }
    }

    /*
    // Java Solution
    class Solution {
        public boolean searchMatrix(int[][] matrix, int target) {
            int rows = matrix.length;
            int cols = matrix[0].length;

            int top = 0;
            int bot = rows - 1;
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

            if (!(top <= bot)) {
                return false;
            }
            int row = top + (bot - top) / 2;
            int l = 0;
            int r = cols - 1;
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
                row = (top + bot) // 2
                if target > matrix[row][-1]:
                    top = row + 1
                elif target < matrix[row][0]:
                    bot = row - 1
                else:
                    break

            if not (top <= bot):
                return False
            row = (top + bot) // 2
            l, r = 0, COLS - 1
            while l <= r:
                m = (l + r) // 2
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
        // >>> SUGGESTED ORDER: 4 (no row can hold target), 1, 2, 3, 11, 5, 6, 9, 10, 7, 8, 12 <<<

        // Test 1 hits every branch that can reach true, in the smallest matrix that has them all (5 x 5):
        // Step 1: target < matrix[row][0] (row 2), target > matrix[row][cols - 1] (row 0), break (row 1).
        // Step 2: target < matrix[row][m] (m = 2), target > matrix[row][m] (m = 0), found (m = 1).
        // Not reached here: the row loop ending on top > bot with return false (Test 4), and the
        // column loop ending on l > r with return false (Test 3). Neither can happen in a run
        // that returns true.
        int[][] matrix1 = {
                {1, 3, 5, 7, 9},
                {11, 13, 15, 17, 19},
                {21, 23, 25, 27, 29},
                {31, 33, 35, 37, 39},
                {41, 43, 45, 47, 49}
        };
        int target1 = 13;
        System.out.println("Test 1: " + solution.searchMatrix(matrix1, target1));    // true
        System.out.println("-----------------");

        // // LeetCode example 1: row 0 is found after one bot move, then 3 is found inside it
        // int[][] matrix2 = {{1, 3, 5, 7}, {10, 11, 16, 20}, {23, 30, 34, 60}};
        // int target2 = 3;
        // System.out.println("Test 2: " + solution.searchMatrix(matrix2, target2));    // true
        // System.out.println("-----------------");

        // // LeetCode example 2: row 1 = [10, 11, 16, 20] can hold 13, but 13 is not in it ->
        // // the column loop ends on l > r
        // int[][] matrix3 = {{1, 3, 5, 7}, {10, 11, 16, 20}, {23, 30, 34, 60}};
        // int target3 = 13;
        // System.out.println("Test 3: " + solution.searchMatrix(matrix3, target3));    // false
        // System.out.println("-----------------");

        // // Best test to start with: the smallest input where NO row can hold target. 4 is after
        // // row 0's last value (3) and before row 1's first value (5): top moves down, bot moves up,
        // // the row loop ends on top > bot, and !(top <= bot) returns false before step 2.
        // int[][] matrix4 = {{1, 3}, {5, 7}};
        // int target4 = 4;
        // System.out.println("Test 4: " + solution.searchMatrix(matrix4, target4));    // false
        // System.out.println("-----------------");

        // // Target smaller than every value: only bot moves, until bot = -1
        // int[][] matrix5 = {{1, 3, 5, 7}, {10, 11, 16, 20}, {23, 30, 34, 60}};
        // int target5 = 0;
        // System.out.println("Test 5: " + solution.searchMatrix(matrix5, target5));    // false
        // System.out.println("-----------------");

        // // Target larger than every value: only top moves, until top = rows
        // int[][] matrix6 = {{1, 3, 5, 7}, {10, 11, 16, 20}, {23, 30, 34, 60}};
        // int target6 = 61;
        // System.out.println("Test 6: " + solution.searchMatrix(matrix6, target6));    // false
        // System.out.println("-----------------");

        // // Single cell, found
        // int[][] matrix7 = {{5}};
        // int target7 = 5;
        // System.out.println("Test 7: " + solution.searchMatrix(matrix7, target7));    // true
        // System.out.println("-----------------");

        // // Single cell, not found: bot = -1 right away
        // int[][] matrix8 = {{5}};
        // int target8 = 1;
        // System.out.println("Test 8: " + solution.searchMatrix(matrix8, target8));    // false
        // System.out.println("-----------------");

        // // Single row: step 1 breaks on the first pass, all the work is in step 2
        // int[][] matrix9 = {{1, 3, 5, 7, 9}};
        // int target9 = 9;
        // System.out.println("Test 9: " + solution.searchMatrix(matrix9, target9));    // true
        // System.out.println("-----------------");

        // // Single column: all the work is in step 1, step 2 finds target on its first pass
        // int[][] matrix10 = {{1}, {3}, {5}, {7}};
        // int target10 = 5;
        // System.out.println("Test 10: " + solution.searchMatrix(matrix10, target10));    // true
        // System.out.println("-----------------");

        // // Target equals a row's FIRST value: target < matrix[row][0] is false (10 < 10 is false),
        // // so the row is kept (break), not ruled out
        // int[][] matrix11 = {{1, 3, 5, 7}, {10, 11, 16, 20}, {23, 30, 34, 60}};
        // int target11 = 10;
        // System.out.println("Test 11: " + solution.searchMatrix(matrix11, target11));    // true
        // System.out.println("-----------------");

        // // Longer input: 6 rows, target in the last row's last column
        // int[][] matrix12 = {
        //         {1, 2, 3, 4},
        //         {10, 12, 14, 16},
        //         {20, 25, 30, 35},
        //         {40, 41, 42, 43},
        //         {50, 60, 70, 80},
        //         {90, 91, 92, 99}
        // };
        // int target12 = 99;
        // System.out.println("Test 12: " + solution.searchMatrix(matrix12, target12));    // true
        // System.out.println("-----------------");
    }
}
