// Run: java Lc226_InvertBinaryTree_DFS_Recursive.java

import java.util.*;

public class Lc226_InvertBinaryTree_DFS_Recursive {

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
    // with / and \ for the links that exist, e.g. for [4, 2, 7, 1, null, null, 9]:
    //           4
    //        /     \
    //     2           7
    //   /               \
    //  1                 9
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

        // LeetCode 226. Invert Binary Tree
        // Given the root of a binary tree, mirror it (swap the left and right child of
        // every node) and return its root.
        //
        // In the comments and the log, "node 4" means the node whose value is 4
        // (every test uses distinct values, so each name points to exactly one node).
        //
        // Classic algorithm: Recursive Depth-First Search (DFS), preorder.
        // Main idea: a tree is mirrored when every single node has its two children swapped.
        // So each call does its own small job first (swap the two children of root), then
        // asks two recursive calls to do the same for everything below each child.
        // Preorder means the node's own work (the swap) happens before visiting its children.
        // Why it works here: the subtree under each child is a smaller binary tree of exactly
        // the same shape of problem, and an empty tree (root == null) is already inverted,
        // which stops the recursion.
        // Time: O(n): each node is visited by exactly one call, and each call does O(1) work
        // (plus one call on each null child, at most n + 1 of them in total).
        // Space: O(h), h = the tree's height: the recursion goes one call deeper per level.
        // That is O(log n) for a balanced tree and O(n) for a tree that is one long chain.
        // Java note: LeetCode allows at most 100 nodes, so the recursion is at most about
        // 100 calls deep, which easily fits in Java's default call stack.
        public TreeNode invertTree(TreeNode root) {
            // An empty tree is already inverted: there is nothing to swap.
            if (root == null) {
                // Base case: one short block, since it runs once for every missing child
                System.out.println("\n=== Entering invertTree(root = null) === root == null -> return null");
                System.out.println("  invertTree(null) returns null (empty subtree: nothing to invert)");
                return null;
            } else {
                // Print-only: the full header of a call that does more than its base case,
                // then why it did not return early
                System.out.println("\n=== Entering invertTree(root = " + root.val + ") ===");
                printTree("subtree at root (as this call receives it):", root);
                System.out.println("root != null");
                System.out.println("  node " + root.val
                        + " exists -> swap its two children, then invert each child's subtree");
            }

            // Swap the two children. temp keeps the old left child, because the very next
            // line overwrites root.left and nothing else would still point to it.
            TreeNode temp = root.left;
            System.out.println("TreeNode temp = root.left");
            System.out.println("  temp = " + nodeName(temp)
                    + " (saves the old left child: the next line overwrites root.left)");

            root.left = root.right;
            System.out.println("root.left = root.right");
            System.out.println("  " + root.val + ".left: " + nodeName(temp) + " -> " + nodeName(root.left)
                    + " (temp still holds the old left child, " + nodeName(temp) + ")");

            root.right = temp;
            System.out.println("root.right = temp");
            System.out.println("  " + root.val + ".right: " + nodeName(root.left) + " -> " + nodeName(root.right));

            // Print-only: name which of the four situations this swap was.
            // After the swap, root.right is the old left child and root.left the old right child:
            //  - both children:  4 (left 2, right 7)  ->  4 (left 7, right 2)
            //  - left only:      2 (left 1)           ->  2 (right 1)
            //  - right only:     7 (right 9)          ->  7 (left 9)
            //  - leaf:           1 (no children)      ->  1 (no children): null swapped with null
            // The same three lines are right for all four: whatever each side held, null or a
            // node, it ends up on the other side.
            if (root.left != null && root.right != null) {
                System.out.println("  node " + root.val + " had left " + root.right.val + ", right " + root.left.val
                        + " -> now left " + root.left.val + ", right " + root.right.val
                        + ": the two children traded places");
                System.out.println("  next: the two calls below invert the subtree under each child");
            } else if (root.right != null) {
                System.out.println("  node " + root.val + " had only a left child (" + root.right.val
                        + ") -> it is now the right child");
                System.out.println("  next: the two calls below invert the subtree under each child");
            } else if (root.left != null) {
                System.out.println("  node " + root.val + " had only a right child (" + root.left.val
                        + ") -> it is now the left child");
                System.out.println("  next: the two calls below invert the subtree under each child");
            } else {
                System.out.println("  node " + root.val
                        + " is a leaf: both children are null, so the swap changes nothing");
                System.out.println("  next: the two calls below get null and return at once");
            }
            printTree("subtree at root = " + root.val + " after the swap:", root);

            // Invert the subtree under each (already swapped) child.
            // The return values are not used: each call changes the nodes of its subtree in
            // place, and root.left / root.right already point to those nodes.
            System.out.println("  calling invertTree(root.left) = invertTree(" + nodeName(root.left) + ")");
            invertTree(root.left);
            System.out.println("\n--- back in invertTree(root = " + root.val + ") ---");
            System.out.println("invertTree(root.left)");
            if (root.left != null) {
                System.out.println("  node " + root.left.val
                        + " (the new left child) and every node below it now have their children swapped");
            } else {
                System.out.println("  root.left is null -> the call returned at once, nothing to invert on the left");
            }
            printTree("subtree at root = " + root.val + " (left side done, right side not yet):", root);

            System.out.println("  calling invertTree(root.right) = invertTree(" + nodeName(root.right) + ")");
            invertTree(root.right);
            System.out.println("\n--- back in invertTree(root = " + root.val + ") ---");
            System.out.println("invertTree(root.right)");
            if (root.right != null) {
                System.out.println("  node " + root.right.val
                        + " (the new right child) and every node below it now have their children swapped");
            } else {
                System.out.println("  root.right is null -> the call returned at once, nothing to invert on the right");
            }
            printTree("subtree at root = " + root.val + " (fully inverted):", root);

            System.out.println("return root");
            System.out.println("  invertTree(" + root.val + ") returns root = " + root.val
                    + " (its subtree, shown just above, is fully inverted)");
            return root;
        }
    }

    /*
    // Java Solution
    class Solution {
        public TreeNode invertTree(TreeNode root) {
            if (root == null) {
                return null;
            }

            TreeNode temp = root.left;
            root.left = root.right;
            root.right = temp;

            invertTree(root.left);
            invertTree(root.right);

            return root;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def invertTree(self, root: TreeNode) -> TreeNode:
            if not root:
                return None

            temp = root.left
            root.left = root.right
            root.right = temp

            self.invertTree(root.left)
            self.invertTree(root.right)

            return root
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2, 1, 3, 4, 6, 5 <<<

        // Test 1 hits every branch: root == null (the empty children of the leaves),
        // root != null, and all four swap situations: both children (node 4),
        // right child only (node 7), left child only (node 2), leaf (nodes 9 and 1).
        // No branch is rare: root == null fires under every leaf, and each swap situation
        // only needs a node of that shape.
        TreeNode root1 = buildTree(4, 2, 7, 1, null, null, 9);
        System.out.println("Test 1 input:  " + treeToString(root1));
        TreeNode result1 = solution.invertTree(root1);
        System.out.println("Test 1 output: " + treeToString(result1));    // [4, 7, 2, 9, null, null, 1]
        System.out.println("-----------------");

        // // Best test to start with: the smallest tree that shows one full swap (node 2),
        // // the leaf swap (nodes 3 and 1) and the root == null base case.
        // // LeetCode Example 2
        // TreeNode root2 = buildTree(2, 1, 3);
        // System.out.println("Test 2 input:  " + treeToString(root2));
        // TreeNode result2 = solution.invertTree(root2);
        // System.out.println("Test 2 output: " + treeToString(result2));    // [2, 3, 1]
        // System.out.println("-----------------");

        // // LeetCode Example 1. Full tree with 3 levels: every non-leaf has both children
        // TreeNode root3 = buildTree(4, 2, 7, 1, 3, 6, 9);
        // System.out.println("Test 3 input:  " + treeToString(root3));
        // TreeNode result3 = solution.invertTree(root3);
        // System.out.println("Test 3 output: " + treeToString(result3));    // [4, 7, 2, 9, 6, 3, 1]
        // System.out.println("-----------------");

        // // LeetCode Example 3. Empty tree: root == null at the first call -> return null
        // TreeNode root4 = buildTree();
        // System.out.println("Test 4 input:  " + treeToString(root4));
        // TreeNode result4 = solution.invertTree(root4);
        // System.out.println("Test 4 output: " + treeToString(result4));    // []
        // System.out.println("-----------------");

        // // Single node: a leaf swap (null with null), then two invertTree(null) calls
        // TreeNode root5 = buildTree(1);
        // System.out.println("Test 5 input:  " + treeToString(root5));
        // TreeNode result5 = solution.invertTree(root5);
        // System.out.println("Test 5 output: " + treeToString(result5));    // [1]
        // System.out.println("-----------------");

        // // A chain of right children becomes a chain of left children; the recursion is
        // // as deep as the tree has nodes (the O(n) worst case of the space bound)
        // TreeNode root6 = buildTree(1, null, 2, null, 3);
        // System.out.println("Test 6 input:  " + treeToString(root6));
        // TreeNode result6 = solution.invertTree(root6);
        // System.out.println("Test 6 output: " + treeToString(result6));    // [1, 2, null, 3]
        // System.out.println("-----------------");
    }
}
