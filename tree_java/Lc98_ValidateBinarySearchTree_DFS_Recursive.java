// Run: java Lc98_ValidateBinarySearchTree_DFS_Recursive.java

import java.util.*;

public class Lc98_ValidateBinarySearchTree_DFS_Recursive {

    // Print-only helper: names a node by its value, or "null" when there is no node,
    // e.g. 4 or null.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String nodeName(TreeNode node) {
        if (node == null) {
            return "null";
        }
        return String.valueOf(node.val);
    }

    // Print-only helper: shows one limit of a range, with the two starting values
    // Long.MIN_VALUE and Long.MAX_VALUE written as MIN_VALUE and MAX_VALUE so "no limit yet" is
    // easy to spot, e.g. 5 or MAX_VALUE.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String limitText(long limit) {
        if (limit == Long.MIN_VALUE) {
            return "MIN_VALUE";
        }
        if (limit == Long.MAX_VALUE) {
            return "MAX_VALUE";
        }
        return String.valueOf(limit);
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

        // LeetCode 98. Validate Binary Search Tree
        // Given the root of a binary tree, return true if it is a valid binary search tree (BST):
        // for EVERY node, all values in its left subtree are smaller than the node's value, and
        // all values in its right subtree are bigger. Equal values are not allowed.
        //
        // In the comments and the log, "node 4" means the node whose value is 4.
        //
        // ================= What "range (left, right)" means =================
        // The range is the pair of limits a node's value must be STRICTLY between:
        //     left < node.val < right
        //  - left  = the LOWER limit: the value of the closest node above where the path turned RIGHT.
        //  - right = the UPPER limit: the value of the closest node above where the path turned LEFT.
        //  - Long.MIN_VALUE / Long.MAX_VALUE mean "no limit yet" (MIN_VALUE / MAX_VALUE in the log).
        // Test 1:
        //               5
        //            /     \
        //         3           8
        //                   /   \
        //                  4     9
        //     node 5: (MIN_VALUE, MAX_VALUE)    nothing is above the root
        //     node 3: (MIN_VALUE, 5)            left of 5
        //     node 8: (5, MAX_VALUE)            right of 5
        //     node 4: (5, 8)                    right of 5, then left of 8: 4 is outside -> false
        // !!! left / right are LIMITS (numbers). node.left / node.right are CHILDREN (nodes). !!!
        // ====================================================================
        //
        // ================== TRAVERSAL: DFS, recursive, PREORDER ==================
        //   Search: Depth-First Search (DFS): follow one path all the way down before
        //           trying the next one.
        //   Style:  recursive: the call stack remembers where to come back to, and each call
        //           has its own left and right limits.
        //   Order:  PREORDER: a node is checked against its range BEFORE any node below it,
        //           then its left subtree, then its right subtree.
        //           Test 1 checks 5, 3, 8, 4 and stops there: node 9 is never checked.
        //   Does the order matter here? Not for the answer: each node has its own range, so the
        //           nodes can be checked in any order. It only decides how soon a bad node is found.
        //   Compare: ..._BFS_Iterative is LEVEL ORDER. In Test 8 this file checks
        //           4, 2, 1, 3, 6, 5, 7 and the BFS file checks 4, 2, 6, 1, 3, 5, 7.
        // ==========================================================================
        //
        // Classic algorithm: Recursive Depth-First Search (DFS) that carries information down.
        // Main idea: walk down from the root and pass each node the range it must fit in. Each
        // step down makes the range narrower. The tree is a BST when every node fits its range.
        // !!! COMMON MISTAKE: comparing a node only with its PARENT. !!!
        //   In Test 1, node 4 is the left child of 8, and 4 < 8 looks fine. But node 4 is also in the
        //   RIGHT subtree of 5, so it must be bigger than 5. The range remembers the 5, the parent
        //   check does not: it would return true (wrong: false).
        // Time: O(n): each node is checked at most once, plus one short call per missing child.
        // Space: O(h), h = the tree's height, for the call stack: O(log n) for a balanced tree,
        // O(n) for a chain.
        public boolean isValidBST(TreeNode root) {
            printTree("whole tree:", root);

            // Nothing is above the root, so it has no limits: any value is allowed.
            // ========== !!! WHY THE STARTING LIMITS ARE Long, NOT Integer !!! ==========
            // LeetCode's constraint: -2^31 <= Node.val <= 2^31 - 1, so Node.val can be ANY int:
            //     Integer.MIN_VALUE = -2^31     = -2147483648            <- the smallest Node.val
            //     Integer.MAX_VALUE =  2^31 - 1 =  2147483647            <- the biggest Node.val
            //     Long.MIN_VALUE    = -2^63     = -9223372036854775808   <- far below every Node.val
            //     Long.MAX_VALUE    =  2^63 - 1 =  9223372036854775807   <- far above every Node.val
            // The check is STRICT: left < node.val && node.val < right. So the starting limits must be
            // OUTSIDE all possible values. The Integer limits are themselves possible values.
            //
            // Single node 2147483647 (Test 6). One node is always a valid BST, so the answer is true:
            //     Integer limits:  -2147483648 < 2147483647            true
            //                       2147483647 < 2147483647            FALSE (equal, not smaller)
            //                      -> returns false   !!! WRONG !!!
            //     Long limits:     -9223372036854775808 < 2147483647   true
            //                       2147483647 < 9223372036854775807   true
            //                      -> returns true    CORRECT
            // Single node -2147483648 fails on the other side:
            //     Integer limits:  -2147483648 < -2147483648           FALSE -> returns false (WRONG)
            //     Long limits:     -9223372036854775808 < -2147483648  true  -> returns true
            //
            // Two "fixes" that do NOT work:
            //  - Integer.MAX_VALUE + 1: it overflows. 2147483647 + 1 = -2147483648 in int arithmetic.
            //  - <= instead of <: equal values would then be accepted ([1, 1] would return true, Test 5).
            // (Python's float("-inf") / float("inf") are below / above every number, so it has no such trap.)
            // ===========================================================================
            // Original code: return valid(root, Long.MIN_VALUE, Long.MAX_VALUE);
            System.out.println("return valid(root, Long.MIN_VALUE, Long.MAX_VALUE)");
            System.out.println("  first the call runs: valid(" + nodeName(root) + ", MIN_VALUE, MAX_VALUE)");
            System.out.println("  nothing is above the root, so every value is allowed");
            boolean result = valid(root, Long.MIN_VALUE, Long.MAX_VALUE);

            System.out.println("\n--- back in isValidBST ---");
            printTree("whole tree (never changed by the traversal):", root);
            System.out.println("return valid(root, Long.MIN_VALUE, Long.MAX_VALUE)");
            if (root == null) {
                System.out.println("  isValidBST returns true (the tree is empty: no value can break the rule)");
            } else if (result) {
                System.out.println("  isValidBST returns true (every node is inside its range: a valid BST)");
            } else {
                System.out.println("  isValidBST returns false (one node is outside its range: not a BST)");
            }
            return result;
        }

        // Returns true if every node in the subtree at node is a valid BST node AND every value
        // in it is strictly between left and right.
        // Java note: node.val is an int. Passing it as a long parameter, or comparing it with a
        // long, turns it into a long automatically.
        public boolean valid(TreeNode node, long left, long right) {
            // Base case: an empty subtree has no value that could break the rule.
            if (node == null) {
                System.out.println("\n=== Entering valid(node = null, left = " + limitText(left) + ", right = "
                        + limitText(right) + ") === node == null -> return true");
                System.out.println("  valid(null, " + limitText(left) + ", " + limitText(right)
                        + ") returns true (no node here: nothing can break the rule)");
                return true;
            } else {
                // Print-only: the full header of a call that does more than its base case
                System.out.println("\n=== Entering valid(node = " + node.val + ", left = " + limitText(left)
                        + ", right = " + limitText(right) + ") ===");
                printTree("subtree at node = " + node.val + ":", node);
                System.out.println("node != null");
                System.out.println("  check node " + node.val + " against its range (" + limitText(left) + ", "
                        + limitText(right) + ")");
            }

            // The node must be strictly inside its range. NOT inside -> the tree is not a BST.
            // < (not <=) matters when node.val == left or node.val == right:
            //  - It happens when the same value is higher up on the path (Test 5: 1 below 1).
            //  - A BST here has no equal values: smaller goes left, bigger goes right, equal fits nowhere.
            //  - With <=, Test 5 ([1, 1]) would return true (wrong: false).
            // >>> PREORDER VISIT: the node is checked here, before any node below it <<<
            if (!(left < node.val && node.val < right)) {
                System.out.println("!(left < node.val && node.val < right)");
                // Print-only: name the part that is false
                if (left < node.val) {
                    System.out.println("  left = " + limitText(left) + " < node.val = " + node.val + " (fine)");
                    if (node.val == right) {
                        System.out.println("  node.val = " + node.val + " is NOT smaller than right = " + limitText(right)
                                + ": they are equal, and equal values are not allowed");
                    } else {
                        System.out.println("  node.val = " + node.val + " is NOT smaller than right = " + limitText(right) + ": too big");
                    }
                    System.out.println("  node " + node.val + " is in the LEFT subtree of node " + right
                            + ", so it must be smaller than " + right);
                } else {
                    if (node.val == left) {
                        System.out.println("  node.val = " + node.val + " is NOT bigger than left = " + limitText(left)
                                + ": they are equal, and equal values are not allowed");
                    } else {
                        System.out.println("  node.val = " + node.val + " is NOT bigger than left = " + limitText(left) + ": too small");
                    }
                    System.out.println("  node " + node.val + " is in the RIGHT subtree of node " + left
                            + ", so it must be bigger than " + left);
                    System.out.println("  node.val < right is not checked: && stops at the first false part");
                }
                System.out.println("return false");
                System.out.println("  valid(" + node.val + ", " + limitText(left) + ", " + limitText(right)
                        + ") returns false (nothing below node " + node.val + " is checked)");
                return false;
            } else {
                // Print-only: both parts hold
                System.out.println("left < node.val && node.val < right");
                System.out.println("  left = " + limitText(left) + " < node.val = " + node.val + " (bigger than the lower limit)");
                System.out.println("  node.val = " + node.val + " < right = " + limitText(right) + " (smaller than the upper limit)");
            }

            // The node is fine, so the answer depends on its two subtrees.
            //  - LEFT subtree:  everything must be SMALLER than node.val -> node.val is the new right.
            //  - RIGHT subtree: everything must be BIGGER than node.val  -> node.val is the new left.
            // The other limit is passed on unchanged: the rules from higher up still hold.
            //
            // Original code: return valid(node.left, left, node.val) &&
            //                       valid(node.right, node.val, right);
            // Split so each call's result can be printed. The right call is still written after
            // &&, so it runs ONLY when leftValid is true, exactly as in the original line.
            System.out.println("boolean leftValid = valid(node.left, left, node.val)");
            System.out.println("  going LEFT of node " + node.val + ": values must be smaller than " + node.val
                    + " -> right: " + limitText(right) + " -> " + node.val + ", left stays " + limitText(left));
            System.out.println("  1. first the call runs: valid(" + nodeName(node.left) + ", " + limitText(left) + ", "
                    + node.val + ")");
            System.out.println("  2. then the answer it returns is stored in leftValid");
            boolean leftValid = valid(node.left, left, node.val);

            System.out.println("\n--- back in valid(node = " + node.val + ", left = " + limitText(left) + ", right = "
                    + limitText(right) + ") ---");
            System.out.println("boolean leftValid = valid(node.left, left, node.val)");
            System.out.println("  the call returned " + leftValid + " -> leftValid = " + leftValid);

            // Print-only: say whether && will make the right call
            System.out.println("boolean result = leftValid && valid(node.right, node.val, right)");
            if (leftValid) {
                System.out.println("  leftValid is true, so && goes on to the right call");
                System.out.println("  going RIGHT of node " + node.val + ": values must be bigger than " + node.val
                        + " -> left: " + limitText(left) + " -> " + node.val + ", right stays " + limitText(right));
                System.out.println("  1. first the call runs: valid(" + nodeName(node.right) + ", " + node.val + ", "
                        + limitText(right) + ")");
                System.out.println("  2. then result = true && (the answer it returns)");
            } else {
                System.out.println("  leftValid is false, so the right call is NOT made: && stops at the first false part");
                System.out.println("  result = false");
            }
            boolean result = leftValid && valid(node.right, node.val, right);
            if (leftValid) {
                System.out.println("\n--- back in valid(node = " + node.val + ", left = " + limitText(left) + ", right = "
                        + limitText(right) + ") ---");
                System.out.println("boolean result = leftValid && valid(node.right, node.val, right)");
                System.out.println("  the call returned " + result + " -> result = true && " + result + " = " + result);
            }

            System.out.println("return result");
            if (result) {
                System.out.println("  valid(" + node.val + ", " + limitText(left) + ", " + limitText(right)
                        + ") returns true (every node in the subtree at node " + node.val + " is inside its range)");
            } else {
                System.out.println("  valid(" + node.val + ", " + limitText(left) + ", " + limitText(right)
                        + ") returns false (a node below node " + node.val + " is outside its range)");
            }
            return result;
        }
    }

    /*
    // Java Solution
    class Solution {
        public boolean isValidBST(TreeNode root) {
            return valid(root, Long.MIN_VALUE, Long.MAX_VALUE);
        }

        // returns true if the subtree at node is a BST with all values strictly between left and right
        public boolean valid(TreeNode node, long left, long right) {
            if (node == null) {
                return true;
            }
            if (!(left < node.val && node.val < right)) {
                return false;
            }
            return valid(node.left, left, node.val) &&
                   valid(node.right, node.val, right);
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def isValidBST(self, root: Optional[TreeNode]) -> bool:
            return self.valid(root, float("-inf"), float("inf"))

        # returns True if the subtree at node is a BST with all values strictly between left and right
        def valid(self, node: Optional[TreeNode], left: float, right: float) -> bool:
            if not node:
                return True
            if not (left < node.val < right):
                return False
            return (self.valid(node.left, left, node.val) and
                    self.valid(node.right, node.val, right))
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2, 4, 5, 6, 7 (the rare situations), 1, 3, 9, 8 <<<

        // Test 1 hits every branch: a missing child (node 3), nodes inside their range (5, 3, 8), a node
        // outside its range (4), a left call that returns true (node 5) and one that returns false
        // (node 8, so && skips its right call for node 9). Two things need another test: a value that
        // is too big (Test 4) and the answer true (Test 2).
        // Node 4 is smaller than its parent 8, but it is in the right subtree of 5, so it is too small.
        //
        //           5
        //        /     \
        //     3           8
        //               /   \
        //              4     9
        TreeNode root1 = buildTree(5, 3, 8, null, null, 4, 9);
        System.out.println("Test 1 input:  " + treeToString(root1));
        System.out.println("Test 1 output: " + solution.isValidBST(root1));    // false
        System.out.println("-----------------");

        // // Test 2. Best test to start with (LeetCode Example 1): the smallest tree with two children. Every
        // // node is inside its range.
        // //
        // //     2
        // //   /   \
        // //  1     3
        // TreeNode root2 = buildTree(2, 1, 3);
        // System.out.println("Test 2 input:  " + treeToString(root2));
        // System.out.println("Test 2 output: " + solution.isValidBST(root2));    // true
        // System.out.println("-----------------");

        // // Test 3. LeetCode Example 2. The right child 4 is smaller than the root 5, so the search stops at
        // // node 4. Nodes 3 and 6 are never checked.
        // //
        // //           5
        // //        /     \
        // //     1           4
        // //               /   \
        // //              3     6
        // TreeNode root3 = buildTree(5, 1, 4, null, null, 3, 6);
        // System.out.println("Test 3 input:  " + treeToString(root3));
        // System.out.println("Test 3 output: " + solution.isValidBST(root3));    // false
        // System.out.println("-----------------");

        // // Rare situations (Tests 4, 5, 6, 7). Most wrong trees fail against the direct parent, like
        // // Test 3, and most values are far from the int limits, so ordinary inputs miss these:
        // //  - A node that fits its parent but not a node higher up: Test 4 (too big), Test 1 (too small).
        // //  - A value equal to one of its limits: Test 5.
        // //  - A value equal to Integer.MIN_VALUE or Integer.MAX_VALUE: Tests 6 and 7.

        // // Test 4. Too big: node 6 is the right child of 3 (6 > 3 looks fine), but it is in the left subtree
        // // of 5, so its range is (3, 5) and 6 is NOT smaller than 5.
        // // The left call returns false at node 5, so node 8 is never checked.
        // //
        // //           5
        // //        /     \
        // //     3           8
        // //   /   \
        // //  1     6
        // TreeNode root4 = buildTree(5, 3, 8, 1, 6);
        // System.out.println("Test 4 input:  " + treeToString(root4));
        // System.out.println("Test 4 output: " + solution.isValidBST(root4));    // false
        // System.out.println("-----------------");

        // // Test 5. Equal values: the left child 1 has the range (MIN_VALUE, 1), and 1 is NOT smaller than 1.
        // // With <= the answer would be true (wrong).
        // //
        // //     1
        // //   /
        // //  1
        // TreeNode root5 = buildTree(1, 1);
        // System.out.println("Test 5 input:  " + treeToString(root5));
        // System.out.println("Test 5 output: " + solution.isValidBST(root5));    // false
        // System.out.println("-----------------");

        // // Test 6. Single node with the biggest int (2^31 - 1). One node is always valid. With Integer.MAX_VALUE as
        // // the first right limit, 2147483647 < 2147483647 is false, so the answer would be false (wrong).
        // //
        // //  2147483647
        // TreeNode root6 = buildTree(2147483647);
        // System.out.println("Test 6 input:  " + treeToString(root6));
        // System.out.println("Test 6 output: " + solution.isValidBST(root6));    // true
        // System.out.println("-----------------");

        // // Test 7. The smallest and the biggest int in one tree. With Integer limits the root already fails:
        // // -2147483648 < -2147483648 is false, so the answer would be false (wrong).
        // //
        // //               -2147483648
        // //                           \
        // //                            2147483647
        // TreeNode root7 = buildTree(-2147483648, null, 2147483647);
        // System.out.println("Test 7 input:  " + treeToString(root7));
        // System.out.println("Test 7 output: " + solution.isValidBST(root7));    // true
        // System.out.println("-----------------");

        // // Test 8. Full tree with 3 levels, a valid BST, to compare the visit orders:
        // // DFS checks 4, 2, 1, 3, 6, 5, 7 (preorder).
        // //
        // //           4
        // //        /     \
        // //     2           6
        // //   /   \       /   \
        // //  1     3     5     7
        // TreeNode root8 = buildTree(4, 2, 6, 1, 3, 5, 7);
        // System.out.println("Test 8 input:  " + treeToString(root8));
        // System.out.println("Test 8 output: " + solution.isValidBST(root8));    // true
        // System.out.println("-----------------");

        // // Test 9. Outside LeetCode's constraints (at least 1 node): empty tree: the first call is already the
        // // base case
        // //
        // // (empty tree)
        // TreeNode root9 = buildTree();
        // System.out.println("Test 9 input:  " + treeToString(root9));
        // System.out.println("Test 9 output: " + solution.isValidBST(root9));    // true
        // System.out.println("-----------------");
    }
}
