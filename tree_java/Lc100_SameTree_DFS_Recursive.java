// Run: java Lc100_SameTree_DFS_Recursive.java

import java.util.*;

public class Lc100_SameTree_DFS_Recursive {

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
    // with / and \ for the links that exist, e.g. for [1, 2, 3, 4, null, 5]:
    //              1
    //           /     \
    //        2           3
    //      /           /
    //     4           5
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

        // LeetCode 100. Same Tree
        // Given the roots of two binary trees p and q, return true if they are the same tree:
        // the same shape, with the same value in every matching node.
        //
        // In the comments and the log, "p's node 4" means the node of tree p whose value is 4
        // (every test uses distinct values inside each tree, so each name points to exactly
        // one node). The two trees are walked together: each call gets one node of p and the
        // node in the SAME position in q, e.g. isSameTree(p = 2, q = 2).
        //
        // ================== TRAVERSAL: DFS, recursive, PREORDER ==================
        //   Search: Depth-First Search (DFS): follow one path all the way down before
        //           trying the next one. Here the same path is followed in BOTH trees at
        //           once (p.left with q.left, p.right with q.right).
        //   Style:  recursive: isSameTree calls itself on the left pair, then on the right
        //           pair, and the call stack remembers where to come back to.
        //   Order:  PREORDER: each call compares its own two nodes (p.val == q.val) BEFORE
        //           any node below them: the pair, then the left pair, then the right pair.
        //           Test 1 compares (1, 1), (2, 2), (4, 4), (3, 3), then stops at
        //           (null, 5).
        //   Does the order matter here? Not for the answer: the trees are the same only if
        //           every pair matches, in any order. It matters for the work done: checking
        //           the pair first means a mismatch stops the call before its children are
        //           compared, and && skips the right pair once the left pair differs.
        // ==========================================================================
        //
        // Classic algorithm: Recursive Depth-First Search (DFS) over two trees in lockstep.
        // The same pattern solves LeetCode 101 (Symmetric Tree: compare left with right, as a
        // mirror) and 572 (Subtree of Another Tree: calls this check at every node).
        // Main idea: two trees are the same when
        //   1. both are empty, or
        //   2. both roots exist with the same value, AND the left subtrees are the same, AND
        //      the right subtrees are the same.
        // Each subtree pair is a smaller version of the same question, so the method calls
        // itself on it. Any other case (one empty and one not, or different values) is a
        // difference: return false at once.
        // The first difference ends the whole search: its false makes every && above it
        // false, so no pair to its right is compared (Test 2).
        // Time: O(min(n, m)), n and m = the two trees' sizes: a call recurses only when both
        // nodes exist, so at most the smaller tree's nodes are compared, each in O(1).
        // Space: O(min(h1, h2)), h1 and h2 = the two heights, for the recursion: O(log n) for
        // balanced trees, O(n) for chains.
        public boolean isSameTree(TreeNode p, TreeNode q) {
            // Two empty subtrees are the same.
            if (p == null && q == null) {
                // Base case: one short block, since it runs once for every pair of missing children
                System.out.println("\n=== Entering isSameTree(p = null, q = null) === p == null && q == null -> return true");
                System.out.println("  isSameTree(null, null) returns true (two empty subtrees are the same)");
                return true;
            } else {
                // Print-only: the full header of a call that does more than its base case, then
                // why the first if is false:
                // NOT (p == null && q == null)  ->  p != null || q != null  (at least one node exists)
                System.out.println("\n=== Entering isSameTree(p = " + nodeName(p) + ", q = " + nodeName(q) + ") ===");
                printTree("p's subtree:", p);
                printTree("q's subtree:", q);
                System.out.println("p != null || q != null");
                if (p != null) {
                    System.out.println("  p != null is true (p is node " + p.val + ")");
                    System.out.println("  q != null is not checked: || stops at the first true part");
                } else {
                    System.out.println("  p != null is false (p is null)");
                    System.out.println("  q != null is true (q is node " + q.val + ")");
                }
            }

            // Both nodes exist and hold the same value: this pair matches, so the answer
            // depends on the two pairs below it.
            // p.val == q.val is checked last on purpose: && stops at the first false part, so
            // when p or q is null, .val is never read (that would throw NullPointerException).
            // Java note: val is an int, so == compares the values. (p == q alone would only
            // check whether p and q are the same node object, never the case for two trees.)
            if (p != null && q != null && p.val == q.val) {
                System.out.println("p != null && q != null && p.val == q.val");
                System.out.println("  p != null (p is node " + p.val + ")");
                System.out.println("  q != null (q is node " + q.val + ")");
                System.out.println("  p.val = " + p.val + " == q.val = " + q.val + " (same value: this pair matches)");

                // Original code: return isSameTree(p.left, q.left) && isSameTree(p.right, q.right);
                // Split so each call's result can be printed. The right call is still written
                // after &&, so it still runs ONLY when leftSame is true, exactly as in the
                // original line. (Two separate statements, boolean rightSame = isSameTree(...),
                // would run the right call even after the left pair differs: not the same code.)
                System.out.println("  calling isSameTree(p.left, q.left) = isSameTree(" + nodeName(p.left) + ", "
                        + nodeName(q.left) + ")");
                boolean leftSame = isSameTree(p.left, q.left);
                System.out.println("\n--- back in isSameTree(p = " + p.val + ", q = " + q.val + ") ---");
                System.out.println("boolean leftSame = isSameTree(p.left, q.left)");
                if (leftSame) {
                    System.out.println("  leftSame = true (the left subtrees of p's node " + p.val + " and q's node "
                            + q.val + " are the same)");
                } else {
                    System.out.println("  leftSame = false (the left subtrees of p's node " + p.val + " and q's node "
                            + q.val + " differ)");
                }

                // Print-only: say whether && will make the right call
                if (leftSame) {
                    System.out.println("  calling isSameTree(p.right, q.right) = isSameTree(" + nodeName(p.right) + ", "
                            + nodeName(q.right) + ")");
                } else {
                    System.out.println("  isSameTree(p.right, q.right) is NOT called: && stops at the first false part");
                }
                boolean result = leftSame && isSameTree(p.right, q.right);
                if (leftSame) {
                    System.out.println("\n--- back in isSameTree(p = " + p.val + ", q = " + q.val + ") ---");
                    System.out.println("boolean result = leftSame && isSameTree(p.right, q.right)");
                    if (result) {
                        System.out.println("  result = true && true = true (the right subtrees are the same too)");
                    } else {
                        System.out.println("  result = true && false = false (the right subtrees differ)");
                    }
                } else {
                    System.out.println("boolean result = leftSame && isSameTree(p.right, q.right)");
                    System.out.println("  result = false (leftSame is false; the right pair was never compared)");
                }

                System.out.println("return result");
                if (result) {
                    System.out.println("  isSameTree(" + p.val + ", " + q.val + ") returns true (the subtrees at p's node "
                            + p.val + " and q's node " + q.val + " are the same: same shape, same values)");
                } else {
                    System.out.println("  isSameTree(" + p.val + ", " + q.val + ") returns false (the subtrees at p's node "
                            + p.val + " and q's node " + q.val + " differ somewhere below)");
                }
                return result;
            } else {
                // Reached when the if above is false:
                // NOT (p != null && q != null && p.val == q.val)
                //   ->  p == null || q == null || p.val != q.val
                // Together with the first if (not both null), that is exactly one of:
                //  - p == null (so q != null): q has a node where p has none   -> false
                //  - q == null (so p != null): p has a node where q has none   -> false
                //  - both exist, p.val != q.val: same position, different value -> false
                // Each one is a difference, so the trees cannot be the same.
                // Print-only: name which of the three it is
                if (p == null) {
                    System.out.println("p == null");
                    System.out.println("  p is null but q is node " + q.val + ": q has a node where p has none (the shapes differ)");
                    System.out.println("  q != null and p.val == q.val are not checked: && stops at the first false part");
                } else if (q == null) {
                    System.out.println("p != null && q == null");
                    System.out.println("  p is node " + p.val + " but q is null: p has a node where q has none (the shapes differ)");
                    System.out.println("  p.val == q.val is not checked: && stops at the first false part");
                } else {
                    System.out.println("p != null && q != null && p.val != q.val");
                    System.out.println("  p.val = " + p.val + " != q.val = " + q.val
                            + " (both nodes exist, in the same position, with different values)");
                }
                System.out.println("return false");
                System.out.println("  isSameTree(" + nodeName(p) + ", " + nodeName(q) + ") returns false");
                return false;
            }
        }
    }

    /*
    // Java Solution
    class Solution {
        public boolean isSameTree(TreeNode p, TreeNode q) {
            if (p == null && q == null) {
                return true;
            }
            if (p != null && q != null && p.val == q.val) {
                return isSameTree(p.left, q.left) && isSameTree(p.right, q.right);
            } else {
                return false;
            }
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def isSameTree(self, p: Optional[TreeNode], q: Optional[TreeNode]) -> bool:
            if not p and not q:
                return True
            if p and q and p.val == q.val:
                return self.isSameTree(p.left, q.left) and self.isSameTree(p.right, q.right)
            else:
                return False
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2 (&& skips the right pair), 3, 1, 4, 5, 8, 10, 7, 6, 9 <<<

        // Test 1 hits every branch: p == null && q == null (the base case), p != null (|| stops
        // there), p == null with q != null (the pair (null, 5)), the matching pair branch,
        // leftSame true (so the right pair is compared: at p's node 1) and leftSame false (so
        // it is skipped: at p's node 3), result true (p's node 2, 4) and false (p's node 1, 3),
        // and the difference "q has a node where p has none".
        // Not reached: the other two differences, since the first difference ends the search
        // (one per run): "p has a node where q has none" (Tests 5 and 7) and "different values"
        // (Tests 4, 8 and 10). Also not reached: true at the top (Tests 3, 6 and 9).
        //
        // p:
        //           1
        //        /     \
        //     2           3
        //   /
        //  4
        //
        // q:
        //           1
        //        /     \
        //     2           3
        //   /           /
        //  4           5
        TreeNode p1 = buildTree(1, 2, 3, 4);
        TreeNode q1 = buildTree(1, 2, 3, 4, null, 5);
        System.out.println("Test 1 input:  p = " + treeToString(p1) + ", q = " + treeToString(q1));
        System.out.println("Test 1 output: " + solution.isSameTree(p1, q1));    // false
        System.out.println("-----------------");

        // // Test 2. Best test to start with: LeetCode Example 2. The roots match (1, 1), but the
        // // left pair is (2, null): a difference. leftSame is false, so && never compares the
        // // right pair (null, 2).
        // //
        // // p:
        // //     1
        // //   /
        // //  2
        // //
        // // q:
        // //     1
        // //       \
        // //        2
        // TreeNode p2 = buildTree(1, 2);
        // TreeNode q2 = buildTree(1, null, 2);
        // System.out.println("Test 2 input:  p = " + treeToString(p2) + ", q = " + treeToString(q2));
        // System.out.println("Test 2 output: " + solution.isSameTree(p2, q2));    // false
        // System.out.println("-----------------");

        // // Test 3. LeetCode Example 1. Same trees: every pair matches, both calls run at
        // // every node
        // //
        // // p:
        // //     1
        // //   /   \
        // //  2     3
        // //
        // // q:
        // //     1
        // //   /   \
        // //  2     3
        // TreeNode p3 = buildTree(1, 2, 3);
        // TreeNode q3 = buildTree(1, 2, 3);
        // System.out.println("Test 3 input:  p = " + treeToString(p3) + ", q = " + treeToString(q3));
        // System.out.println("Test 3 output: " + solution.isSameTree(p3, q3));    // true
        // System.out.println("-----------------");

        // // Test 4. LeetCode Example 3, with distinct values (LeetCode's is p = [1, 2, 1],
        // // q = [1, 1, 2]). Same shape, but the left pair holds different values (2 vs 3)
        // //
        // // p:
        // //     1
        // //   /   \
        // //  2     3
        // //
        // // q:
        // //     1
        // //   /   \
        // //  3     2
        // TreeNode p4 = buildTree(1, 2, 3);
        // TreeNode q4 = buildTree(1, 3, 2);
        // System.out.println("Test 4 input:  p = " + treeToString(p4) + ", q = " + treeToString(q4));
        // System.out.println("Test 4 output: " + solution.isSameTree(p4, q4));    // false
        // System.out.println("-----------------");

        // // Test 5. p has a node where q has none: the right pair is (3, null)
        // //
        // // p:
        // //     1
        // //   /   \
        // //  2     3
        // //
        // // q:
        // //     1
        // //   /
        // //  2
        // TreeNode p5 = buildTree(1, 2, 3);
        // TreeNode q5 = buildTree(1, 2);
        // System.out.println("Test 5 input:  p = " + treeToString(p5) + ", q = " + treeToString(q5));
        // System.out.println("Test 5 output: " + solution.isSameTree(p5, q5));    // false
        // System.out.println("-----------------");

        // // Test 6. Two empty trees: the first call is the base case
        // //
        // // p:
        // // (empty tree)
        // //
        // // q:
        // // (empty tree)
        // TreeNode p6 = buildTree();
        // TreeNode q6 = buildTree();
        // System.out.println("Test 6 input:  p = " + treeToString(p6) + ", q = " + treeToString(q6));
        // System.out.println("Test 6 output: " + solution.isSameTree(p6, q6));    // true
        // System.out.println("-----------------");

        // // Test 7. One empty tree: the very first pair is (1, null)
        // //
        // // p:
        // //  1
        // //
        // // q:
        // // (empty tree)
        // TreeNode p7 = buildTree(1);
        // TreeNode q7 = buildTree();
        // System.out.println("Test 7 input:  p = " + treeToString(p7) + ", q = " + treeToString(q7));
        // System.out.println("Test 7 output: " + solution.isSameTree(p7, q7));    // false
        // System.out.println("-----------------");

        // // Test 8. The roots differ (1 vs 2): no pair below them is ever compared
        // //
        // // p:
        // //  1
        // //
        // // q:
        // //  2
        // TreeNode p8 = buildTree(1);
        // TreeNode q8 = buildTree(2);
        // System.out.println("Test 8 input:  p = " + treeToString(p8) + ", q = " + treeToString(q8));
        // System.out.println("Test 8 output: " + solution.isSameTree(p8, q8));    // false
        // System.out.println("-----------------");

        // // Test 9. Same full trees with 3 levels: all 7 pairs and all 8 pairs of missing
        // // children are compared
        // //
        // // p:
        // //           1
        // //        /     \
        // //     2           3
        // //   /   \       /   \
        // //  4     5     6     7
        // //
        // // q:
        // //           1
        // //        /     \
        // //     2           3
        // //   /   \       /   \
        // //  4     5     6     7
        // TreeNode p9 = buildTree(1, 2, 3, 4, 5, 6, 7);
        // TreeNode q9 = buildTree(1, 2, 3, 4, 5, 6, 7);
        // System.out.println("Test 9 input:  p = " + treeToString(p9) + ", q = " + treeToString(q9));
        // System.out.println("Test 9 output: " + solution.isSameTree(p9, q9));    // true
        // System.out.println("-----------------");

        // // Test 10. The only difference is the very last pair compared (7 vs 8): everything
        // // before it matches
        // //
        // // p:
        // //           1
        // //        /     \
        // //     2           3
        // //   /   \       /   \
        // //  4     5     6     7
        // //
        // // q:
        // //           1
        // //        /     \
        // //     2           3
        // //   /   \       /   \
        // //  4     5     6     8
        // TreeNode p10 = buildTree(1, 2, 3, 4, 5, 6, 7);
        // TreeNode q10 = buildTree(1, 2, 3, 4, 5, 6, 8);
        // System.out.println("Test 10 input:  p = " + treeToString(p10) + ", q = " + treeToString(q10));
        // System.out.println("Test 10 output: " + solution.isSameTree(p10, q10));    // false
        // System.out.println("-----------------");
    }
}
