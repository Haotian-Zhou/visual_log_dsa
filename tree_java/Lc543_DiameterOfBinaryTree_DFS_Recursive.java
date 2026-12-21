// Run: java Lc543_DiameterOfBinaryTree_DFS_Recursive.java

import java.util.*;

public class Lc543_DiameterOfBinaryTree_DFS_Recursive {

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

        // LeetCode 543. Diameter of Binary Tree
        // Given the root of a binary tree, return the length of its diameter: the longest path
        // between any two nodes, counted in edges (links), not nodes. The path may or may not
        // pass through the root.
        //
        // In the comments and the log, "node 4" means the node whose value is 4
        // (every test uses distinct values, so each name points to exactly one node).
        //
        // ============================ What "top node" means ============================
        // A path's top node is the one node on the path that is closest to the root: the
        // place where the path turns. Every path has exactly one top node:
        //          1           path 4 - 2 - 1 - 3 - 5: top node 1 (it turns at 1)
        //        /   \         path 4 - 2 - 1:         top node 1
        //       2     3        path 4 - 2:             top node 2 (it never reaches 1)
        //      /       \       path 4 alone:           top node 4 (0 edges)
        //     4         5
        //  - From its top node, a path goes down at most one way into the left subtree and
        //    at most one way into the right subtree. It can never go up, and never split.
        //  - Going down the left side as far as possible takes exactly left edges, where
        //    left = dfs(root.left) is the height of the left subtree counted in NODES: one
        //    edge from the top node into its left child, then left - 1 edges inside the
        //    left subtree. The same holds for right.
        //  - So the longest path whose top node is root has left + right edges.
        //  - Every node is the top node of some paths, so the longest path of all (the
        //    diameter) is the largest left + right over all nodes.
        // ================================================================================
        //
        // ================== TRAVERSAL: DFS, recursive, POSTORDER ==================
        //   Search: Depth-First Search (DFS): follow one path all the way down before
        //           trying the next one.
        //   Style:  recursive: dfs calls itself on root.left, then on root.right, and the
        //           call stack remembers where to come back to. Each call returns one int:
        //           the height of its subtree.
        //   Order:  POSTORDER: a node's own work (res = max(res, left + right), then
        //           return 1 + max(left, right)) happens AFTER both of its children have
        //           returned: left subtree, right subtree, then the node.
        //           Test 1 visits 4, 2, 5, 3, 1.
        //   Does the order matter here? Yes: a node needs left and right, the heights of
        //           BOTH of its subtrees, before it can do either line. In preorder (node
        //           first) neither height would be known yet. Left before right does not
        //           matter: swapping the two calls gives the same left + right.
        // ==========================================================================
        //
        // Classic algorithm: Recursive Depth-First Search (DFS) that returns one value up the
        // tree (the height) and keeps a second value on the side (res, the best path so far).
        // This "return the height, update a best answer" pattern also solves LeetCode 124
        // (Binary Tree Maximum Path Sum) and 110 (Balanced Binary Tree).
        // Main idea: try every node as the top node of a path (see above). With the heights
        // of its two subtrees, the longest path that turns at the node has left + right
        // edges. res keeps the largest of them, so once every node has been visited, res is
        // the diameter.
        // Each call gives two different numbers, don't mix them up:
        //   - recorded in res:  left + right (BOTH sides): the path turns at this node.
        //   - returned:         1 + max(left, right) (ONE side only): the parent can extend
        //                       only one branch of this node, because a path cannot split.
        // dfs is exactly LeetCode 104's maxDepth (1 + max(left, right), 0 for null) plus the
        // one res line.
        // Why this problem fits: the longest path does not have to pass through the root
        // (Test 2: it turns at node 2), so the root alone is not enough. Every path has one
        // top node, and dfs visits every node, so every path is counted at its top node.
        // Time: O(n): each node is visited by exactly one call, and each call does O(1) work
        // (plus one call on each null child, at most n + 1 of them in total).
        // Space: O(h), h = the tree's height, for the recursion (one call deeper per level):
        // O(log n) for a balanced tree (Test 8), O(n) for a chain (Test 7).
        // Java note: LeetCode allows up to 10^4 nodes, so a chain-shaped tree recurses
        // 10^4 calls deep. That still fits in Java's default call stack.

        // Python: res = 0, then nonlocal res inside the nested function dfs
        // Java note: Java has no nested functions and no nonlocal. dfs becomes a private
        // helper method, and res becomes a field of Solution, so dfs can change it. A local
        // variable of diameterOfBinaryTree could not be changed from dfs. The field is reset
        // to 0 at the start of diameterOfBinaryTree, so each call on the same Solution
        // object starts fresh (main uses one object for every test).
        // Another common form: pass an int[] res = {0} into dfs and update res[0].
        private int res;

        public int diameterOfBinaryTree(TreeNode root) {
            System.out.println("\n=== diameterOfBinaryTree(root = " + nodeName(root) + ") ===");
            printTree("whole tree:", root);

            res = 0;
            System.out.println("res = 0");
            System.out.println("  res = the longest path found so far, in edges: none yet for this tree");

            System.out.println("  calling dfs(root) = dfs(" + nodeName(root) + ")");
            dfs(root);
            System.out.println("\n--- back in diameterOfBinaryTree(root = " + nodeName(root) + ") ---");
            System.out.println("dfs(root)");
            if (root != null) {
                System.out.println("  every node has been the top node once, so res = " + res
                        + " is the longest path of all");
                System.out.println("  (dfs's own return value, the height of the whole tree, is not used)");
            } else {
                System.out.println("  dfs(null) returned at once: there are no nodes, so res stays 0");
            }
            printTree("whole tree (never changed by the search):", root);

            System.out.println("return res");
            if (root != null) {
                System.out.println("  diameterOfBinaryTree returns res = " + res
                        + " (the longest path between any two nodes has " + res + " edge(s))");
            } else {
                System.out.println("  diameterOfBinaryTree returns res = 0 (an empty tree has no paths)");
            }
            return res;
        }

        // Returns the height of the subtree at root, counted in NODES: the number of nodes
        // on the longest path from root straight down to a leaf (0 for an empty subtree).
        // Along the way it records in res the longest path whose top node is root.
        // (root here is the root of the subtree this call works on, not of the whole tree.)
        private int dfs(TreeNode root) {
            // Python: if not root:
            // An empty subtree has no nodes, so its height is 0.
            if (root == null) {
                // Base case: one short block, since it runs once for every missing child
                System.out.println("\n=== Entering dfs(root = null) === root == null -> return 0");
                System.out.println("  dfs(null) returns 0 (empty subtree: no nodes, height 0)");
                return 0;
            } else {
                // Print-only: the full header of a call that does more than its base case,
                // then why it did not return early
                System.out.println("\n=== Entering dfs(root = " + root.val + ") ===");
                printTree("subtree at root = " + root.val + ":", root);
                System.out.println("root != null");

                // Print-only: name which of the four shapes this node has. The same lines below
                // are right for all four: a missing child just returns height 0.
                //  - both children:  1 (left 2, right 3)  -> the path can turn here, down both sides
                //  - left only:      2 (left 4)           -> right = 0: the path only goes down the left
                //  - right only:     3 (right 5)          -> left = 0: the path only goes down the right
                //  - leaf:           4 (no children)      -> left + right = 0 + 0 = 0 edges
                if (root.left != null && root.right != null) {
                    System.out.println("  node " + root.val + " has left child " + root.left.val
                            + " and right child " + root.right.val
                            + " -> a path can turn here and go down both sides");
                } else if (root.left != null) {
                    System.out.println("  node " + root.val + " has only a left child (" + root.left.val
                            + ") -> the right side gives height 0");
                } else if (root.right != null) {
                    System.out.println("  node " + root.val + " has only a right child (" + root.right.val
                            + ") -> the left side gives height 0");
                } else {
                    System.out.println("  node " + root.val + " is a leaf -> both sides give height 0");
                }
            }

            System.out.println("  calling dfs(root.left) = dfs(" + nodeName(root.left) + ")");
            int left = dfs(root.left);
            System.out.println("\n--- back in dfs(root = " + root.val + ") ---");
            System.out.println("int left = dfs(root.left)");
            if (root.left != null) {
                System.out.println("  left = " + left + " (the subtree under node " + root.left.val + " is "
                        + left + " node(s) high, so going down the left side from node " + root.val
                        + " takes " + left + " edge(s))");
            } else {
                System.out.println("  left = 0 (root.left is null: no path goes down the left side)");
            }

            System.out.println("  calling dfs(root.right) = dfs(" + nodeName(root.right) + ")");
            int right = dfs(root.right);
            System.out.println("\n--- back in dfs(root = " + root.val + ") ---");
            System.out.println("int right = dfs(root.right)");
            if (root.right != null) {
                System.out.println("  right = " + right + " (the subtree under node " + root.right.val + " is "
                        + right + " node(s) high, so going down the right side from node " + root.val
                        + " takes " + right + " edge(s))");
            } else {
                System.out.println("  right = 0 (root.right is null: no path goes down the right side)");
            }

            // >>> POSTORDER VISIT: both children have returned; the node's own work is done here <<<
            // The longest path whose top node is root goes down both sides: left + right edges.
            // res keeps the longest such path seen so far, over every node visited.
            // Print-only: res before the update. The solution logic never reads it.
            int resBefore = res;
            res = Math.max(res, left + right);
            System.out.println("res = Math.max(res, left + right) = Math.max(" + resBefore + ", " + (left + right)
                    + ") = " + res);
            System.out.println("  left + right = " + left + " + " + right + " = " + (left + right)
                    + ": the longest path with top node " + root.val + " has " + (left + right) + " edge(s)");
            // Print-only: say whether this node's path beat the best one so far
            if (left + right > resBefore) {
                System.out.println("  res: " + resBefore + " -> " + res + " (longer than every path found so far)");
            } else if (left + right == resBefore) {
                System.out.println("  res stays " + res + " (as long as the longest path so far, not longer)");
            } else {
                System.out.println("  res stays " + res + " (shorter than the longest path so far)");
            }

            // The parent can extend only ONE side of this node (a path cannot split), so the
            // height passed up is root itself plus the taller side.
            System.out.println("return 1 + Math.max(left, right)");
            System.out.println("  1 + max(" + left + ", " + right + ") = " + (1 + Math.max(left, right)));
            // Print-only: say which side was taller
            if (left > right) {
                System.out.println("  the left side is taller: node " + root.val + " + " + left
                        + " node(s) on the left");
            } else if (right > left) {
                System.out.println("  the right side is taller: node " + root.val + " + " + right
                        + " node(s) on the right");
            } else if (left > 0) {
                System.out.println("  both sides are equally tall (" + left + "): node " + root.val + " + "
                        + left + " node(s) on either side");
            } else {
                System.out.println("  both sides are empty: node " + root.val + " is a leaf, height 1");
            }
            System.out.println("  dfs(" + root.val + ") returns " + (1 + Math.max(left, right))
                    + " (the height of the subtree at node " + root.val + ", passed back to its caller)");
            return 1 + Math.max(left, right);
        }
    }

    /*
    // Java Solution
    class Solution {
        private int res;

        public int diameterOfBinaryTree(TreeNode root) {
            res = 0;

            dfs(root);
            return res;
        }

        // returns height of the subtree at root (in nodes); updates res
        private int dfs(TreeNode root) {
            if (root == null) {
                return 0;
            }
            int left = dfs(root.left);
            int right = dfs(root.right);
            res = Math.max(res, left + right);

            return 1 + Math.max(left, right);
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def diameterOfBinaryTree(self, root: Optional[TreeNode]) -> int:
            res = 0

            # returns height of the subtree at root (in nodes); updates res
            def dfs(root):
                nonlocal res

                if not root:
                    return 0
                left = dfs(root.left)
                right = dfs(root.right)
                res = max(res, left + right)

                return 1 + max(left, right)

            dfs(root)
            return res
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2 (the path does not pass through the root), 3 (the root ties it), 1, 4, 5, 8, 7, 6, 9 <<<

        // // Test 1 hits every branch: root == null (the missing children), root != null, all
        // // four node shapes: both children (node 1), left child only (node 2), right child
        // // only (node 3), leaf (nodes 4 and 5); every way res can go: it grows (node 2:
        // // 0 -> 1, node 1: 1 -> 4), it ties (node 4: 0 == 0, node 3: 1 == 1) and it stays
        // // because the path is shorter (node 5: 0 < 1); and every way the height can go:
        // // left taller (node 2), right taller (node 3), equally tall (node 1), both empty
        // // (the leaves).
        // // Not reached: the root's own path losing to a path lower down (the longest path here,
        // // 4 - 2 - 1 - 3 - 5, turns at the root). Test 2 reaches it, and Test 3 shows the root's
        // // path tying a path lower down.
        // //
        // //           1
        // //        /     \
        // //     2           3
        // //   /               \
        // //  4                 5
        // TreeNode root1 = buildTree(1, 2, 3, 4, null, null, 5);
        // System.out.println("Test 1 input:  " + treeToString(root1));
        // System.out.println("Test 1 output: " + solution.diameterOfBinaryTree(root1));    // 4
        // System.out.println("-----------------");

        // Test 2. Best test to start with: the longest path does NOT pass through the root.
        // It is 5 - 3 - 2 - 4 - 6 (4 edges), with top node 2: res becomes 4 at node 2. At
        // the root, left + right = 3 + 0 = 3 < 4, so res stays 4. Also shows the two
        // numbers of one call apart: node 2 records 2 + 2 = 4 in res but returns only
        // 1 + max(2, 2) = 3, since node 1 can extend just one of its sides.
        //
        //                       1
        //                 /
        //           2
        //        /     \
        //     3           4
        //   /               \
        //  5                 6
        TreeNode root2 = buildTree(1, 2, null, 3, 4, 5, null, null, 6);
        System.out.println("Test 2 input:  " + treeToString(root2));
        System.out.println("Test 2 output: " + solution.diameterOfBinaryTree(root2));    // 4
        System.out.println("-----------------");

        // // Test 3. Like Test 2 with one node less: here the root's path TIES the best one.
        // // At node 2: left + right = 2 + 1 = 3 (path 5 - 3 - 2 - 6), so res: 1 -> 3. At the
        // // root: left + right = 3 + 0 = 3 (path 5 - 3 - 2 - 1), equal, so res stays 3.
        // // Two different paths are both longest: res keeps the length, not which path it is.
        // //
        // //                       1
        // //                 /
        // //           2
        // //        /     \
        // //     3           6
        // //   /
        // //  5
        // TreeNode root3 = buildTree(1, 2, null, 3, 6, 5);
        // System.out.println("Test 3 input:  " + treeToString(root3));
        // System.out.println("Test 3 output: " + solution.diameterOfBinaryTree(root3));    // 3
        // System.out.println("-----------------");

        // // Test 4. LeetCode Example 1. The longest path is 4 - 2 - 1 - 3 (or 5 - 2 - 1 - 3),
        // // with top node 1: left + right = 2 + 1 = 3
        // //
        // //           1
        // //        /     \
        // //     2           3
        // //   /   \
        // //  4     5
        // TreeNode root4 = buildTree(1, 2, 3, 4, 5);
        // System.out.println("Test 4 input:  " + treeToString(root4));
        // System.out.println("Test 4 output: " + solution.diameterOfBinaryTree(root4));    // 3
        // System.out.println("-----------------");

        // // Test 5. LeetCode Example 2. Two nodes: one edge, 2 - 1
        // //
        // //     1
        // //   /
        // //  2
        // TreeNode root5 = buildTree(1, 2);
        // System.out.println("Test 5 input:  " + treeToString(root5));
        // System.out.println("Test 5 output: " + solution.diameterOfBinaryTree(root5));    // 1
        // System.out.println("-----------------");

        // // Test 6. Single node: the only path is the node alone, 0 edges
        // //
        // //  1
        // TreeNode root6 = buildTree(1);
        // System.out.println("Test 6 input:  " + treeToString(root6));
        // System.out.println("Test 6 output: " + solution.diameterOfBinaryTree(root6));    // 0
        // System.out.println("-----------------");

        // // Test 7. A chain of left children: the path runs from the bottom to the root, and
        // // the recursion is as deep as the tree (the O(n) worst case of the space bound)
        // //
        // //           3
        // //        /
        // //     2
        // //   /
        // //  1
        // TreeNode root7 = buildTree(3, 2, null, 1);
        // System.out.println("Test 7 input:  " + treeToString(root7));
        // System.out.println("Test 7 output: " + solution.diameterOfBinaryTree(root7));    // 2
        // System.out.println("-----------------");

        // // Test 8. Full tree with 3 levels: four longest paths tie at 4 edges (e.g. 4 - 2 - 1 - 3 - 6),
        // // all with top node 1. Nodes 2 and 3 both give 1 + 1 = 2, so res ties at node 3
        // //
        // //           1
        // //        /     \
        // //     2           3
        // //   /   \       /   \
        // //  4     5     6     7
        // TreeNode root8 = buildTree(1, 2, 3, 4, 5, 6, 7);
        // System.out.println("Test 8 input:  " + treeToString(root8));
        // System.out.println("Test 8 output: " + solution.diameterOfBinaryTree(root8));    // 4
        // System.out.println("-----------------");

        // // Test 9. Outside LeetCode's constraints (at least 1 node): an empty tree. dfs(null)
        // // returns at once and res stays 0
        // //
        // // (empty tree)
        // TreeNode root9 = buildTree();
        // System.out.println("Test 9 input:  " + treeToString(root9));
        // System.out.println("Test 9 output: " + solution.diameterOfBinaryTree(root9));    // 0
        // System.out.println("-----------------");
    }
}
