from typing import List


class Solution:
    def pacificAtlantic(self, heights: List[List[int]]) -> List[List[int]]:
        # Classic algorithm: Depth-First Search (DFS) on a grid.
        # Instead of checking whether water from every cell can reach both oceans,
        # start at the ocean-facing borders and search inward.
        # Water can flow from a cell to a neighboring cell if the neighbor's
        # height is greater than or equal to the current cell's height.
        # A cell reachable from both oceans is included in the final answer.

        ROWS, COLS = len(heights), len(heights[0])

        # pac: cells that can reach the Pacific Ocean.
        # atl: cells that can reach the Atlantic Ocean.
        pac, atl = set(), set()

        def dfs(r, c, visit, prevHeight):
            # Stop if the cell is outside the grid or has already been visited.
            # Also stop if its height is lower than the previous cell's height.
            # We search backward from the ocean, so we can only move uphill
            # or stay at the same height.
            if (
                (r, c) in visit
                or r < 0
                or c < 0
                or r == ROWS
                or c == COLS
                or heights[r][c] < prevHeight
            ):
                print(
                    f"  DFS stop at ({r}, {c}): "
                    f"out of bounds, already visited, or height too low."
                )
                return

            # This cell can reach the ocean represented by this visited set.
            visit.add((r, c))
            print(
                f"  DFS visit ({r}, {c}), height={heights[r][c]}; "
                f"visited cells={len(visit)}"
            )

            # Explore the four neighboring cells.
            # Pass the current cell's height as the minimum allowed height.
            dfs(r + 1, c, visit, heights[r][c])
            dfs(r - 1, c, visit, heights[r][c])
            dfs(r, c + 1, visit, heights[r][c])
            dfs(r, c - 1, visit, heights[r][c])

        # Start DFS from every cell on the top and bottom borders.
        # The top border touches the Pacific; the bottom touches the Atlantic.
        for c in range(COLS):
            print(f"\nStart border DFS: top ({0}, {c}) -> Pacific")
            dfs(0, c, pac, heights[0][c])

            print(f"\nStart border DFS: bottom ({ROWS - 1}, {c}) -> Atlantic")
            dfs(ROWS - 1, c, atl, heights[ROWS - 1][c])

        # Start DFS from every cell on the left and right borders.
        # The left border touches the Pacific; the right touches the Atlantic.
        for r in range(ROWS):
            print(f"\nStart border DFS: left ({r}, {0}) -> Pacific")
            dfs(r, 0, pac, heights[r][0])

            print(f"\nStart border DFS: right ({r}, {COLS - 1}) -> Atlantic")
            dfs(r, COLS - 1, atl, heights[r][COLS - 1])

        # A cell belongs in the answer if it is reachable from both oceans.
        res = []
        print("\nChecking which cells can reach both oceans:")

        for r in range(ROWS):
            for c in range(COLS):
                if (r, c) in pac and (r, c) in atl:
                    print(
                        f"  ({r}, {c}), height={heights[r][c]} "
                        f"is reachable from BOTH oceans."
                    )
                    res.append([r, c])

        print(f"\nPacific reachable cells: {sorted(pac)}")
        print(f"Atlantic reachable cells: {sorted(atl)}")
        print(f"Final result: {res}")

        return res


"""
// Java Solution
class Solution {
    public List<List<Integer>> pacificAtlantic(int[][] heights) {
        int ROWS = heights.length;
        int COLS = heights[0].length;
        Set<List<Integer>> pac = new HashSet<>();
        Set<List<Integer>> atl = new HashSet<>();

        class DFS {
            void dfs(int r, int c, Set<List<Integer>> visit, int prevHeight) {
                if (visit.contains(Arrays.asList(r, c)) ||
                    r < 0 || c < 0 || r == ROWS || c == COLS ||
                    heights[r][c] < prevHeight) {
                    return;
                }

                visit.add(Arrays.asList(r, c));
                dfs(r + 1, c, visit, heights[r][c]);
                dfs(r - 1, c, visit, heights[r][c]);
                dfs(r, c + 1, visit, heights[r][c]);
                dfs(r, c - 1, visit, heights[r][c]);
            }
        }

        DFS dfsHelper = new DFS();

        for (int c = 0; c < COLS; c++) {
            dfsHelper.dfs(0, c, pac, heights[0][c]);
            dfsHelper.dfs(ROWS - 1, c, atl, heights[ROWS - 1][c]);
        }

        for (int r = 0; r < ROWS; r++) {
            dfsHelper.dfs(r, 0, pac, heights[r][0]);
            dfsHelper.dfs(r, COLS - 1, atl, heights[r][COLS - 1]);
        }

        List<List<Integer>> res = new ArrayList<>();
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (pac.contains(Arrays.asList(r, c)) &&
                    atl.contains(Arrays.asList(r, c))) {
                    res.add(Arrays.asList(r, c));
                }
            }
        }

        return res;
    }
}
"""


if __name__ == "__main__":
    solution = Solution()

    heights1 = [
        [1, 2, 2, 3, 5],
        [3, 2, 3, 4, 4],
        [2, 4, 5, 3, 1],
        [6, 7, 1, 4, 5],
        [5, 1, 1, 2, 4],
    ]
    print("\n========== Test 1 ==========")
    print(f"Input: {heights1}")
    print(f"Output: {solution.pacificAtlantic(heights1)}")
    # Expected: [[0, 4], [1, 3], [1, 4], [2, 2], [3, 0], [3, 1], [4, 0]]

    print("\n" + "=" * 60)

    heights2 = [[1]]
    print("\n========== Test 2 ==========")
    print(f"Input: {heights2}")
    print(f"Output: {solution.pacificAtlantic(heights2)}")
    # Expected: [[0, 0]]

    print("\n" + "=" * 60)

    heights3 = [
        [1, 2],
        [4, 3],
    ]
    print("\n========== Test 3 ==========")
    print(f"Input: {heights3}")
    print(f"Output: {solution.pacificAtlantic(heights3)}")
    # Expected: [[0, 1], [1, 0], [1, 1]]

    print("\n" + "=" * 60)

    heights4 = [
        [10, 10, 10],
        [10,  1, 10],
        [10, 10, 10],
    ]
    print("\n========== Test 4 ==========")
    print(f"Input: {heights4}")
    print(f"Output: {solution.pacificAtlantic(heights4)}")
    # Expected: all border cells; the center cell [1, 1] is excluded.