// Run: java Lc104_MaximumDepthOfBinaryTree_DFS_Recursive.java

import java.util.*;

public class Lc104_MaximumDepthOfBinaryTree_DFS_Recursive {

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

        // LeetCode 104. Maximum Depth of Binary Tree
        // Given the root of a binary tree, return its maximum depth: the number of nodes on
        // the longest path from the root down to a leaf.
        //
        // In the comments and the log, "node 4" means the node whose value is 4
        // (every test uses distinct values, so each name points to exactly one node).
        //
        // Classic algorithm: Recursive Depth-First Search (DFS), postorder.
        // Main idea: the depth of a tree is its root's own level (1) plus the depth of its
        // deeper subtree: 1 + max(depth of left subtree, depth of right subtree).
        // Each subtree is a smaller binary tree, so the same rule applies to it, and an empty
        // tree (root == null) has depth 0, which stops the recursion.
        // Postorder means the node's own work (1 + max) happens after both of its children
        // have returned their depths, so depths are built from the leaves up: a leaf gets
        // 1 + max(0, 0) = 1, its parent 2, and so on.
        // Time: O(n): each node is visited by exactly one call, and each call does O(1) work
        // (plus one call on each null child, at most n + 1 of them in total).
        // Space: O(h), h = the tree's height, for the recursion (one call deeper per level):
        // O(log n) for a balanced tree (Test 8), O(n) for a chain (Test 7).
        // Java note: LeetCode allows up to 10^4 nodes, so a chain-shaped tree recurses
        // 10^4 calls deep. That still fits in Java's default call stack, but it is the reason
        // an iterative version (with an explicit stack or a BFS queue) is sometimes preferred.
        public int maxDepth(TreeNode root) {
            // An empty tree has no levels.
            if (root == null) {
                // Base case: one short block, since it runs once for every missing child
                System.out.println("\n=== Entering maxDepth(root = null) === root == null -> return 0");
                System.out.println("  maxDepth(null) returns 0 (empty subtree: no levels)");
                return 0;
            } else {
                // Print-only: the full header of a call that does more than its base case,
                // then why it did not return early
                System.out.println("\n=== Entering maxDepth(root = " + root.val + ") ===");
                printTree("subtree at root = " + root.val + ":", root);
                System.out.println("root != null");

                // Print-only: name which of the four shapes this node has. The same lines below
                // are right for all four: a missing child just returns depth 0.
                //  - both children:  1 (left 2, right 3)  -> 1 + max(depth under 2, depth under 3)
                //  - left only:      2 (left 4)           -> 1 + max(depth under 4, 0)
                //  - right only:     3 (right 5)          -> 1 + max(0, depth under 5)
                //  - leaf:           4 (no children)      -> 1 + max(0, 0) = 1
                if (root.left != null && root.right != null) {
                    System.out.println("  node " + root.val + " has left child " + root.left.val
                            + " and right child " + root.right.val + " -> its depth is 1 + the deeper of the two"
                            + " subtrees");
                } else if (root.left != null) {
                    System.out.println("  node " + root.val + " has only a left child (" + root.left.val
                            + ") -> the right side gives depth 0");
                } else if (root.right != null) {
                    System.out.println("  node " + root.val + " has only a right child (" + root.right.val
                            + ") -> the left side gives depth 0");
                } else {
                    System.out.println("  node " + root.val + " is a leaf -> both sides give depth 0,"
                            + " so its depth is 1");
                }
            }

            // Original code: return 1 + Math.max(maxDepth(root.left), maxDepth(root.right));
            // The two recursive calls are stored in local variables first, so each result can
            // be printed when its call returns. Java evaluates method arguments from left to
            // right, so maxDepth(root.left) still runs before maxDepth(root.right), and the
            // returned value is the same.
            System.out.println("  calling maxDepth(root.left) = maxDepth(" + nodeName(root.left) + ")");
            int leftDepth = maxDepth(root.left);
            System.out.println("\n--- back in maxDepth(root = " + root.val + ") ---");
            System.out.println("int leftDepth = maxDepth(root.left)");
            if (root.left != null) {
                System.out.println("  leftDepth = " + leftDepth + " (the subtree under node " + root.left.val
                        + " has " + leftDepth + " level(s))");
            } else {
                System.out.println("  leftDepth = 0 (root.left is null: no levels on the left)");
            }

            System.out.println("  calling maxDepth(root.right) = maxDepth(" + nodeName(root.right) + ")");
            int rightDepth = maxDepth(root.right);
            System.out.println("\n--- back in maxDepth(root = " + root.val + ") ---");
            System.out.println("int rightDepth = maxDepth(root.right)");
            if (root.right != null) {
                System.out.println("  rightDepth = " + rightDepth + " (the subtree under node " + root.right.val
                        + " has " + rightDepth + " level(s))");
            } else {
                System.out.println("  rightDepth = 0 (root.right is null: no levels on the right)");
            }

            // Node root adds its own level on top of the deeper side.
            System.out.println("return 1 + Math.max(leftDepth, rightDepth)");
            System.out.println("  1 + max(" + leftDepth + ", " + rightDepth + ") = "
                    + (1 + Math.max(leftDepth, rightDepth)));
            // Print-only: say which side was deeper
            if (leftDepth > rightDepth) {
                System.out.println("  the left side is deeper: node " + root.val + "'s level + " + leftDepth
                        + " level(s) on the left");
            } else if (rightDepth > leftDepth) {
                System.out.println("  the right side is deeper: node " + root.val + "'s level + " + rightDepth
                        + " level(s) on the right");
            } else if (leftDepth > 0) {
                System.out.println("  both sides are equally deep (" + leftDepth + "): node " + root.val
                        + "'s level + " + leftDepth);
            } else {
                System.out.println("  both sides are empty: node " + root.val + " is a leaf, only its own level");
            }
            System.out.println("  maxDepth(" + root.val + ") returns " + (1 + Math.max(leftDepth, rightDepth)));
            return 1 + Math.max(leftDepth, rightDepth);
        }
    }

    /*
    // Java Solution
    class Solution {
        public int maxDepth(TreeNode root) {
            if (root == null) {
                return 0;
            }

            return 1 + Math.max(maxDepth(root.left), maxDepth(root.right));
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def maxDepth(self, root: Optional[TreeNode]) -> int:
            if not root:
                return 0

            return 1 + max(self.maxDepth(root.left), self.maxDepth(root.right))
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2, 1, 3, 4, 8, 7, 6, 5 <<<

        // Test 1 hits every branch: root == null (the missing children), root != null, all
        // four node shapes: both children (node 1), left child only (node 2), right child
        // only (node 3), leaf (nodes 4 and 5), and every way the max can go: left deeper
        // (node 2: 1 vs 0), right deeper (node 3: 0 vs 1), both equally deep (node 1: 2 vs 2)
        // and both empty (the leaves 4 and 5).
        // No branch is rare: each one only needs a node of that shape.
        //
        //           1
        //        /     \
        //     2           3
        //   /               \
        //  4                 5
        TreeNode root1 = buildTree(1, 2, 3, 4, null, null, 5);
        System.out.println("Test 1 input:  " + treeToString(root1));
        System.out.println("Test 1 output: " + solution.maxDepth(root1));    // 3
        System.out.println("-----------------");

        // // Test 2. Best test to start with: the smallest tree where the two sides differ:
        // // node 1 gets 2 from the left (node 2 -> node 4) and 1 from the right (node 3),
        // // and keeps the larger one.
        // //
        // //           1
        // //        /     \
        // //     2           3
        // //   /
        // //  4
        // TreeNode root2 = buildTree(1, 2, 3, 4);
        // System.out.println("Test 2 input:  " + treeToString(root2));
        // System.out.println("Test 2 output: " + solution.maxDepth(root2));    // 3
        // System.out.println("-----------------");

        // // Test 3. LeetCode Example 1. The right side (node 20) is deeper than the left (node 9)
        // //
        // //              3
        // //           /       \
        // //      9               20
        // //                     /   \
        // //                  15      7
        // TreeNode root3 = buildTree(3, 9, 20, null, null, 15, 7);
        // System.out.println("Test 3 input:  " + treeToString(root3));
        // System.out.println("Test 3 output: " + solution.maxDepth(root3));    // 3
        // System.out.println("-----------------");

        // // Test 4. LeetCode Example 2. Right child only: the left side gives 0
        // //
        // //     1
        // //       \
        // //        2
        // TreeNode root4 = buildTree(1, null, 2);
        // System.out.println("Test 4 input:  " + treeToString(root4));
        // System.out.println("Test 4 output: " + solution.maxDepth(root4));    // 2
        // System.out.println("-----------------");

        // // Test 5. Empty tree (LeetCode allows 0 nodes): root == null at the first call -> 0
        // //
        // // (empty tree)
        // TreeNode root5 = buildTree();
        // System.out.println("Test 5 input:  " + treeToString(root5));
        // System.out.println("Test 5 output: " + solution.maxDepth(root5));    // 0
        // System.out.println("-----------------");

        // // Test 6. Single node: a leaf, 1 + max(0, 0) = 1
        // //
        // //  1
        // TreeNode root6 = buildTree(1);
        // System.out.println("Test 6 input:  " + treeToString(root6));
        // System.out.println("Test 6 output: " + solution.maxDepth(root6));    // 1
        // System.out.println("-----------------");

        // // Test 7. A chain of left children: the depth equals the number of nodes, and the
        // // recursion is as deep as the tree (the O(n) worst case of the space bound)
        // //
        // //           3
        // //        /
        // //     2
        // //   /
        // //  1
        // TreeNode root7 = buildTree(3, 2, null, 1);
        // System.out.println("Test 7 input:  " + treeToString(root7));
        // System.out.println("Test 7 output: " + solution.maxDepth(root7));    // 3
        // System.out.println("-----------------");

        // // Test 8. Full tree with 3 levels: both sides are equally deep at every node
        // //
        // //           1
        // //        /     \
        // //     2           3
        // //   /   \       /   \
        // //  4     5     6     7
        // TreeNode root8 = buildTree(1, 2, 3, 4, 5, 6, 7);
        // System.out.println("Test 8 input:  " + treeToString(root8));
        // System.out.println("Test 8 output: " + solution.maxDepth(root8));    // 3
        // System.out.println("-----------------");
    }
}
