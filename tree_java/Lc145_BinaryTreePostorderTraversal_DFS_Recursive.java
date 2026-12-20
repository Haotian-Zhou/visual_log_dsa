// Run: java Lc145_BinaryTreePostorderTraversal_DFS_Recursive.java

import java.util.*;

public class Lc145_BinaryTreePostorderTraversal_DFS_Recursive {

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

        // LeetCode 145. Binary Tree Postorder Traversal
        // Given the root of a binary tree, return the values of its nodes in postorder:
        // the left subtree, then the right subtree, then the node itself.
        //
        // In the comments and the log, "node 4" means the node whose value is 4
        // (every test uses distinct values, so each name points to exactly one node).
        //
        // Classic algorithm: Recursive Depth-First Search (DFS), postorder.
        // Main idea: postorder of a tree = postorder of its left subtree, then postorder of
        // its right subtree, then the root's value. Each subtree is a smaller binary tree, so
        // the same rule applies to it, and an empty tree (node == null) adds nothing, which
        // stops the recursion.
        // So postorder(node) does three things in this order:
        //   1. postorder(node.left)   -> every value of the left subtree goes into res,
        //   2. postorder(node.right)  -> then every value of the right subtree,
        //   3. res.add(node.val)      -> then the node's own value, last.
        // Postorder means the node's own work (the add) happens AFTER both of its children.
        // (Preorder would add before both calls, inorder between them.)
        // So every node comes after all the nodes below it, and the root is always last
        // (Test 7). This is the order to use when a node needs its children's results first,
        // e.g. a subtree's height or sum, or deleting a tree from the bottom up.
        // Time: O(n): each node is visited by exactly one call, and each call does O(1) work
        // (plus one call on each null child, at most n + 1 of them in total).
        // Space: O(h), h = the tree's height, for the recursion (one call deeper per level):
        // O(log n) for a balanced tree, O(n) for a tree that is one long chain (Test 8).
        // The result list res itself takes O(n).
        // LeetCode's follow-up asks for an iterative version: it replaces the call stack with
        // an explicit stack of nodes (a different solution, not shown in this file).
        // Java note: LeetCode allows at most 100 nodes, so the recursion is at most about
        // 100 calls deep, which easily fits in Java's default call stack.

        // res is a field, so every postorder call adds to the same list without passing it
        // around. postorderTraversal resets it at the start, so repeated calls on the same
        // Solution object (like the tests in main) each start from an empty list.
        // Another common form passes the list as a parameter instead:
        //     postorder(root, res);  with  private void postorder(TreeNode node, List<Integer> res)
        // Java note: collections hold objects, so the list holds Integer, not int.
        private List<Integer> res;

        public List<Integer> postorderTraversal(TreeNode root) {
            System.out.println("=== Entering postorderTraversal(root = " + nodeName(root) + ") ===");
            System.out.println("  input tree (level order): " + treeToString(root));

            res = new ArrayList<>();
            System.out.println("res = new ArrayList<>()");
            System.out.println("  res starts empty: " + res);

            System.out.println("  calling postorder(root) = postorder(" + nodeName(root) + ")");
            postorder(root);
            System.out.println("\n--- back in postorderTraversal(root = " + nodeName(root) + ") ---");
            System.out.println("postorder(root)");
            if (root != null) {
                System.out.println("  every node has been visited: at each node, its left subtree's values,"
                        + " then its right subtree's values, then its own value");
            } else {
                System.out.println("  root is null: the tree was empty, so postorder added nothing");
            }
            printTree("whole tree (never changed by the traversal):", root);

            System.out.println("return res");
            System.out.println("  postorderTraversal returns res = " + res);
            return res;
        }

        private void postorder(TreeNode node) {
            // An empty subtree has no values to add.
            if (node == null) {
                // Base case: one short block, since it runs once for every missing child
                System.out.println("\n=== Entering postorder(node = null) === node == null -> return");
                System.out.println("  postorder(null) returns (empty subtree: nothing to add), res = " + res);
                return;
            } else {
                // Print-only: the full header of a call that does more than its base case,
                // then why it did not return early
                System.out.println("\n=== Entering postorder(node = " + node.val + ") ===");
                printTree("subtree at node = " + node.val + ":", node);
                System.out.println("  res (values added so far) = " + res);
                System.out.println("node != null");

                // Print-only: name which of the four shapes this node has. The same three
                // lines below are right for all four: a missing child just makes that
                // postorder call return at once (the base case above).
                //  - both children:  1 (left 2, right 3)  -> 2's subtree, then 3's subtree, then 1
                //  - left only:      2 (left 4)           -> 4's subtree, then 2
                //  - right only:     3 (right 5)          -> 5's subtree, then 3
                //  - leaf:           4 (no children)      -> just 4
                if (node.left != null && node.right != null) {
                    System.out.println("  node " + node.val + " has left child " + node.left.val
                            + " and right child " + node.right.val + " -> add the subtree under "
                            + node.left.val + ", then the subtree under " + node.right.val + ", then " + node.val);
                } else if (node.left != null) {
                    System.out.println("  node " + node.val + " has only a left child (" + node.left.val
                            + ") -> add the subtree under " + node.left.val + ", then " + node.val
                            + " (postorder(node.right) gets null)");
                } else if (node.right != null) {
                    System.out.println("  node " + node.val + " has only a right child (" + node.right.val
                            + ") -> add the subtree under " + node.right.val + ", then " + node.val
                            + " (postorder(node.left) gets null)");
                } else {
                    System.out.println("  node " + node.val + " is a leaf -> both calls get null, so only "
                            + node.val + " itself is added");
                }
            }

            // Print-only: where this call's values start in res. The solution logic never reads it.
            int startSize = res.size();

            // 1. Left subtree first.
            System.out.println("  calling postorder(node.left) = postorder(" + nodeName(node.left) + ")");
            postorder(node.left);
            System.out.println("\n--- back in postorder(node = " + node.val + ") ---");
            System.out.println("postorder(node.left)");
            if (node.left != null) {
                System.out.println("  the left subtree (under node " + node.left.val + ") added "
                        + res.subList(startSize, res.size()));
            } else {
                System.out.println("  node.left is null -> the call returned at once, nothing added on the left");
            }

            // 2. Then the right subtree.
            System.out.println("  calling postorder(node.right) = postorder(" + nodeName(node.right) + ")");
            postorder(node.right);
            System.out.println("\n--- back in postorder(node = " + node.val + ") ---");
            System.out.println("postorder(node.right)");
            if (node.right != null) {
                System.out.println("  the right subtree (under node " + node.right.val + ") is now in res too: "
                        + res);
            } else {
                System.out.println("  node.right is null -> the call returned at once, nothing added on the right");
            }

            // 3. The node itself last, after everything below it.
            res.add(node.val);
            System.out.println("res.add(node.val)");
            System.out.println("  added " + node.val + " last: its left subtree (if any) and right subtree (if any)"
                    + " are already in res");
            System.out.println("  res: " + res.subList(0, res.size() - 1) + " -> " + res);

            // The method returns here (void, no return statement): print what this call added.
            System.out.println("  postorder(" + node.val + ") returns: the subtree at node " + node.val + " added "
                    + res.subList(startSize, res.size()) + " (left subtree, then right subtree, then "
                    + node.val + ")");
        }
    }

    /*
    // Java Solution
    class Solution {
        private List<Integer> res;

        public List<Integer> postorderTraversal(TreeNode root) {
            res = new ArrayList<>();
            postorder(root);
            return res;
        }

        private void postorder(TreeNode node) {
            if (node == null) {
                return;
            }
            postorder(node.left);
            postorder(node.right);
            res.add(node.val);
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def postorderTraversal(self, root: Optional[TreeNode]) -> List[int]:
            self.res = []
            self.postorder(root)
            return self.res

        def postorder(self, node: Optional[TreeNode]) -> None:
            if not node:
                return
            self.postorder(node.left)
            self.postorder(node.right)
            self.res.append(node.val)
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2, 1, 3, 7, 8, 6, 5, 4 <<<

        // Test 1 hits every branch: node == null (the missing children), node != null, and all
        // four node shapes: both children (node 1), left child only (node 2), right child
        // only (node 3), leaf (nodes 4 and 5).
        // No branch is rare: node == null fires under every leaf, and each shape only needs
        // a node of that shape.
        TreeNode root1 = buildTree(1, 2, 3, 4, null, null, 5);
        System.out.println("Test 1 input:  " + treeToString(root1));
        List<Integer> result1 = solution.postorderTraversal(root1);
        System.out.println("Test 1 output: " + result1);    // [4, 2, 5, 3, 1]
        System.out.println("-----------------");

        // // Test 2. Best test to start with: the smallest tree with both children (node 1),
        // // two leaves (nodes 2 and 3) and the node == null base case. Shows that the root's
        // // value is added only after both of its children.
        // TreeNode root2 = buildTree(1, 2, 3);
        // System.out.println("Test 2 input:  " + treeToString(root2));
        // List<Integer> result2 = solution.postorderTraversal(root2);
        // System.out.println("Test 2 output: " + result2);    // [2, 3, 1]
        // System.out.println("-----------------");

        // // Test 3. LeetCode Example 1. Right child only at node 1, left child only at node 2
        // TreeNode root3 = buildTree(1, null, 2, 3);
        // System.out.println("Test 3 input:  " + treeToString(root3));
        // List<Integer> result3 = solution.postorderTraversal(root3);
        // System.out.println("Test 3 output: " + result3);    // [3, 2, 1]
        // System.out.println("-----------------");

        // // Test 4. LeetCode Example 2. A bigger tree with 4 levels
        // TreeNode root4 = buildTree(1, 2, 3, 4, 5, null, 8, null, null, 6, 7, 9);
        // System.out.println("Test 4 input:  " + treeToString(root4));
        // List<Integer> result4 = solution.postorderTraversal(root4);
        // System.out.println("Test 4 output: " + result4);    // [4, 6, 7, 5, 2, 9, 8, 3, 1]
        // System.out.println("-----------------");

        // // Test 5. LeetCode Example 3. Empty tree: node == null at the first call -> res stays []
        // TreeNode root5 = buildTree();
        // System.out.println("Test 5 input:  " + treeToString(root5));
        // List<Integer> result5 = solution.postorderTraversal(root5);
        // System.out.println("Test 5 output: " + result5);    // []
        // System.out.println("-----------------");

        // // Test 6. LeetCode Example 4. Single node: a leaf, then two postorder(null) calls
        // TreeNode root6 = buildTree(1);
        // System.out.println("Test 6 input:  " + treeToString(root6));
        // List<Integer> result6 = solution.postorderTraversal(root6);
        // System.out.println("Test 6 output: " + result6);    // [1]
        // System.out.println("-----------------");

        // // Test 7. Full tree with 3 levels: every node comes after both of its children,
        // // and the root (1) comes last
        // TreeNode root7 = buildTree(1, 2, 3, 4, 5, 6, 7);
        // System.out.println("Test 7 input:  " + treeToString(root7));
        // List<Integer> result7 = solution.postorderTraversal(root7);
        // System.out.println("Test 7 output: " + result7);    // [4, 5, 2, 6, 7, 3, 1]
        // System.out.println("-----------------");

        // // Test 8. A chain of left children: the recursion goes all the way down to node 1
        // // before the first add (the O(n) worst case of the space bound)
        // TreeNode root8 = buildTree(3, 2, null, 1);
        // System.out.println("Test 8 input:  " + treeToString(root8));
        // List<Integer> result8 = solution.postorderTraversal(root8);
        // System.out.println("Test 8 output: " + result8);    // [1, 2, 3]
        // System.out.println("-----------------");
    }
}
