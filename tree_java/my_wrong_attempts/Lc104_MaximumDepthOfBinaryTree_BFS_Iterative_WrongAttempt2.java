// Run: java Lc104_MaximumDepthOfBinaryTree_BFS_Iterative_WrongAttempt2.java

import java.util.*;

public class Lc104_MaximumDepthOfBinaryTree_BFS_Iterative_WrongAttempt2 {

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

    // Print-only check helper: the level (1 = root) of the node with value val in the tree
    // below node, or 0 if it is not there, e.g. depthOf(root, 4) = 3 in [1, 2, 3, null, 4].
    // A check for the log only: the solution never calls it.
    private static int depthOf(TreeNode node, int val) {
        if (node == null) {
            return 0;
        }
        if (node.val == val) {
            return 1;
        }
        int below = Math.max(depthOf(node.left, val), depthOf(node.right, val));
        if (below == 0) {
            return 0;
        }
        return below + 1;
    }

    // Print-only check helper: the values on level d (1 = root) of the tree below node, left to
    // right, e.g. levelValues(root, 2) = [2, 3] in [1, 2, 3]. [] when the tree has no level d.
    // A check for the log only: the solution never calls it.
    private static List<Integer> levelValues(TreeNode node, int d) {
        List<Integer> out = new ArrayList<>();
        if (node == null) {
            return out;
        }
        if (d == 1) {
            out.add(node.val);
            return out;
        }
        out.addAll(levelValues(node.left, d - 1));
        out.addAll(levelValues(node.right, d - 1));
        return out;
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
        // The queue holds one whole level at a time: each pass of the while loop polls every
        // node of that level and adds their children (the next level) to the back, and counts
        // one level. The number of passes is the depth.
        // (Compared with WrongAttempt1, the poll is now inside the for loop, which is half of
        // the fix: the for loop's end, i < q.size(), is still the old one.)
        //
        // THE BUG: the for loop runs while i < q.size(), and q.size() changes inside the loop.
        //   Each pass of the for loop polls one node (q.size() - 1) and adds its children
        //   (q.size() + 1 or + 2), and i < q.size() is checked again after every pass. So the
        //   loop stops as soon as the number of nodes polled in this while pass (i) catches up
        //   with the number left in the queue, not when one level is done:
        //    - if the polled nodes add children, the loop runs past the level into the next one,
        //    - if they add none, it stops early and leaves part of the level in the queue, and
        //      the next while pass counts those nodes as a new level.
        //   So one while pass no longer equals one level, and the count can be too big or too
        //   small.
        //   Smallest failing input, [1, 2, 3, null, 4, 5, 6]
        //   (levels: 1 = [1], 2 = [2, 3], 3 = [4, 5, 6]):
        //     while pass 1 (level = 0): i = 0 < 1: poll 1, add 2, 3   -> q = [2, 3]
        //                               i = 1 < 2: poll 2, add 4      -> q = [3, 4]
        //                                          (node 2 is on level 2: ran into the next level)
        //                               i = 2 < 2 is false -> level = 1
        //     while pass 2 (level = 1): i = 0 < 2: poll 3, add 5, 6   -> q = [4, 5, 6]
        //                               i = 1 < 3: poll 4             -> q = [5, 6]
        //                                          (node 4 is on level 3: ran into the next level)
        //                               i = 2 < 2 is false -> level = 2
        //     while pass 3 (level = 2): i = 0 < 2: poll 5             -> q = [6]
        //                               i = 1 < 1 is false -> level = 3
        //                                          (stopped early: node 6 of level 3 is left over)
        //     while pass 4 (level = 3): i = 0 < 1: poll 6             -> q = []
        //                               i = 1 < 0 is false -> level = 4
        //   The code returns 4, but the real answer is 3 (the path 1 -> 3 -> 5).
        //   The opposite happens in [1, 2, 3, 4, 5, null, null, 6] (Test 3): pass 1 polls
        //   1, 2 and 3 (two levels in one pass), and the code returns 3 instead of 4.
        //   In short: q.size() is read again after every poll and add, so the for loop does not
        //   poll exactly one level, and the number of while passes drifts away from the depth.
        //
        // ========== !!! Java i < q.size() is NOT Python's range(len(q)) !!! ==========
        //   Python:  for i in range(len(q)):
        //            len(q) runs ONCE, when the loop starts. range(...) keeps that number, so
        //            appending to q inside the loop does not change how many times it runs.
        //            -> this is the correct BFS: it polls exactly one level.
        //   Java:    for (int i = 0; i < q.size(); i++)
        //            i < q.size() is the loop condition, checked again BEFORE EVERY PASS, so
        //            q.size() sees every poll and every add made inside the loop.
        //            -> this is the bug in this file.
        //   The Java line that matches Python's range(len(q)) reads the size once first:
        //       int size = q.size();
        //       for (int i = 0; i < size; i++)
        //   And the Python that matches this buggy Java re-checks len(q) every time:
        //       i = 0
        //       while i < len(q):
        //           ...
        //           i += 1
        //   (That is why the Python block below uses while, not for ... in range: range would
        //   quietly fix the bug.)
        //   Easy trap when translating the usual Python BFS to Java.
        // ==============================================================================
        //
        // Why many tests still pass (including both LeetCode examples):
        //   - Running past a level and stopping early often cancel out. In LeetCode Example 1
        //     (Test 4), the passes poll [3, 9], [20, 15], [7]: each pass runs one node into the
        //     next level, yet there are still 3 passes for 3 levels.
        //   - With one node per level (LeetCode Example 2, Test 5, and every chain), each pass
        //     polls 1 node and q.size() ends at 0 or 1, so every pass is exactly one level.
        //   - Every tree with up to 5 nodes passes (all 65 shapes), and 6,390 of the 6,918 tree
        //     shapes with up to 9 nodes pass: 264 fail too big, 264 too small.
        //   The answer goes wrong only when the drift does not cancel: the smallest such trees
        //   have 6 nodes, and the error can reach 2 (Test 9, 11 nodes: 7 instead of 5).
        //
        // THE FIX: read the level's size once, before the for loop, and loop to it:
        //     int size = q.size();
        //     for (int i = 0; i < size; i++) {
        // (This is exactly what Python's for i in range(len(q)) does on its own.)
        // size is read before any child of this level is added, so the for loop polls exactly
        // the nodes of this level, however many children they add. When it ends, the queue
        // holds exactly the next level again.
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
            System.out.println("  each pass is meant to poll one whole level and count it");
            while(!q.isEmpty()){
                System.out.println("\n=== level = " + level + ", queue (front first): " + queueToString(q) + " ===");
                if (level + 1 <= height(root)) {
                    System.out.println("  this pass counts level " + (level + 1) + ", which really is "
                            + levelValues(root, level + 1));
                } else {
                    System.out.println("  this pass counts level " + (level + 1) + ", but the tree has only "
                            + height(root) + " levels: everything left in the queue is from earlier levels");
                }

                // Print-only: the nodes this while pass polls, and the real level of each.
                // The solution logic never reads them.
                List<Integer> polledVals = new ArrayList<>();
                List<Integer> polledLevels = new ArrayList<>();

                // BUG: q.size() is read again before every pass of this loop, and the polls and
                // adds below keep changing it, so the loop does not stop at the end of the level.
                // !!! Unlike Python's for i in range(len(q)), which reads len(q) only once. !!!
                // See THE FIX.
                System.out.println("for (int i = 0; i < q.size(); i++) {");
                System.out.println("  each pass polls one node and adds its children; the loop ends when i catches"
                        + " up with q.size(), which moves as nodes are polled and added");
                for(int i = 0; i < q.size(); i++){
                    System.out.println("--- i = " + i + ", q.size() = " + q.size() + " ---");
                    TreeNode node = q.poll();
                    System.out.println("TreeNode node = q.poll()");
                    // Print-only: the node's real level, and the record of what this pass polled
                    int nodeLevel = depthOf(root, node.val);
                    polledVals.add(node.val);
                    polledLevels.add(nodeLevel);
                    System.out.println("  took node " + node.val + " from the front (it is on level " + nodeLevel + ")");
                    System.out.println("  queue (front first): " + queueToString(q));
                    if (nodeLevel == level + 1) {
                        System.out.println("  node " + node.val + " is on level " + nodeLevel
                                + ", the level this pass counts");
                    } else if (nodeLevel > level + 1) {
                        System.out.println("  BUG: node " + node.val + " is on level " + nodeLevel
                                + ", but this pass counts level " + (level + 1) + " -> the loop has run into the next level");
                    } else {
                        System.out.println("  BUG: node " + node.val + " is on level " + nodeLevel
                                + ", but this pass counts level " + (level + 1)
                                + " -> it was left behind by an earlier pass that stopped early");
                    }

                    if(node.left != null){
                        System.out.println("node.left != null");
                        q.add(node.left);
                        System.out.println("q.add(node.left)");
                        System.out.println("  added node " + node.left.val + " (level " + (nodeLevel + 1) + ") to the back");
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
                        System.out.println("  added node " + node.right.val + " (level " + (nodeLevel + 1) + ") to the back");
                        System.out.println("  queue (front first): " + queueToString(q));
                    } else {
                        // Print-only: why nothing is added
                        System.out.println("node.right == null");
                        System.out.println("  node " + node.val + " has no right child: nothing to add");
                    }

                    // Print-only: the values the next loop check will compare
                    if (i + 1 < q.size()) {
                        System.out.println("  next check: i = " + (i + 1) + " < q.size() = " + q.size()
                                + " -> the loop goes on");
                    } else {
                        System.out.println("  next check: i = " + (i + 1) + " >= q.size() = " + q.size()
                                + " -> the loop ends");
                    }
                }
                // Print-only: why the for loop ended
                System.out.println("i >= q.size()");
                System.out.println("  i = " + polledVals.size() + " >= q.size() = " + q.size()
                        + ": this pass polled " + polledVals + " (on levels " + polledLevels + ")");

                level++;
                System.out.println("level++");
                System.out.println("  level: " + (level - 1) + " -> " + level);

                // Print-only check: did this pass poll exactly one whole level?
                if (polledVals.equals(levelValues(root, level))) {
                    System.out.println("  OK: this pass polled exactly level " + level + ": " + polledVals);
                } else if (level <= height(root)) {
                    System.out.println("  WRONG: this pass polled " + polledVals + " (on levels " + polledLevels
                            + "), but level " + level + " is " + levelValues(root, level)
                            + " -> this pass is not one whole level");
                } else {
                    System.out.println("  WRONG: this pass polled " + polledVals + " (on levels " + polledLevels
                            + "), but the tree has no level " + level + " -> this pass should not exist");
                }
                System.out.println("  end of pass: level = " + level + ", queue (front first): " + queueToString(q));
            }
            // Print-only: why the while loop ended
            System.out.println("q.isEmpty()");
            if (root == null) {
                System.out.println("  the loop never ran: the tree is empty");
            } else {
                System.out.println("  every node has been polled");
            }

            System.out.println("return level");
            if (level == height(root)) {
                System.out.println("Final result: " + level + " (what this wrong attempt returns; correct here:"
                        + " the tree has " + height(root) + " level(s))");
            } else {
                System.out.println("Final result: " + level + " (what this wrong attempt returns; WRONG: the tree has "
                        + height(root) + " level(s))");
            }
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
                for(int i = 0; i < q.size(); i++){
                    TreeNode node = q.poll();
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
                i = 0
                while i < len(q):
                    node = q.popleft()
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
        // >>> SUGGESTED ORDER: 1, 2, 3, 4, 5, 6, 7, 8, 9 <<<

        // Test 1. Best test to start with: the smallest failing input (too big). Pass 1 polls
        // 1 and 2 and pass 2 polls 3 and 4 (each runs into the next level: BUG), pass 3 polls
        // only 5 and stops early, and pass 4 counts the left-over node 6 as a 4th level.
        // Branches reached: root != null, a node on the counted level, on a deeper level and on
        // an earlier level (node 6), both children (1, 3), right child only (2), leaf (4, 5, 6),
        // "the loop goes on" and "the loop ends", WRONG.
        // Not reached: OK (a pass that is exactly one level) and a left child only (both in
        // Test 2), root == null (Test 8).
        //
        //           1
        //        /     \
        //     2           3
        //       \       /   \
        //        4     5     6
        TreeNode root1 = buildTree(1, 2, 3, null, 4, 5, 6);
        System.out.println("Test 1 input:  " + treeToString(root1));
        System.out.println("Test 1 output: " + solution.maxDepth(root1));    // 4  (WRONG: correct is 3)
        System.out.println("-----------------");

        // // Test 2. Every branch except root == null: pass 1 is exactly level 1 (OK, node 1
        // // has a left child only), then the same drift as Test 1 one level lower: 5 passes
        // // for 4 levels.
        // //
        // //                       1
        // //                 /
        // //           2
        // //        /     \
        // //     3           4
        // //       \       /   \
        // //        5     6     7
        // TreeNode root2 = buildTree(1, 2, null, 3, 4, null, 5, 6, 7);
        // System.out.println("Test 2 input:  " + treeToString(root2));
        // System.out.println("Test 2 output: " + solution.maxDepth(root2));    // 5  (WRONG: correct is 4)
        // System.out.println("-----------------");

        // // Test 3. The smallest input that fails too small: pass 1 polls 1, 2 and 3, so
        // // levels 1 and 2 are counted as one: 3 passes for 4 levels.
        // //
        // //                       1
        // //                 /           \
        // //           2                       3
        // //        /     \
        // //     4           5
        // //   /
        // //  6
        // TreeNode root3 = buildTree(1, 2, 3, 4, 5, null, null, 6);
        // System.out.println("Test 3 input:  " + treeToString(root3));
        // System.out.println("Test 3 output: " + solution.maxDepth(root3));    // 3  (WRONG: correct is 4)
        // System.out.println("-----------------");

        // // Test 4. LeetCode Example 1. PASSES even though no pass is one level: the passes
        // // poll [3, 9], [20, 15], [7], each running one node into the next level, and that
        // // still makes 3 passes for 3 levels.
        // //
        // //              3
        // //           /       \
        // //      9               20
        // //                     /   \
        // //                  15      7
        // TreeNode root4 = buildTree(3, 9, 20, null, null, 15, 7);
        // System.out.println("Test 4 input:  " + treeToString(root4));
        // System.out.println("Test 4 output: " + solution.maxDepth(root4));    // 3  (correct)
        // System.out.println("-----------------");

        // // Test 5. LeetCode Example 2. PASSES: one node per level, so every pass polls exactly
        // // one level (OK each time).
        // //
        // //     1
        // //       \
        // //        2
        // TreeNode root5 = buildTree(1, null, 2);
        // System.out.println("Test 5 input:  " + treeToString(root5));
        // System.out.println("Test 5 output: " + solution.maxDepth(root5));    // 2  (correct)
        // System.out.println("-----------------");

        // // Test 6. Full tree with 3 levels. PASSES by luck: pass 1 polls 1, 2, 3 and 4 (nodes
        // // from levels 1, 2 and 3), then [5, 6], then [7]: 3 passes for 3 levels.
        // //
        // //           1
        // //        /     \
        // //     2           3
        // //   /   \       /   \
        // //  4     5     6     7
        // TreeNode root6 = buildTree(1, 2, 3, 4, 5, 6, 7);
        // System.out.println("Test 6 input:  " + treeToString(root6));
        // System.out.println("Test 6 output: " + solution.maxDepth(root6));    // 3  (correct)
        // System.out.println("-----------------");

        // // Test 7. PASSES: single node, one pass polls it and stops (OK)
        // //
        // //  1
        // TreeNode root7 = buildTree(1);
        // System.out.println("Test 7 input:  " + treeToString(root7));
        // System.out.println("Test 7 output: " + solution.maxDepth(root7));    // 1  (correct)
        // System.out.println("-----------------");

        // // Test 8. PASSES: empty tree (LeetCode allows 0 nodes): root == null, the while loop
        // // never runs, and level stays 0
        // //
        // // (empty tree)
        // TreeNode root8 = buildTree();
        // System.out.println("Test 8 input:  " + treeToString(root8));
        // System.out.println("Test 8 output: " + solution.maxDepth(root8));    // 0  (correct)
        // System.out.println("-----------------");

        // // Test 9. A longer tree (11 nodes) where the drift adds up: 7 passes for 5 levels,
        // // the largest error among all tree shapes with up to 11 nodes.
        // //
        // //                                                              1
        // //                                               /                               \
        // //                              2                                                               3
        // //                                       \                                               /               \
        // //                                              4                               5                               6
        // //                                                                                                           /       \
        // //                                                                                                      7               8
        // //                                                                                                         \           /   \
        // //                                                                                                          9       10      11
        // TreeNode root9 = buildTree(1, 2, 3, null, 4, 5, 6, null, null, null, null, 7, 8, null, 9, 10, 11);
        // System.out.println("Test 9 input:  " + treeToString(root9));
        // System.out.println("Test 9 output: " + solution.maxDepth(root9));    // 7  (WRONG: correct is 5)
        // System.out.println("-----------------");
    }
}
