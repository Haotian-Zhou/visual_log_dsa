from typing import List


class Solution:
    def countComponents(self, n: int, edges: List[List[int]]) -> int:
        # Classic algorithm: Union-Find / Disjoint Set Union (DSU)
        # Main idea:
        #   - Each node starts in its own group (component).
        #   - Every group has one "root" node that represents it.
        #   - find(x) returns the root of x's group.
        #   - union(a, b) merges the groups of a and b if they are different.
        # Why it fits this problem:
        #   - Start with n separate components.
        #   - Every edge that connects two DIFFERENT groups merges them,
        #     so the number of components goes down by exactly 1.
        #   - An edge inside the same group changes nothing.
        #   - After processing all edges, the remaining count is the answer.
        #
        # Two classic DSU optimizations are used here:
        #   1) Path compression (the "path halving" form) inside find():
        #      nodes are re-pointed closer to the root while we search,
        #      so future find() calls are faster.
        #   2) Union by rank inside union():
        #      the smaller group is attached under the bigger one,
        #      which keeps the trees shallow.
        #      Note: here "rank" actually stores the SIZE of each group
        #      (number of nodes), and it is only meaningful for root nodes.

        # par[i] = parent of node i. At the start every node is its own parent,
        # meaning every node is the root of its own one-node group.
        par = [i for i in range(n)]

        # rank[i] = size of the group whose root is i. Every group starts with 1 node.
        rank = [1] * n

        print(f"Start: n = {n}, edges = {edges}")
        print(f"  node = {list(range(n))}")
        print(f"  par  = {par}")
        print(f"  rank = {rank}")
        print(f"  Every node is its own component -> res starts at {n}")

        def find(n1):
            print(f"---find({n1})---")
            # Walk up parent pointers until we reach a root.
            # A root is a node whose parent is itself (res == par[res]).
            res = n1

            while res != par[res]:
                # Path compression (path halving):
                # point this node to its grandparent, skipping one level.
                # This flattens the tree a little more every time we search.
                print(f"    find({n1}): node {res} is not a root (parent = {par[res]}) "
                      f"-> compress: par[{res}] = grandparent {par[par[res]]}")
                par[res] = par[par[res]]

                # Move up to the (new) parent and keep searching.
                res = par[res]
                print(f"    find({n1}): move up to node {res}")

            print(f"    find({n1}) -> root is {res}")
            return res

        def union(n1, n2):
            print(f"---union({n1},{n2})---")
            # Find the root (group leader) of each endpoint of the edge.
            p1, p2 = find(n1), find(n2)
            print(f"  Roots: find({n1}) = {p1}, find({n2}) = {p2}")

            # Same root means both nodes are already in the same component.
            # This edge does not merge anything, so return 0 (no change to count).
            if p1 == p2:
                print(f"  Same root {p1} -> already connected, nothing to merge (return 0)")
                return 0 # False

            # Different roots -> merge the two groups.
            # Attach the smaller group under the larger one to keep trees short.
            if rank[p2] > rank[p1]:
                print(f"  rank[{p2}] = {rank[p2]} > rank[{p1}] = {rank[p1]} "
                      f"-> attach root {p1} under root {p2}")
                par[p1] = p2
                rank[p2] += rank[p1]  # p2's group now also contains p1's nodes
            else:
                print(f"  rank[{p2}] = {rank[p2]} <= rank[{p1}] = {rank[p1]} "
                      f"-> attach root {p2} under root {p1}")
                par[p2] = p1
                rank[p1] += rank[p2]  # p1's group now also contains p2's nodes

            # A real merge happened, so the number of components drops by 1.
            print("  Two components merged into one (return 1)")
            return 1 # True

        # Start by assuming every node is its own separate component.
        res = n

        # Process each edge: if it joins two different components,
        # union() returns 1 and we subtract it from the component count.
        for n1, n2 in edges:
            print(f"\nEdge [{n1}, {n2}]:")
            # res -= union(n1, n2)
            if union(n1, n2):   # a real merge happened
                res -= 1        # one fewer group
            # else: same group already, do nothing
            print(f"  node = {list(range(n))}")
            print(f"  par  = {par}")
            print(f"  rank = {rank}")
            print(f"  Components so far: res = {res}")

        print(f"\nFinal number of connected components: {res}")
        return res


"""
// Java Solution
class Solution {
    private int[] par;
    private int[] rank;

    public int countComponents(int n, int[][] edges) {
        par = new int[n];
        rank = new int[n];
        for (int i = 0; i < n; i++) {
            par[i] = i;
            rank[i] = 1;
        }

        int res = n;
        for (int[] edge : edges) {
            res -= union(edge[0], edge[1]);
        }
        return res;
    }

    private int find(int n1) {
        int res = n1;
        while (res != par[res]) {
            par[res] = par[par[res]];
            res = par[res];
        }
        return res;
    }

    private int union(int n1, int n2) {
        int p1 = find(n1);
        int p2 = find(n2);

        if (p1 == p2) {
            return 0;
        }

        if (rank[p2] > rank[p1]) {
            par[p1] = p2;
            rank[p2] += rank[p1];
        } else {
            par[p2] = p1;
            rank[p1] += rank[p2];
        }
        return 1;
    }
}
"""

if __name__ == "__main__":
    solution = Solution()

    # n1 = 5
    # edges1 = [[0, 1], [1, 2], [3, 4]]
    # print(f"Test 1: {solution.countComponents(n1, edges1)}")    # 2
    # print("-----------------")

    # n2 = 5
    # edges2 = [[0, 1], [1, 2], [2, 3], [3, 4]]
    # print(f"Test 2: {solution.countComponents(n2, edges2)}")    # 1
    # print("-----------------")

    # n3 = 4
    # edges3 = []
    # print(f"Test 3: {solution.countComponents(n3, edges3)}")    # 4
    # print("-----------------")

    # # Last edge is redundant (same root) and also triggers path compression
    # n4 = 4
    # edges4 = [[0, 1], [2, 3], [1, 2], [0, 3]]
    # print(f"Test 4: {solution.countComponents(n4, edges4)}")    # 1
    # print("-----------------")

    # # Edge [5, 2] triggers the "rank[p2] > rank[p1]" branch
    # n5 = 6
    # edges5 = [[2, 3], [3, 4], [5, 2], [0, 1]]
    # print(f"Test 5: {solution.countComponents(n5, edges5)}")    # 2
    # print("-----------------")

    n6 = 7
    edges6 = [[0, 1], [0, 2], [3, 4], [3, 0], [4, 2], [5, 6]]
    print(f"Test 6: {solution.countComponents(n6, edges6)}")    # 2
    print("-----------------")