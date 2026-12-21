// Run: java Lc110_BalancedBinaryTree_DFS_Recursive.java

import java.util.*;

public class Lc110_BalancedBinaryTree_DFS_Recursive {

    // Print-only helper: names a node by its value, or "null" when there is no node,
    // e.g. 4 or null.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String nodeName(TreeNode node) {
        if (node == null) {
            return "null";
        }
        return String.valueOf(node.val);
    }

    // Print-only helper: describes a dfs result [balanced flag, height] in words,
    // e.g. [1, 2] (balanced, height 2) or [0, 3] (NOT balanced, height 3).
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String resultText(int[] result) {
        if (result[0] == 1) {
            return Arrays.toString(result) + " (balanced, height " + result[1] + ")";
        }
        return Arrays.toString(result) + " (NOT balanced, height " + result[1] + ")";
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
    // with / and \ for the links that exist, e.g. for [3, 9, 20, null, null, 15, 7]:
    //              3
    //           /       \
    //      9               20
    //                     /   \
    //                  15      7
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

        // LeetCode 110. Balanced Binary Tree
        // Given the root of a binary tree, return true if it is height-balanced: at EVERY node,
        // the heights of the left and right subtrees differ by at most 1.
        //
        // In the comments and the log, "node 4" means the node whose value is 4
        // (every test uses distinct values, so each name points to exactly one node).
        // "Height" here is the number of nodes on the longest path from a node straight down
        // to a leaf: 0 for an empty subtree, 1 for a leaf. (Counting edges instead would shift
        // every height by 1, so the differences, and the answer, stay the same.)
        //
        // ================== TRAVERSAL: DFS, recursive, POSTORDER ==================
        //   Search: Depth-First Search (DFS): follow one path all the way down before
        //           trying the next one.
        //   Style:  recursive: dfs calls itself on root.left, then on root.right, and the
        //           call stack remembers where to come back to. Each call returns one
        //           int[] {balanced flag, height} for its subtree.
        //   Order:  POSTORDER: a node's own work (balanced = ..., height = ..., return)
        //           happens AFTER both of its children have returned: left subtree, right
        //           subtree, then the node. Test 1 visits 3, 6, 5, 4, 2, 1.
        //   Does the order matter here? Yes: a node can only judge itself once it has
        //           BOTH children's flags and heights. In preorder (node first) neither
        //           would be known yet. Left before right does not matter: swapping the
        //           two calls gives the same result.
        // ==========================================================================
        //
        // Classic algorithm: Recursive Depth-First Search (DFS) that returns two values up the
        // tree at once: "is my subtree balanced?" and "how tall is it?". The same bottom-up
        // pattern as LeetCode 104 (height only) and 543 (height + a best answer on the side).
        // Main idea: a subtree is balanced when
        //   1. its left subtree is balanced,
        //   2. its right subtree is balanced, and
        //   3. the heights of the two differ by at most 1 at this node.
        // Each call returns {1 or 0 for balanced, height}, so its parent can check all three
        // in O(1), with no extra work. isBalanced only reads the root's flag.
        // Why this problem fits: checking the root alone is not enough (Test 3: the root's two
        // sides are equally tall, yet nodes 2 and 3 are not balanced), so every node needs
        // its own check, and that check needs its subtrees' heights. Computing a height
        // separately at every node (top-down) costs O(n^2) on a chain; returning the height
        // together with the flag, bottom-up, visits each node once.
        // No early exit: once a subtree is found unbalanced, dfs still visits the rest of the
        // tree (Test 3: node 3's subtree is still checked after node 2's fails); the flag 0
        // is just passed up. (A common variant returns height -1 to mean "unbalanced" and
        // stops as soon as it sees -1.)
        // Time: O(n): each node is visited by exactly one call, and each call does O(1) work
        // (plus one call on each null child, at most n + 1 of them in total).
        // Space: O(h), h = the tree's height, for the recursion (one call deeper per level):
        // O(log n) for a balanced tree (Test 9), O(n) for a chain (Test 2).
        public boolean isBalanced(TreeNode root) {
            System.out.println("\n=== isBalanced(root = " + nodeName(root) + ") ===");
            printTree("whole tree:", root);

            // Original code: return dfs(root)[0] == 1;
            // The call's result is stored in a local variable first, so it can be printed.
            // Same call, same result.
            System.out.println("  calling dfs(root) = dfs(" + nodeName(root) + ")");
            int[] rootResult = dfs(root);
            System.out.println("\n--- back in isBalanced(root = " + nodeName(root) + ") ---");
            System.out.println("int[] rootResult = dfs(root)");
            System.out.println("  rootResult = " + resultText(rootResult) + " for the whole tree");
            printTree("whole tree (never changed by the search):", root);

            // The flag is 1 only if every node passed its check (the flags are passed up).
            System.out.println("return rootResult[0] == 1");
            if (root == null) {
                System.out.println("  rootResult[0] = 1 -> true: an empty tree is balanced");
            } else if (rootResult[0] == 1) {
                System.out.println("  rootResult[0] = 1 -> true: at every node, the two sides differ by at most 1 level");
            } else {
                System.out.println("  rootResult[0] = 0 -> false: at some node, the two sides differ by more than 1 level");
            }
            return rootResult[0] == 1;
        }

        // Returns {1 if the subtree at root is balanced, else 0, the subtree's height}.
        // (root here is the root of the subtree this call works on, not of the whole tree.)
        // Java note: a Java method returns one value, so the two results travel in one int[],
        // with the boolean stored as 1 / 0 (an int[] cannot hold a boolean). A record would
        // name the two parts instead, e.g. record Result(boolean balanced, int height) {},
        // read with result.balanced() and result.height().
        private int[] dfs(TreeNode root) {
            // An empty subtree is balanced and has height 0.
            if (root == null) {
                // Base case: one short block, since it runs once for every missing child
                System.out.println("\n=== Entering dfs(root = null) === root == null -> return new int[]{1, 0}");
                System.out.println("  dfs(null) returns [1, 0] (empty subtree: balanced, height 0)");
                return new int[]{1, 0};
            } else {
                // Print-only: the full header of a call that does more than its base case,
                // then why it did not return early
                System.out.println("\n=== Entering dfs(root = " + root.val + ") ===");
                printTree("subtree at root = " + root.val + ":", root);
                System.out.println("root != null");

                // Print-only: name which of the four shapes this node has. The same lines below
                // are right for all four: a missing child just returns [1, 0].
                //  - both children:  2 (left 3, right 4)  -> compare the two subtrees' heights
                //  - left only:      1 (left 2)           -> right = [1, 0]: the left may be at most 1 high
                //  - right only:     4 (right 5)          -> left = [1, 0]: the right may be at most 1 high
                //  - leaf:           3 (no children)      -> 0 vs 0: always balanced, height 1
                if (root.left != null && root.right != null) {
                    System.out.println("  node " + root.val + " has left child " + root.left.val
                            + " and right child " + root.right.val + " -> compare the heights of the two subtrees");
                } else if (root.left != null) {
                    System.out.println("  node " + root.val + " has only a left child (" + root.left.val
                            + ") -> the right side is empty (height 0), so the left may be at most 1 high");
                } else if (root.right != null) {
                    System.out.println("  node " + root.val + " has only a right child (" + root.right.val
                            + ") -> the left side is empty (height 0), so the right may be at most 1 high");
                } else {
                    System.out.println("  node " + root.val + " is a leaf -> both sides are empty: balanced, height 1");
                }
            }

            System.out.println("  calling dfs(root.left) = dfs(" + nodeName(root.left) + ")");
            int[] left = dfs(root.left);
            System.out.println("\n--- back in dfs(root = " + root.val + ") ---");
            System.out.println("int[] left = dfs(root.left)");
            if (root.left != null) {
                System.out.println("  left = " + resultText(left) + " for the subtree under node " + root.left.val);
            } else {
                System.out.println("  left = [1, 0] (root.left is null: an empty side is balanced, height 0)");
            }

            System.out.println("  calling dfs(root.right) = dfs(" + nodeName(root.right) + ")");
            int[] right = dfs(root.right);
            System.out.println("\n--- back in dfs(root = " + root.val + ") ---");
            System.out.println("int[] right = dfs(root.right)");
            if (root.right != null) {
                System.out.println("  right = " + resultText(right) + " for the subtree under node " + root.right.val);
            } else {
                System.out.println("  right = [1, 0] (root.right is null: an empty side is balanced, height 0)");
            }

            // >>> POSTORDER VISIT: both children have returned; the node's own work is done here <<<
            // The subtree at root is balanced when both sides are balanced (flags 1) AND their
            // heights differ by at most 1 here.
            // <= 1 (not < 1) matters when the two heights differ by exactly 1 (e.g. a node whose
            // only child is a leaf: 1 vs 0):
            //  - LeetCode's rule allows a difference of "no more than one", so exactly 1 is still
            //    balanced; only 2 or more is not.
            //  - With < 1, [1, 2] (node 1: 1 vs 0) would give |1 - 0| = 1 < 1 -> false, and
            //    isBalanced would return false (wrong: it is balanced).
            // && stops at the first false part: when left[0] is 0, neither right[0] nor the
            // heights are checked.
            boolean balanced = (left[0] == 1 && right[0] == 1) &&
                                (Math.abs(left[1] - right[1]) <= 1);
            System.out.println("boolean balanced = (left[0] == 1 && right[0] == 1) && (Math.abs(left[1] - right[1]) <= 1)");
            // Print-only: each part with its values, in the order && checks them
            if (left[0] != 1) {
                System.out.println("  left[0] = " + left[0] + ": left[0] == 1 is false (the left subtree is NOT balanced)");
                System.out.println("  right[0] == 1 is not checked: && stops at the first false part");
                System.out.println("  Math.abs(left[1] - right[1]) <= 1 is not checked: && stops at the first false part");
                System.out.println("  balanced = false (an unbalanced subtree on the left makes node " + root.val
                        + "'s subtree unbalanced too)");
            } else {
                System.out.println("  left[0] = 1: left[0] == 1 is true (the left side is balanced)");
                if (right[0] != 1) {
                    System.out.println("  right[0] = " + right[0] + ": right[0] == 1 is false (the right subtree is NOT balanced)");
                    System.out.println("  Math.abs(left[1] - right[1]) <= 1 is not checked: && stops at the first false part");
                    System.out.println("  balanced = false (an unbalanced subtree on the right makes node " + root.val
                            + "'s subtree unbalanced too)");
                } else {
                    System.out.println("  right[0] = 1: right[0] == 1 is true (the right side is balanced)");
                    if (Math.abs(left[1] - right[1]) <= 1) {
                        System.out.println("  Math.abs(left[1] - right[1]) = |" + left[1] + " - " + right[1] + "| = "
                                + Math.abs(left[1] - right[1]) + " <= 1 is true (node " + root.val
                                + "'s two sides differ by at most 1 level)");
                        System.out.println("  balanced = true");
                    } else {
                        System.out.println("  Math.abs(left[1] - right[1]) = |" + left[1] + " - " + right[1] + "| = "
                                + Math.abs(left[1] - right[1]) + " <= 1 is false (node " + root.val
                                + "'s two sides differ by " + Math.abs(left[1] - right[1]) + " levels)");
                        System.out.println("  balanced = false (node " + root.val + "'s own two sides are too far apart)");
                    }
                }
            }

            // The height is computed even when balanced is false: the parent still reads it.
            int height = 1 + Math.max(left[1], right[1]);
            System.out.println("int height = 1 + Math.max(left[1], right[1])");
            System.out.println("  1 + max(" + left[1] + ", " + right[1] + ") = " + height);
            // Print-only: say which side the height comes from
            if (left[1] > right[1]) {
                System.out.println("  node " + root.val + " on top of its taller side, the left");
            } else if (right[1] > left[1]) {
                System.out.println("  node " + root.val + " on top of its taller side, the right");
            } else if (left[1] > 0) {
                System.out.println("  node " + root.val + " on top of two equally tall sides (" + left[1] + ")");
            } else {
                System.out.println("  node " + root.val + " alone: both sides are empty");
            }

            // Original code: return new int[]{balanced ? 1 : 0, height};
            // The array is stored in a local variable first, so it can be printed.
            // Same values, same order.
            int[] result = new int[]{balanced ? 1 : 0, height};
            System.out.println("return new int[]{balanced ? 1 : 0, height}");
            if (balanced) {
                System.out.println("  balanced is true -> 1");
            } else {
                System.out.println("  balanced is false -> 0");
            }
            System.out.println("  dfs(" + root.val + ") returns " + resultText(result)
                    + " for the subtree at node " + root.val);
            return result;
        }
    }

    /*
    // Java Solution
    class Solution {
        public boolean isBalanced(TreeNode root) {
            return dfs(root)[0] == 1;
        }

        // returns {1 if the subtree at root is balanced else 0, its height}
        private int[] dfs(TreeNode root) {
            if (root == null) {
                return new int[]{1, 0};
            }

            int[] left = dfs(root.left);
            int[] right = dfs(root.right);

            boolean balanced = (left[0] == 1 && right[0] == 1) &&
                                (Math.abs(left[1] - right[1]) <= 1);
            int height = 1 + Math.max(left[1], right[1]);

            return new int[]{balanced ? 1 : 0, height};
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def isBalanced(self, root: Optional[TreeNode]) -> bool:
            return self.dfs(root)[0] == 1

        # returns [1 if the subtree at root is balanced else 0, its height]
        def dfs(self, root):
            if not root:
                return [1, 0]

            left = self.dfs(root.left)
            right = self.dfs(root.right)

            balanced = (left[0] == 1 and right[0] == 1) and \
                       (abs(left[1] - right[1]) <= 1)
            height = 1 + max(left[1], right[1])

            return [1 if balanced else 0, height]
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2, 3 (every node must be balanced, not just the root), 1, 4, 5, 8, 9, 7, 6 <<<

        // Test 1 hits every branch: root == null (the missing children), root != null, all
        // four node shapes: both children (node 2), left child only (node 1), right child
        // only (nodes 4 and 5), leaf (nodes 3 and 6); every way balanced can end: true with a
        // difference of 0 (the leaves) and of exactly 1 (node 5: 0 vs 1), false because the
        // heights differ by 2 (node 4: 0 vs 2), false because right[0] is 0 (node 2: the
        // height check is skipped) and false because left[0] is 0 (node 1: nothing else is
        // checked); and the false answer at isBalanced.
        // Not reached: the true answer at isBalanced (one answer per run). Tests 4, 6, 7, 8
        // and 9 reach it.
        //
        //                                               1
        //                                   /
        //                       2
        //                 /           \
        //           3                       4
        //                                      \
        //                                         5
        //                                           \
        //                                            6
        TreeNode root1 = buildTree(1, 2, null, 3, 4, null, null, null, 5, null, 6);
        System.out.println("Test 1 input:  " + treeToString(root1));
        System.out.println("Test 1 output: " + solution.isBalanced(root1));    // false
        System.out.println("-----------------");

        // // Test 2. Best test to start with: the smallest unbalanced tree, a chain of 3.
        // // Node 2's sides differ by exactly 1 (1 vs 0): still balanced. Node 1's sides
        // // differ by 2 (2 vs 0): not balanced.
        // //
        // //           1
        // //        /
        // //     2
        // //   /
        // //  3
        // TreeNode root2 = buildTree(1, 2, null, 3);
        // System.out.println("Test 2 input:  " + treeToString(root2));
        // System.out.println("Test 2 output: " + solution.isBalanced(root2));    // false
        // System.out.println("-----------------");

        // // Test 3. Every node must be balanced, not just the root: the root's two sides are
        // // equally tall (3 vs 3), yet node 2 (2 vs 0) and node 3 (0 vs 2) are not balanced.
        // // Their flag 0 is passed up, so the root's check stops at left[0] == 1. Node 3's
        // // subtree is still visited after node 2's fails (no early exit).
        // //
        // //                       1
        // //                 /           \
        // //           2                       3
        // //        /                             \
        // //     4                                   5
        // //   /                                       \
        // //  6                                         7
        // TreeNode root3 = buildTree(1, 2, 3, 4, null, null, 5, 6, null, null, 7);
        // System.out.println("Test 3 input:  " + treeToString(root3));
        // System.out.println("Test 3 output: " + solution.isBalanced(root3));    // false
        // System.out.println("-----------------");

        // // Test 4. LeetCode Example 1. Node 3's sides differ by exactly 1 (1 vs 2)
        // //
        // //              3
        // //           /       \
        // //      9               20
        // //                     /   \
        // //                  15      7
        // TreeNode root4 = buildTree(3, 9, 20, null, null, 15, 7);
        // System.out.println("Test 4 input:  " + treeToString(root4));
        // System.out.println("Test 4 output: " + solution.isBalanced(root4));    // true
        // System.out.println("-----------------");

        // // Test 5. LeetCode Example 2, with distinct values (LeetCode's is
        // // [1, 2, 2, 3, 3, null, null, 4, 4]). Node 2 is balanced (2 vs 1), but the root's
        // // sides differ by 2 (3 vs 1)
        // //
        // //                       1
        // //                 /           \
        // //           2                       3
        // //        /     \
        // //     4           5
        // //   /   \
        // //  6     7
        // TreeNode root5 = buildTree(1, 2, 3, 4, 5, null, null, 6, 7);
        // System.out.println("Test 5 input:  " + treeToString(root5));
        // System.out.println("Test 5 output: " + solution.isBalanced(root5));    // false
        // System.out.println("-----------------");

        // // Test 6. LeetCode Example 3. Empty tree: dfs(null) returns [1, 0] at once
        // //
        // // (empty tree)
        // TreeNode root6 = buildTree();
        // System.out.println("Test 6 input:  " + treeToString(root6));
        // System.out.println("Test 6 output: " + solution.isBalanced(root6));    // true
        // System.out.println("-----------------");

        // // Test 7. Single node: a leaf, 0 vs 0
        // //
        // //  1
        // TreeNode root7 = buildTree(1);
        // System.out.println("Test 7 input:  " + treeToString(root7));
        // System.out.println("Test 7 output: " + solution.isBalanced(root7));    // true
        // System.out.println("-----------------");

        // // Test 8. Balanced but not full: a difference of exactly 1 at node 1 (2 vs 1) and at
        // // node 2 (1 vs 0)
        // //
        // //           1
        // //        /     \
        // //     2           3
        // //   /
        // //  4
        // TreeNode root8 = buildTree(1, 2, 3, 4);
        // System.out.println("Test 8 input:  " + treeToString(root8));
        // System.out.println("Test 8 output: " + solution.isBalanced(root8));    // true
        // System.out.println("-----------------");

        // // Test 9. Full tree with 3 levels: a difference of 0 at every node
        // //
        // //           1
        // //        /     \
        // //     2           3
        // //   /   \       /   \
        // //  4     5     6     7
        // TreeNode root9 = buildTree(1, 2, 3, 4, 5, 6, 7);
        // System.out.println("Test 9 input:  " + treeToString(root9));
        // System.out.println("Test 9 output: " + solution.isBalanced(root9));    // true
        // System.out.println("-----------------");
    }
}
