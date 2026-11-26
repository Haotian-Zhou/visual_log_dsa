from typing import List


class Solution:
    def solve(self, board: List[List[str]]) -> None:
        ROWS, COLS = len(board), len(board[0])

        # Classic algorithm: Depth-First Search (DFS).
        #
        # Main idea:
        # 1. An "O" connected to the boundary cannot be surrounded.
        # 2. Use DFS to find all boundary-connected "O" cells.
        # 3. Temporarily mark these safe cells as "T".
        # 4. Convert all remaining "O" cells into "X".
        # 5. Restore the temporary "T" cells back to "O".
        #
        # Why DFS works:
        # DFS explores all four directions from a starting cell,
        # allowing us to find every connected "O" region.

        # Print-only helper function to visualize the board.
        # It does not perform any algorithm or modify the board.
        def print_board(message):
            print(f"\n{message}")
            for row in board:
                print(" ".join(row))
            print()

        print_board("Initial board:")

        def capture(r, c):
            # Stop DFS if:
            # 1. The current row or column is outside the board.
            # 2. The current cell is not an "O".
            #
            # The equality checks are sufficient because DFS
            # moves exactly one cell at a time.
            if (r < 0 or c < 0 or r == ROWS or c == COLS
                    or board[r][c] != "O"):
                return

            # Temporarily mark this cell as "T".
            # This means the cell is safe and connected to a boundary.
            #
            # Marking it immediately also prevents DFS from
            # visiting the same cell repeatedly.
            board[r][c] = "T"
            print(f"DFS: Marked cell ({r}, {c}) as T")

            # Explore all four neighboring directions.
            capture(r + 1, c)  # Down
            capture(r - 1, c)  # Up
            capture(r, c + 1)  # Right
            capture(r, c - 1)  # Left

        # --------------------------------------------------
        # Step 1: Capture unsurrounded regions (O -> T)
        # --------------------------------------------------
        #
        # Only boundary-connected "O" cells can survive.
        # Start DFS from every boundary cell containing "O".
        #
        # The DFS will also find all connected "O" cells
        # that are not directly on the boundary.

        print("STEP 1: Searching boundary-connected regions")

        for r in range(ROWS):
            for c in range(COLS):

                # Check whether the current cell is an "O"
                # and whether it belongs to the board boundary.
                if (board[r][c] == "O" and
                        (r in [0, ROWS - 1] or
                         c in [0, COLS - 1])):

                    print(f"\nStarting DFS from boundary cell ({r}, {c})")
                    capture(r, c)

        print_board("After Step 1: Safe regions marked as T")

        # --------------------------------------------------
        # Step 2: Capture surrounded regions (O -> X)
        # --------------------------------------------------
        #
        # Any "O" that remains was not connected to the boundary.
        # Therefore, it is completely surrounded and must become "X".

        print("STEP 2: Converting surrounded O cells into X")

        for r in range(ROWS):
            for c in range(COLS):

                if board[r][c] == "O":
                    print(f"Cell ({r}, {c}): O -> X")
                    board[r][c] = "X"

        print_board("After Step 2: Surrounded regions captured")

        # --------------------------------------------------
        # Step 3: Uncapture unsurrounded regions (T -> O)
        # --------------------------------------------------
        #
        # Restore all temporary "T" cells back to "O".
        # These cells were connected to the boundary,
        # so they must remain unchanged in the final board.

        print("STEP 3: Restoring safe regions (T -> O)")

        for r in range(ROWS):
            for c in range(COLS):

                if board[r][c] == "T":
                    print(f"Cell ({r}, {c}): T -> O")
                    board[r][c] = "O"

        print_board("Final board:")


"""
// Java Solution
class Solution {
    public void solve(char[][] board) {
        int ROWS = board.length;
        int COLS = board[0].length;

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (r < 0 || c < 0 || r == ROWS || c == COLS
                        || board[r][c] != 'O') {
                    continue;
                }
            }
        }

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (board[r][c] == 'O' &&
                        (r == 0 || r == ROWS - 1 ||
                         c == 0 || c == COLS - 1)) {
                    capture(r, c, board, ROWS, COLS);
                }
            }
        }

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (board[r][c] == 'O') {
                    board[r][c] = 'X';
                }
            }
        }

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (board[r][c] == 'T') {
                    board[r][c] = 'O';
                }
            }
        }
    }

    private void capture(int r, int c, char[][] board,
                         int ROWS, int COLS) {
        if (r < 0 || c < 0 || r == ROWS || c == COLS
                || board[r][c] != 'O') {
            return;
        }

        board[r][c] = 'T';

        capture(r + 1, c, board, ROWS, COLS);
        capture(r - 1, c, board, ROWS, COLS);
        capture(r, c + 1, board, ROWS, COLS);
        capture(r, c - 1, board, ROWS, COLS);
    }
}
"""


if __name__ == "__main__":

    solution = Solution()

    # Test Case 1: Standard example
    board1 = [
        ["X", "X", "X", "X"],
        ["X", "O", "O", "X"],
        ["X", "X", "O", "X"],
        ["X", "O", "X", "X"]
    ]

    solution.solve(board1)
    print("Test 1 Result:")
    for row in board1:
        print(row)

    print("-----------------------------------")

    # Test Case 2: All O cells are connected to the boundary
    board2 = [
        ["O", "O", "O"],
        ["O", "O", "O"],
        ["O", "O", "O"]
    ]

    solution.solve(board2)
    print("Test 2 Result:")
    for row in board2:
        print(row)

    print("-----------------------------------")

    # Test Case 3: All O cells are surrounded
    board3 = [
        ["X", "X", "X", "X"],
        ["X", "O", "O", "X"],
        ["X", "O", "O", "X"],
        ["X", "X", "X", "X"]
    ]

    solution.solve(board3)
    print("Test 3 Result:")
    for row in board3:
        print(row)

    print("-----------------------------------")

    # Test Case 4: Multiple separate regions
    board4 = [
        ["O", "X", "X", "X", "O"],
        ["X", "O", "O", "X", "X"],
        ["X", "O", "X", "O", "X"],
        ["X", "X", "X", "O", "X"],
        ["O", "X", "X", "X", "O"]
    ]

    solution.solve(board4)
    print("Test 4 Result:")
    for row in board4:
        print(row)

    print("-----------------------------------")

    # Test Case 5: Single row
    board5 = [
        ["X", "O", "O", "X", "O"]
    ]

    solution.solve(board5)
    print("Test 5 Result:")
    for row in board5:
        print(row)