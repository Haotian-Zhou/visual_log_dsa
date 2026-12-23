// Run: java Lc701_InsertIntoABinarySearchTree_DFS_Recursive.java

import java.util.*;

public class Lc701_InsertIntoABinarySearchTree_DFS_Recursive {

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

        // LeetCode 701. Insert into a Binary Search Tree
        // Given the root of a binary search tree (BST) and a value val that is not in it, add
        // val to the tree so that it is still a BST, and return the root.
        //
        // In the comments and the log, "node 4" means the node whose value is 4
        // (every test uses distinct values, so each name points to exactly one node).
        //
        // ======= TRAVERSAL: DFS, recursive, PREORDER + POSTORDER (ONE PATH DOWN, THEN BACK UP) =======
        //   Search: Depth-First Search (DFS) along a single path: each node sends the search to
        //           one side only, and the other side is never visited.
        //   Style:  recursive: the call stack remembers the nodes on the path, so each one can
        //           store the result of its call on the way back up.
        //   Order:  on the way DOWN (PREORDER work, before the call): compare val with the node
        //           and pick a side.
        //           On the way UP (POSTORDER work, after the call): store the returned node in
        //           root.left or root.right.
        //   Path:   Test 1 goes down 4, 1, 3, null and comes back up 3, 1, 4.
        //   Does the order matter here? Yes: the side must be picked before the call, and the
        //           link can only be stored after the call has returned the node to store.
        // =============================================================================================
        //
        // Classic algorithm: insert into a Binary Search Tree (BST) as a new leaf.
        // BST rule: every value in a node's left subtree is SMALLER than the node's value, and
        // every value in its right subtree is BIGGER.
        // Main idea: search for val as if it were in the tree: bigger -> go right, smaller ->
        // go left. val is not there, so the walk ends at an empty spot (null), and that is
        // exactly the spot where val belongs: every node on the path agreed on the side.
        // No existing node has to move. (LeetCode accepts any valid BST that holds all the
        // values; adding a leaf is the simplest one.)
        // Each call means: "insert val into the subtree at root, and return the root of that
        // subtree". For an empty subtree the root is the new node; otherwise it is root itself.
        // Time: O(h), h = the tree's height: one call per level of the path. O(log n) for a
        // balanced tree, O(n) for a chain (Test 8).
        // Space: O(h) for the call stack. (A loop with a cur pointer would do it in O(1).)
        public TreeNode insertIntoBST(TreeNode root, int val) {
            // The empty spot where val belongs: the new node is the whole subtree here.
            // This also handles an empty tree (Test 6): the new node becomes the root.
            if (root == null) {
                System.out.println("\n=== Entering insertIntoBST(root = null, val = " + val
                        + ") === root == null -> return new TreeNode(val)");
                System.out.println("  insertIntoBST(null, " + val + ") returns the new node " + val
                        + ": this spot is empty, so node " + val + " goes here");
                return new TreeNode(val);
            } else {
                // Print-only: the full header of a call that does more than its base case
                System.out.println("\n=== Entering insertIntoBST(root = " + root.val + ", val = " + val + ") ===");
                printTree("subtree at root = " + root.val + " (before the insert):", root);
                System.out.println("root != null");
                System.out.println("  node " + root.val + " is here, so this spot is taken: compare "
                        + val + " with it and pick a side");
            }

            // !!! root is NOT NULL here: the if above already returned when root == null. !!!
            // So reading root.val is safe.
            // The else means val < root.val: LeetCode guarantees val is not in the tree, so
            // val == root.val never happens, and > or >= would give the same result.
            // >>> PREORDER VISIT (way down): compare with the node and pick a side, before the call <<<
            if (val > root.val) {
                System.out.println("val > root.val");
                System.out.println("  val = " + val + " > root.val = " + root.val + ": " + val
                        + " belongs in the right subtree of node " + root.val);

                // !!! WHY root.right = ... and not just the call: !!!
                //  - If root.right is a node, the call returns that same node, so the link is
                //    set to what it already was: nothing changes (Test 1 at node 1).
                //  - If root.right is null, the call returns the NEW node, and this assignment
                //    is the only thing that attaches it to the tree (Test 2 at node 3).
                //    Without "root.right =", the new node would be created and then lost.
                // Java note: root.right is passed by value (a copy of the reference), so the
                // call cannot change this node's link from the inside: it has to return the
                // node, and the caller has to store it.
                // Print-only: the link before the call. The solution logic never reads it.
                String rightBefore = nodeName(root.right);
                System.out.println("root.right = insertIntoBST(root.right, val)");
                System.out.println("  1. first the call runs: insertIntoBST(" + rightBefore + ", " + val + ")");
                System.out.println("  2. then the node it returns is assigned to root.right (" + root.val
                        + ".right, which is " + rightBefore + " for now)");
                // >>> POSTORDER VISIT (way up): the link is stored after the call returns <<<
                root.right = insertIntoBST(root.right, val);
                System.out.println("\n--- back in insertIntoBST(root = " + root.val + ", val = " + val + ") ---");
                System.out.println("root.right = insertIntoBST(root.right, val)");
                System.out.println("  the call returned node " + root.right.val + " -> assign it to root.right ("
                        + root.val + ".right)");
                if (rightBefore.equals("null")) {
                    System.out.println("  " + root.val + ".right: null -> " + root.right.val
                            + " (the new node is attached here: this is the one link that changes)");
                } else {
                    System.out.println("  " + root.val + ".right: " + rightBefore + " -> " + root.right.val
                            + " (the same node came back: this link does not change)");
                }
            } else {
                System.out.println("val < root.val");
                System.out.println("  val = " + val + " < root.val = " + root.val + ": " + val
                        + " belongs in the left subtree of node " + root.val);

                // The same as above, for the left link: a node comes back unchanged (Test 1 at
                // node 4), or the new node is attached (Test 1 at node 3).
                // Print-only: the link before the call. The solution logic never reads it.
                String leftBefore = nodeName(root.left);
                System.out.println("root.left = insertIntoBST(root.left, val)");
                System.out.println("  1. first the call runs: insertIntoBST(" + leftBefore + ", " + val + ")");
                System.out.println("  2. then the node it returns is assigned to root.left (" + root.val
                        + ".left, which is " + leftBefore + " for now)");
                // >>> POSTORDER VISIT (way up): the link is stored after the call returns <<<
                root.left = insertIntoBST(root.left, val);
                System.out.println("\n--- back in insertIntoBST(root = " + root.val + ", val = " + val + ") ---");
                System.out.println("root.left = insertIntoBST(root.left, val)");
                System.out.println("  the call returned node " + root.left.val + " -> assign it to root.left ("
                        + root.val + ".left)");
                if (leftBefore.equals("null")) {
                    System.out.println("  " + root.val + ".left: null -> " + root.left.val
                            + " (the new node is attached here: this is the one link that changes)");
                } else {
                    System.out.println("  " + root.val + ".left: " + leftBefore + " -> " + root.left.val
                            + " (the same node came back: this link does not change)");
                }
            }
            printTree("subtree at root = " + root.val + " (after the insert):", root);

            // root is still the root of this subtree: the new node went somewhere below it.
            // Returning it lets the caller store the same link again.
            System.out.println("return root");
            System.out.println("  insertIntoBST(" + root.val + ", " + val + ") returns root = " + root.val
                    + " (still the root of this subtree, which now holds " + val + ")");
            return root;
        }
    }

    /*
    // Java Solution
    class Solution {
        public TreeNode insertIntoBST(TreeNode root, int val) {
            if (root == null) {
                return new TreeNode(val);
            }

            if (val > root.val) {
                root.right = insertIntoBST(root.right, val);
            } else {
                root.left = insertIntoBST(root.left, val);
            }

            return root;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def insertIntoBST(self, root: Optional[TreeNode], val: int) -> Optional[TreeNode]:
            if not root:
                return TreeNode(val)

            if val > root.val:
                root.right = self.insertIntoBST(root.right, val)
            else:
                root.left = self.insertIntoBST(root.left, val)

            return root
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2, 1, 3, 4, 5, 7, 6, 8 <<<

        // Test 1 hits every branch: left at node 4 (4.left does not change), right at node 1
        // (1.right does not change), left at node 3, where 3.left is null, so the base case makes
        // the new node and 3.left: null -> 2 attaches it. Node 6 is never visited.
        // Not reached: the new node attached as a RIGHT child (only one link can be new per run):
        // Test 2.
        //
        //           4
        //        /     \
        //     1           6
        //       \
        //        3
        TreeNode root1 = buildTree(4, 1, 6, null, 3);
        System.out.println("Test 1 input:  root = " + treeToString(root1) + ", val = 2");
        TreeNode result1 = solution.insertIntoBST(root1, 2);
        System.out.println("Test 1 output: " + treeToString(result1));    // [4, 1, 6, null, 3, null, null, 2]
        System.out.println("-----------------");

        // // Test 2. Best test to start with: a small tree that shows both kinds of link.
        // // On the way back up, 3.right: null -> 4 attaches the new node, and 2.right: 3 -> 3 does
        // // not change.
        // //
        // //     2
        // //   /   \
        // //  1     3
        // TreeNode root2 = buildTree(2, 1, 3);
        // System.out.println("Test 2 input:  root = " + treeToString(root2) + ", val = 4");
        // TreeNode result2 = solution.insertIntoBST(root2, 4);
        // System.out.println("Test 2 output: " + treeToString(result2));    // [2, 1, 3, null, null, null, 4]
        // System.out.println("-----------------");

        // // Test 3. LeetCode Example 1. Right at node 4, left at node 7: 5 becomes 7's left child
        // //
        // //           4
        // //        /     \
        // //     2           7
        // //   /   \
        // //  1     3
        // TreeNode root3 = buildTree(4, 2, 7, 1, 3);
        // System.out.println("Test 3 input:  root = " + treeToString(root3) + ", val = 5");
        // TreeNode result3 = solution.insertIntoBST(root3, 5);
        // System.out.println("Test 3 output: " + treeToString(result3));    // [4, 2, 7, 1, 3, 5]
        // System.out.println("-----------------");

        // // Test 4. LeetCode Example 2. Left at 40, right at 20, left at 30: only 3 of the 7 nodes
        // // are visited
        // //
        // //              40
        // //           /       \
        // //      20              60
        // //     /   \           /   \
        // //  10      30      50      70
        // TreeNode root4 = buildTree(40, 20, 60, 10, 30, 50, 70);
        // System.out.println("Test 4 input:  root = " + treeToString(root4) + ", val = 25");
        // TreeNode result4 = solution.insertIntoBST(root4, 25);
        // System.out.println("Test 4 output: " + treeToString(result4));    // [40, 20, 60, 10, 30, 50, 70, null, null, 25]
        // System.out.println("-----------------");

        // // Test 5. LeetCode Example 3. The same tree as Test 3: the extra nulls at the end of the
        // // input add nothing
        // //
        // //           4
        // //        /     \
        // //     2           7
        // //   /   \
        // //  1     3
        // TreeNode root5 = buildTree(4, 2, 7, 1, 3, null, null, null, null, null, null);
        // System.out.println("Test 5 input:  root = " + treeToString(root5) + ", val = 5");
        // TreeNode result5 = solution.insertIntoBST(root5, 5);
        // System.out.println("Test 5 output: " + treeToString(result5));    // [4, 2, 7, 1, 3, 5]
        // System.out.println("-----------------");

        // // Test 6. Empty tree (LeetCode allows 0 nodes): the first call is already the base case,
        // // so the new node is returned as the root
        // //
        // // (empty tree)
        // TreeNode root6 = buildTree();
        // System.out.println("Test 6 input:  root = " + treeToString(root6) + ", val = 5");
        // TreeNode result6 = solution.insertIntoBST(root6, 5);
        // System.out.println("Test 6 output: " + treeToString(result6));    // [5]
        // System.out.println("-----------------");

        // // Test 7. Single node: 1 is smaller, so it becomes the root's left child
        // //
        // //  2
        // TreeNode root7 = buildTree(2);
        // System.out.println("Test 7 input:  root = " + treeToString(root7) + ", val = 1");
        // TreeNode result7 = solution.insertIntoBST(root7, 1);
        // System.out.println("Test 7 output: " + treeToString(result7));    // [2, 1]
        // System.out.println("-----------------");

        // // Test 8. A chain of right children: every node is on the path, the O(n) worst case
        // //
        // //           1
        // //              \
        // //                 2
        // //                   \
        // //                    3
        // TreeNode root8 = buildTree(1, null, 2, null, 3);
        // System.out.println("Test 8 input:  root = " + treeToString(root8) + ", val = 4");
        // TreeNode result8 = solution.insertIntoBST(root8, 4);
        // System.out.println("Test 8 output: " + treeToString(result8));    // [1, null, 2, null, 3, null, 4]
        // System.out.println("-----------------");
    }
}
