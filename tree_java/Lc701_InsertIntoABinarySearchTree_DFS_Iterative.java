// Run: java Lc701_InsertIntoABinarySearchTree_DFS_Iterative.java

import java.util.*;

public class Lc701_InsertIntoABinarySearchTree_DFS_Iterative {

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
        // ================= TRAVERSAL: DFS, iterative (ONE PATH DOWN, NO STACK) =================
        //   Search: Depth-First Search (DFS) along a single path: each node sends the search to
        //           one side only, and the other side is never visited.
        //   Style:  iterative: a single pointer cur. No stack is needed, because the walk never
        //           comes back up: the new node is attached at the bottom, and then it is done.
        //   Path:   no PREORDER / INORDER / POSTORDER here: each node on the path is visited
        //           once, top to bottom. Test 1 visits 4, 1, 3.
        //   Does the order matter here? Yes: val must be compared with a node before moving on,
        //           because the comparison picks the side.
        //   Compare: Lc701_..._DFS_Recursive walks the same path down, but then comes back up
        //           and stores every link on the path again. Here only ONE link is written.
        // ========================================================================================
        //
        // Classic algorithm: insert into a Binary Search Tree (BST) as a new leaf.
        // BST rule: every value in a node's left subtree is SMALLER than the node's value, and
        // every value in its right subtree is BIGGER.
        // Main idea: search for val as if it were in the tree: bigger -> go right, smaller ->
        // go left. val is not there, so the walk reaches a node whose child on that side is
        // missing. That empty spot is exactly where val belongs, so attach the new node there.
        // No existing node has to move. (LeetCode accepts any valid BST that holds all the
        // values; adding a leaf is the simplest one.)
        // Time: O(h), h = the tree's height: each pass moves one level down. O(log n) for a
        // balanced tree, O(n) for a chain (Test 8).
        // Space: O(1): only the pointer cur (the recursive version uses O(h) call stack).
        public TreeNode insertIntoBST(TreeNode root, int val) {
            System.out.println("val = " + val);
            printTree("whole tree (before the insert):", root);

            // An empty tree has no node to attach to: the new node becomes the root.
            if (root == null) {
                System.out.println("root == null");
                System.out.println("  the tree is empty: the new node " + val + " becomes the root");
                System.out.println("return new TreeNode(val)");
                System.out.println("  insertIntoBST returns the new node " + val);
                return new TreeNode(val);
            } else {
                // Print-only: why the method goes on
                System.out.println("root != null");
                System.out.println("  the tree is not empty: walk down from node " + root.val
                        + " to find the empty spot for " + val);
            }

            // cur walks down; root stays at the top, because root is what gets returned.
            TreeNode cur = root;
            System.out.println("TreeNode cur = root");
            System.out.println("  cur = " + cur.val);

            // while (true) is safe here: every pass either attaches the new node and returns, or
            // moves cur one level down, and the tree has a bottom.
            // !!! cur is NEVER NULL in this loop: it starts at root (not null, checked above), !!!
            // !!! and it only moves to a child that was just checked to be not null.           !!!
            // Java note: no return is needed after while (true): the compiler knows the loop can
            // only be left through a return inside it.
            System.out.println("while (true) {");
            System.out.println("  each pass picks a side: if that child is missing, attach the new node there and"
                    + " return, otherwise move down to it");
            while (true) {
                System.out.println("\n=== cur = " + cur.val + " ===");
                printTree("subtree at cur = " + cur.val + ":", cur);

                // The else means val < cur.val: LeetCode guarantees val is not in the tree, so
                // val == cur.val never happens, and > or >= would give the same result.
                if (val > cur.val) {
                    System.out.println("val > cur.val");
                    System.out.println("  val = " + val + " > cur.val = " + cur.val + ": " + val
                            + " belongs in the right subtree of node " + cur.val);

                    // !!! LOOK BEFORE MOVING: check cur.right while cur is still the parent. !!!
                    // The new node is attached by writing the PARENT's link (cur.right = ...).
                    // If cur moved first and became null, the parent would be lost, and
                    // cur = new TreeNode(val) would only change the variable cur, not the tree.
                    if (cur.right == null) {
                        System.out.println("cur.right == null");
                        System.out.println("  node " + cur.val + " has no right child: this is the empty spot for " + val);
                        cur.right = new TreeNode(val);
                        System.out.println("cur.right = new TreeNode(val)");
                        System.out.println("  " + cur.val + ".right: null -> " + cur.right.val
                                + " (the new node is attached here: the only link that changes)");
                        printTree("whole tree (after the insert):", root);
                        System.out.println("return root");
                        System.out.println("  insertIntoBST returns root = " + root.val
                                + " (the top of the tree; node " + val + " was attached below node " + cur.val + ")");
                        return root;
                    } else {
                        // Print-only: why the new node does not go here
                        System.out.println("cur.right != null");
                        System.out.println("  node " + cur.val + " already has a right child, " + cur.right.val
                                + ": this spot is taken, keep walking");
                    }
                    // Print-only: cur's value before it moves down. The solution logic never reads it.
                    int curBefore = cur.val;
                    cur = cur.right;
                    System.out.println("cur = cur.right");
                    System.out.println("  cur: " + curBefore + " -> " + cur.val);
                } else {
                    System.out.println("val < cur.val");
                    System.out.println("  val = " + val + " < cur.val = " + cur.val + ": " + val
                            + " belongs in the left subtree of node " + cur.val);

                    // The same as above, for the left side: look at cur.left before moving there.
                    if (cur.left == null) {
                        System.out.println("cur.left == null");
                        System.out.println("  node " + cur.val + " has no left child: this is the empty spot for " + val);
                        cur.left = new TreeNode(val);
                        System.out.println("cur.left = new TreeNode(val)");
                        System.out.println("  " + cur.val + ".left: null -> " + cur.left.val
                                + " (the new node is attached here: the only link that changes)");
                        printTree("whole tree (after the insert):", root);
                        System.out.println("return root");
                        System.out.println("  insertIntoBST returns root = " + root.val
                                + " (the top of the tree; node " + val + " was attached below node " + cur.val + ")");
                        return root;
                    } else {
                        // Print-only: why the new node does not go here
                        System.out.println("cur.left != null");
                        System.out.println("  node " + cur.val + " already has a left child, " + cur.left.val
                                + ": this spot is taken, keep walking");
                    }
                    // Print-only: cur's value before it moves down. The solution logic never reads it.
                    int curBefore = cur.val;
                    cur = cur.left;
                    System.out.println("cur = cur.left");
                    System.out.println("  cur: " + curBefore + " -> " + cur.val);
                }
                System.out.println("  end of pass: cur = " + cur.val + " (compared with " + val + " in the next pass)");
            }
        }
    }

    /*
    // Java Solution
    class Solution {
        public TreeNode insertIntoBST(TreeNode root, int val) {
            if (root == null) {
                return new TreeNode(val);
            }

            TreeNode cur = root;
            while (true) {
                if (val > cur.val) {
                    if (cur.right == null) {
                        cur.right = new TreeNode(val);
                        return root;
                    }
                    cur = cur.right;
                } else {
                    if (cur.left == null) {
                        cur.left = new TreeNode(val);
                        return root;
                    }
                    cur = cur.left;
                }
            }
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def insertIntoBST(self, root: Optional[TreeNode], val: int) -> Optional[TreeNode]:
            if not root:
                return TreeNode(val)

            cur = root
            while True:
                if val > cur.val:
                    if not cur.right:
                        cur.right = TreeNode(val)
                        return root
                    cur = cur.right
                else:
                    if not cur.left:
                        cur.left = TreeNode(val)
                        return root
                    cur = cur.left
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2, 1, 3, 4, 5, 7, 6, 8 <<<

        // Test 1 hits every branch: move left at node 4, move right at node 1, then attach on the
        // left at node 3 (3.left: null -> 2). Node 6 is never visited.
        // Not reached: attaching on the RIGHT (Test 2), because each run attaches only once, and
        // the empty tree (Test 6).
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

        // // Test 2. Best test to start with: one move and one attach. Node 2 already has a right
        // // child, so cur moves to 3; node 3 has none, so 3.right: null -> 4 attaches the new node.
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

        // // Test 6. Empty tree (LeetCode allows 0 nodes): root == null, so the loop never runs and
        // // the new node is returned as the root
        // //
        // // (empty tree)
        // TreeNode root6 = buildTree();
        // System.out.println("Test 6 input:  root = " + treeToString(root6) + ", val = 5");
        // TreeNode result6 = solution.insertIntoBST(root6, 5);
        // System.out.println("Test 6 output: " + treeToString(result6));    // [5]
        // System.out.println("-----------------");

        // // Test 7. Single node: 1 is smaller and 2.left is null, so it is attached in the first
        // // pass, without any move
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
