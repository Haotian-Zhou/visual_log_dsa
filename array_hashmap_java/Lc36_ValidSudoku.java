// Run: java Lc36_ValidSudoku.java

import java.util.*;

public class Lc36_ValidSudoku {

    // Print-only helper: shows the 9x9 board with row/column numbers and
    // lines between the 3x3 squares, so every cell (r, c) is easy to find.
    // It does NOT take part in the solution logic; it only displays the board.
    static void printBoard(char[][] board) {
        // Column numbers across the top
        StringBuilder header = new StringBuilder("   ");
        for (int c = 0; c < 9; c++) {
            if (c % 3 == 0 && c != 0) {
                header.append("  ");
            }
            header.append(c).append(' ');
        }
        System.out.println(header);

        for (int r = 0; r < 9; r++) {
            // Horizontal line between each band of three rows
            if (r % 3 == 0 && r != 0) {
                System.out.println("   ------+-------+------");
            }

            // Row number, then the 9 cells with "|" between the squares
            StringBuilder line = new StringBuilder();
            line.append(r).append("  ");
            for (int c = 0; c < 9; c++) {
                if (c % 3 == 0 && c != 0) {
                    line.append("| ");
                }
                line.append(board[r][c]).append(' ');
            }
            System.out.println(line);
        }
    }

    // Print-only helper: shows which digits have been seen so far in every
    // row, column, and 3x3 square.
    // It does NOT take part in the solution logic; it only displays the state.
    static void printState(Map<Integer, Set<Character>> rows,
                           Map<Integer, Set<Character>> cols,
                           Map<String, Set<Character>> squares) {
        // Small Integer keys (0..8) and digit characters print in ascending order
        System.out.println("  rows    (row -> digits seen):    " + rows);
        System.out.println("  cols    (col -> digits seen):    " + cols);

        // A HashMap with String keys prints in no useful order, so the squares
        // are listed in board order: "0,0", "0,1", ..., "2,2"
        StringBuilder squareText = new StringBuilder("{");
        for (int squareRow = 0; squareRow < 3; squareRow++) {
            for (int squareCol = 0; squareCol < 3; squareCol++) {
                String key = squareRow + "," + squareCol;
                if (squares.containsKey(key)) {
                    if (squareText.length() > 1) {
                        squareText.append(", ");
                    }
                    squareText.append("\"").append(key).append("\"=").append(squares.get(key));
                }
            }
        }
        squareText.append("}");
        System.out.println("  squares (square -> digits seen): " + squareText);
    }

    static class Solution {

        // Classic pattern: Hashing / Hash Set lookup (one pass over the board).
        // Idea: keep a set of "digits already seen" for every row, every column,
        // and every 3x3 square. A set answers "have I seen this digit here
        // before?" in O(1) time.
        // Why it fits: a Sudoku board is valid exactly when no digit repeats in
        // any row, column, or 3x3 square. So for each filled cell, one lookup in
        // each of its three sets tells us whether the digit is a repeat.
        // Each cell belongs to square (r / 3, c / 3), stored as the String key
        // "boxRow,boxCol":
        //   rows 0-2 -> 0, rows 3-5 -> 1, rows 6-8 -> 2 (same for columns).
        //   "0,0" is the top-left square, "2,2" is the bottom-right square.
        // Time: O(81) = O(1) for a fixed 9x9 board. Space: O(81) = O(1).
        //
        // Java note: LeetCode's Java version gives the board as char[][], so each
        // cell is a char like '5' or '.' (single quotes), not a String.
        public boolean isValidSudoku(char[][] board) {

            // Digits already seen in each column: column index -> set of digits.
            // Java note: Python's defaultdict(set) creates an empty set the first
            // time a key is used. HashMap has no default value, so below we
            // create each set ourselves before looking inside it.
            Map<Integer, Set<Character>> cols = new HashMap<>();

            // Digits already seen in each row: row index -> set of digits.
            Map<Integer, Set<Character>> rows = new HashMap<>();

            // Digits already seen in each 3x3 square: "boxRow,boxCol" -> set of digits.
            Map<String, Set<Character>> squares = new HashMap<>();

            System.out.println("Board being validated:");
            printBoard(board);
            System.out.println("Initial state (nothing seen yet):");
            printState(rows, cols, squares);

            // Visit every cell of the 9x9 board, row by row, left to right.
            for (int r = 0; r < 9; r++) {
                for (int c = 0; c < 9; c++) {
                    System.out.println("\n=== r = " + r + ", c = " + c + " ===");
                    System.out.println("board[" + r + "][" + c + "] = '" + board[r][c] + "'");

                    // Empty cells do not need to be validated.
                    // (The state is printed only for digit cells, because an
                    // empty cell never changes anything.)
                    if (board[r][c] == '.') {
                        System.out.println("board[r][c] == '.'");
                        System.out.println("  empty cell -> nothing to check -> continue");
                        continue;
                    }

                    // The 3x3 square this cell belongs to, as a String key.
                    // squares.get((r / 3) + "," + (c / 3)) -> the key is stored in
                    // a variable so it can be printed and reused below.
                    // Java note: Python uses the tuple (r // 3, c // 3) as a dict key.
                    // Java has no tuple, so the two numbers are joined into one
                    // String like "1,2". Strings compare by contents, so building
                    // "1,2" again later finds the same map entry. Keep the comma:
                    // without a separator, different pairs can produce the same
                    // text, e.g. (1, 23) and (12, 3) would both become "123".
                    // Never use int[] as a HashMap key: arrays compare by
                    // reference, so a new int[]{1, 2} would never match.
                    // Java note: another common choice here is the int index
                    // (r / 3) * 3 + c / 3, which numbers the squares 0..8.
                    // Java note: r and c are never negative, so Java's / gives the
                    // same result as Python's //. The parentheses are just for
                    // readability (division already happens before +).
                    String squareKey = (r / 3) + "," + (c / 3);

                    // Print-only: the cell holds a digit, so it must be checked
                    System.out.println("board[r][c] != '.'");
                    System.out.println("  digit '" + board[r][c] + "' -> check row " + r
                            + ", column " + c + " and square \"" + squareKey + "\"");
                    System.out.println("state before checking this digit:");
                    printState(rows, cols, squares);

                    // Make sure the three sets exist before looking inside them.
                    // Python's defaultdict(set) does this automatically when the
                    // code reads rows[r], cols[c], or squares[(r // 3, c // 3)].
                    // Java note: same as rows.computeIfAbsent(r, k -> new HashSet<>())
                    if (!rows.containsKey(r)) {
                        rows.put(r, new HashSet<>());
                        System.out.println("rows.put(r, new HashSet<>())");
                        System.out.println("  row " + r + " has no set yet -> created an empty one");
                        System.out.println("  row " + r + " seen: " + rows.get(r));
                    }
                    if (!cols.containsKey(c)) {
                        cols.put(c, new HashSet<>());
                        System.out.println("cols.put(c, new HashSet<>())");
                        System.out.println("  column " + c + " has no set yet -> created an empty one");
                        System.out.println("  col " + c + " seen: " + cols.get(c));
                    }
                    if (!squares.containsKey(squareKey)) {
                        squares.put(squareKey, new HashSet<>());
                        System.out.println("squares.put(squareKey, new HashSet<>())");
                        System.out.println("  square \"" + squareKey + "\" has no set yet -> created an empty one");
                        System.out.println("  square \"" + squareKey + "\" seen: " + squares.get(squareKey));
                    }

                    // If the current digit has already appeared in:
                    //   - the current row, OR
                    //   - the current column, OR
                    //   - the current 3x3 square
                    // then the Sudoku board is invalid.
                    // Java note: contains() takes an object, so the char is
                    // auto-boxed to Character for the lookup.
                    if (rows.get(r).contains(board[r][c])
                            || cols.get(c).contains(board[r][c])
                            || squares.get(squareKey).contains(board[r][c])) {
                        System.out.println("rows.get(r).contains(board[r][c]) || cols.get(c).contains(board[r][c])"
                                + " || squares.get(squareKey).contains(board[r][c])");

                        // Print-only: look at each group separately to show where the repeat is
                        if (rows.get(r).contains(board[r][c])) {
                            System.out.println("  row " + r + " " + rows.get(r)
                                    + " already has '" + board[r][c] + "' -> repeat in this row");
                        } else {
                            System.out.println("  row " + r + " " + rows.get(r)
                                    + " does not have '" + board[r][c] + "'");
                        }
                        if (cols.get(c).contains(board[r][c])) {
                            System.out.println("  column " + c + " " + cols.get(c)
                                    + " already has '" + board[r][c] + "' -> repeat in this column");
                        } else {
                            System.out.println("  column " + c + " " + cols.get(c)
                                    + " does not have '" + board[r][c] + "'");
                        }
                        if (squares.get(squareKey).contains(board[r][c])) {
                            System.out.println("  square \"" + squareKey + "\" " + squares.get(squareKey)
                                    + " already has '" + board[r][c] + "' -> repeat in this square");
                        } else {
                            System.out.println("  square \"" + squareKey + "\" " + squares.get(squareKey)
                                    + " does not have '" + board[r][c] + "'");
                        }

                        System.out.println("  '" + board[r][c] + "' was already seen -> board is invalid -> return false");
                        return false;
                    } else {
                        // Print-only: explain why there is no conflict
                        System.out.println("!rows.get(r).contains(board[r][c]) && !cols.get(c).contains(board[r][c])"
                                + " && !squares.get(squareKey).contains(board[r][c])");
                        System.out.println("  '" + board[r][c] + "' is not in row " + r + " " + rows.get(r)
                                + ", column " + c + " " + cols.get(c)
                                + " or square \"" + squareKey + "\" " + squares.get(squareKey)
                                + " -> no conflict, record it");
                    }

                    // Record the current digit in its column.
                    cols.get(c).add(board[r][c]);
                    System.out.println("cols.get(c).add(board[r][c])");
                    System.out.println("  remember that column " + c + " now contains '" + board[r][c] + "'");
                    System.out.println("  col " + c + " seen: " + cols.get(c));

                    // Record the current digit in its row.
                    rows.get(r).add(board[r][c]);
                    System.out.println("rows.get(r).add(board[r][c])");
                    System.out.println("  remember that row " + r + " now contains '" + board[r][c] + "'");
                    System.out.println("  row " + r + " seen: " + rows.get(r));

                    // Record the current digit in its 3x3 square.
                    squares.get(squareKey).add(board[r][c]);
                    System.out.println("squares.get(squareKey).add(board[r][c])");
                    System.out.println("  remember that square \"" + squareKey + "\" now contains '" + board[r][c] + "'");
                    System.out.println("  square \"" + squareKey + "\" seen: " + squares.get(squareKey));

                    System.out.println("state at end of this cell:");
                    printState(rows, cols, squares);
                }
            }

            // If we made it through every cell without finding a duplicate,
            // the board is valid.
            System.out.println("\nchecked every cell and found no repeated digit -> return true");
            return true;
        }
    }

    /*
    # Python Solution
    class Solution:
        def isValidSudoku(self, board: list[list[str]]) -> bool:
            cols = collections.defaultdict(set)
            rows = collections.defaultdict(set)
            squares = collections.defaultdict(set)

            for r in range(9):
                for c in range(9):
                    if board[r][c] == ".":
                        continue
                    if (
                        board[r][c] in rows[r]
                        or board[r][c] in cols[c]
                        or board[r][c] in squares[(r // 3, c // 3)]
                    ):
                        return False
                    cols[c].add(board[r][c])
                    rows[r].add(board[r][c])
                    squares[(r // 3, c // 3)].add(board[r][c])

            return True
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        // Test 1: LeetCode Example 2. Invalid, because '8' appears twice in the
        // top-left 3x3 square, at (0, 0) and (2, 2). The repeat is found at
        // cell (2, 2), so the trace is short and shows empty cells, new sets,
        // the "no conflict" branch, and the "duplicate found" branch.
        char[][] board1 = {
            {'8', '3', '.', '.', '7', '.', '.', '.', '.'},
            {'6', '.', '.', '1', '9', '5', '.', '.', '.'},
            {'.', '9', '8', '.', '.', '.', '.', '6', '.'},
            {'8', '.', '.', '.', '6', '.', '.', '.', '3'},
            {'4', '.', '.', '8', '.', '3', '.', '.', '1'},
            {'7', '.', '.', '.', '2', '.', '.', '.', '6'},
            {'.', '6', '.', '.', '.', '.', '2', '8', '.'},
            {'.', '.', '.', '4', '1', '9', '.', '.', '5'},
            {'.', '.', '.', '.', '8', '.', '.', '7', '9'}
        };
        System.out.println("Test 1: " + solution.isValidSudoku(board1));    // false
        System.out.println("-----------------");

        // Test 2: LeetCode Example 1. Valid board.
        // char[][] board2 = {
        //     {'5', '3', '.', '.', '7', '.', '.', '.', '.'},
        //     {'6', '.', '.', '1', '9', '5', '.', '.', '.'},
        //     {'.', '9', '8', '.', '.', '.', '.', '6', '.'},
        //     {'8', '.', '.', '.', '6', '.', '.', '.', '3'},
        //     {'4', '.', '.', '8', '.', '3', '.', '.', '1'},
        //     {'7', '.', '.', '.', '2', '.', '.', '.', '6'},
        //     {'.', '6', '.', '.', '.', '.', '2', '8', '.'},
        //     {'.', '.', '.', '4', '1', '9', '.', '.', '5'},
        //     {'.', '.', '.', '.', '8', '.', '.', '7', '9'}
        // };
        // System.out.println("Test 2: " + solution.isValidSudoku(board2));    // true
        // System.out.println("-----------------");

        // Test 3: Invalid because '5' appears twice in row 0, at (0, 0) and (0, 8).
        // Only the row has the repeat; column 8 and square "0,2" do not.
        // char[][] board3 = {
        //     {'5', '3', '.', '.', '7', '.', '.', '.', '5'},
        //     {'6', '.', '.', '1', '9', '5', '.', '.', '.'},
        //     {'.', '9', '8', '.', '.', '.', '.', '6', '.'},
        //     {'8', '.', '.', '.', '6', '.', '.', '.', '3'},
        //     {'4', '.', '.', '8', '.', '3', '.', '.', '1'},
        //     {'7', '.', '.', '.', '2', '.', '.', '.', '6'},
        //     {'.', '6', '.', '.', '.', '.', '2', '8', '.'},
        //     {'.', '.', '.', '4', '1', '9', '.', '.', '5'},
        //     {'.', '.', '.', '.', '8', '.', '.', '7', '9'}
        // };
        // System.out.println("Test 3: " + solution.isValidSudoku(board3));    // false
        // System.out.println("-----------------");

        // Test 4: Invalid because '5' appears twice in column 0, at (0, 0) and (8, 0).
        // Only the column has the repeat; row 8 and square "2,0" do not.
        // char[][] board4 = {
        //     {'5', '3', '.', '.', '7', '.', '.', '.', '.'},
        //     {'6', '.', '.', '1', '9', '5', '.', '.', '.'},
        //     {'.', '9', '8', '.', '.', '.', '.', '6', '.'},
        //     {'8', '.', '.', '.', '6', '.', '.', '.', '3'},
        //     {'4', '.', '.', '8', '.', '3', '.', '.', '1'},
        //     {'7', '.', '.', '.', '2', '.', '.', '.', '6'},
        //     {'.', '6', '.', '.', '.', '.', '2', '8', '.'},
        //     {'.', '.', '.', '4', '1', '9', '.', '.', '5'},
        //     {'5', '.', '.', '.', '8', '.', '.', '7', '9'}
        // };
        // System.out.println("Test 4: " + solution.isValidSudoku(board4));    // false
        // System.out.println("-----------------");

        // Test 5: Completely empty board. No digits means no repeats, so it is valid.
        // char[][] board5 = {
        //     {'.', '.', '.', '.', '.', '.', '.', '.', '.'},
        //     {'.', '.', '.', '.', '.', '.', '.', '.', '.'},
        //     {'.', '.', '.', '.', '.', '.', '.', '.', '.'},
        //     {'.', '.', '.', '.', '.', '.', '.', '.', '.'},
        //     {'.', '.', '.', '.', '.', '.', '.', '.', '.'},
        //     {'.', '.', '.', '.', '.', '.', '.', '.', '.'},
        //     {'.', '.', '.', '.', '.', '.', '.', '.', '.'},
        //     {'.', '.', '.', '.', '.', '.', '.', '.', '.'},
        //     {'.', '.', '.', '.', '.', '.', '.', '.', '.'}
        // };
        // System.out.println("Test 5: " + solution.isValidSudoku(board5));    // true
        // System.out.println("-----------------");

        // Test 6: A completely filled valid Sudoku board.
        // char[][] board6 = {
        //     {'5', '3', '4', '6', '7', '8', '9', '1', '2'},
        //     {'6', '7', '2', '1', '9', '5', '3', '4', '8'},
        //     {'1', '9', '8', '3', '4', '2', '5', '6', '7'},
        //     {'8', '5', '9', '7', '6', '1', '4', '2', '3'},
        //     {'4', '2', '6', '8', '5', '3', '7', '9', '1'},
        //     {'7', '1', '3', '9', '2', '4', '8', '5', '6'},
        //     {'9', '6', '1', '5', '3', '7', '2', '8', '4'},
        //     {'2', '8', '7', '4', '1', '9', '6', '3', '5'},
        //     {'3', '4', '5', '2', '8', '6', '1', '7', '9'}
        // };
        // System.out.println("Test 6: " + solution.isValidSudoku(board6));    // true
        // System.out.println("-----------------");
    }
}