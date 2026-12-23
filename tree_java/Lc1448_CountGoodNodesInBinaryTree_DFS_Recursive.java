// Run: java Lc1448_CountGoodNodesInBinaryTree_DFS_Recursive.java

import java.util.*;

public class Lc1448_CountGoodNodesInBinaryTree_DFS_Recursive {

    // Print-only helper: names a node by its value, or "null" when there is no node,
    // e.g. 4 or null.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String nodeName(TreeNode node) {
        if (node == null) {
            return "null";
        }
        return String.valueOf(node.val);
    }

    // Print-only helper: shows a tree in level order the way LeetCode writes it,
    // e.g. [4, 7, 2, 9, null, null, 1]. Missing children inside the tree show as null,
    // trailing nulls are left out, and an empty tree shows as [].
    // It does NOT take part in the solution logic; it only builds text to print.
    // Java note: LinkedList is used as the queue because it accepts null entries,
    // while ArrayDeque throws NullPointerException on offer(null).
    private static String treeToString(TreeNode root) {
        List<String> items = new ArrayList<>();
        Queue<TreeNode> q = new LinkedList<>();
        q.offer(root);
        while (!q.isEmpty()) {
            TreeNode node = q.poll();
            if (node == null) {
                items.add("null");
            } else {
                items.add(String.valueOf(node.val));
                q.offer(node.left);
                q.offer(node.right);
            }
        }
        // Drop the trailing nulls, like LeetCode does
        while (!items.isEmpty() && items.get(items.size() - 1).equals("null")) {
            items.remove(items.size() - 1);
        }
        return items.toString();
    }

    // Print-only helper used by printTree: the number of levels in the tree
    // (0 for an empty tree, 1 for a single node).
    // It does NOT take part in the solution logic; it only measures the tree for drawing.
    private static int height(TreeNode node) {
        if (node == null) {
            return 0;
        }
        return 1 + Math.max(height(node.left), height(node.right));
    }

    // Print-only helper used by printHeap and printTree: centres text inside a fixed-width cell.
    static String center(String s, int width) {
        int total = Math.max(0, width - s.length());
        int left = total / 2;
        return " ".repeat(left) + s + " ".repeat(total - left);
    }

    // Print-only helper: draws the tree below root, each parent centred above its children,
    // with / and \ for the links that exist, e.g. for [1, 2, 3, 4, null, null, 5]:
    //              1
    //           /     \
    //        2           3
    //      /               \
    //     4                 5
    // A missing child leaves a gap. An empty tree prints (empty tree).
    // It does NOT take part in the solution logic; it only displays the state.
    private static void printTree(String label, TreeNode root) {
        System.out.println("  " + label);
        if (root == null) {
            System.out.println("    (empty tree)");
            return;
        }

        // Lay the tree out level by level as if it were full: level d has 2^d slots,
        // and the children of slot k sit in slots 2k and 2k + 1 of the next level.
        int depth = height(root);
        List<TreeNode[]> levels = new ArrayList<>();
        TreeNode[] level = new TreeNode[]{root};
        for (int d = 0; d < depth; d++) {
            levels.add(level);
            TreeNode[] next = new TreeNode[level.length * 2];
            for (int k = 0; k < level.length; k++) {
                if (level[k] != null) {
                    next[2 * k] = level[k].left;
                    next[2 * k + 1] = level[k].right;
                }
            }
            level = next;
        }

        // Every value is printed inside a cell of the same width
        int cell = 0;
        for (TreeNode[] row : levels) {
            for (TreeNode node : row) {
                if (node != null) {
                    cell = Math.max(cell, String.valueOf(node.val).length());
                }
            }
        }
        cell += 2;
        int width = ((1 << depth) - 1) * cell;

        for (int d = 0; d < depth; d++) {
            int indent = ((1 << (depth - d - 1)) - 1) * cell;
            int spacing = ((1 << (depth - d)) - 1) * cell;
            TreeNode[] nodes = levels.get(d);

            // The values of this level
            char[] valueLine = " ".repeat(width).toCharArray();
            for (int k = 0; k < nodes.length; k++) {
                if (nodes[k] != null) {
                    String text = center(String.valueOf(nodes[k].val), cell);
                    int col = indent + k * (cell + spacing);
                    for (int i = 0; i < text.length(); i++) {
                        valueLine[col + i] = text.charAt(i);
                    }
                }
            }
            System.out.println("    " + new String(valueLine).stripTrailing());

            // The links down to the next level: / halfway to a left child, \ to a right child
            if (d < depth - 1) {
                int childIndent = ((1 << (depth - d - 2)) - 1) * cell;
                int childSpacing = ((1 << (depth - d - 1)) - 1) * cell;
                char[] linkLine = " ".repeat(width).toCharArray();
                for (int k = 0; k < nodes.length; k++) {
                    if (nodes[k] == null) {
                        continue;
                    }
                    int parentCenter = indent + k * (cell + spacing) + cell / 2;
                    if (nodes[k].left != null) {
                        int childCenter = childIndent + (2 * k) * (cell + childSpacing) + cell / 2;
                        linkLine[(parentCenter + childCenter) / 2] = '/';
                    }
                    if (nodes[k].right != null) {
                        int childCenter = childIndent + (2 * k + 1) * (cell + childSpacing) + cell / 2;
                        // + 1 rounds up, so \ sits as close to its child as / does
                        linkLine[(parentCenter + childCenter + 1) / 2] = '\\';
                    }
                }
                System.out.println("    " + new String(linkLine).stripTrailing());
            }
        }
    }

    // Input helper: builds a tree from LeetCode's level order, with null for a missing child,
    // e.g. buildTree(4, 2, 7, 1, null, null, 9). buildTree() with no values returns null.
    // It does NOT take part in the solution logic; it only builds test input.
    private static TreeNode buildTree(Integer... levelOrder) {
        if (levelOrder.length == 0 || levelOrder[0] == null) {
            return null;
        }
        TreeNode root = new TreeNode(levelOrder[0]);
        Queue<TreeNode> q = new ArrayDeque<>();
        q.offer(root);
        int i = 1;
        while (!q.isEmpty() && i < levelOrder.length) {
            TreeNode node = q.poll();
            if (i < levelOrder.length && levelOrder[i] != null) {
                node.left = new TreeNode(levelOrder[i]);
                q.offer(node.left);
            }
            i++;
            if (i < levelOrder.length && levelOrder[i] != null) {
                node.right = new TreeNode(levelOrder[i]);
                q.offer(node.right);
            }
            i++;
        }
        return root;
    }

    // LeetCode's definition of a binary tree node.
    static class TreeNode {
        int val;
        TreeNode left;
        TreeNode right;

        TreeNode() {
        }

        TreeNode(int val) {
            this.val = val;
        }

        TreeNode(int val, TreeNode left, TreeNode right) {
            this.val = val;
            this.left = left;
            this.right = right;
        }
    }

    static class Solution {

        // LeetCode 1448. Count Good Nodes in Binary Tree
        // A node is good when no node on the path from the root down to it has a BIGGER value.
        // Given the root of a binary tree, return the number of good nodes.
        //
        // In the comments and the log, "node 4" means the node whose value is 4.
        // Equal values matter in this problem (a tie is good), so in Tests 1 and 2 two nodes have
        // the same value. The subtree drawn at the
        // start of each call shows which one it is.
        //
        // ============= TRAVERSAL: DFS, recursive, PREORDER + POSTORDER =============
        //   Search: Depth-First Search (DFS): follow one path all the way down before
        //           trying the next one.
        //   Style:  recursive: the call stack remembers where to come back to, and each call
        //           has its own maxVal and its own res.
        //   Order:  on the way DOWN (PREORDER work, before the calls): check the node against
        //           maxVal, then update maxVal for its children.
        //           On the way UP (POSTORDER work, after each call): add the child's count to
        //           res. Test 1 checks the nodes in the order 3, 1, 3, 4, 1, 5.
        //   Does the order matter here? Yes for parent and child: maxVal must include the node
        //           before it is passed down. No for left and right: the two subtrees do not
        //           affect each other, so either one could go first.
        //   Compare: ..._DFS_Iterative checks the nodes in the same order (PREORDER) with its
        //           own stack; ..._BFS_Iterative is LEVEL ORDER.
        // ============================================================================
        //
        // Classic algorithm: Recursive Depth-First Search (DFS) that carries information down.
        // Main idea: to know whether a node is good, only one number is needed: the biggest value
        // on the path above it. So each call receives that number (maxVal), checks its own node,
        // and passes the updated maximum on to its children. The counts travel the other way:
        // each call returns the number of good nodes in its own subtree.
        // !!! maxVal BELONGS TO ONE PATH, NOT TO THE WHOLE TREE: !!!
        //   maxVal is an int parameter, so every call has its own copy. A big value in the left
        //   subtree never reaches the right subtree. In Test 4 ([2, 9, 3]), node 3 is good even
        //   though 9 was visited before it, because 9 is not above it. With one shared field for
        //   the maximum, node 3 would be compared with 9 and the answer would be 2 (wrong: 3).
        // Time: O(n): each node is checked once, plus one short call per missing child.
        // Space: O(h), h = the tree's height, for the call stack: O(log n) for a balanced tree,
        // O(n) for a chain (Test 5).
        // Java note: LeetCode allows up to 100,000 nodes. A chain of about 10,000 nodes can
        // already overflow Java's default call stack (the limit depends on the machine). The two
        // iterative versions do not have this problem.
        public int goodNodes(TreeNode root) {
            printTree("whole tree:", root);

            // The root has nothing above it, so its own value is used as the starting maximum:
            // root.val >= root.val is true, so the root is always good.
            // LeetCode guarantees at least 1 node, so root is never null and root.val is safe.
            // Original code: return dfs(root, root.val);
            System.out.println("return dfs(root, root.val)");
            System.out.println("  first the call runs: dfs(" + root.val + ", " + root.val
                    + "), with the root's own value as the first maxVal");
            int result = dfs(root, root.val);

            System.out.println("\n--- back in goodNodes ---");
            printTree("whole tree (never changed by the traversal):", root);
            System.out.println("return dfs(root, root.val)");
            System.out.println("  goodNodes returns " + result + " (the number of good nodes in the whole tree)");
            return result;
        }

        // Returns the number of good nodes in the subtree at node.
        // maxVal = the biggest value on the path above node (for the root: its own value).
        private int dfs(TreeNode node, int maxVal) {
            if (node == null) {
                System.out.println("\n=== Entering dfs(node = null, maxVal = " + maxVal + ") === node == null -> return 0");
                System.out.println("  dfs(null, " + maxVal + ") returns 0 (no node here: nothing to count)");
                return 0;
            } else {
                // Print-only: the full header of a call that does more than its base case
                System.out.println("\n=== Entering dfs(node = " + node.val + ", maxVal = " + maxVal + ") ===");
                printTree("subtree at node = " + node.val + ":", node);
                System.out.println("node != null");
                System.out.println("  check node " + node.val + " against maxVal = " + maxVal);
            }

            // >= (not >) matters when node.val == maxVal:
            //  - It happens at the root (maxVal starts as root.val), and when an equal value is
            //    above the node and nothing is bigger (Test 2, the second 3).
            //  - A good node only needs nothing BIGGER above it, so a tie is good.
            //  - With >, Test 2 would return 1 (only node 4), not 3.
            // >>> PREORDER VISIT (way down): the node is checked before any node below it <<<
            int res = (node.val >= maxVal) ? 1 : 0;
            System.out.println("int res = (node.val >= maxVal) ? 1 : 0");
            if (node.val > maxVal) {
                System.out.println("  node.val = " + node.val + " > maxVal = " + maxVal
                        + ": bigger than everything above it -> GOOD, res = 1");
            } else if (node.val == maxVal) {
                System.out.println("  node.val = " + node.val + " == maxVal = " + maxVal
                        + ": a tie, nothing above it is bigger -> GOOD, res = 1");
            } else {
                System.out.println("  node.val = " + node.val + " < maxVal = " + maxVal
                        + ": a bigger value is above it -> NOT good, res = 0");
            }

            // From here on, maxVal includes this node: it is the maximum for the children.
            // Java note: maxVal is this call's own copy, so changing it does not change the
            // caller's maxVal.
            // Print-only: the value this call received. The solution logic never reads it.
            int maxValBefore = maxVal;
            maxVal = Math.max(maxVal, node.val);
            System.out.println("maxVal = Math.max(maxVal, node.val) = Math.max(" + maxValBefore + ", " + node.val
                    + ") = " + maxVal);
            if (maxVal > maxValBefore) {
                System.out.println("  maxVal: " + maxValBefore + " -> " + maxVal + " (this node is the new biggest value for its children)");
            } else {
                System.out.println("  maxVal stays " + maxVal);
            }

            // Original code: res += dfs(node.left, maxVal);
            // The result is stored first only so it can be printed; the calls run in the same order.
            System.out.println("res += dfs(node.left, maxVal)");
            System.out.println("  1. first the call runs: dfs(" + nodeName(node.left) + ", " + maxVal + ")");
            System.out.println("  2. then the count it returns is added to res (which is " + res + " for now)");
            int leftCount = dfs(node.left, maxVal);
            res += leftCount;
            // >>> POSTORDER WORK (way up): the left subtree's count is added after its call returns <<<
            System.out.println("\n--- back in dfs(node = " + node.val + ", maxVal = " + maxValBefore + ") ---");
            System.out.println("res += dfs(node.left, maxVal)");
            System.out.println("  the call returned " + leftCount + " -> res: " + (res - leftCount) + " + " + leftCount
                    + " = " + res);

            // maxVal is still this call's own value here: nothing the left subtree saw can
            // change it.
            // Original code: res += dfs(node.right, maxVal);
            System.out.println("res += dfs(node.right, maxVal)");
            System.out.println("  1. first the call runs: dfs(" + nodeName(node.right) + ", " + maxVal
                    + ") (maxVal is still " + maxVal + ": the left subtree cannot change it)");
            System.out.println("  2. then the count it returns is added to res (which is " + res + " for now)");
            int rightCount = dfs(node.right, maxVal);
            res += rightCount;
            System.out.println("\n--- back in dfs(node = " + node.val + ", maxVal = " + maxValBefore + ") ---");
            System.out.println("res += dfs(node.right, maxVal)");
            System.out.println("  the call returned " + rightCount + " -> res: " + (res - rightCount) + " + " + rightCount
                    + " = " + res);

            System.out.println("return res");
            System.out.println("  dfs(" + node.val + ", " + maxValBefore + ") returns " + res
                    + " (good nodes in the subtree at this node)");
            return res;
        }
    }

    /*
    // Java Solution
    class Solution {
        public int goodNodes(TreeNode root) {
            return dfs(root, root.val);
        }

        // returns the number of good nodes in the subtree at node; maxVal = biggest value above it
        private int dfs(TreeNode node, int maxVal) {
            if (node == null) {
                return 0;
            }

            int res = (node.val >= maxVal) ? 1 : 0;
            maxVal = Math.max(maxVal, node.val);
            res += dfs(node.left, maxVal);
            res += dfs(node.right, maxVal);
            return res;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def goodNodes(self, root: TreeNode) -> int:
            return self.dfs(root, root.val)

        # returns the number of good nodes in the subtree at node; max_val = biggest value above it
        def dfs(self, node: Optional[TreeNode], max_val: int) -> int:
            if not node:
                return 0

            res = 1 if node.val >= max_val else 0
            max_val = max(max_val, node.val)
            res += self.dfs(node.left, max_val)
            res += self.dfs(node.right, max_val)
            return res
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2, 4 (the maximum belongs to one path), 1, 3, 5, 6, 7 <<<

        // Test 1 hits every branch (LeetCode Example 1): bigger than everything above it (4 and 5),
        // a tie (the root and the lower 3), and a bigger value above it (both 1s); nodes with
        // two children (the root and 4), only a left child (the left 1), and none.
        // The good nodes are the root 3, the lower 3, 4 and 5.
        //
        //           3
        //        /     \
        //     1           4
        //   /           /   \
        //  3           1     5
        TreeNode root1 = buildTree(3, 1, 4, 3, null, 1, 5);
        System.out.println("Test 1 input:  " + treeToString(root1));
        System.out.println("Test 1 output: " + solution.goodNodes(root1));    // 4
        System.out.println("-----------------");

        // // Test 2. Best test to start with (LeetCode Example 2): one node of each kind below the root.
        // // The second 3 is a tie (good), 4 is bigger (good), and 2 has a 3 above it (not good).
        // //
        // //           3
        // //        /
        // //     3
        // //   /   \
        // //  4     2
        // TreeNode root2 = buildTree(3, 3, null, 4, 2);
        // System.out.println("Test 2 input:  " + treeToString(root2));
        // System.out.println("Test 2 output: " + solution.goodNodes(root2));    // 3
        // System.out.println("-----------------");

        // // Test 3. LeetCode Example 3. Single node: nothing is above the root, so it is always good
        // //
        // //  1
        // TreeNode root3 = buildTree(1);
        // System.out.println("Test 3 input:  " + treeToString(root3));
        // System.out.println("Test 3 output: " + solution.goodNodes(root3));    // 1
        // System.out.println("-----------------");

        // // Test 4. The maximum belongs to one path: 9 is visited before 3, but it is not above 3, so
        // // 3 is compared with 2 and is good. One shared maximum for the whole tree would give 2.
        // //
        // //     2
        // //   /   \
        // //  9     3
        // TreeNode root4 = buildTree(2, 9, 3);
        // System.out.println("Test 4 input:  " + treeToString(root4));
        // System.out.println("Test 4 output: " + solution.goodNodes(root4));    // 3
        // System.out.println("-----------------");

        // // Test 5. A chain with values going down: only the root is good
        // //
        // //           5
        // //        /
        // //     4
        // //   /
        // //  3
        // TreeNode root5 = buildTree(5, 4, null, 3);
        // System.out.println("Test 5 input:  " + treeToString(root5));
        // System.out.println("Test 5 output: " + solution.goodNodes(root5));    // 1
        // System.out.println("-----------------");

        // // Test 6. Negative values: -3 is bigger than -5 (good), -7 is not. Starting the maximum at
        // // 0 would give 0, because every value here is below 0.
        // //
        // //      -5
        // //     /   \
        // //  -3      -7
        // TreeNode root6 = buildTree(-5, -3, -7);
        // System.out.println("Test 6 input:  " + treeToString(root6));
        // System.out.println("Test 6 output: " + solution.goodNodes(root6));    // 2
        // System.out.println("-----------------");

        // // Test 7. Full tree with 3 levels and 7 different values, to compare the visit orders:
        // // DFS checks 4, 2, 1, 3, 6, 5, 7 (preorder). The good nodes are 4, 6 and 7.
        // //
        // //           4
        // //        /     \
        // //     2           6
        // //   /   \       /   \
        // //  1     3     5     7
        // TreeNode root7 = buildTree(4, 2, 6, 1, 3, 5, 7);
        // System.out.println("Test 7 input:  " + treeToString(root7));
        // System.out.println("Test 7 output: " + solution.goodNodes(root7));    // 3
        // System.out.println("-----------------");
    }
}
