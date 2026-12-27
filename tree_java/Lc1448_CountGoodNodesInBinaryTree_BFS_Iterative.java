// Run: java Lc1448_CountGoodNodesInBinaryTree_BFS_Iterative.java

import java.util.*;

public class Lc1448_CountGoodNodesInBinaryTree_BFS_Iterative {

    // Print-only helper: shows a maxVal, with the starting value Integer.MIN_VALUE
    // (-2147483648) written as MIN_VALUE so it is easy to spot.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String maxText(int maxVal) {
        if (maxVal == Integer.MIN_VALUE) {
            return "MIN_VALUE";
        }
        return String.valueOf(maxVal);
    }

    // Print-only helper: shows one queue entry as (node value, maxVal), e.g. (4, 3).
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String pairText(Pair pair) {
        return "(" + pair.node().val + ", " + maxText(pair.maxVal()) + ")";
    }

    // Print-only helper: shows the queue of (node, maxVal) pairs, front of the queue first,
    // e.g. [(1, 3), (4, 3)]. An empty queue shows as [].
    // It does NOT take part in the solution logic; it only builds text to print.
    // Java note: iterating a queue gives its elements from front to back.
    private static String queueToString(Queue<Pair> q) {
        List<String> items = new ArrayList<>();
        for (Pair pair : q) {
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

    // One queue entry: a tree node, and the biggest value on the path above it.
    // Java note: a record is a small class with named, read-only fields. It replaces the Python
    // tuple (node, maxval).
    // Java note: Java names use camelCase, so Python's maxval becomes maxVal.
    record Pair(TreeNode node, int maxVal) {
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
        // ================ TRAVERSAL: BFS, iterative, LEVEL ORDER ================
        //   Search: Breadth-First Search (BFS): one whole level at a time, top to bottom.
        //   Style:  iterative: a queue of (node, maxVal) pairs.
        //   Order:  LEVEL ORDER: children are added at the BACK and nodes are taken from the
        //           FRONT (first in, first out). The left child is added first, so each level is
        //           read left to right. Test 1 visits 3, 1, 4, 3, 1, 5.
        //   !!! STILL LEVEL ORDER, even with no inner "for each node of this level" loop: !!!
        //           see the block below.
        //   Does the order matter here? No: each node carries its own maxVal, so any order that
        //           visits every node once gives the same count.
        //   Compare: ..._DFS_Recursive and ..._DFS_Iterative both check the nodes in PREORDER
        //           (Test 1: 3, 1, 3, 4, 1, 5).
        // =========================================================================
        //
        // ======= !!! WHY THERE IS NO for LOOP FOR EACH LEVEL !!! =======
        // !!! The QUEUE makes the level order. The for loop only shows WHERE A LEVEL ENDS. !!!
        //
        // Why the queue is enough: children go to the BACK, so every node of level 1 is taken
        // out before any node of level 2. Test 1 (node values only):
        //     take 3, add 1 and 4    queue: [1, 4]
        //     take 1, add 3          queue: [4, 3]      <- two levels mixed: 4 (level 1), 3 (level 2)
        //     take 4, add 1 and 5    queue: [3, 1, 5]
        //     take 3, then 1, then 5: they have no children, so nothing is added
        // The order is still level by level, but in the mixed queue the code cannot tell where
        // level 1 ends.
        //
        // What the for loop would add: the SAME visit order, plus one place to do something
        // once per level:
        //     while (!q.isEmpty()) {
        //         int size = q.size();    // number of nodes on this level
        //         for (int i = 0; i < size; i++) {
        //             Pair pair = q.poll();
        //             // check the node, add its children
        //         }
        //         // here, one whole level is finished
        //     }
        //
        // Ask yourself: "Do I need to do something ONCE PER LEVEL?"
        //   YES -> use the for loop:
        //       LeetCode 102 (Level Order Traversal): each level goes in its own list.
        //       LeetCode 104 (Maximum Depth): add 1 after each level (not needed when each node
        //           is stored with its depth).
        //       LeetCode 199 (Right Side View): the last node of each level.
        //   NO  -> the plain while loop is enough:
        //       LeetCode 1448 (this one): whether a node is good depends only on the path above
        //           it, and that answer travels with the node as maxVal. Its level is never used.
        // ===============================================================
        //
        // Classic algorithm: Breadth-First Search (BFS) with a queue of (node, maxVal) pairs.
        // Main idea: to know whether a node is good, only one number is needed: the biggest value
        // on the path above it. That number waits in the queue together with its node.
        // !!! EACH NODE CARRIES ITS OWN maxVal, because the maximum belongs to ONE PATH: !!!
        //   In a queue, neighbours come from different paths. In Test 4 ([2, 9, 3]), 9 is visited
        //   just before 3, but 9 is not above 3. Node 3 comes off the queue with its own
        //   maxVal = 2, so it is good. With one shared running maximum, node 3 would be compared
        //   with 9 and the answer would be 2 (wrong: 3).
        // Time: O(n): each node is added and taken out once.
        // Space: O(w), w = the most nodes on one level: the queue holds at most one level plus
        // part of the next, O(n) for a full tree (Test 7). For a chain it holds 1 pair.
        public int goodNodes(TreeNode root) {
            printTree("whole tree:", root);

            int res = 0;
            System.out.println("int res = 0");
            System.out.println("  res = 0 (good nodes counted so far)");

            // Python: q = deque()
            Queue<Pair> q = new ArrayDeque<>();
            System.out.println("Queue<Pair> q = new ArrayDeque<>()");
            System.out.println("  queue (front first): " + queueToString(q));

            // The root has nothing above it. Starting with the smallest possible number means any
            // root value is >= it, so the root is always good.
            // Java note: -float('inf') becomes Integer.MIN_VALUE, the smallest int. Node values are
            // between -10^4 and 10^4, so it is smaller than all of them.
            // Original-code quirk: there is no root == null check. With an empty tree, node.val
            // below would crash (NullPointerException). That is fine on LeetCode, where the tree
            // always has at least 1 node.
            // Usual interview form (safe for any input), before the queue is used:
            //     if (root == null) {
            //         return 0;
            //     }
            // Python: q.append((root,-float('inf')))
            // As one line: q.offer(new Pair(root, Integer.MIN_VALUE));
            Pair rootPair = new Pair(root, Integer.MIN_VALUE);
            q.offer(rootPair);
            System.out.println("q.offer(new Pair(root, Integer.MIN_VALUE))");
            System.out.println("  added " + pairText(rootPair) + ": nothing is above the root, so it starts with the smallest int");
            System.out.println("  queue (front first): " + queueToString(q));

            System.out.println("while (!q.isEmpty()) {");
            System.out.println("  each pass takes one (node, maxVal) pair, checks the node, and adds its real"
                    + " children with the updated maximum");
            // !!! One pass = ONE NODE, not one level. No for loop is needed: the queue already gives !!!
            // !!! level order, and nothing here has to happen once per level.                       !!!
            while (!q.isEmpty()) {
                System.out.println("\n=== res = " + res + ", queue (front first): " + queueToString(q) + " ===");

                // Python: node,maxval = q.popleft()
                // Java note: Java cannot unpack a pair into two variables in one line, so the pair
                // is taken out first and then read field by field.
                Pair pair = q.poll();
                TreeNode node = pair.node();
                int maxVal = pair.maxVal();
                System.out.println("Pair pair = q.poll()");
                System.out.println("TreeNode node = pair.node()");
                System.out.println("int maxVal = pair.maxVal()");
                System.out.println("  took " + pairText(pair) + " from the front: node = " + node.val + ", maxVal = "
                        + maxText(maxVal));
                System.out.println("  path from the root: " + pathTo(root, node));
                System.out.println("  queue (front first): " + queueToString(q));

                // >= (not >) matters when node.val == maxVal:
                //  - It happens when an equal value is above the node and nothing is bigger
                //    (Test 2, the second 3).
                //  - A good node only needs nothing BIGGER above it, so a tie is good.
                //  - With >, Test 2 would return 2 (the root and node 4), not 3.
                // >>> LEVEL ORDER VISIT: the node is checked here, after every node added before it <<<
                if (node.val >= maxVal) {
                    System.out.println("node.val >= maxVal");
                    if (node.val > maxVal) {
                        System.out.println("  " + node.val + " > " + maxText(maxVal)
                                + ": bigger than everything above it -> GOOD");
                    } else {
                        System.out.println("  " + node.val + " == " + maxText(maxVal)
                                + ": a tie, nothing above it is bigger -> GOOD");
                    }
                    res += 1;
                    System.out.println("res += 1");
                    System.out.println("  res: " + (res - 1) + " -> " + res);
                } else {
                    // Print-only: why the node is not counted
                    System.out.println("node.val < maxVal");
                    System.out.println("  " + node.val + " < " + maxText(maxVal)
                            + ": a bigger value is above it -> NOT good, res stays " + res);
                }

                // The children get the maximum of everything above them, including this node.
                if (node.left != null) {
                    System.out.println("node.left != null");
                    // As one line: q.offer(new Pair(node.left, Math.max(maxVal, node.val)));
                    Pair leftPair = new Pair(node.left, Math.max(maxVal, node.val));
                    q.offer(leftPair);
                    System.out.println("q.offer(new Pair(node.left, Math.max(maxVal, node.val)))");
                    System.out.println("  Math.max(" + maxText(maxVal) + ", " + node.val + ") = " + leftPair.maxVal());
                    System.out.println("  added " + pairText(leftPair) + ": the left child of node " + node.val);
                    System.out.println("  queue (front first): " + queueToString(q));
                } else {
                    // Print-only: why nothing is added
                    System.out.println("node.left == null");
                    System.out.println("  node " + node.val + " has no left child: nothing to add");
                }

                if (node.right != null) {
                    System.out.println("node.right != null");
                    // As one line: q.offer(new Pair(node.right, Math.max(maxVal, node.val)));
                    Pair rightPair = new Pair(node.right, Math.max(maxVal, node.val));
                    q.offer(rightPair);
                    System.out.println("q.offer(new Pair(node.right, Math.max(maxVal, node.val)))");
                    System.out.println("  Math.max(" + maxText(maxVal) + ", " + node.val + ") = " + rightPair.maxVal());
                    System.out.println("  added " + pairText(rightPair) + ": the right child of node " + node.val);
                    System.out.println("  queue (front first): " + queueToString(q));
                } else {
                    // Print-only: why nothing is added
                    System.out.println("node.right == null");
                    System.out.println("  node " + node.val + " has no right child: nothing to add");
                }
                System.out.println("  end of pass: res = " + res + ", queue (front first): " + queueToString(q));
            }
            // Print-only: why the loop ended
            System.out.println("q.isEmpty()");
            System.out.println("  every node has been taken out and checked");
            printTree("whole tree (never changed by the traversal):", root);

            System.out.println("return res");
            System.out.println("  goodNodes returns res = " + res + " (the number of good nodes in the whole tree)");
            return res;
        }
    }

    /*
    // Java Solution
    record Pair(TreeNode node, int maxVal) {}

    class Solution {
        public int goodNodes(TreeNode root) {
            int res = 0;
            Queue<Pair> q = new ArrayDeque<>();

            q.offer(new Pair(root, Integer.MIN_VALUE));

            while (!q.isEmpty()) {
                Pair pair = q.poll();
                TreeNode node = pair.node();
                int maxVal = pair.maxVal();
                if (node.val >= maxVal) {
                    res += 1;
                }

                if (node.left != null) {
                    q.offer(new Pair(node.left, Math.max(maxVal, node.val)));
                }

                if (node.right != null) {
                    q.offer(new Pair(node.right, Math.max(maxVal, node.val)));
                }
            }

            return res;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def goodNodes(self, root: TreeNode) -> int:
            res = 0
            q = deque()

            q.append((root,-float('inf')))

            while q:
                node,maxval = q.popleft()
                if node.val >= maxval:
                    res += 1

                if node.left:
                    q.append((node.left,max(maxval,node.val)))

                if node.right:
                    q.append((node.right,max(maxval,node.val)))

            return res
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2, 4 (the maximum belongs to one path), 1, 3, 5, 6, 7 <<<

        // Test 1 hits every branch (LeetCode Example 1): bigger than everything above it (the root, 4 and 5),
        // a tie (the lower 3), and a bigger value above it (both 1s); nodes with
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
        // // BFS checks 4, 2, 6, 1, 3, 5, 7 (level order). The good nodes are 4, 6 and 7.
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
    }
}
