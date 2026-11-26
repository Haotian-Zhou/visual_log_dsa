class Solution:
    def validTree(self, n, edges):
        # ------------------------------------------------------------------
        # Classic algorithm: Depth-First Search (DFS) cycle detection on an
        # UNDIRECTED graph, using a "parent" pointer (called `prev` here).
        #
        # A graph is a valid TREE only when BOTH of these are true:
        #   1. It has NO cycles (no loops).
        #   2. It is fully CONNECTED (every node can be reached from node 0).
        #
        # Main idea:
        #   - Start a DFS from node 0 and walk to each neighbor, going as deep
        #     as possible before backing up.
        #   - In an undirected graph every edge works in both directions
        #     (edge a-b means a->b AND b->a). So when we walk from node i to
        #     node j, node j will see node i in its own neighbor list. That is
        #     NOT a cycle. It is just the edge we came through. We skip it by
        #     remembering `prev`, the node we came from.
        #   - If we ever reach a node that is ALREADY visited by some other
        #     path, there must be a loop, so the graph is not a tree.
        #   - After the DFS, if we visited exactly n nodes, the graph is
        #     connected.
        # ------------------------------------------------------------------
        print(f"Input: n = {n}, edges = {edges}")

        # Edge case: a graph with 0 nodes is treated as a valid (empty) tree.
        if not n:
            print("n is 0 -> an empty graph is considered a valid tree")
            return True

        # Build an adjacency list: each node maps to a list of its neighbors.
        # Every node 0..n-1 starts with an empty neighbor list.
        adj = { i:[] for i in range(n) }

        # The graph is undirected, so store each edge in BOTH directions.
        for n1, n2 in edges:
            adj[n1].append(n2)
            adj[n2].append(n1)
            print(f"Add edge {n1} <-> {n2}")

        print("\nAdjacency list (node: neighbors):")
        for node in adj:
            print(f"  {node}: {adj[node]}")
        print()

        # Set of nodes the DFS has already visited.
        # It is used to detect cycles AND to count how many nodes we reached.
        visit = set()

        # dfs(i, prev)
        #   i    = the current node
        #   prev = the node we just came from (the "parent").
        #          The starting call uses -1 because node 0 has no parent.
        # Returns True if no cycle is found from this node, otherwise False.
        def dfs(i, prev):
            came_from = "start (no parent)" if prev == -1 else f"node {prev}"
            print(f"dfs({i}, prev={prev}): arrived at node {i} from {came_from}")

            # Arriving at a node that is already visited means we reached it
            # by a second, different path, so there is a cycle.
            if i in visit:
                print(f"  Node {i} is already in visit {sorted(visit)} -> CYCLE found! return False")
                return False

            # First time here: mark this node as visited.
            visit.add(i)
            print(f"  Mark node {i} as visited -> visit = {sorted(visit)}")

            # Explore every neighbor of the current node.
            for j in adj[i]:
                # Skip the parent. That edge is the one we just walked over,
                # so going back along it would falsely look like a cycle.
                if j == prev:
                    print(f"  Node {i}: neighbor {j} is the parent -> skip it")
                    continue

                print(f"  Node {i}: go deeper into neighbor {j}")
                # Recurse into the neighbor. If a cycle is found anywhere
                # deeper, stop immediately and pass False back up the chain.
                if not dfs(j, i):
                    print(f"  Node {i}: a cycle was reported via neighbor {j} -> return False")
                    return False

            # All neighbors were explored and no cycle was found from here.
            print(f"  Node {i}: all neighbors done, no cycle -> return True")
            return True

        # Original line: return dfs(0, -1) and n == len(visit)
        # It is split into two steps only so the DFS result can be printed.
        # The logic is identical:
        #   - dfs(0, -1) checks that there is NO cycle (starting from node 0).
        #   - n == len(visit) checks that ALL nodes were reached (connected).
        no_cycle = dfs(0, -1)
        print(f"\nDFS finished: no_cycle = {no_cycle}")
        print(f"Visited {len(visit)} of {n} nodes: {sorted(visit)}")
        if no_cycle:
            print(f"Connected check: n == len(visit) -> {n} == {len(visit)} -> {n == len(visit)}")
        return no_cycle and n == len(visit)


"""
// Java Solution
class Solution {
    public boolean validTree(int n, int[][] edges) {
        if (n == 0) {
            return true;
        }
        Map<Integer, List<Integer>> adj = new HashMap<>();
        for (int i = 0; i < n; i++) {
            adj.put(i, new ArrayList<>());
        }
        for (int[] edge : edges) {
            int n1 = edge[0];
            int n2 = edge[1];
            adj.get(n1).add(n2);
            adj.get(n2).add(n1);
        }

        Set<Integer> visit = new HashSet<>();
        return dfs(0, -1, adj, visit) && n == visit.size();
    }

    private boolean dfs(int i, int prev, Map<Integer, List<Integer>> adj, Set<Integer> visit) {
        if (visit.contains(i)) {
            return false;
        }

        visit.add(i);
        for (int j : adj.get(i)) {
            if (j == prev) {
                continue;
            }
            if (!dfs(j, i, adj, visit)) {
                return false;
            }
        }
        return true;
    }
}
"""

if __name__ == "__main__":
    solution = Solution()

    # Valid tree: connected, no cycle
    n1 = 5
    edges1 = [[0, 1], [0, 2], [0, 3], [1, 4]]
    print(f"Test 1: {solution.validTree(n1, edges1)}")    # True
    print("-----------------")

    # Has a cycle: 1 -> 2 -> 3 -> 1
    n2 = 5
    edges2 = [[0, 1], [1, 2], [2, 3], [1, 3], [1, 4]]
    print(f"Test 2: {solution.validTree(n2, edges2)}")    # False
    print("-----------------")

    # No cycle, but disconnected: {0, 1} and {2, 3}
    n3 = 4
    edges3 = [[0, 1], [2, 3]]
    print(f"Test 3: {solution.validTree(n3, edges3)}")    # False
    print("-----------------")

    # Single node, no edges
    n4 = 1
    edges4 = []
    print(f"Test 4: {solution.validTree(n4, edges4)}")    # True
    print("-----------------")

    # Straight line: 0 - 1 - 2 - 3
    n5 = 4
    edges5 = [[0, 1], [1, 2], [2, 3]]
    print(f"Test 5: {solution.validTree(n5, edges5)}")    # True
    print("-----------------")