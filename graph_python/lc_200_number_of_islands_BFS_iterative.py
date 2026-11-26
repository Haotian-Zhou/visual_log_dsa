
from typing import List
from collections import deque


class Solution:
    def numIslands(self, grid: List[List[str]]) -> int:
        # Classic algorithm: Breadth-First Search (BFS).
        # Each piece of connected land ("1") forms an island.
        # Scan the grid, and whenever we find unvisited land, start BFS
        # to visit all connected land cells and count one new island.

        # An empty grid contains no islands.
        if not grid:
            print("The grid is empty. Number of islands: 0")
            return 0

        rows, cols = len(grid), len(grid[0])

        # Keep track of cells that have already been discovered.
        # A set prevents the same land cell from being processed repeatedly.
        visit = set()

        # Count how many separate islands we discover.
        islands = 0

        # Print the grid so we can see the starting board.
        print("Starting grid:")
        for row in grid:
            print(" ".join(row))
        print(f"Grid size: {rows} rows x {cols} columns")
        print("-" * 40)

        def bfs(r, c):
            # Start a BFS from the current land cell.
            # A queue processes discovered cells in first-in, first-out order.
            q = deque()
            visit.add((r, c))
            q.append((r, c))

            print(f"Starting BFS at land cell ({r}, {c})")

            while q:
                # Remove the next cell waiting to be processed.
                row, col = q.popleft()
                print(f"Processing cell ({row}, {col})")

                # Check the four neighboring cells:
                # down, up, right, and left.
                directions = [[1, 0], [-1, 0], [0, 1], [0, -1]]

                for dr, dc in directions:
                    r, c = row + dr, col + dc

                    # A neighbor must:
                    # 1. Be inside the grid.
                    # 2. Contain land ("1").
                    # 3. Not have been visited already.
                    if (
                        r in range(rows)
                        and c in range(cols)
                        and grid[r][c] == "1"
                        and (r, c) not in visit
                    ):
                        # Mark the cell when discovered so it cannot
                        # be added to the queue multiple times.
                        q.append((r, c))
                        visit.add((r, c))

                        print(
                            f"  Found connected land at ({r}, {c}); "
                            f"added to queue"
                        )

                print(f"  Queue after checking neighbors: {list(q)}")

            # BFS finishes when every reachable land cell is visited.
            print(f"Finished exploring the island from ({r}, {c})")
            print(f"Total visited land cells: {len(visit)}")
            print("-" * 40)

        # Scan every cell in the grid.
        for r in range(rows):
            for c in range(cols):
                # An unvisited land cell means we have found a new island.
                if grid[r][c] == "1" and (r, c) not in visit:
                    islands += 1
                    print(
                        f"Found a new island at ({r}, {c}). "
                        f"Island count: {islands}"
                    )

                    # Explore all land connected to this starting cell.
                    bfs(r, c)

        # Every island has now been counted.
        print(f"Finished scanning the grid. Total islands: {islands}")
        return islands


"""
// Java Solution
class Solution {
    public int numIslands(char[][] grid) {
        if (grid.length == 0) {
            return 0;
        }

        int rows = grid.length;
        int cols = grid[0].length;
        Set<String> visit = new HashSet<>();
        int islands = 0;

        void bfs(int r, int c) {
            Deque<int[]> q = new ArrayDeque<>();
            visit.add(r + "," + c);
            q.addLast(new int[]{r, c});

            while (!q.isEmpty()) {
                int[] cell = q.removeFirst();
                int row = cell[0];
                int col = cell[1];
                int[][] directions = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

                for (int[] direction : directions) {
                    r = row + direction[0];
                    c = col + direction[1];

                    if (r >= 0 && r < rows &&
                        c >= 0 && c < cols &&
                        grid[r][c] == '1' &&
                        !visit.contains(r + "," + c)) {
                        q.addLast(new int[]{r, c});
                        visit.add(r + "," + c);
                    }
                }
            }
        }

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c] == '1' &&
                    !visit.contains(r + "," + c)) {
                    bfs(r, c);
                    islands += 1;
                }
            }
        }

        return islands;
    }
}
"""


if __name__ == "__main__":
    solution = Solution()

    # print("TEST 1: Multiple islands")
    # grid1 = [
    #     ["1", "1", "1", "1", "0"],
    #     ["1", "1", "0", "1", "0"],
    #     ["1", "1", "0", "0", "0"],
    #     ["0", "0", "0", "0", "0"],
    # ]
    # print(f"Result: {solution.numIslands(grid1)}")  # 1
    # print("=" * 50)

    print("TEST 2: Three separate islands")
    grid2 = [
        ["1", "1", "0", "0", "0"],
        ["1", "1", "0", "0", "0"],
        ["0", "0", "1", "0", "0"],
        ["0", "0", "0", "1", "1"],
    ]
    print(f"Result: {solution.numIslands(grid2)}")  # 3
    print("=" * 50)

    # print("TEST 3: All water")
    # grid3 = [
    #     ["0", "0", "0"],
    #     ["0", "0", "0"],
    # ]
    # print(f"Result: {solution.numIslands(grid3)}")  # 0
    # print("=" * 50)

    # print("TEST 4: All land")
    # grid4 = [
    #     ["1", "1"],
    #     ["1", "1"],
    # ]
    # print(f"Result: {solution.numIslands(grid4)}")  # 1
    # print("=" * 50)

    # print("TEST 5: Empty grid")
    # grid5 = []
    # print(f"Result: {solution.numIslands(grid5)}")  # 0
