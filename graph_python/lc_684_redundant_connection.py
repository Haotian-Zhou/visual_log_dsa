from typing import List


# ---------------------------------------------------------------
# Print-only visualization helper (does NOT do any solution logic).
# Union-Find is really a "forest" of small trees hidden inside two
# arrays, which is hard to picture, so this prints it as a table.
# It only READS par/rank. It never changes them.
# Note: rank values only matter for ROOT nodes; for non-root nodes
# they are just leftover numbers from before they were merged.
# ---------------------------------------------------------------
def print_dsu_state(par, rank):
    nodes = range(1, len(par))  # node 0 is unused (nodes are labeled 1..N)
    print("      node   : " + " ".join(f"{i:>2}" for i in nodes))
    print("      parent : " + " ".join(f"{par[i]:>2}" for i in nodes))
    print("      rank   : " + " ".join(f"{rank[i]:>2}" for i in nodes))
    # A node whose parent is itself is a root (the "leader" of its group).
    roots = [i for i in nodes if par[i] == i]
    print(f"      roots (group leaders): {roots}")


class Solution:
    def findRedundantConnection(self, edges: List[List[int]]) -> List[int]:
        # Classic algorithm: Union-Find / Disjoint Set Union (DSU)
        #   with Path Compression + Union by Rank
        #   (here "rank" actually stores the SIZE of each group).
        #
        # Main idea:
        #   - Every node starts in its own group.
        #   - Each node stores a "parent". Following parents upward leads to
        #     the ROOT, which acts as the ID / leader of that group.
        #   - find(x)     -> returns the root of x's group.
        #   - union(a, b) -> merges the groups of a and b into one group.
        #
        # Why it works for this problem:
        #   The graph was a tree (no cycles) plus ONE extra edge, and that
        #   extra edge creates exactly one cycle. We add the edges one by one.
        #   If an edge connects two nodes that are ALREADY in the same group,
        #   a path between them already exists, so this edge closes a cycle
        #   and is redundant.
        #   A cycle can only "close" when its LAST edge (in input order) is
        #   processed, so the first such edge we detect is exactly the answer
        #   the problem wants (the redundant edge that appears last in input).

        # A tree with N nodes has N - 1 edges. We have one extra edge,
        # so the number of nodes equals the number of edges.
        N = len(edges)

        # par[i] = parent of node i. At the start every node is its own parent,
        # meaning every node is alone in its own group.
        # Size is N + 1 because nodes are labeled 1..N (index 0 is unused).
        par = [i for i in range(N + 1)]  # ith node -> parent (1 - n)

        # rank[i] = how many nodes are in the group whose root is i.
        # Every group starts with exactly 1 node.
        rank = [1] * (N + 1)

        print(f"edges = {edges}")
        print(f"Initial state: {N} nodes, each node is its own group")
        print_dsu_state(par, rank)

        # find(n): return the root (leader) of n's group.
        # Path compression: while returning from the recursion, make n point
        # DIRECTLY at the root. This flattens the tree so future find() calls
        # on n (and nodes below it) are much faster.
        # (find and union are nested functions, so they can use par and rank.)
        def find(n):
            # If n is not its own parent, it is not the root, so keep climbing.
            if n != par[n]:
                old_parent = par[n]  # saved only so we can print the change
                par[n] = find(par[n])
                if par[n] != old_parent:
                    print(f"      path compression: node {n} now points directly "
                          f"to root {par[n]} (was {old_parent})")
            return par[n]

        # union(n1, n2): try to merge the groups containing n1 and n2.
        # Returns True  -> the groups were different and are now merged.
        # Returns False -> they were already in the same group (cycle found!).
        def union(n1, n2):
            # Find the leader of each endpoint's group.
            p1, p2 = find(n1), find(n2)
            print(f"    find({n1}) -> root {p1},  find({n2}) -> root {p2}")

            # Same leader means n1 and n2 are already connected.
            # Adding this edge would create a cycle, so we refuse to merge.
            if p1 == p2:
                print(f"    Same root ({p1}): nodes {n1} and {n2} are ALREADY "
                      f"connected -> this edge creates a CYCLE!")
                return False

            # Union by rank (size): attach the SMALLER group under the BIGGER
            # group's root. This keeps the trees shallow so find() stays fast.
            if rank[p1] > rank[p2]:
                print(f"    rank[{p1}]={rank[p1]} > rank[{p2}]={rank[p2]} "
                      f"-> attach root {p2} under root {p1}")
                par[p2] = p1
                rank[p1] += rank[p2]  # p1's group now also contains p2's nodes
            else:
                # When sizes are equal (or p2 is bigger), p1 goes under p2.
                print(f"    rank[{p1}]={rank[p1]} <= rank[{p2}]={rank[p2]} "
                      f"-> attach root {p1} under root {p2}")
                par[p1] = p2
                rank[p2] += rank[p1]  # p2's group now also contains p1's nodes
            return True

        # Process the edges in the given order.
        # The first edge whose endpoints are already connected is the answer.
        # (The problem guarantees such an edge exists, so this loop always
        # returns and no return statement is needed after it.)
        for n1, n2 in edges:
            print(f"\n  Edge [{n1}, {n2}]:")
            if not union(n1, n2):
                print(f"  => Redundant edge found: [{n1}, {n2}]")
                return [n1, n2]
            print("    Groups merged. State now:")
            print_dsu_state(par, rank)


"""
// Java Solution
class Solution {
    private int[] par;
    private int[] rank;

    public int[] findRedundantConnection(int[][] edges) {
        int N = edges.length;
        par = new int[N + 1];
        rank = new int[N + 1];
        for (int i = 0; i <= N; i++) {
            par[i] = i;
            rank[i] = 1;
        }

        for (int[] edge : edges) {
            int n1 = edge[0], n2 = edge[1];
            if (!union(n1, n2)) {
                return new int[]{n1, n2};
            }
        }
        return new int[0];
    }

    private int find(int n) {
        if (n != par[n]) {
            par[n] = find(par[n]);
        }
        return par[n];
    }

    private boolean union(int n1, int n2) {
        int p1 = find(n1), p2 = find(n2);
        if (p1 == p2) {
            return false;
        }

        if (rank[p1] > rank[p2]) {
            par[p2] = p1;
            rank[p1] += rank[p2];
        } else {
            par[p1] = p2;
            rank[p2] += rank[p1];
        }
        return true;
    }
}
"""

if __name__ == "__main__":
    solution = Solution()

    edges1 = [[1, 2], [1, 3], [2, 3]]
    print(f"Test 1: {solution.findRedundantConnection(edges1)}")    # [2, 3]
    print("-----------------")

    edges2 = [[1, 2], [2, 3], [3, 4], [1, 4], [1, 5]]
    print(f"Test 2: {solution.findRedundantConnection(edges2)}")    # [1, 4]
    print("-----------------")

    # This test shows path compression in action (node 1 gets re-pointed).
    edges3 = [[1, 2], [3, 4], [2, 4], [1, 4]]
    print(f"Test 3: {solution.findRedundantConnection(edges3)}")    # [1, 4]
    print("-----------------")

    edges4 = [[3, 4], [1, 2], [2, 4], [3, 5], [2, 5]]
    print(f"Test 4: {solution.findRedundantConnection(edges4)}")    # [2, 5]
    print("-----------------")