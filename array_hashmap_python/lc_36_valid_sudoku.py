import collections


def print_board(board: list[list[str]]) -> None:
    """Pretty-print the 9x9 board with 3x3 square separators."""
    for r in range(9):
        if r % 3 == 0 and r != 0:
            print("-" * 21)
        row_str = ""
        for c in range(9):
            if c % 3 == 0 and c != 0:
                row_str += "| "
            row_str += board[r][c] + " "
        print(row_str)


def print_state(cols, rows, squares) -> None:
    """Show the current contents of the row/col/square tracking sets."""
    print(f"    rows:    { {k: sorted(v) for k, v in sorted(rows.items())} }")
    print(f"    cols:    { {k: sorted(v) for k, v in sorted(cols.items())} }")
    print(f"    squares: { {k: sorted(v) for k, v in sorted(squares.items())} }")


class Solution:
    def isValidSudoku(self, board: list[list[str]]) -> bool:

        # Store the numbers we've already seen in each column.
        cols = collections.defaultdict(set)

        # Store the numbers we've already seen in each row.
        rows = collections.defaultdict(set)

        # Store the numbers we've already seen in each 3x3 square.
        # The key is (row // 3, col // 3), which identifies the square.
        squares = collections.defaultdict(set)

        print("Board being validated:")
        print_board(board)
        print()

        # Visit every cell in the 9x9 Sudoku board.
        for r in range(9):
            for c in range(9):

                # Empty cells do not need to be validated.
                if board[r][c] == ".":
                    continue

                val = board[r][c]
                square_key = (r // 3, c // 3)
                print(f"Visiting cell (row={r}, col={c}) = '{val}', square={square_key}")

                # If the current number has already appeared in:
                #   - the current row, OR
                #   - the current column, OR
                #   - the current 3x3 square
                # then the Sudoku board is invalid.
                if (
                    board[r][c] in rows[r]
                    or board[r][c] in cols[c]
                    or board[r][c] in squares[(r // 3, c // 3)]
                ):
                    print(f"  -> DUPLICATE '{val}' found! "
                          f"(already in row {r}? {val in rows[r]}, "
                          f"already in col {c}? {val in cols[c]}, "
                          f"already in square {square_key}? {val in squares[square_key]})")
                    print("Result: False\n")
                    return False

                # Record the current number in its column.
                cols[c].add(board[r][c])

                # Record the current number in its row.
                rows[r].add(board[r][c])

                # Record the current number in its 3x3 square.
                squares[(r // 3, c // 3)].add(board[r][c])

                print(f"  -> OK, recorded '{val}' in row {r}, col {c}, square {square_key}")
                print_state(cols, rows, squares)

        # If we made it through every cell without finding a duplicate,
        # the board is valid.
        print("Result: True\n")
        return True


if __name__ == "__main__":
    solution = Solution()

#     # Test 1: Valid Sudoku board.
#     board1 = [
#         ["5", "3", ".", ".", "7", ".", ".", ".", "."],
#         ["6", ".", ".", "1", "9", "5", ".", ".", "."],
#         [".", "9", "8", ".", ".", ".", ".", "6", "."],
#         ["8", ".", ".", ".", "6", ".", ".", ".", "3"],
#         ["4", ".", ".", "8", ".", "3", ".", ".", "1"],
#         ["7", ".", ".", ".", "2", ".", ".", ".", "6"],
#         [".", "6", ".", ".", ".", ".", "2", "8", "."],
#         [".", ".", ".", "4", "1", "9", ".", ".", "5"],
#         [".", ".", ".", ".", "8", ".", ".", "7", "9"],
#     ]
#     print(f"Test 1: {solution.isValidSudoku(board1)}")    # True
#     print("-----------------")

    # Test 2: Invalid because the number "8" appears twice in the same
    # 3x3 square (top-left square).
    board2 = [
        ["8", "3", ".", ".", "7", ".", ".", ".", "."],
        ["6", ".", ".", "1", "9", "5", ".", ".", "."],
        [".", "8", "8", ".", ".", ".", ".", "6", "."],
        ["8", ".", ".", ".", "6", ".", ".", ".", "3"],
        ["4", ".", ".", "8", ".", "3", ".", ".", "1"],
        ["7", ".", ".", ".", "2", ".", ".", ".", "6"],
        [".", "6", ".", ".", ".", ".", "2", "8", "."],
        [".", ".", ".", "4", "1", "9", ".", ".", "5"],
        [".", ".", ".", ".", "8", ".", ".", "7", "9"],
    ]
    print(f"Test 2: {solution.isValidSudoku(board2)}")    # False
    print("-----------------")

    # # Test 3: Invalid because "5" appears twice in the same row.
    # board3 = [
    #     ["5", "3", ".", ".", "7", ".", ".", ".", "."],
    #     ["6", ".", ".", "1", "9", "5", ".", ".", "."],
    #     [".", "9", "8", ".", ".", ".", ".", "6", "."],
    #     ["8", ".", ".", ".", "6", ".", ".", ".", "3"],
    #     ["4", ".", ".", "8", ".", "3", ".", ".", "1"],
    #     ["7", ".", ".", ".", "2", ".", ".", ".", "6"],
    #     [".", "6", ".", ".", ".", ".", "2", "8", "."],
    #     [".", ".", ".", "4", "1", "9", ".", ".", "5"],
    #     [".", ".", ".", ".", "8", ".", "5", "7", "9"],
    # ]
    # print(f"Test 3: {solution.isValidSudoku(board3)}")    # False
    # print("-----------------")

    # # Test 4: Invalid because "9" appears twice in the same column.
    # board4 = [
    #     ["5", "3", ".", ".", "7", ".", ".", ".", "."],
    #     ["6", ".", ".", "1", "9", "5", ".", ".", "."],
    #     [".", "9", "8", ".", ".", ".", ".", "6", "."],
    #     ["8", ".", ".", ".", "6", ".", ".", ".", "3"],
    #     ["4", ".", ".", "8", ".", "3", ".", ".", "1"],
    #     ["7", ".", ".", ".", "2", ".", ".", ".", "6"],
    #     [".", "6", ".", ".", ".", ".", "2", "8", "."],
    #     [".", ".", ".", "4", "1", "9", ".", ".", "5"],
    #     [".", ".", ".", ".", "9", ".", ".", "7", "9"],
    # ]
    # print(f"Test 4: {solution.isValidSudoku(board4)}")    # False
    # print("-----------------")

    # # Test 5: Completely empty board.
    # # There are no duplicates, so it is valid.
    # board5 = [
    #     [".", ".", ".", ".", ".", ".", ".", ".", "."],
    #     [".", ".", ".", ".", ".", ".", ".", ".", "."],
    #     [".", ".", ".", ".", ".", ".", ".", ".", "."],
    #     [".", ".", ".", ".", ".", ".", ".", ".", "."],
    #     [".", ".", ".", ".", ".", ".", ".", ".", "."],
    #     [".", ".", ".", ".", ".", ".", ".", ".", "."],
    #     [".", ".", ".", ".", ".", ".", ".", ".", "."],
    #     [".", ".", ".", ".", ".", ".", ".", ".", "."],
    #     [".", ".", ".", ".", ".", ".", ".", ".", "."],
    # ]
    # print(f"Test 5: {solution.isValidSudoku(board5)}")    # True
    # print("-----------------")

    # # Test 6: A completely filled valid Sudoku board.
    # board6 = [
    #     ["5", "3", "4", "6", "7", "8", "9", "1", "2"],
    #     ["6", "7", "2", "1", "9", "5", "3", "4", "8"],
    #     ["1", "9", "8", "3", "4", "2", "5", "6", "7"],
    #     ["8", "5", "9", "7", "6", "1", "4", "2", "3"],
    #     ["4", "2", "6", "8", "5", "3", "7", "9", "1"],
    #     ["7", "1", "3", "9", "2", "4", "8", "5", "6"],
    #     ["9", "6", "1", "5", "3", "7", "2", "8", "4"],
    #     ["2", "8", "7", "4", "1", "9", "6", "3", "5"],
    #     ["3", "4", "5", "2", "8", "6", "1", "7", "9"],
    # ]
    # print(f"Test 6: {solution.isValidSudoku(board6)}")    # True
    # print("-----------------")