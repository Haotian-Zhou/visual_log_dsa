// Run: java Lc104_MaximumDepthOfBinaryTree_BFS_Iterative.java

import java.util.*;

public class Lc104_MaximumDepthOfBinaryTree_BFS_Iterative {

    // Print-only helper: shows the nodes in the queue by value, front of the queue first,
    // e.g. [2, 3]. An empty queue shows as [].
    // It does NOT take part in the solution logic; it only builds text to print.
    // Java note: iterating a queue gives its elements from front to back.
    private static String queueToString(Queue<TreeNode> q) {
        List<Integer> vals = new ArrayList<>();
        for (TreeNode node : q) {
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

        // LeetCode 104. Maximum Depth of Binary Tree
        // Given the root of a binary tree, return its maximum depth: the number of nodes on
        // the longest path from the root down to a leaf.
        //
        // In the comments and the log, "node 4" means the node whose value is 4
        // (every test uses distinct values, so each name points to exactly one node).
        //
        // Classic algorithm: Breadth-First Search (BFS), level by level (level-order traversal),
        // with a queue.
        // Main idea: the maximum depth is the number of levels in the tree, so count them.
        // At the start of each pass of the while loop, the queue holds exactly one whole level.
        // The pass polls every node of that level and adds their children to the back of the
        // queue, so when the pass ends, the queue holds exactly the next level. Each pass
        // finishes one level, so level++ once per pass counts the levels.
        // Why int size = q.size() is read once, before the for loop: the for loop adds the
        // children to the same queue, so q.size() grows while it runs. size remembers how many
        // nodes belong to THIS level, so the loop stops before it reaches the next level's
        // nodes. (With i < q.size() instead, the first pass would run through the whole tree
        // and level would end at 1.)
        // A queue is first in, first out: nodes leave in the order they were added, so all of
        // one level leaves before any node of the next level.
        // Time: O(n): each node is added once and polled once.
        // Space: O(w), w = the tree's largest width (the most nodes on one level): the queue
        // holds at most one level plus part of the next. For a full tree the last level has
        // about n / 2 nodes, so O(n) (Test 8); for a chain it is just 1 node (Test 7).
        // (The DFS version uses O(h) instead, h = the height: the opposite trade-off.)
        public int maxDepth(TreeNode root) {
            // Original code: Queue<TreeNode> q = new LinkedList<>();
            // Java note: ArrayDeque is backed by an array, so it is faster and uses less memory
            // than LinkedList, which creates one node object per element. It rejects null, which
            // is fine here: a child is added only after a != null check.
            // The declared type stays Queue: it offers only the queue operations BFS needs (add
            // at the back, poll from the front). Deque<TreeNode> q = new ArrayDeque<>() would
            // also work, but would allow stack operations at the front too.
            // Speed and memory depend only on the class after new (ArrayDeque vs LinkedList), not
            // on the declared type: Queue or Deque only decides which methods the code may call.
            Queue<TreeNode> q = new ArrayDeque<>();
            System.out.println("Queue<TreeNode> q = new ArrayDeque<>()");
            System.out.println("  queue (front first): " + queueToString(q));
            printTree("whole tree:", root);

            // An empty tree adds nothing: the queue stays empty and the loop never runs.
            if (root != null) {
                System.out.println("root != null");
                // Java note: q.add is kept from the original. offer is the usual name for a queue;
                // on an ArrayDeque both add to the back and behave the same (add only throws when
                // a size-limited queue is full, and ArrayDeque has no size limit).
                q.add(root);
                System.out.println("q.add(root)");
                System.out.println("  added node " + root.val + " (the root): level 1 is just this node");
                System.out.println("  queue (front first): " + queueToString(q));
            } else {
                // Print-only: why nothing is added
                System.out.println("root == null");
                System.out.println("  the tree is empty: nothing to add, the queue stays empty");
            }

            // level counts the levels finished so far; the pass that is running handles level + 1.
            int level = 0;
            System.out.println("int level = 0");
            System.out.println("  level = 0 (levels finished so far)");

            System.out.println("while (!q.isEmpty()) {");
            System.out.println("  each pass polls every node of one level and adds their children,"
                    + " which make up the next level");
            while (!q.isEmpty()) {
                System.out.println("\n=== level = " + level + ", queue (front first): " + queueToString(q) + " ===");
                System.out.println("  the queue holds exactly level " + (level + 1) + ": " + queueToString(q));

                int size = q.size();
                System.out.println("int size = q.size()");
                System.out.println("  size = " + size + ": the number of nodes on level " + (level + 1)
                        + " (children added below belong to level " + (level + 2) + " and are not counted)");

                System.out.println("for (int i = 0; i < size; i++) {");
                System.out.println("  each pass polls one node of level " + (level + 1)
                        + " and adds its children to the back of the queue");
                for (int i = 0; i < size; i++) {
                    System.out.println("--- i = " + i + ", size = " + size + " ---");
                    TreeNode node = q.poll();
                    System.out.println("TreeNode node = q.poll()");
                    System.out.println("  took node " + node.val + " from the front (level " + (level + 1) + ")");
                    System.out.println("  queue (front first): " + queueToString(q));

                    if (node.left != null) {
                        System.out.println("node.left != null");
                        q.add(node.left);
                        System.out.println("q.add(node.left)");
                        System.out.println("  added node " + node.left.val + " (node " + node.val
                                + "'s left child) to the back: it is on level " + (level + 2));
                        System.out.println("  queue (front first): " + queueToString(q));
                    } else {
                        // Print-only: why nothing is added
                        System.out.println("node.left == null");
                        System.out.println("  node " + node.val + " has no left child: nothing to add");
                    }

                    if (node.right != null) {
                        System.out.println("node.right != null");
                        q.add(node.right);
                        System.out.println("q.add(node.right)");
                        System.out.println("  added node " + node.right.val + " (node " + node.val
                                + "'s right child) to the back: it is on level " + (level + 2));
                        System.out.println("  queue (front first): " + queueToString(q));
                    } else {
                        // Print-only: why nothing is added
                        System.out.println("node.right == null");
                        System.out.println("  node " + node.val + " has no right child: nothing to add");
                    }
                }
                // Print-only: why the for loop ended
                System.out.println("i >= size");
                if (!q.isEmpty()) {
                    System.out.println("  all " + size + " node(s) of level " + (level + 1)
                            + " polled: the queue now holds exactly level " + (level + 2) + ": " + queueToString(q));
                } else {
                    System.out.println("  all " + size + " node(s) of level " + (level + 1)
                            + " polled: none of them has a child, so there is no level " + (level + 2));
                }

                level++;
                System.out.println("level++");
                System.out.println("  level: " + (level - 1) + " -> " + level + " (level " + level + " is finished)");

                System.out.println("  end of pass: level = " + level + ", queue (front first): " + queueToString(q));
            }
            // Print-only: why the while loop ended
            System.out.println("q.isEmpty()");
            if (root == null) {
                System.out.println("  the loop never ran: the tree is empty");
            } else {
                System.out.println("  the last level had no children: no more levels");
            }
            printTree("whole tree (never changed by the traversal):", root);

            System.out.println("return level");
            System.out.println("  maxDepth returns level = " + level + " (the number of levels in the tree)");
            return level;
        }
    }

    /*
    // Java Solution
    class Solution {
        public int maxDepth(TreeNode root) {
            Queue<TreeNode> q = new ArrayDeque<>();
            if (root != null) {
                q.add(root);
            }

            int level = 0;
            while (!q.isEmpty()) {
                int size = q.size();
                for (int i = 0; i < size; i++) {
                    TreeNode node = q.poll();
                    if (node.left != null) {
                        q.add(node.left);
                    }
                    if (node.right != null) {
                        q.add(node.right);
                    }
                }
                level++;
            }
            return level;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def maxDepth(self, root: Optional[TreeNode]) -> int:
            q = deque()
            if root:
                q.append(root)

            level = 0
            while q:
                for i in range(len(q)):
                    node = q.popleft()
                    if node.left:
                        q.append(node.left)
                    if node.right:
                        q.append(node.right)
                level += 1
            return level
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2, 1, 3, 4, 8, 7, 6, 5 <<<

        // Test 1 hits every branch: root != null, node.left != null (nodes 1 and 2) and
        // node.left == null (nodes 3, 4 and 5), node.right != null (nodes 1 and 3) and
        // node.right == null (nodes 2, 4 and 5), levels of 1 and 2 nodes, and both ways the
        // for loop can end: with a next level in the queue (levels 1 and 2) and with an
        // empty queue (level 3, whose nodes have no children).
        // The root == null branch (empty tree, the while loop never runs) is in Test 5.
        //
        //           1
        //        /     \
        //     2           3
        //   /               \
        //  4                 5
        TreeNode root1 = buildTree(1, 2, 3, 4, null, null, 5);
        System.out.println("Test 1 input:  " + treeToString(root1));
        System.out.println("Test 1 output: " + solution.maxDepth(root1));    // 3
        System.out.println("-----------------");

        // // Test 2. Best test to start with: the smallest tree that shows size at work: level 2
        // // has 2 nodes (2 and 3), and node 4 is added during that pass but waits for the
        // // next one, because size was read before it was added.
        // //
        // //           1
        // //        /     \
        // //     2           3
        // //   /
        // //  4
        // TreeNode root2 = buildTree(1, 2, 3, 4);
        // System.out.println("Test 2 input:  " + treeToString(root2));
        // System.out.println("Test 2 output: " + solution.maxDepth(root2));    // 3
        // System.out.println("-----------------");

        // // Test 3. LeetCode Example 1. Level 2 has 2 nodes, and only node 20 has children
        // //
        // //              3
        // //           /       \
        // //      9               20
        // //                     /   \
        // //                  15      7
        // TreeNode root3 = buildTree(3, 9, 20, null, null, 15, 7);
        // System.out.println("Test 3 input:  " + treeToString(root3));
        // System.out.println("Test 3 output: " + solution.maxDepth(root3));    // 3
        // System.out.println("-----------------");

        // // Test 4. LeetCode Example 2. Right child only: one node per level
        // //
        // //     1
        // //       \
        // //        2
        // TreeNode root4 = buildTree(1, null, 2);
        // System.out.println("Test 4 input:  " + treeToString(root4));
        // System.out.println("Test 4 output: " + solution.maxDepth(root4));    // 2
        // System.out.println("-----------------");

        // // Test 5. Empty tree (LeetCode allows 0 nodes): root == null, nothing is added, the
        // // while loop never runs, and level stays 0
        // //
        // // (empty tree)
        // TreeNode root5 = buildTree();
        // System.out.println("Test 5 input:  " + treeToString(root5));
        // System.out.println("Test 5 output: " + solution.maxDepth(root5));    // 0
        // System.out.println("-----------------");

        // // Test 6. Single node: one pass polls node 1, adds nothing, and level becomes 1
        // //
        // //  1
        // TreeNode root6 = buildTree(1);
        // System.out.println("Test 6 input:  " + treeToString(root6));
        // System.out.println("Test 6 output: " + solution.maxDepth(root6));    // 1
        // System.out.println("-----------------");

        // // Test 7. A chain of left children: every level has 1 node, so the queue never holds
        // // more than 1 node (BFS uses little space here, while the DFS recursion goes 3 deep)
        // //
        // //           3
        // //        /
        // //     2
        // //   /
        // //  1
        // TreeNode root7 = buildTree(3, 2, null, 1);
        // System.out.println("Test 7 input:  " + treeToString(root7));
        // System.out.println("Test 7 output: " + solution.maxDepth(root7));    // 3
        // System.out.println("-----------------");

        // // Test 8. Full tree with 3 levels: the last level has 4 nodes, the most the queue
        // // ever holds (the O(w) space bound, about n / 2 for a full tree)
        // //
        // //           1
        // //        /     \
        // //     2           3
        // //   /   \       /   \
        // //  4     5     6     7
        // TreeNode root8 = buildTree(1, 2, 3, 4, 5, 6, 7);
        // System.out.println("Test 8 input:  " + treeToString(root8));
        // System.out.println("Test 8 output: " + solution.maxDepth(root8));    // 3
        // System.out.println("-----------------");
    }
}
