from typing import List


class Solution:
    def exist(self, board: List[List[str]], word: str) -> bool:
        # Classic algorithm: Depth-First Search (DFS) + Backtracking.
        #
        # The idea is to start from every cell and try to build the word
        # one character at a time by moving up, down, left, or right.
        #
        # "path" remembers the cells currently being used so that we do not
        # use the same board cell more than once in one search path.
        #
        # If a path does not work, we backtrack by removing the current cell
        # from "path" and try another direction.

        # Print the initial board state.
        for row in board:
            print("  " + " ".join(row))

        ROWS, COLS = len(board), len(board[0])
        path = set()

        # This helper only prints the current board/search state.
        # It does NOT perform any part of the algorithm.
        def print_state(r, c, i, message):
            print(
                f"{message} | "
                f"position=({r}, {c}), "
                f"word_index={i}, "
                f"word_so_far='{word[:i]}', "
                f"path={path}"
            )
            print()

        def dfs(r, c, i):
            # If we have matched every character in the word,
            # the search was successful.
            if i == len(word):
                print_state(r, c, i, "SUCCESS: entire word matched")
                return True

            # Reject this cell if:
            # 1. It is outside the board.
            # 2. Its character does not match word[i].
            # 3. This cell has already been used in the current path.
            if (
                r < 0
                or c < 0
                or r >= ROWS
                or c >= COLS
                or word[i] != board[r][c]
                or (r, c) in path
            ):
                # Avoid trying to print board state for out-of-bounds cells.
                if 0 <= r < ROWS and 0 <= c < COLS:
                    if word[i] != board[r][c]:
                        print_state(r, c, i, f"REJECT '{board[r][c]}' mismatch word[{i}] {word[i]}")
                    elif (r, c) in path:
                        print_state(r, c, i, f"REJECT '{board[r][c]}' already in path")
                else:
                    print_state(r, c, i, "REJECT out-of-bounds")
                return False

            # We found the correct character, so add this cell to
            # the current search path.
            path.add((r, c))
            print_state(r, c, i, f"CHOOSE '{board[r][c]}'")

            # Try all four possible directions.
            #
            # The "or" operator short-circuits:
            # once one DFS call returns True, the remaining calls
            # are not executed.
            res = (
                dfs(r + 1, c, i + 1)
                or dfs(r - 1, c, i + 1)
                or dfs(r, c + 1, i + 1)
                or dfs(r, c - 1, i + 1)
            )

            # Backtracking:
            # remove this cell before returning so that another
            # possible search path can use this cell.
            path.remove((r, c))
            print_state(
                r,
                c,
                i,
                f"BACKTRACK from '{board[r][c]}' -> result={res}",
            )

            return res

        # The word can start from any cell in the board,
        # so try DFS from every possible starting position.
        for r in range(ROWS):
            for c in range(COLS):
                print(f"START DFS from ({r}, {c})")
                if dfs(r, c, 0):
                    print(f"FOUND '{word}' starting from ({r}, {c})")
                    return True

        print(f"'{word}' was not found.")
        return False

    """
    // Java Solution
    class Solution {
        private int ROWS;
        private int COLS;
        private Set<String> path;
        private char[][] board;
        private String word;

        public boolean exist(char[][] board, String word) {
            this.board = board;
            this.word = word;
            ROWS = board.length;
            COLS = board[0].length;
            path = new HashSet<>();

            for (int r = 0; r < ROWS; r++) {
                for (int c = 0; c < COLS; c++) {
                    if (dfs(r, c, 0)) {
                        return true;
                    }
                }
            }

            return false;
        }

        private boolean dfs(int r, int c, int i) {
            if (i == word.length()) {
                return true;
            }

            if (r < 0 || c < 0 || r >= ROWS || c >= COLS
                    || word.charAt(i) != board[r][c]
                    || path.contains(r + "," + c)) {
                return false;
            }

            path.add(r + "," + c);

            boolean res = dfs(r + 1, c, i + 1)
                    || dfs(r - 1, c, i + 1)
                    || dfs(r, c + 1, i + 1)
                    || dfs(r, c - 1, i + 1);

            path.remove(r + "," + c);

            return res;
        }
    }
    """


if __name__ == "__main__":
    solution = Solution()

    # # Test 1:
    # # A -> B -> C -> C can be formed through adjacent cells.
    # board1 = [
    #     ["A", "B", "C", "E"],
    #     ["S", "F", "C", "S"],
    #     ["A", "D", "E", "E"],
    # ]
    # word1 = "ABCCED"
    # print(f"Test 1: {solution.exist(board1, word1)}")  # True
    # print("-----------------")

    # Test 2:
    # The word "SEE" exists in the board.
    board2 = [
        ["A", "B", "C", "E"],
        ["S", "F", "C", "S"],
        ["A", "D", "E", "E"],
    ]
    word2 = "SEE"
    print(f"Test 2: {solution.exist(board2, word2)}")  # True
    print("-----------------")

    # # Test 3:
    # # "ABCB" cannot be formed because the same B cell would
    # # need to be used more than once in the same path.
    # board3 = [
    #     ["A", "B", "C", "E"],
    #     ["S", "F", "C", "S"],
    #     ["A", "D", "E", "E"],
    # ]
    # word3 = "ABCB"
    # print(f"Test 3: {solution.exist(board3, word3)}")  # False
    # print("-----------------")