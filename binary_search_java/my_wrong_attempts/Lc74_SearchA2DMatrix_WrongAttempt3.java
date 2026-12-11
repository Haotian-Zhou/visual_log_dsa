// Run: java Lc74_SearchA2DMatrix_WrongAttempt3.java

import java.util.*;

public class Lc74_SearchA2DMatrix_WrongAttempt3 {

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
    // LeetCode's failing case: matrix = [[1],[3]], target = 1 -> output false, expected true.
    //
    // Pattern I was going for: Binary Search, done twice (the same plan as
    // binary_search_java/Lc74_SearchA2DMatrix.java).
    //  1. Binary search over the ROWS to find the only row that could hold target
    //     (first value <= target <= last value). The loop itself is correct.
    //  2. If no row was found, return false. (THE BUG is in this check.)
    //  3. Binary search inside that row (LeetCode 704). This part is correct.
    //
    // THE BUG: after the row loop, "no row was found" is tested as top != bot instead of top > bot.
    //   break leaves the loop at once and does NOT move top or bot. So when the row is found,
    //   top and bot are wherever the earlier passes left them: top == bot only if those passes had
    //   already narrowed the range to that one row. If the row is found as the middle of a range
    //   that still has two or more rows, then top < bot, and top != bot is true -> return false,
    //   even though a row that can hold target was just found.
    //
    //     matrix = [[1],[3]], target = 1. rows = 2, cols = 1, so top = 0, bot = 1.
    //     Pass 1: row = 0 + (1 - 0) / 2 = 0 -> matrix[0] = [1].
    //       target > matrix[0][0]? 1 > 1 is false. target < matrix[0][0]? 1 < 1 is false.
    //       -> else: break. Row 0 is the row that can hold 1, but top = 0, bot = 1 stay as they are.
    //     top != bot: 0 != 1 -> return false. Row 0 is never searched.
    //     The code returns false, but the real answer is true (1 is matrix[0][0]).
    //
    //   Which rows fail: a row fails when the row loop reaches it while top < bot.
    //   - 2 rows: row 0 fails (the first pass picks it, with top = 0, bot = 1); row 1 works.
    //   - 3 rows (the LeetCode example matrix): row 1 fails; rows 0 and 2 work.
    //   - 7 rows: rows 1, 3, 5 fail; rows 0, 2, 4, 6 work.
    //   A matrix with ONE row always works: top = bot = 0 from the start.
    //
    //   In short: break keeps top and bot apart, so top != bot also fires on a found row and
    //   throws it away. The attempt only ever returns false wrongly, never true wrongly: true only
    //   comes from finding target itself in step 3.
    //
    // Why many tests still pass (including both LeetCode examples):
    //   - When the row loop has narrowed the range to the target's row alone before it breaks,
    //     top == bot, the check passes, and step 3 runs as it should (LeetCode example 1: target 3,
    //     bot moves to 0, then row 0 is found with top = bot = 0).
    //   - When target is not in the matrix, false is right anyway. Either the loop ended on
    //     top > bot (top != bot is then right too), or it broke at a row that does not hold target
    //     (LeetCode example 2: target 13 breaks at row 1 = [10, 11, 16, 20] with top = 0, bot = 2;
    //     row 1 is never searched, but 13 is not in it, so false is right by luck).
    //   The answer goes wrong only when target is in the matrix and its row is found while top < bot.
    //   The same LeetCode matrix with target 11 (in row 1) fails (Test 6).
    //
    // THE FIX: test the case where the loop ended without break, which is exactly top > bot:
    //     if (top > bot) {
    //         return false;
    //     }
    // The loop ends either by break (a row was found; top <= bot still holds) or by top > bot
    // (every row was ruled out). top > bot tells the two apart; top != bot does not, because a
    // break with top < bot looks the same as "no row". After the fix, row = top + (bot - top) / 2
    // gives the row the loop broke at, since break left top and bot unchanged.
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

            // Print-only: true when the row loop ends with break (a row was found), and the row it
            // broke at. Used only to explain why the loop ended and to check the top != bot test.
            boolean brokeOut = false;
            int foundRow = -1;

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
                    // This else is reached only because both checks above were false:
                    //   NOT (target > matrix[row][cols - 1])  ->  target <= matrix[row][cols - 1]
                    //     (target is not after this row's last value)
                    //   NOT (target < matrix[row][0])         ->  target >= matrix[row][0]
                    //     (target is not before this row's first value)
                    // Together: matrix[row][0] <= target <= matrix[row][cols - 1], so target can only be
                    // in this row (every other row is wholly before or wholly after it).
                    System.out.println("matrix[row][0] <= target && target <= matrix[row][cols - 1]");
                    System.out.println("  target = " + target + " >= matrix[" + row + "][0] = " + matrix[row][0]
                            + " (target is not before row " + row + ")");
                    System.out.println("  target = " + target + " <= matrix[" + row + "][" + (cols - 1) + "] = "
                            + matrix[row][cols - 1] + " (target is not after row " + row + ")");
                    System.out.println("  -> row " + row + " is the only row that can hold target -> stop searching rows");
                    brokeOut = true;
                    foundRow = row;
                    System.out.println("break");
                    System.out.println("  top = " + top + ", bot = " + bot + " stay as they are (break moves neither)");
                    // Print-only: say what this means for the top != bot check below
                    if (top == bot) {
                        System.out.println("  top == bot here: the range is down to row " + row
                                + " alone -> the check below will let it through");
                    } else {
                        System.out.println("  BUG AHEAD: top = " + top + " < bot = " + bot + " -> top != bot below"
                                + " will treat this found row as 'no row found'");
                    }
                    break;
                }

                System.out.println("End of this pass: top = " + top + ", bot = " + bot);
            }

            // Print-only: explain why the row loop ended
            if (brokeOut) {
                System.out.println("\nthe row loop ended with break at row " + foundRow + " -> a row was found"
                        + " (top = " + top + ", bot = " + bot + ")");
            } else {
                System.out.println("\ntop > bot");
                System.out.println("  top = " + top + ", bot = " + bot + " -> every row is ruled out");
            }

            // Print-only: before the buggy check, say which case this is
            if (!brokeOut) {
                System.out.println("Case: no row was found -> top > bot, so top != bot is right here");
            } else if (top == bot) {
                System.out.println("Case: a row was found with top == bot -> top != bot is false, as it should be");
            } else {
                System.out.println("Case: a row was found, but top = " + top + " < bot = " + bot
                        + " -> top != bot is true, and the found row " + foundRow + " will be thrown away");
            }

            // BUG: top != bot is meant to mean "no row was found", but break leaves top and bot
            // unchanged, so a row found while top < bot also makes top != bot true. Only top > bot
            // means "no row" (see THE FIX above).
            if (top != bot) {
                System.out.println("top != bot");
                System.out.println("  " + top + " != " + bot + " -> treated as 'no row can hold target'");
                System.out.println("return false");
                // Print-only: check the answer against where target really is
                String where = positionOf(matrix, target);
                if (!where.isEmpty()) {
                    System.out.println("  WRONG: returns false, but target " + target + " is at " + where
                            + " -> row " + foundRow + " was found but never searched");
                } else if (brokeOut) {
                    System.out.println("  OK (by luck): row " + foundRow + " was never searched, but target "
                            + target + " is not in the matrix anyway");
                } else {
                    System.out.println("  OK: target " + target + " is not in the matrix");
                }
                System.out.println("\nFinal result: false (what this wrong attempt returns)");
                return false;
            } else {
                // Print-only: explain why there is no early return
                System.out.println("top == bot");
                System.out.println("  " + top + " == " + bot + " -> go on to search inside the row");
            }

            // Original-code quirk: row is computed again here instead of being kept from the loop.
            // This is fine: break leaves top and bot unchanged, so the same formula gives the same row
            // (here top == bot, so row = top). In Java the loop's row is out of scope here, so this
            // declares a new row variable.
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

            // ===== Step 3: binary search inside matrix[row] (correct) =====
            // Print-only: index-labelled view of the row so l, r and m can be read off directly
            String rowWithIndex = indexedView(matrix[row]);

            int l = 0, r = cols - 1;
            System.out.println("\n*** Step 3: binary search inside row " + row + " = " + Arrays.toString(matrix[row])
                    + " ***");
            System.out.println("int l = 0, r = cols - 1");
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
                    // This else is reached only because both checks above were false:
                    //   NOT (target > matrix[row][m])  ->  target <= matrix[row][m]  (target is not right of m)
                    //   NOT (target < matrix[row][m])  ->  target >= matrix[row][m]  (target is not left of m)
                    // Together: target == matrix[row][m], so target is found.
                    System.out.println("target == matrix[row][m]");
                    System.out.println("  target = " + target + " <= matrix[" + row + "][" + m + "] = " + matrix[row][m]
                            + " (target is not right of m)");
                    System.out.println("  target = " + target + " >= matrix[" + row + "][" + m + "] = " + matrix[row][m]
                            + " (target is not left of m)");
                    System.out.println("  -> found target at matrix[" + row + "][" + m + "]");
                    System.out.println("return true");
                    System.out.println("  OK: true is right");
                    System.out.println("\nFinal result: true (what this wrong attempt returns)");
                    return true;
                }

                System.out.println("End of this pass: l = " + l + ", r = " + r);
            }

            // Print-only: explain why the column loop ended
            System.out.println("\nl > r");
            System.out.println("  l = " + l + " > r = " + r + " -> the range is empty -> target is not in row " + row);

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
            if (top != bot) {
                return false;
            }
            int row = top + (bot - top) / 2;
            int l = 0, r = cols - 1;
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
            if top != bot:
                return False
            row = top + (bot - top) // 2
            l, r = 0, cols - 1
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
        // >>> SUGGESTED ORDER: 1 (the bug), 2 (row moves before the bug), 6, 11, 3 (every branch of step 3), 4, 5, 7, 8, 9, 10 <<<

        // Best test to start with: LeetCode's failing case, the smallest input that fails.
        // Pass 1 picks row 0 (top = 0, bot = 1) and breaks there, so top != bot (0 != 1) returns
        // false without searching row 0.
        // Test 1 hits: the row loop's break with top < bot (BUG AHEAD), the top != bot return
        // (BUG), and the final WRONG check.
        // Not reached here: top and bot moving before the bug (Test 2), the break with top == bot and
        // every branch of step 3 (Test 3), the column loop ending on l > r (Test 9), the row loop
        // ending on top > bot (Test 8), and a found row that does not hold target ("OK (by luck)",
        // Test 5).
        int[][] matrix1 = {{1}, {3}};
        int target1 = 1;
        System.out.println("Test 1: " + solution.searchMatrix(matrix1, target1));    // false  (WRONG: correct is true, 1 is matrix[0][0])
        System.out.println("-----------------");

        // // Both row moves before the bug, in the smallest such matrix (9 rows): bot moves (row 4),
        // // then top moves (row 1), then row 2 is found with top = 2 < bot = 3 -> false.
        // // No single test can reach every case of the top != bot check (each run ends in one case);
        // // Tests 1, 3, 5 and 8 cover the four cases between them.
        // int[][] matrix2 = {{1, 3}, {5, 7}, {9, 11}, {13, 15}, {17, 19}, {21, 23}, {25, 27}, {29, 31}, {33, 35}};
        // int target2 = 11;
        // System.out.println("Test 2: " + solution.searchMatrix(matrix2, target2));    // false  (WRONG: correct is true, 11 is matrix[2][1])
        // System.out.println("-----------------");

        // // PASSES and reaches every branch of step 3: bot moves (row 2), top moves (row 0), and row 1
        // // is found with top = bot = 1, so the check lets it through. Step 3 moves r (m = 2), then l
        // // (m = 0), then finds 13 at m = 1.
        // int[][] matrix3 = {
        //         {1, 3, 5, 7, 9},
        //         {11, 13, 15, 17, 19},
        //         {21, 23, 25, 27, 29},
        //         {31, 33, 35, 37, 39},
        //         {41, 43, 45, 47, 49}
        // };
        // int target3 = 13;
        // System.out.println("Test 3: " + solution.searchMatrix(matrix3, target3));    // true  (correct)
        // System.out.println("-----------------");

        // // LeetCode example 1 PASSES: bot moves to 0, then row 0 is found with top = bot = 0
        // int[][] matrix4 = {{1, 3, 5, 7}, {10, 11, 16, 20}, {23, 30, 34, 60}};
        // int target4 = 3;
        // System.out.println("Test 4: " + solution.searchMatrix(matrix4, target4));    // true  (correct)
        // System.out.println("-----------------");

        // // LeetCode example 2 PASSES by luck: the bug fires (row 1 is found with top = 0 < bot = 2,
        // // and row 1 is never searched), but 13 is not in row 1, so false is right anyway
        // int[][] matrix5 = {{1, 3, 5, 7}, {10, 11, 16, 20}, {23, 30, 34, 60}};
        // int target5 = 13;
        // System.out.println("Test 5: " + solution.searchMatrix(matrix5, target5));    // false  (correct)
        // System.out.println("-----------------");

        // // The LeetCode example matrix FAILS for any target in row 1: the first pass picks row 1
        // // with top = 0 < bot = 2
        // int[][] matrix6 = {{1, 3, 5, 7}, {10, 11, 16, 20}, {23, 30, 34, 60}};
        // int target6 = 11;
        // System.out.println("Test 6: " + solution.searchMatrix(matrix6, target6));    // false  (WRONG: correct is true, 11 is matrix[1][1])
        // System.out.println("-----------------");

        // // Test 1's matrix PASSES for the other row: top moves to 1, then row 1 is found with top = bot = 1
        // int[][] matrix7 = {{1}, {3}};
        // int target7 = 3;
        // System.out.println("Test 7: " + solution.searchMatrix(matrix7, target7));    // true  (correct)
        // System.out.println("-----------------");

        // // Target bigger than everything PASSES: the row loop ends on top = 2 > bot = 1 with no break,
        // // and top != bot is right here
        // int[][] matrix8 = {{1}, {3}};
        // int target8 = 4;
        // System.out.println("Test 8: " + solution.searchMatrix(matrix8, target8));    // false  (correct)
        // System.out.println("-----------------");

        // // One row PASSES: top = bot = 0 from the start. 3 is inside the row's range but not in it,
        // // so step 3 moves l (m = 0), then r (m = 1), and ends on l = 1 > r = 0
        // int[][] matrix9 = {{1, 5}};
        // int target9 = 3;
        // System.out.println("Test 9: " + solution.searchMatrix(matrix9, target9));    // false  (correct)
        // System.out.println("-----------------");

        // // Edge case: one value
        // int[][] matrix10 = {{1}};
        // int target10 = 1;
        // System.out.println("Test 10: " + solution.searchMatrix(matrix10, target10));    // true  (correct)
        // System.out.println("-----------------");

        // // Longer matrix FAILS on its middle row: the first pass picks row 3 with top = 0 < bot = 6.
        // // In a 7-row matrix rows 1, 3, 5 fail and rows 0, 2, 4, 6 work.
        // int[][] matrix11 = {
        //         {1, 3, 5}, {11, 13, 15}, {21, 23, 25}, {31, 33, 35},
        //         {41, 43, 45}, {51, 53, 55}, {61, 63, 65}
        // };
        // int target11 = 35;
        // System.out.println("Test 11: " + solution.searchMatrix(matrix11, target11));    // false  (WRONG: correct is true, 35 is matrix[3][2])
        // System.out.println("-----------------");
    }
}
