// Run: java Lc104_MaximumDepthOfBinaryTree_BFS_Iterative_WrongAttempt1.java

import java.util.*;

public class Lc104_MaximumDepthOfBinaryTree_BFS_Iterative_WrongAttempt1 {

    // Print-only helper: names a node by its value, or "null" when there is no node,
    // e.g. 4 or null.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String nodeName(TreeNode node) {
        if (node == null) {
            return "null";
        }
        return String.valueOf(node.val);
    }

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
        // ===================== MY WRONG ATTEMPT (fails on LeetCode) =====================
        // The code below is kept exactly as I wrote it. Only comments and prints were added,
        // so the trace shows where and why it goes wrong.
        //
        // Pattern I was going for: Breadth-First Search (BFS), level by level, with a queue.
        // The queue holds one whole level at a time: poll every node of that level, add
        // their children (the next level) to the back, and count one level per pass of the
        // while loop. The number of passes is the depth.
        //
        // THE BUG: q.poll() is outside the for loop, and the for loop runs while i < q.size().
        //   The poll takes the root out before the for loop starts. The root was the only node
        //   in the queue, so the queue is now empty, and i < q.size() is 0 < 0 at once: the for
        //   loop never runs, so the root's children are never added. The while loop then sees
        //   an empty queue and stops after one pass, with level = 1.
        //   Smallest failing input, [1, 2] (node 2 is node 1's left child):
        //     q = [1], level = 0
        //     while pass 1: node = q.poll() -> node 1, q = []
        //                   for: i = 0 < q.size() = 0 is false -> the loop never runs,
        //                        so q.add(node.left) (node 2) never happens
        //                   level++ -> level = 1
        //     q is empty -> the while loop ends.
        //   The code returns 1, but the real answer is 2 (the path 1 -> 2).
        //   In short: only the root ever enters the queue, so every non-empty tree gets
        //   depth 1.
        //
        // Why some tests still pass (only trees with 0 or 1 node; both LeetCode examples fail):
        //   - [] (empty tree): nothing is added, the while loop never runs, level = 0 (correct).
        //   - [1] (one node): node 1 has no children, so the for loop that never runs misses
        //     nothing, and level = 1 (correct).
        //   The answer goes wrong for every tree with 2 or more nodes: across all 626 tree
        //   shapes with up to 7 nodes, only these 2 pass.
        //
        // A second, smaller problem: the fix needs BOTH changes below. Each one alone still
        // fails (checked on every tree shape with up to 7 nodes):
        //   - Only moving the poll inside the for loop, but keeping i < q.size(): the children
        //     added during a pass make q.size() grow, so the pass runs into the next level.
        //     [1, 2, 3, null, 4, 5, 6] returns 4 (correct 3).
        //   - Only reading int size = q.size() before the poll, with the poll still outside:
        //     each pass polls just one node and adds its children size times.
        //     [1, 2, 3] returns 3 (correct 2), and on the 7-node tree
        //     [1, 2, 3, null, 4, null, 5, null, null, null, 6, null, 7] the queue grows past
        //     100,000 nodes (without a limit, Java runs out of memory).
        //
        // THE FIX: read the level's size once before the for loop, and poll inside it:
        //     int size = q.size();
        //     for (int i = 0; i < size; i++) {
        //         TreeNode node = q.poll();
        //         if (node.left != null) {
        //             q.add(node.left);
        //         }
        //         if (node.right != null) {
        //             q.add(node.right);
        //         }
        //     }
        // size is read before any child of this level is added, so the for loop polls exactly
        // the nodes of this level, one poll per node, and adds each node's children once.
        // When the for loop ends, the queue holds exactly the next level again.
        // Time (fixed version): O(n): each node is added once and polled once.
        // Space: O(w), w = the most nodes on one level: the queue holds one level at a time.
        // =================================================================================
        public int maxDepth(TreeNode root) {
            Queue<TreeNode> q = new ArrayDeque<>();
            System.out.println("Queue<TreeNode> q = new ArrayDeque<>()");
            System.out.println("  queue (front first): " + queueToString(q));
            printTree("whole tree:", root);

            if(root != null){
                System.out.println("root != null");
                q.add(root);
                System.out.println("q.add(root)");
                System.out.println("  added node " + root.val + " (the root): level 1 is just this node");
                System.out.println("  queue (front first): " + queueToString(q));
            } else {
                // Print-only: why nothing is added
                System.out.println("root == null");
                System.out.println("  the tree is empty: nothing to add, the queue stays empty");
            }

            int level = 0;
            System.out.println("int level = 0");
            System.out.println("  level = 0 (levels counted so far)");

            System.out.println("while (!q.isEmpty()) {");
            System.out.println("  each pass is meant to handle one whole level of the tree");
            while(!q.isEmpty()){
                System.out.println("\n=== level = " + level + ", queue (front first): " + queueToString(q) + " ===");

                // BUG (part 1): this poll is outside the for loop, so each while pass takes out
                // only one node. Here it takes out the root, which empties the queue. See THE FIX.
                TreeNode node = q.poll();
                System.out.println("TreeNode node = q.poll()");
                System.out.println("  took node " + node.val + " from the front (children: left = "
                        + nodeName(node.left) + ", right = " + nodeName(node.right) + ")");
                System.out.println("  queue (front first): " + queueToString(q));

                // Print-only: what the for loop below is about to do
                if (q.isEmpty()) {
                    if (node.left != null || node.right != null) {
                        System.out.println("  BUG AHEAD: node " + node.val + " has children (left = "
                                + nodeName(node.left) + ", right = " + nodeName(node.right)
                                + "), but the poll emptied the queue: i < q.size() is 0 < 0,"
                                + " so the for loop will not run and they are never added");
                    } else {
                        System.out.println("  node " + node.val + " has no children: the for loop will not run"
                                + " (0 < 0 is false), but there is nothing to add anyway");
                    }
                } else {
                    System.out.println("  q.size() = " + q.size() + " -> the for loop runs");
                }

                // Print-only: whether the for loop runs at all. The solution logic never reads it.
                boolean forRan = false;

                // BUG (part 2): i < q.size() is read again on every pass, and right after the poll
                // above it is 0, so this loop never runs. See THE FIX.
                System.out.println("for (int i = 0; i < q.size(); i++) {");
                System.out.println("  each pass is meant to add the children of one node");
                for(int i = 0; i < q.size(); i++){
                    forRan = true;
                    System.out.println("--- i = " + i + ", q.size() = " + q.size() + " ---");
                    if(node.left != null){
                        System.out.println("node.left != null");
                        q.add(node.left);
                        System.out.println("q.add(node.left)");
                        System.out.println("  added node " + node.left.val + " to the back");
                        System.out.println("  queue (front first): " + queueToString(q));
                    } else {
                        // Print-only: why nothing is added
                        System.out.println("node.left == null");
                        System.out.println("  node " + node.val + " has no left child: nothing to add");
                    }
                    if(node.right != null){
                        System.out.println("node.right != null");
                        q.add(node.right);
                        System.out.println("q.add(node.right)");
                        System.out.println("  added node " + node.right.val + " to the back");
                        System.out.println("  queue (front first): " + queueToString(q));
                    } else {
                        // Print-only: why nothing is added
                        System.out.println("node.right == null");
                        System.out.println("  node " + node.val + " has no right child: nothing to add");
                    }
                }
                // Print-only: why the for loop ended
                System.out.println("i >= q.size()");
                if (!forRan) {
                    System.out.println("  the loop never ran: i = 0 and q.size() = 0 from the start");
                } else {
                    System.out.println("  i caught up with q.size() = " + q.size());
                }

                level++;
                System.out.println("level++");
                System.out.println("  level: " + (level - 1) + " -> " + level);

                // Print-only check: compare with the tree's real depth (height(root), the
                // drawing helper's level count, used here only to check the log).
                if (q.isEmpty() && level < height(root)) {
                    System.out.println("  WRONG: the queue is empty, so the while loop stops at level = " + level
                            + ", but the tree has " + height(root) + " levels: node " + node.val
                            + "'s children were never added");
                } else if (q.isEmpty()) {
                    System.out.println("  OK: the queue is empty and level = " + level
                            + " is the tree's real depth: node " + node.val + " has no children to miss");
                } else {
                    System.out.println("  queue (front first): " + queueToString(q) + " -> the while loop goes on");
                }
                System.out.println("  end of pass: level = " + level + ", queue (front first): " + queueToString(q));
            }
            // Print-only: why the while loop ended
            System.out.println("q.isEmpty()");
            if (root == null) {
                System.out.println("  the loop never ran: the tree is empty");
            } else {
                System.out.println("  the queue is empty: only the root ever entered it");
            }

            System.out.println("return level");
            System.out.println("Final result: " + level + " (what this wrong attempt returns; the real depth is "
                    + height(root) + ")");
            return level;
        }
    }

    /*
    // Java Solution
    class Solution {
        public int maxDepth(TreeNode root) {
            Queue<TreeNode> q = new ArrayDeque<>();
            if(root != null){
                q.add(root);
            }

            int level = 0;
            while(!q.isEmpty()){
                TreeNode node = q.poll();
                for(int i = 0; i < q.size(); i++){
                    if(node.left != null){
                        q.add(node.left);
                    }
                    if(node.right != null){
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
                node = q.popleft()
                i = 0
                while i < len(q):
                    if node.left:
                        q.append(node.left)
                    if node.right:
                        q.append(node.right)
                    i += 1
                level += 1
            return level
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 1, 2, 3, 4, 5, 6, 7 <<<

        // Test 1. Best test to start with: the smallest failing input. In the only while pass,
        // q.poll() takes node 1 and empties the queue, so the for loop never runs (0 < 0) and
        // node 2 is never added: BUG AHEAD, the loop that never ran, then WRONG at level = 1.
        // Branches reached: root != null, node with children (BUG AHEAD), WRONG.
        // Not reached: root == null (Test 6), a node with no children (OK, Test 5).
        // No single input reaches every branch: the while loop runs at most once, so one run
        // has either an empty tree or one pass with a node that has, or has no, children.
        // The branches inside the for loop are never reached by any input.
        //
        //     1
        //   /
        //  2
        TreeNode root1 = buildTree(1, 2);
        System.out.println("Test 1 input:  " + treeToString(root1));
        System.out.println("Test 1 output: " + solution.maxDepth(root1));    // 1  (WRONG: correct is 2)
        System.out.println("-----------------");

        // // Test 2. LeetCode Example 1. Node 3's children (9 and 20) are never added
        // //
        // //              3
        // //           /       \
        // //      9               20
        // //                     /   \
        // //                  15      7
        // TreeNode root2 = buildTree(3, 9, 20, null, null, 15, 7);
        // System.out.println("Test 2 input:  " + treeToString(root2));
        // System.out.println("Test 2 output: " + solution.maxDepth(root2));    // 1  (WRONG: correct is 3)
        // System.out.println("-----------------");

        // // Test 3. LeetCode Example 2. A right child only: missed the same way
        // //
        // //     1
        // //       \
        // //        2
        // TreeNode root3 = buildTree(1, null, 2);
        // System.out.println("Test 3 input:  " + treeToString(root3));
        // System.out.println("Test 3 output: " + solution.maxDepth(root3));    // 1  (WRONG: correct is 2)
        // System.out.println("-----------------");

        // // Test 4. A chain of 4 nodes: the answer is always 1, so the error grows with the depth
        // //
        // //                       1
        // //                 /
        // //           2
        // //        /
        // //     3
        // //   /
        // //  4
        // TreeNode root4 = buildTree(1, 2, null, 3, null, 4);
        // System.out.println("Test 4 input:  " + treeToString(root4));
        // System.out.println("Test 4 output: " + solution.maxDepth(root4));    // 1  (WRONG: correct is 4)
        // System.out.println("-----------------");

        // // Test 5. PASSES: a single node has no children, so the for loop that never runs
        // // misses nothing (OK at level = 1)
        // //
        // //  1
        // TreeNode root5 = buildTree(1);
        // System.out.println("Test 5 input:  " + treeToString(root5));
        // System.out.println("Test 5 output: " + solution.maxDepth(root5));    // 1  (correct)
        // System.out.println("-----------------");

        // // Test 6. PASSES: empty tree (LeetCode allows 0 nodes): root == null, nothing is
        // // added, the while loop never runs, and level stays 0
        // //
        // // (empty tree)
        // TreeNode root6 = buildTree();
        // System.out.println("Test 6 input:  " + treeToString(root6));
        // System.out.println("Test 6 output: " + solution.maxDepth(root6));    // 0  (correct)
        // System.out.println("-----------------");

        // // Test 7. Full tree with 3 levels and 7 nodes: still 1
        // //
        // //           1
        // //        /     \
        // //     2           3
        // //   /   \       /   \
        // //  4     5     6     7
        // TreeNode root7 = buildTree(1, 2, 3, 4, 5, 6, 7);
        // System.out.println("Test 7 input:  " + treeToString(root7));
        // System.out.println("Test 7 output: " + solution.maxDepth(root7));    // 1  (WRONG: correct is 3)
        // System.out.println("-----------------");
    }
}
