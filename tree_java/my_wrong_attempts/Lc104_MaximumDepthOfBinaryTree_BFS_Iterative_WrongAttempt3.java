// Run: java Lc104_MaximumDepthOfBinaryTree_BFS_Iterative_WrongAttempt3.java

import java.util.*;

public class Lc104_MaximumDepthOfBinaryTree_BFS_Iterative_WrongAttempt3 {

    // Print-only helper: names a node by its value, or "null" when there is no node,
    // e.g. 4 or null.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String nodeName(TreeNode node) {
        if (node == null) {
            return "null";
        }
        return String.valueOf(node.val);
    }

    // Print-only helper: shows the entries in the queue by node value, front of the queue
    // first, with null for a null entry, e.g. [2, 3] or [null]. An empty queue shows as [].
    // It does NOT take part in the solution logic; it only builds text to print.
    // Java note: iterating a queue gives its elements from front to back.
    private static String queueToString(Queue<TreeNode> q) {
        List<String> vals = new ArrayList<>();
        for (TreeNode node : q) {
            vals.add(nodeName(node));
        }
        return vals.toString();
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

    // Print-only check helper: the values in the queue, front first, e.g. [2, 3]. Used only
    // to compare the queue with levelValues; the solution never calls it.
    private static List<Integer> queueValues(Queue<TreeNode> q) {
        List<Integer> vals = new ArrayList<>();
        for (TreeNode node : q) {
            if (node != null) {
                vals.add(node.val);
            }
        }
        return vals;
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
        // ========================== TRAVERSAL: BFS, iterative, LEVEL ORDER ==========================
        //   Search: Breadth-First Search (BFS): one whole level at a time, top to bottom.
        //   Style:  iterative: a queue holds the nodes of the level being read (each entry is
        //           a node). size = q.size() marks where this level ends and the next begins.
        //   Order:  LEVEL ORDER: q.add puts a child at the BACK and q.poll takes from the
        //           FRONT (first in, first out), so each level is read left to right, and a
        //           whole level leaves the queue before any node of the next one.
        //           Test 2 visits 1, 2, 3, 4, 5.
        //           The order is right in this attempt: the bug is the empty tree, which
        //           crashes before any real node is visited.
        //   Does the order matter here? No for the answer: maxDepth only counts levels. Yes
        //           for the method: the count is right only because every pass of the while
        //           loop polls exactly one whole level.
        //   Compare: Lc104_..._DFS_Recursive is POSTORDER; Lc104_..._DFS_Iterative is a
        //           MIRRORED PREORDER (node, right, left); Lc104_..._BFS_Iterative is this
        //           same loop with the root check: LEVEL ORDER.
        // =============================================================================================
        //
        // ===================== MY WRONG ATTEMPT (fails on LeetCode) =====================
        // The code below is kept exactly as I wrote it. Only comments and prints were added,
        // so the trace shows where and why it goes wrong.
        //
        // Pattern I was going for: Breadth-First Search (BFS), level by level, with a queue.
        // The queue holds one whole level at a time: size = q.size() is read before the for
        // loop, so the for loop polls exactly the nodes of this level and adds their children
        // (the next level) to the back. One pass of the while loop = one level, so the number
        // of passes is the depth.
        // (Compared with WrongAttempt2, the size is now read once before the for loop, which
        // fixes the level count. What is left is the empty tree.)
        //
        // THE BUG: q.add(root) has no root != null check.
        //   LeetCode allows an empty tree ("the number of nodes is in the range [0, 10^4]").
        //   Then root is null, and LinkedList accepts null, so q.add(root) puts a null ENTRY
        //   in the queue. The queue is not empty, so the while loop runs, q.poll() hands back
        //   that null, and reading node.left on a null node throws NullPointerException.
        //   Smallest failing input, [] (Test 1):
        //     q.add(root)            -> q = [null]  (1 entry: NOT empty)
        //     level = 0
        //     while pass 1:  !q.isEmpty() is true, size = 1
        //       i = 0:       node = q.poll() -> null, q = []
        //                    if(node.left != null) -> NullPointerException
        //                    (Java's message: Cannot read field "left" because "<local6>" is
        //                    null: java File.java compiles without local variable names, so
        //                    node shows up as <local6>)
        //   The code crashes, but the real answer is 0 (an empty tree has no levels).
        //   In short: an empty tree must leave the queue empty, but q.add(null) puts one null
        //   entry in it, and the loop then reads a field of that null.
        //   (The Python block below fails the same way: q.append(None) also counts as an
        //   entry, and node.left raises AttributeError: 'NoneType' object has no attribute 'left'.)
        //
        // Why many tests still pass (including both LeetCode examples):
        //   - Every non-empty tree passes (all 23,713 non-empty tree shapes with up to 10
        //     nodes): the root is a real node, and a child is added only after a != null
        //     check, so no null ever gets into the queue (Tests 2 to 7).
        //   - The LeetCode examples (Tests 3 and 4) both have nodes. The empty tree is only in
        //     LeetCode's hidden tests.
        //   The answer goes wrong only when root == null, and then it is a crash, not a
        //   wrong number.
        //
        // THE FIX: add the root only when there is one (the correct solution,
        // Lc104_..._BFS_Iterative):
        //     Queue<TreeNode> q = new ArrayDeque<>();
        //     if(root != null){
        //         q.add(root);
        //     }
        // (or return 0 first: if (root == null) return 0;)
        // An empty tree then leaves the queue empty, the while loop never runs, and level
        // stays 0. Every entry in the queue is a real node again, so node.left is safe.
        // The switch to ArrayDeque is not part of the fix, just the faster queue: it is safe
        // only because of the check, since ArrayDeque throws on add(null). Without the check,
        // ArrayDeque would only move the crash up to q.add(root).
        // Time (fixed version): O(n): each node is added once and polled once.
        // Space: O(w), w = the most nodes on one level: the queue holds at most one level plus
        // part of the next.
        // =================================================================================
        public int maxDepth(TreeNode root) {
            // Original code is kept: Queue<TreeNode> q = new LinkedList<>();
            // Java note: other files in this repo switch a LinkedList queue to ArrayDeque, which
            // is faster. Not here: ArrayDeque rejects null, so with it the crash would move to
            // q.add(root) itself (NullPointerException on add). LinkedList accepts null, which
            // is why the empty tree gets past q.add(root) and crashes later, at node.left.
            Queue<TreeNode> q = new LinkedList<>();
            System.out.println("Queue<TreeNode> q = new LinkedList<>()");
            System.out.println("  queue (front first): " + queueToString(q));
            printTree("whole tree:", root);

            // BUG: no root != null check. For an empty tree, root is null, and LinkedList
            // accepts null, so this puts a null entry in the queue: the queue is not empty,
            // and the loop below polls that null and reads node.left. See THE FIX.
            q.add(root);
            System.out.println("q.add(root)");
            if (root != null) {
                System.out.println("  added node " + root.val + " (the root): level 1 is just this node");
            } else {
                System.out.println("  BUG: root is null, but add still puts it in: the queue now holds one null"
                        + " entry, so it is NOT empty and the loop will run");
            }
            System.out.println("  queue (front first): " + queueToString(q) + ", q.size() = " + q.size());

            // level counts the levels finished so far; the pass that is running handles level + 1.
            int level = 0;
            System.out.println("int level = 0");
            System.out.println("  level = 0 (levels finished so far)");

            System.out.println("while(!q.isEmpty()){");
            System.out.println("  each pass polls every node of one level and adds their children,"
                    + " which make up the next level");
            while(!q.isEmpty()){
                System.out.println("\n=== level = " + level + ", queue (front first): " + queueToString(q) + " ===");
                // Print-only check: does the queue hold exactly the next level?
                if (queueValues(q).size() < q.size()) {
                    System.out.println("  WRONG: the queue holds a null entry, but the tree has no level "
                            + (level + 1) + ": this pass should not run");
                } else {
                    System.out.println("  OK: the queue holds exactly level " + (level + 1) + ": "
                            + levelValues(root, level + 1));
                }

                int size = q.size();
                System.out.println("int size = q.size()");
                System.out.println("  size = " + size + ": the number of entries on level " + (level + 1)
                        + " (children added below belong to level " + (level + 2) + " and are not counted)");

                System.out.println("for(int i = 0; i < size; i++){");
                System.out.println("  each pass polls one node of level " + (level + 1)
                        + " and adds its children to the back of the queue");
                for(int i = 0; i < size; i++){
                    System.out.println("--- i = " + i + ", size = " + size + " ---");
                    // >>> LEVEL ORDER VISIT: the node is taken from the front, after every node added before it <<<
                    TreeNode node = q.poll();
                    System.out.println("TreeNode node = q.poll()");
                    if (node != null) {
                        System.out.println("  took node " + node.val + " from the front (level " + (level + 1) + ")");
                        System.out.println("  queue (front first): " + queueToString(q));
                    } else {
                        System.out.println("  BUG: took null from the front (the null root added at the start)");
                        System.out.println("  queue (front first): " + queueToString(q));
                        System.out.println("  the next line reads node.left, but node is null"
                                + " -> NullPointerException, and the method stops here");
                    }

                    // This line throws when node is null (see the BUG at q.add(root)).
                    if(node.left != null){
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
                    if(node.right != null){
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
                System.out.println("i == size");
                System.out.println("  polled all " + size + " node(s) of level " + (level + 1)
                        + "; the queue now holds level " + (level + 2) + ": " + queueToString(q));

                level++;
                System.out.println("level++");
                System.out.println("  level: " + (level - 1) + " -> " + level);
                System.out.println("  end of pass: level = " + level + ", queue (front first): " + queueToString(q));
            }
            // Print-only: why the while loop ended (only reached when the tree is not empty)
            System.out.println("q.isEmpty()");
            System.out.println("  every node has been polled: the last level added no children");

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
            Queue<TreeNode> q = new LinkedList<>();
            q.add(root);

            int level = 0;
            while(!q.isEmpty()){
                int size = q.size();
                for(int i = 0; i < size; i++){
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
            q.append(root)

            level = 0
            while q:
                size = len(q)
                for i in range(size):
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
        // >>> SUGGESTED ORDER: 1, 2, 3, 4, 5, 6, 7 <<<

        // Test 1. Best test to start with: the smallest failing input, and the only one: the
        // empty tree. q.add(null) leaves one null entry in the queue (BUG), the while loop
        // runs, q.poll() returns null, and node.left throws NullPointerException.
        // Branches reached: the null root added, WRONG (a null entry in the queue), polling
        // null. Not reached: every branch of a real node (OK, left / right child or none,
        // the loop ending normally): all in Test 2.
        // The call is wrapped in try / catch (print-only) so the log ends with the exception's
        // message instead of a stack trace, and the tests after it can still run.
        //
        // (empty tree)
        TreeNode root1 = buildTree();
        System.out.println("Test 1 input:  " + treeToString(root1));
        try {
            System.out.println("Test 1 output: " + solution.maxDepth(root1));
        } catch (NullPointerException e) {
            System.out.println("Test 1 output: NullPointerException: " + e.getMessage());    // NullPointerException  (WRONG: correct is 0)
        }
        System.out.println("-----------------");

        // // Test 2. Every branch of a real node: node 1 has both children, node 2 a left child
        // // only, node 3 a right child only, and 4 and 5 are leaves. PASSES: the root is a real
        // // node, so the queue never holds null (OK on every pass).
        // //
        // //           1
        // //        /     \
        // //     2           3
        // //   /               \
        // //  4                 5
        // TreeNode root2 = buildTree(1, 2, 3, 4, null, null, 5);
        // System.out.println("Test 2 input:  " + treeToString(root2));
        // System.out.println("Test 2 output: " + solution.maxDepth(root2));    // 3  (correct)
        // System.out.println("-----------------");

        // // Test 3. LeetCode Example 1. PASSES: the tree is not empty.
        // //
        // //              3
        // //           /       \
        // //      9               20
        // //                     /   \
        // //                  15      7
        // TreeNode root3 = buildTree(3, 9, 20, null, null, 15, 7);
        // System.out.println("Test 3 input:  " + treeToString(root3));
        // System.out.println("Test 3 output: " + solution.maxDepth(root3));    // 3  (correct)
        // System.out.println("-----------------");

        // // Test 4. LeetCode Example 2. PASSES: one node per level.
        // //
        // //     1
        // //       \
        // //        2
        // TreeNode root4 = buildTree(1, null, 2);
        // System.out.println("Test 4 input:  " + treeToString(root4));
        // System.out.println("Test 4 output: " + solution.maxDepth(root4));    // 2  (correct)
        // System.out.println("-----------------");

        // // Test 5. PASSES: single node, the smallest non-empty tree: one pass polls it and
        // // adds nothing.
        // //
        // //  1
        // TreeNode root5 = buildTree(1);
        // System.out.println("Test 5 input:  " + treeToString(root5));
        // System.out.println("Test 5 output: " + solution.maxDepth(root5));    // 1  (correct)
        // System.out.println("-----------------");

        // // Test 6. PASSES: a chain of left children, one node per level.
        // //
        // //           3
        // //        /
        // //     2
        // //   /
        // //  1
        // TreeNode root6 = buildTree(3, 2, null, 1);
        // System.out.println("Test 6 input:  " + treeToString(root6));
        // System.out.println("Test 6 output: " + solution.maxDepth(root6));    // 3  (correct)
        // System.out.println("-----------------");

        // // Test 7. PASSES: full tree with 3 levels: the last pass polls 4 nodes.
        // //
        // //           1
        // //        /     \
        // //     2           3
        // //   /   \       /   \
        // //  4     5     6     7
        // TreeNode root7 = buildTree(1, 2, 3, 4, 5, 6, 7);
        // System.out.println("Test 7 input:  " + treeToString(root7));
        // System.out.println("Test 7 output: " + solution.maxDepth(root7));    // 3  (correct)
        // System.out.println("-----------------");
    }
}
