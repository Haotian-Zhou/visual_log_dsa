// Run: java Lc94_BinaryTreeInorderTraversal_DFS_Iterative.java

import java.util.*;

public class Lc94_BinaryTreeInorderTraversal_DFS_Iterative {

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

        // LeetCode 94. Binary Tree Inorder Traversal
        // Given the root of a binary tree, return the values of its nodes in inorder:
        // the left subtree, then the node itself, then the right subtree.
        //
        // In the comments and the log, "node 4" means the node whose value is 4
        // (every test uses distinct values, so each name points to exactly one node).
        //
        // Classic algorithm: Iterative Depth-First Search (DFS), inorder, with an explicit stack.
        // Main idea: the recursive version (inorder(left), add node, inorder(right)) keeps
        // its unfinished calls on Java's call stack. This version keeps them on its own stack
        // instead. A node on the stack is "waiting": it has been reached, but its value is not
        // in res yet, because part of its left subtree is still being added.
        // Each pass of the outer loop does three things:
        //   1. Walk down the left edge from cur, pushing every node on the way. The last node
        //      pushed has no left child, so nothing in inorder comes before it any more.
        //   2. Pop that node and add its value: its whole left subtree is already in res.
        //   3. Move cur to its right child: its right subtree comes next in inorder.
        //      If there is none (cur == null), the next pass skips step 1 and pops the next
        //      waiting node, which is the nearest ancestor whose left subtree is now finished.
        // The loop runs while there is a subtree left to walk (cur != null) or a waiting node
        // left to add (!stack.isEmpty()).
        // For a binary search tree, inorder visits the values in ascending order (Test 7).
        // Time: O(n): each node is pushed once, popped once and added once.
        // Space: O(h), h = the tree's height: the stack holds at most one left edge of the
        // tree at a time, so O(log n) for a balanced tree and O(n) for a chain (Test 8).
        // The result list res itself takes O(n).
        public List<Integer> inorderTraversal(TreeNode root) {
            // Java note: collections hold objects, so the list holds Integer, not int.
            List<Integer> res = new ArrayList<>();
            System.out.println("List<Integer> res = new ArrayList<>()");
            System.out.println("  res starts empty: " + res);

            // Original code: Stack<TreeNode> stack = new Stack<>();
            // Java note: Stack is an old class built on Vector: every method is synchronized
            // (slower), and it also allows access by index, which a stack should not need.
            // Java's own docs recommend Deque / ArrayDeque for a stack. push, pop and isEmpty
            // work the same way, on the top of the stack. ArrayDeque rejects null, which is
            // fine here: cur is never null when it is pushed (the inner loop checks first).
            Deque<TreeNode> stack = new ArrayDeque<>();
            System.out.println("Deque<TreeNode> stack = new ArrayDeque<>()");
            System.out.println("  stack (top first): " + stackToString(stack)
                    + " (nodes reached but not added to res yet)");

            TreeNode cur = root;
            System.out.println("TreeNode cur = root");
            if (cur != null) {
                System.out.println("  cur = " + cur.val + " (the next subtree to walk: the whole tree)");
            } else {
                System.out.println("  cur = null (the tree is empty: nothing to walk)");
            }
            printTree("whole tree:", root);

            System.out.println("while (cur != null || !stack.isEmpty()) {");
            System.out.println("  each pass walks down the left edge from cur, pushing every node, then pops one"
                    + " node, adds it to res and moves cur to its right child");
            while (cur != null || !stack.isEmpty()) {
                System.out.println("\n=== cur = " + nodeName(cur) + ", stack (top first): " + stackToString(stack)
                        + " ===");
                System.out.println("  res = " + res);

                // Print-only: why the loop runs this pass. || stops at the first true part.
                System.out.println("cur != null || !stack.isEmpty()");
                if (cur != null) {
                    System.out.println("  cur != null is true (cur = " + cur.val + ": a subtree to walk)");
                    System.out.println("  !stack.isEmpty() is not checked: || stops at the first true part");
                    printTree("subtree at cur = " + cur.val + " (this pass walks down its left edge):", cur);
                } else {
                    System.out.println("  cur != null is false (cur = null: the last node added has no right child)");
                    System.out.println("  !stack.isEmpty() is true (top = " + stack.peek().val
                            + ": a waiting node to add)");
                }

                // Print-only: whether the inner loop below runs at all. The solution logic never reads it.
                boolean curWasNull = cur == null;

                // 1. Walk down the left edge, pushing every node on the way: each one must wait
                //    until everything to its left is in res.
                System.out.println("while (cur != null) {");
                System.out.println("  each pass pushes cur and moves cur to its left child");
                while (cur != null) {
                    System.out.println("--- cur = " + cur.val + " ---");
                    stack.push(cur);
                    System.out.println("stack.push(cur)");
                    System.out.println("  pushed node " + cur.val + ": it waits until its left subtree (if any) is in res");
                    System.out.println("  stack (top first): " + stackToString(stack));

                    // Print-only: cur's value before it moves down. The solution logic never reads it.
                    int curBefore = cur.val;
                    cur = cur.left;
                    System.out.println("cur = cur.left");
                    if (cur != null) {
                        System.out.println("  cur: " + curBefore + " -> " + cur.val + " (down to node "
                                + curBefore + "'s left child)");
                    } else {
                        System.out.println("  cur: " + curBefore + " -> null (node " + curBefore
                                + " has no left child)");
                    }
                }
                // Print-only: why the inner loop ended
                System.out.println("cur == null");
                if (curWasNull) {
                    System.out.println("  the loop never ran: cur was already null, so the next node to add is the"
                            + " one on top of the stack (" + stack.peek().val + ")");
                } else {
                    System.out.println("  reached the end of the left edge: node " + stack.peek().val
                            + " (top of the stack) has no left child, so nothing in inorder comes before it now");
                }

                // 2. Pop the top node: everything in its left subtree is already in res.
                cur = stack.pop();
                System.out.println("cur = stack.pop()");
                System.out.println("  cur: null -> " + cur.val + " (popped node " + cur.val
                        + ": its left subtree (if any) is already in res, so it is next in inorder)");
                System.out.println("  stack (top first): " + stackToString(stack));

                res.add(cur.val);
                System.out.println("res.add(cur.val)");
                System.out.println("  res: " + res.subList(0, res.size() - 1) + " -> " + res);

                // 3. Move to the right subtree: it comes right after cur in inorder.
                // Print-only: cur's value before it moves. The solution logic never reads it.
                int curBefore = cur.val;
                cur = cur.right;
                System.out.println("cur = cur.right");
                if (cur != null) {
                    System.out.println("  cur: " + curBefore + " -> " + cur.val + " (next pass walks the subtree"
                            + " under node " + curBefore + "'s right child)");
                } else if (!stack.isEmpty()) {
                    System.out.println("  cur: " + curBefore + " -> null (node " + curBefore + " has no right child:"
                            + " next pass pops the next waiting node, " + stack.peek().val + ")");
                } else {
                    System.out.println("  cur: " + curBefore + " -> null (node " + curBefore + " has no right child,"
                            + " and no node is waiting on the stack)");
                }

                System.out.println("  end of pass: cur = " + nodeName(cur) + ", stack (top first): "
                        + stackToString(stack) + ", res = " + res);
            }
            // Print-only: why the outer loop ended.
            // NOT (cur != null || !stack.isEmpty())  ->  cur == null && stack.isEmpty()
            System.out.println("cur == null && stack.isEmpty()");
            if (root == null) {
                System.out.println("  cur == null (cur = root = null: the tree is empty)");
                System.out.println("  stack.isEmpty() is true (nothing was ever pushed): the loop never ran");
            } else {
                System.out.println("  cur == null (the last node added has no right child)");
                System.out.println("  stack.isEmpty() is true (every pushed node has been popped and added)");
            }
            printTree("whole tree (never changed by the traversal):", root);

            System.out.println("return res");
            System.out.println("  inorderTraversal returns res = " + res);
            return res;
        }
    }

    /*
    // Java Solution
    class Solution {
        public List<Integer> inorderTraversal(TreeNode root) {
            List<Integer> res = new ArrayList<>();
            Deque<TreeNode> stack = new ArrayDeque<>();
            TreeNode cur = root;

            while (cur != null || !stack.isEmpty()) {
                while (cur != null) {
                    stack.push(cur);
                    cur = cur.left;
                }
                cur = stack.pop();
                res.add(cur.val);
                cur = cur.right;
            }

            return res;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def inorderTraversal(self, root: Optional[TreeNode]) -> List[int]:
            res = []
            stack = []
            cur = root

            while cur or stack:
                while cur:
                    stack.append(cur)
                    cur = cur.left
                cur = stack.pop()
                res.append(cur.val)
                cur = cur.right

            return res
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2, 1, 3, 7, 8, 6, 5, 4 <<<

        // // Test 1 hits every branch: the outer loop runs with cur != null (|| stops there) and
        // // with cur == null but a waiting node on the stack; the inner loop runs (from nodes 1,
        // // 3 and 5) and never runs (the pass after node 4, which has no right child);
        // // cur = cur.left moves to a child (1 -> 2, 2 -> 4) and to null (from 4, 3, 5);
        // // cur = cur.right moves to a child (1 -> 3, 3 -> 5), to null with a node still
        // // waiting (after 4 and 2), and to null with the stack empty (after 5, the last pass).
        // // The outer loop's "never ran" exit (empty tree) is in Test 5.
        // TreeNode root1 = buildTree(1, 2, 3, 4, null, null, 5);
        // System.out.println("Test 1 input:  " + treeToString(root1));
        // List<Integer> result1 = solution.inorderTraversal(root1);
        // System.out.println("Test 1 output: " + result1);    // [4, 2, 1, 3, 5]
        // System.out.println("-----------------");

        // Test 2. Best test to start with: the smallest tree that shows all three steps of a
        // pass: push 1 and 2 down the left edge, pop 2 (no right child), then a pass where the
        // inner loop never runs and 1 is popped, then cur moves right to 3.
        TreeNode root2 = buildTree(1, 2, 3);
        System.out.println("Test 2 input:  " + treeToString(root2));
        List<Integer> result2 = solution.inorderTraversal(root2);
        System.out.println("Test 2 output: " + result2);    // [2, 1, 3]
        System.out.println("-----------------");

        // // Test 3. LeetCode Example 1. Node 1 has no left child (popped at once), then the walk
        // // down from node 2 pushes 2 and 3
        // TreeNode root3 = buildTree(1, null, 2, 3);
        // System.out.println("Test 3 input:  " + treeToString(root3));
        // List<Integer> result3 = solution.inorderTraversal(root3);
        // System.out.println("Test 3 output: " + result3);    // [1, 3, 2]
        // System.out.println("-----------------");

        // // Test 4. LeetCode Example 2. A bigger tree with 4 levels
        // TreeNode root4 = buildTree(1, 2, 3, 4, 5, null, 8, null, null, 6, 7, 9);
        // System.out.println("Test 4 input:  " + treeToString(root4));
        // List<Integer> result4 = solution.inorderTraversal(root4);
        // System.out.println("Test 4 output: " + result4);    // [4, 2, 6, 5, 7, 1, 3, 9, 8]
        // System.out.println("-----------------");

        // // Test 5. LeetCode Example 3. Empty tree: cur = root = null and the stack is empty,
        // // so the outer loop never runs and res stays []
        // TreeNode root5 = buildTree();
        // System.out.println("Test 5 input:  " + treeToString(root5));
        // List<Integer> result5 = solution.inorderTraversal(root5);
        // System.out.println("Test 5 output: " + result5);    // []
        // System.out.println("-----------------");

        // // Test 6. LeetCode Example 4. Single node: one pass pushes 1, pops 1, and cur = null
        // TreeNode root6 = buildTree(1);
        // System.out.println("Test 6 input:  " + treeToString(root6));
        // List<Integer> result6 = solution.inorderTraversal(root6);
        // System.out.println("Test 6 output: " + result6);    // [1]
        // System.out.println("-----------------");

        // // Test 7. Binary search tree: inorder visits its values in ascending order
        // TreeNode root7 = buildTree(4, 2, 6, 1, 3, 5, 7);
        // System.out.println("Test 7 input:  " + treeToString(root7));
        // List<Integer> result7 = solution.inorderTraversal(root7);
        // System.out.println("Test 7 output: " + result7);    // [1, 2, 3, 4, 5, 6, 7]
        // System.out.println("-----------------");

        // // Test 8. A chain of left children: the first pass pushes all 3 nodes, so the stack
        // // holds the whole tree (the O(n) worst case of the space bound)
        // TreeNode root8 = buildTree(3, 2, null, 1);
        // System.out.println("Test 8 input:  " + treeToString(root8));
        // List<Integer> result8 = solution.inorderTraversal(root8);
        // System.out.println("Test 8 output: " + result8);    // [1, 2, 3]
        // System.out.println("-----------------");
    }
}
