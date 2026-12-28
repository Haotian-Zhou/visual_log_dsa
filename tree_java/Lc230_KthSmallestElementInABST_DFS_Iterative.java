// Run: java Lc230_KthSmallestElementInABST_DFS_Iterative.java

import java.util.*;

public class Lc230_KthSmallestElementInABST_DFS_Iterative {

    // Print-only helper: names a node by its value, or "null" when there is no node,
    // e.g. 4 or null.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String nodeName(TreeNode node) {
        if (node == null) {
            return "null";
        }
        return String.valueOf(node.val);
    }

    // Print-only helper: shows the nodes on the stack by value, top of the stack first,
    // e.g. [2, 1]. An empty stack shows as [].
    // It does NOT take part in the solution logic; it only builds text to print.
    // Java note: push adds to the front of an ArrayDeque, so iterating it gives the top first.
    private static String stackToString(Deque<TreeNode> stack) {
        List<Integer> vals = new ArrayList<>();
        for (TreeNode node : stack) {
            vals.add(node.val);
        }
        return vals.toString();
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

        // LeetCode 230. Kth Smallest Element in a BST
        // Given the root of a binary search tree (BST) and an integer k, return the k-th smallest
        // value in the tree. k starts at 1: k = 1 means the smallest value.
        //
        // In the comments and the log, "node 40" means the node whose value is 40
        // (every test uses distinct values, so each name points to exactly one node).
        //
        // ============ !!! INORDER OF A BST = VALUES IN ASCENDING ORDER !!! ============
        // Inorder means: left subtree, then the node, then the right subtree. In a BST everything on
        // the left is SMALLER and everything on the right is BIGGER, so the smaller values always come
        // first. The k-th node in inorder is therefore the k-th smallest value.
        // Test 1, k = 3:
        //                                  40
        //                           /               \
        //                  30                              50
        //               /
        //          10
        //             \
        //              20
        //     inorder:  10, 20, 30, 40, 50
        //     number:    1   2   3   4   5     -> k = 3 gives 30
        // =============================================================================
        //
        // ================== TRAVERSAL: DFS, iterative, INORDER ==================
        //   Search: Depth-First Search (DFS): follow one path all the way down before
        //           trying the next one.
        //   Style:  iterative: an explicit stack of nodes does the job of the recursion's call
        //           stack. A node on the stack is WAITING: it has been reached, but not counted
        //           yet, because everything in its left subtree must be counted first.
        //   Order:  INORDER: a node is counted AFTER its left subtree and BEFORE its right
        //           subtree. Test 1 counts 10, 20, 30 and stops there: 40 and 50 are never counted.
        //   Does the order matter here? YES: only left, node, right visits a BST in ascending order.
        //           PREORDER and POSTORDER are usually not sorted. The mirror (right, node, left) is
        //           descending order: it would give the k-th LARGEST value.
        //   Compare: ..._DFS_Recursive is INORDER too and counts the same nodes. It keeps its
        //           place on Java's call stack instead of its own stack.
        // =========================================================================
        //
        // Classic algorithm: Iterative Depth-First Search (DFS), inorder, that stops early.
        // It is LeetCode 94 (inorder traversal) with one change: instead of adding each value to a
        // list, it counts k down by 1. The node that brings k to 0 is the answer.
        // Each pass of the outer loop does three things:
        //   1. Walk down the left edge from curr, pushing every node on the way.
        //   2. Pop the top node and count it (k--). If k is now 0, return its value.
        //   3. Move curr to its right child, because the right subtree comes next in inorder.
        // Time: O(h + k), h = the tree's height: first the walk down to the smallest value, then
        // k nodes are counted. The rest of the tree is never visited. That is O(n) at worst.
        // Space: O(h): the stack holds only nodes on one path from the root: O(log n) for a
        // balanced tree, O(n) for a chain (Test 5).
        // LeetCode's follow-up (the tree changes often and k-th smallest is asked often): store in each
        // node the number of nodes in its left subtree. Comparing k with that number says whether to go
        // left, stop, or go right, so one search takes O(h).
        public int kthSmallest(TreeNode root, int k) {
            // Print-only: k's value at the start, since k counts down. The solution logic never reads it.
            int kAtStart = k;
            printTree("whole tree (k = " + k + "):", root);

            // Original code: Stack<TreeNode> stack = new Stack<>();
            // Java note: Stack is an old class built on Vector (every method synchronized, so slower,
            // and it allows access by index). Java's docs recommend Deque / ArrayDeque for a stack.
            // ArrayDeque rejects null, which is fine here: curr is never null when it is pushed.
            Deque<TreeNode> stack = new ArrayDeque<>();
            System.out.println("Deque<TreeNode> stack = new ArrayDeque<>()");
            System.out.println("  stack (top first): " + stackToString(stack) + " (nodes reached but not counted yet)");

            TreeNode curr = root;
            System.out.println("TreeNode curr = root");
            if (curr != null) {
                System.out.println("  curr = " + curr.val + " (the next subtree to walk: the whole tree)");
            } else {
                System.out.println("  curr = null (the tree is empty: nothing to walk)");
            }

            // The loop goes on while there is still something to count:
            //  - !stack.isEmpty(): a node is waiting to be counted, or
            //  - curr != null:     a subtree has not been walked yet.
            // Both parts are needed. The stack is empty in the first pass, and it can be empty again
            // later, e.g. right after the root is popped and curr moves to its right child (Test 2,
            // last pass). Then only curr != null keeps the loop going.
            System.out.println("while (!stack.isEmpty() || curr != null) {");
            System.out.println("  each pass walks down the left edge from curr, pushing every node, then pops one"
                    + " node, counts it (k--) and moves curr to its right child");
            while (!stack.isEmpty() || curr != null) {
                System.out.println("\n=== curr = " + nodeName(curr) + ", stack (top first): " + stackToString(stack)
                        + ", k = " + k + " ===");

                // Print-only: why the loop runs this pass. || stops at the first true part.
                System.out.println("!stack.isEmpty() || curr != null");
                if (!stack.isEmpty()) {
                    System.out.println("  !stack.isEmpty() is true (top = " + stack.peek().val + ": a waiting node to count)");
                    System.out.println("  curr != null is not checked: || stops at the first true part");
                } else {
                    System.out.println("  !stack.isEmpty() is false (no node is waiting)");
                    System.out.println("  curr != null is true (curr = " + curr.val + ": a subtree to walk)");
                }

                // Print-only: whether the inner loop below runs at all. The solution logic never reads it.
                boolean currWasNull = curr == null;
                if (!currWasNull) {
                    printTree("subtree at curr = " + curr.val + " (this pass walks down its left edge):", curr);
                }

                // 1. Walk down the left edge. Smaller values are on the left, so every node on the
                //    way must wait until everything to its left has been counted.
                System.out.println("while (curr != null) {");
                System.out.println("  each pass pushes curr and moves curr to its left child");
                while (curr != null) {
                    System.out.println("--- curr = " + curr.val + " ---");
                    stack.push(curr);
                    System.out.println("stack.push(curr)");
                    System.out.println("  pushed node " + curr.val + ": it waits until its left subtree (if any) is counted");
                    System.out.println("  stack (top first): " + stackToString(stack));

                    // Print-only: curr's value before it moves down. The solution logic never reads it.
                    int currBefore = curr.val;
                    curr = curr.left;
                    System.out.println("curr = curr.left");
                    if (curr != null) {
                        System.out.println("  curr: " + currBefore + " -> " + curr.val + " (down to a smaller value)");
                    } else {
                        System.out.println("  curr: " + currBefore + " -> null (node " + currBefore + " has no left child)");
                    }
                }
                // Print-only: why the inner loop ended
                System.out.println("curr == null");
                if (currWasNull) {
                    System.out.println("  the loop never ran: curr was already null, so the next node to count is the"
                            + " one on top of the stack (" + stack.peek().val + ")");
                } else {
                    System.out.println("  reached the end of the left edge: node " + stack.peek().val
                            + " (top of the stack) is the smallest value not counted yet");
                }

                // 2. Pop the smallest value that is not counted yet, and count it.
                // Java note: the stack is never empty here. Either the inner loop just pushed a
                // node, or curr was null, and then the outer loop only runs when a node is waiting.
                curr = stack.pop();
                System.out.println("curr = stack.pop()");
                System.out.println("  curr: null -> " + curr.val + " (its left subtree, if any, is already counted,"
                        + " so it is next in ascending order)");
                System.out.println("  stack (top first): " + stackToString(stack));

                // >>> INORDER VISIT: the node is counted here, after its left subtree and before its right <<<
                // Java note: k is this method's own copy, so counting it down does not change the
                // caller's k.
                k--;
                System.out.println("k--");
                System.out.println("  k: " + (k + 1) + " -> " + k + " (node " + curr.val + " is number " + (kAtStart - k)
                        + " in ascending order)");

                // k == 0 is checked AFTER k--, so k = 1 returns the first node counted (Test 3).
                if (k == 0) {
                    System.out.println("k == 0");
                    System.out.println("  " + kAtStart + " node(s) counted: node " + curr.val + " is the answer");
                    System.out.println("return curr.val");
                    System.out.println("  kthSmallest returns " + curr.val + " (number " + kAtStart
                            + " in ascending order); nothing else in the tree is visited");
                    return curr.val;
                } else {
                    // Print-only: why the search goes on
                    System.out.println("k != 0");
                    System.out.println("  " + k + " more node(s) to count: node " + curr.val + " is not the answer");
                }

                // 3. Move to the right subtree: its values come right after curr in ascending order.
                // Print-only: curr's value before it moves. The solution logic never reads it.
                int currBefore = curr.val;
                curr = curr.right;
                System.out.println("curr = curr.right");
                if (curr != null) {
                    System.out.println("  curr: " + currBefore + " -> " + curr.val + " (next pass walks the subtree under"
                            + " node " + currBefore + "'s right child)");
                } else if (!stack.isEmpty()) {
                    System.out.println("  curr: " + currBefore + " -> null (node " + currBefore + " has no right child:"
                            + " next pass pops the next waiting node, " + stack.peek().val + ")");
                } else {
                    System.out.println("  curr: " + currBefore + " -> null (node " + currBefore + " has no right child,"
                            + " and no node is waiting on the stack)");
                }
                System.out.println("  end of pass: curr = " + nodeName(curr) + ", stack (top first): "
                        + stackToString(stack) + ", k = " + k);
            }
            // Print-only: why the outer loop ended. Neither part of the loop condition holds.
            System.out.println("stack.isEmpty() && curr == null");
            if (root == null) {
                System.out.println("  the tree is empty: the loop never ran");
            } else {
                System.out.println("  every node has been counted, but k = " + k + " is not 0");
            }

            // Never reached on LeetCode: k is at most the number of nodes, so the loop always
            // returns first. Java still needs a return here, or the method does not compile.
            // Test 9 (k bigger than the tree) is the only test that gets here.
            System.out.println("return -1");
            System.out.println("  kthSmallest returns -1 (the tree has no value number " + kAtStart + ")");
            return -1;
        }
    }

    /*
    // Java Solution
    class Solution {
        public int kthSmallest(TreeNode root, int k) {
            Deque<TreeNode> stack = new ArrayDeque<>();
            TreeNode curr = root;

            while (!stack.isEmpty() || curr != null) {
                while (curr != null) {
                    stack.push(curr);
                    curr = curr.left;
                }
                curr = stack.pop();
                k--;
                if (k == 0) {
                    return curr.val;
                }
                curr = curr.right;
            }

            return -1;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def kthSmallest(self, root: Optional[TreeNode], k: int) -> int:
            stack = []
            curr = root

            while stack or curr:
                while curr:
                    stack.append(curr)
                    curr = curr.left
                curr = stack.pop()
                k -= 1
                if k == 0:
                    return curr.val
                curr = curr.right

            return -1
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2, 1 (stops early), 3, 4, 5, 6, 7, 9, 8 <<<
        // Except for the LeetCode examples, values are 10, 20, 30, ... so k is not mistaken for a value.

        // Test 1 hits every branch that LeetCode inputs can reach: the outer loop runs with an empty stack
        // (first pass) and with a waiting node; the inner loop runs (from 40 and from 20) and never runs
        // (third pass, curr = null); curr.right is a child (10 -> 20) and null (after 20); k != 0 (10 and
        // 20) and k == 0 (30). The end of the outer loop (return -1) needs k > number of nodes: Test 9.
        // Nodes 40 and 50 are never counted.
        //
        //                              40
        //                       /               \
        //              30                              50
        //           /
        //      10
        //         \
        //          20
        TreeNode root1 = buildTree(40, 30, 50, 10, null, null, null, null, 20);
        System.out.println("Test 1 input:  " + treeToString(root1) + ", k = 3");
        System.out.println("Test 1 output: " + solution.kthSmallest(root1, 3));    // 30
        System.out.println("-----------------");

        // // Test 2. Best test to start with: the smallest tree where the left child, the root and the right
        // // child are all counted. In the last pass the stack is empty and only curr != null keeps the loop going.
        // //
        // //      20
        // //     /   \
        // //  10      30
        // TreeNode root2 = buildTree(20, 10, 30);
        // System.out.println("Test 2 input:  " + treeToString(root2) + ", k = 3");
        // System.out.println("Test 2 output: " + solution.kthSmallest(root2, 3));    // 30
        // System.out.println("-----------------");

        // // Test 3. LeetCode Example 1. k = 1: the first node counted is the answer, the leftmost node
        // //
        // //           3
        // //        /     \
        // //     1           4
        // //       \
        // //        2
        // TreeNode root3 = buildTree(3, 1, 4, null, 2);
        // System.out.println("Test 3 input:  " + treeToString(root3) + ", k = 1");
        // System.out.println("Test 3 output: " + solution.kthSmallest(root3, 1));    // 1
        // System.out.println("-----------------");

        // // Test 4. LeetCode Example 2. The answer 3 is found before its right child 4 is visited
        // //
        // //                       5
        // //                 /           \
        // //           3                       6
        // //        /     \
        // //     2           4
        // //   /
        // //  1
        // TreeNode root4 = buildTree(5, 3, 6, 2, 4, null, null, 1);
        // System.out.println("Test 4 input:  " + treeToString(root4) + ", k = 3");
        // System.out.println("Test 4 output: " + solution.kthSmallest(root4, 3));    // 3
        // System.out.println("-----------------");

        // // Test 5. A chain to the left: all three nodes are on the stack before the first one is counted
        // //
        // //              30
        // //           /
        // //      20
        // //     /
        // //  10
        // TreeNode root5 = buildTree(30, 20, null, 10);
        // System.out.println("Test 5 input:  " + treeToString(root5) + ", k = 2");
        // System.out.println("Test 5 output: " + solution.kthSmallest(root5, 2));    // 20
        // System.out.println("-----------------");

        // // Test 6. A chain to the right: there is nothing on the left, so the stack never holds more than one node
        // //
        // //              10
        // //                   \
        // //                      20
        // //                         \
        // //                          30
        // TreeNode root6 = buildTree(10, null, 20, null, 30);
        // System.out.println("Test 6 input:  " + treeToString(root6) + ", k = 2");
        // System.out.println("Test 6 output: " + solution.kthSmallest(root6, 2));    // 20
        // System.out.println("-----------------");

        // // Test 7. Single node with the smallest value LeetCode allows (0)
        // //
        // //  0
        // TreeNode root7 = buildTree(0);
        // System.out.println("Test 7 input:  " + treeToString(root7) + ", k = 1");
        // System.out.println("Test 7 output: " + solution.kthSmallest(root7, 1));    // 0
        // System.out.println("-----------------");

        // // Test 8. Full tree with 3 levels: 10, 20, 30, 40, 50 are counted, in ascending order. The answer is
        // // in the left part of the right subtree, so nodes 60 and 70 are never counted.
        // //
        // //              40
        // //           /       \
        // //      20              60
        // //     /   \           /   \
        // //  10      30      50      70
        // TreeNode root8 = buildTree(40, 20, 60, 10, 30, 50, 70);
        // System.out.println("Test 8 input:  " + treeToString(root8) + ", k = 5");
        // System.out.println("Test 8 output: " + solution.kthSmallest(root8, 5));    // 50
        // System.out.println("-----------------");

        // // Test 9. Outside LeetCode's constraints (k is at most the number of nodes): k = 5 with 3 nodes. The
        // // loop ends with k = 2, so the method returns -1. The recursive version returns 0 here.
        // //
        // //      20
        // //     /   \
        // //  10      30
        // TreeNode root9 = buildTree(20, 10, 30);
        // System.out.println("Test 9 input:  " + treeToString(root9) + ", k = 5");
        // System.out.println("Test 9 output: " + solution.kthSmallest(root9, 5));    // -1
        // System.out.println("-----------------");
    }
}
