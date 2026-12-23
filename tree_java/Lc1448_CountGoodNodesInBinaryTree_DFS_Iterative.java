// Run: java Lc1448_CountGoodNodesInBinaryTree_DFS_Iterative.java

import java.util.*;

public class Lc1448_CountGoodNodesInBinaryTree_DFS_Iterative {

    // Print-only helper: shows one stack entry as (node value, maxVal), e.g. (4, 3).
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String pairText(Pair pair) {
        return "(" + pair.treeNode().val + ", " + pair.maxVal() + ")";
    }

    // Print-only helper: shows the stack of (node, maxVal) pairs, top of the stack first,
    // e.g. [(1, 3), (4, 3)]. An empty stack shows as [].
    // It does NOT take part in the solution logic; it only builds text to print.
    // Java note: push adds to the front of an ArrayDeque, so iterating it gives the top first.
    private static String stackToString(Deque<Pair> stack) {
        List<String> items = new ArrayList<>();
        for (Pair pair : stack) {
            items.add(pairText(pair));
        }
        return items.toString();
    }

    // Print-only check helper: the values on the path from node down to target, e.g.
    // "3 -> 1 -> 3", or "" when target is not below node. It compares nodes with ==, so two
    // nodes with the same value are told apart.
    // A check for the log only: the solution never calls it.
    private static String pathTo(TreeNode node, TreeNode target) {
        if (node == null) {
            return "";
        }
        if (node == target) {
            return String.valueOf(node.val);
        }
        String below = pathTo(node.left, target);
        if (below.isEmpty()) {
            below = pathTo(node.right, target);
        }
        if (below.isEmpty()) {
            return "";
        }
        return node.val + " -> " + below;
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

    // One stack entry: a tree node, and the biggest value on the path above it.
    // Java note: a record is a small class with named, read-only fields. It replaces the Python
    // list [node, maxVal], so node[0] becomes node.treeNode() and node[1] becomes node.maxVal().
    record Pair(TreeNode treeNode, int maxVal) {
    }

    static class Solution {

        // LeetCode 1448. Count Good Nodes in Binary Tree
        // A node is good when no node on the path from the root down to it has a BIGGER value.
        // Given the root of a binary tree, return the number of good nodes.
        //
        // In the comments and the log, "node 4" means the node whose value is 4.
        // Equal values matter in this problem (a tie is good), so in Tests 1 and 2 two nodes have
        // the same value. The "path from the root" line
        // in the log shows which one it is.
        //
        // A pair is written (node, maxVal), e.g. (4, 3) is node 4 with 3 as the biggest value
        // above it.
        //
        // ================== TRAVERSAL: DFS, iterative, PREORDER ==================
        //   Search: Depth-First Search (DFS): follow one path all the way down before
        //           trying the next one.
        //   Style:  iterative: an explicit stack of (node, maxVal) pairs does the job of the
        //           recursion's call stack.
        //   Order:  PREORDER: a node is checked as soon as it is popped, BEFORE any node below
        //           it. Test 1 visits 3, 1, 3, 4, 1, 5.
        //   !!! USUAL PREORDER: NODE -> LEFT -> RIGHT, because RIGHT IS PUSHED FIRST !!!
        //       A stack is LAST IN, FIRST OUT: the right child sits UNDER, the left child is
        //       ON TOP and is popped next.
        //   Does the order matter here? No: each node carries its own maxVal, so any order that
        //           visits every node once gives the same count.
        //   Compare: ..._DFS_Recursive checks the nodes in the same order; ..._BFS_Iterative is
        //           LEVEL ORDER.
        // ==========================================================================
        //
        // Classic algorithm: Iterative Depth-First Search (DFS), preorder, with an explicit stack
        // of (node, maxVal) pairs.
        // Main idea: to know whether a node is good, only one number is needed: the biggest value
        // on the path above it. The recursive version passes that number as a parameter; here it
        // waits on the stack together with its node.
        // !!! EACH NODE CARRIES ITS OWN maxVal, because the maximum belongs to ONE PATH: !!!
        //   In Test 4 ([2, 9, 3]), 9 is visited before 3, but 9 is not above 3. Node 3 comes off
        //   the stack with its own maxVal = 2, so it is good. With one shared running maximum,
        //   node 3 would be compared with 9 and the answer would be 2 (wrong: 3).
        // Time: O(n): each node is pushed and popped once.
        // Space: O(h), h = the tree's height: at most one waiting right child per level, plus the
        // pair on top. No call stack, so a very deep tree cannot overflow it.
        public int goodNodes(TreeNode root) {
            printTree("whole tree:", root);

            // Outside LeetCode's constraints (the tree has at least 1 node), but safe to check:
            // root.val below would crash on null.
            if (root == null) {
                System.out.println("root == null");
                System.out.println("  the tree is empty: there are no nodes to count");
                System.out.println("return 0");
                return 0;
            } else {
                // Print-only: why the method goes on
                System.out.println("root != null");
                System.out.println("  the tree has at least one node");
            }

            int num = 0;
            System.out.println("int num = 0");
            System.out.println("  num = 0 (good nodes counted so far)");

            // The root has nothing above it, so its own value is the first maximum:
            // root.val >= root.val is true, so the root is always good.
            int maxVal = root.val;
            System.out.println("int maxVal = root.val");
            System.out.println("  maxVal = " + maxVal);

            // Python: stack = [[root, maxVal]]
            // Java note: Deque / ArrayDeque is the usual Java stack (Stack is an old, slower class).
            Deque<Pair> stack = new ArrayDeque<>();
            // As one line: stack.push(new Pair(root, maxVal));
            Pair rootPair = new Pair(root, maxVal);
            stack.push(rootPair);
            System.out.println("stack.push(new Pair(root, maxVal))");
            System.out.println("  pushed " + pairText(rootPair) + ": the root with its own value as maxVal");
            System.out.println("  stack (top first): " + stackToString(stack));

            System.out.println("while (!stack.isEmpty()) {");
            System.out.println("  each pass pops one (node, maxVal) pair, checks the node, and pushes its real"
                    + " children with the updated maximum");
            while (!stack.isEmpty()) {
                System.out.println("\n=== num = " + num + ", stack (top first): " + stackToString(stack) + " ===");

                // The name node is kept from the original: it is the whole pair, not just the tree
                // node. node.treeNode() is the tree node (Python's node[0]), node.maxVal() is the
                // biggest value above it (Python's node[1]).
                Pair node = stack.pop();
                System.out.println("Pair node = stack.pop()");
                System.out.println("  popped " + pairText(node) + ": node.treeNode() = " + node.treeNode().val
                        + ", node.maxVal() = " + node.maxVal());
                System.out.println("  path from the root: " + pathTo(root, node.treeNode()));
                System.out.println("  stack (top first): " + stackToString(stack));

                // Original-code quirk: this check is always true. The root was checked above, and
                // the ifs below push only real children, so no pair ever holds a null node.
                // It costs nothing and changes nothing.
                // Usual interview form: leave this if out and run its body directly.
                if (node.treeNode() != null) {
                    System.out.println("node.treeNode() != null");
                    System.out.println("  always true here: only real nodes are pushed");

                    // >= (not >) matters when the two values are equal:
                    //  - It happens at the root (its maxVal is its own value), and when an equal
                    //    value is above the node and nothing is bigger (Test 2, the second 3).
                    //  - A good node only needs nothing BIGGER above it, so a tie is good.
                    //  - With >, Test 2 would return 1 (only node 4), not 3.
                    // >>> PREORDER VISIT: the node is checked here, before any node below it <<<
                    if (node.treeNode().val >= node.maxVal()) {
                        System.out.println("node.treeNode().val >= node.maxVal()");
                        if (node.treeNode().val > node.maxVal()) {
                            System.out.println("  " + node.treeNode().val + " > " + node.maxVal()
                                    + ": bigger than everything above it -> GOOD");
                        } else {
                            System.out.println("  " + node.treeNode().val + " == " + node.maxVal()
                                    + ": a tie, nothing above it is bigger -> GOOD");
                        }
                        num += 1;
                        System.out.println("num += 1");
                        System.out.println("  num: " + (num - 1) + " -> " + num);
                    } else {
                        // Print-only: why the node is not counted
                        System.out.println("node.treeNode().val < node.maxVal()");
                        System.out.println("  " + node.treeNode().val + " < " + node.maxVal()
                                + ": a bigger value is above it -> NOT good, num stays " + num);
                    }

                    // The maximum for this node's children. It is computed from the popped pair
                    // (node.maxVal()), never from the old value left in maxVal by the pass before:
                    // that pass may have been on a different path.
                    maxVal = Math.max(node.treeNode().val, node.maxVal());
                    System.out.println("maxVal = Math.max(node.treeNode().val, node.maxVal()) = Math.max("
                            + node.treeNode().val + ", " + node.maxVal() + ") = " + maxVal);
                    System.out.println("  maxVal = " + maxVal + " for the children of node " + node.treeNode().val);

                    // !!! RIGHT is pushed FIRST so LEFT is ON TOP and popped FIRST: !!!
                    // !!! NODE -> LEFT -> RIGHT (usual preorder).                   !!!
                    if (node.treeNode().right != null) {
                        System.out.println("node.treeNode().right != null");
                        // As one line: stack.push(new Pair(node.treeNode().right, maxVal));
                        Pair rightPair = new Pair(node.treeNode().right, maxVal);
                        stack.push(rightPair);
                        System.out.println("stack.push(new Pair(node.treeNode().right, maxVal))");
                        System.out.println("  pushed " + pairText(rightPair) + ": the right child of node "
                                + node.treeNode().val);
                        System.out.println("  stack (top first): " + stackToString(stack));
                    } else {
                        // Print-only: why nothing is pushed
                        System.out.println("node.treeNode().right == null");
                        System.out.println("  node " + node.treeNode().val + " has no right child: nothing to push");
                    }
                    if (node.treeNode().left != null) {
                        System.out.println("node.treeNode().left != null");
                        // As one line: stack.push(new Pair(node.treeNode().left, maxVal));
                        Pair leftPair = new Pair(node.treeNode().left, maxVal);
                        stack.push(leftPair);
                        System.out.println("stack.push(new Pair(node.treeNode().left, maxVal))");
                        System.out.println("  pushed " + pairText(leftPair) + ": the left child of node "
                                + node.treeNode().val + " (on top: popped next)");
                        System.out.println("  stack (top first): " + stackToString(stack));
                    } else {
                        // Print-only: why nothing is pushed
                        System.out.println("node.treeNode().left == null");
                        System.out.println("  node " + node.treeNode().val + " has no left child: nothing to push");
                    }
                }
                System.out.println("  end of pass: num = " + num + ", stack (top first): " + stackToString(stack));
            }
            // Print-only: why the loop ended
            System.out.println("stack.isEmpty()");
            System.out.println("  every node has been popped and checked");
            printTree("whole tree (never changed by the traversal):", root);

            System.out.println("return num");
            System.out.println("  goodNodes returns num = " + num + " (the number of good nodes in the whole tree)");
            return num;
        }
    }

    /*
    // Java Solution
    record Pair(TreeNode treeNode, int maxVal) {}

    class Solution {
        public int goodNodes(TreeNode root) {
            if (root == null) {
                return 0;
            }
            int num = 0;
            int maxVal = root.val;
            Deque<Pair> stack = new ArrayDeque<>();
            stack.push(new Pair(root, maxVal));

            while (!stack.isEmpty()) {
                Pair node = stack.pop();
                if (node.treeNode() != null) {
                    if (node.treeNode().val >= node.maxVal()) {
                        num += 1;
                    }
                    maxVal = Math.max(node.treeNode().val, node.maxVal());
                    if (node.treeNode().right != null) {
                        stack.push(new Pair(node.treeNode().right, maxVal));
                    }
                    if (node.treeNode().left != null) {
                        stack.push(new Pair(node.treeNode().left, maxVal));
                    }
                }
            }
            return num;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def goodNodes(self, root: TreeNode) -> int:
            if not root: return 0
            num = 0
            maxVal = root.val
            stack = [[root, maxVal]]

            while stack:
                node = stack.pop()
                if node[0]:
                    if node[0].val >= node[1]:
                        num += 1
                    maxVal = max(node[0].val, node[1])
                    if node[0].right:
                        stack.append([node[0].right, maxVal])
                    if node[0].left:
                        stack.append([node[0].left, maxVal])
            return num
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2, 4 (the maximum belongs to one path), 1, 3, 5, 6, 7, 8 <<<

        // Test 1 hits every branch (LeetCode Example 1): bigger than everything above it (4 and 5),
        // a tie (the root and the lower 3), and a bigger value above it (both 1s); nodes with
        // two children (the root and 4), only a left child (the left 1), and none.
        // The good nodes are the root 3, the lower 3, 4 and 5.
        //
        //           3
        //        /     \
        //     1           4
        //   /           /   \
        //  3           1     5
        TreeNode root1 = buildTree(3, 1, 4, 3, null, 1, 5);
        System.out.println("Test 1 input:  " + treeToString(root1));
        System.out.println("Test 1 output: " + solution.goodNodes(root1));    // 4
        System.out.println("-----------------");

        // // Test 2. Best test to start with (LeetCode Example 2): one node of each kind below the root.
        // // The second 3 is a tie (good), 4 is bigger (good), and 2 has a 3 above it (not good).
        // //
        // //           3
        // //        /
        // //     3
        // //   /   \
        // //  4     2
        // TreeNode root2 = buildTree(3, 3, null, 4, 2);
        // System.out.println("Test 2 input:  " + treeToString(root2));
        // System.out.println("Test 2 output: " + solution.goodNodes(root2));    // 3
        // System.out.println("-----------------");

        // // Test 3. LeetCode Example 3. Single node: nothing is above the root, so it is always good
        // //
        // //  1
        // TreeNode root3 = buildTree(1);
        // System.out.println("Test 3 input:  " + treeToString(root3));
        // System.out.println("Test 3 output: " + solution.goodNodes(root3));    // 1
        // System.out.println("-----------------");

        // // Test 4. The maximum belongs to one path: 9 is visited before 3, but it is not above 3, so
        // // 3 is compared with 2 and is good. One shared maximum for the whole tree would give 2.
        // //
        // //     2
        // //   /   \
        // //  9     3
        // TreeNode root4 = buildTree(2, 9, 3);
        // System.out.println("Test 4 input:  " + treeToString(root4));
        // System.out.println("Test 4 output: " + solution.goodNodes(root4));    // 3
        // System.out.println("-----------------");

        // // Test 5. A chain with values going down: only the root is good
        // //
        // //           5
        // //        /
        // //     4
        // //   /
        // //  3
        // TreeNode root5 = buildTree(5, 4, null, 3);
        // System.out.println("Test 5 input:  " + treeToString(root5));
        // System.out.println("Test 5 output: " + solution.goodNodes(root5));    // 1
        // System.out.println("-----------------");

        // // Test 6. Negative values: -3 is bigger than -5 (good), -7 is not. Starting the maximum at
        // // 0 would give 0, because every value here is below 0.
        // //
        // //      -5
        // //     /   \
        // //  -3      -7
        // TreeNode root6 = buildTree(-5, -3, -7);
        // System.out.println("Test 6 input:  " + treeToString(root6));
        // System.out.println("Test 6 output: " + solution.goodNodes(root6));    // 2
        // System.out.println("-----------------");

        // // Test 7. Full tree with 3 levels and 7 different values, to compare the visit orders:
        // // DFS checks 4, 2, 1, 3, 6, 5, 7 (preorder). The good nodes are 4, 6 and 7.
        // //
        // //           4
        // //        /     \
        // //     2           6
        // //   /   \       /   \
        // //  1     3     5     7
        // TreeNode root7 = buildTree(4, 2, 6, 1, 3, 5, 7);
        // System.out.println("Test 7 input:  " + treeToString(root7));
        // System.out.println("Test 7 output: " + solution.goodNodes(root7));    // 3
        // System.out.println("-----------------");

        // // Test 8. Outside LeetCode's constraints (at least 1 node): empty tree: root == null, so the
        // // method returns 0 before the loop
        // //
        // // (empty tree)
        // TreeNode root8 = buildTree();
        // System.out.println("Test 8 input:  " + treeToString(root8));
        // System.out.println("Test 8 output: " + solution.goodNodes(root8));    // 0
        // System.out.println("-----------------");
    }
}
