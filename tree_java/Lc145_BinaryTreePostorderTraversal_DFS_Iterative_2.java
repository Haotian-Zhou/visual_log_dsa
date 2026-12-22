// Run: java Lc145_BinaryTreePostorderTraversal_DFS_Iterative_2.java

import java.util.*;

public class Lc145_BinaryTreePostorderTraversal_DFS_Iterative_2 {

    // Print-only helper: names a node by its value, or "null" when there is no node,
    // e.g. 4 or null.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String nodeName(TreeNode node) {
        if (node == null) {
            return "null";
        }
        return String.valueOf(node.val);
    }

    // Print-only helper: shows one stack entry as its node's value and its visited flag,
    // e.g. 2 (false) or null (false).
    // It does NOT take part in the solution logic; it only builds text to print.
    // Java note: a record's own toString() would print the TreeNode as an object address
    // (Pair[node=...TreeNode@1b6d3586, visited=false]), so the node is named by its value.
    private static String pairToString(Pair p) {
        return nodeName(p.node()) + " (" + p.visited() + ")";
    }

    // Print-only helper: shows the stack top first, each entry as node (visited),
    // e.g. [2 (false), 3 (false), 1 (true)]. null is a missing child. An empty stack shows as [].
    // It does NOT take part in the solution logic; it only builds text to print.
    // Java note: push adds to the front of a deque, so iterating it gives the top first.
    private static String stackToString(Deque<Pair> stack) {
        List<String> items = new ArrayList<>();
        for (Pair p : stack) {
            items.add(pairToString(p));
        }
        return items.toString();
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

    // One stack entry: a node together with its visited flag, so the two can never get
    // out of step (Lc145_..._DFS_Iterative keeps them in two separate stacks instead).
    // Java note: a record (Java 16+) is a small class whose fields are set once in the
    // constructor: new Pair(node, false) builds one, and current.node() / current.visited()
    // read the fields back (accessors named after the fields, no "get"). Java also writes
    // its equals, hashCode and toString. A record nested in a class is automatically static.
    // Original-code quirk: visited is a Boolean (an object), not a boolean. This is still
    // correct: every Pair is built with the literal true or false, which Java boxes into
    // Boolean.TRUE / Boolean.FALSE, so visited is never null, and if (visited) unboxes it
    // safely. A null Boolean would throw NullPointerException at if (visited).
    // Usual interview form (primitive, no boxing, can never be null):
    //     record Pair(TreeNode node, boolean visited) {}
    //     ...
    //     boolean visited = current.visited();
    record Pair(TreeNode node, Boolean visited) {}

    static class Solution {

        // LeetCode 145. Binary Tree Postorder Traversal
        // Given the root of a binary tree, return the values of its nodes in postorder:
        // the left subtree, then the right subtree, then the node itself.
        //
        // In the comments and the log, "node 4" means the node whose value is 4
        // (every test uses distinct values, so each name points to exactly one node).
        //
        // ======================= TRAVERSAL: DFS, iterative, POSTORDER =======================
        //   Search: Depth-First Search (DFS): follow one path all the way down before
        //           trying the next one.
        //   Style:  iterative: an explicit stack of Pair(node, visited) entries does the job
        //           of the recursion's call stack.
        //   Order:  POSTORDER: a node's value is added only on its second pop
        //           (visited = true), AFTER both of its subtrees.
        //           The right child is pushed before the left child, so the left child is on
        //           top and popped first: the real order is the usual LEFT, RIGHT, NODE.
        //           Test 1 visits (adds) 4, 2, 5, 3, 1.
        //   Does the order matter here? Yes: the problem asks for the values in postorder,
        //           so res must be filled left subtree, right subtree, node.
        //   Compare: ..._DFS_Iterative is the same POSTORDER with the same pushes, but keeps
        //           nodes and flags in two stacks pushed and popped together (stack + visit)
        //           instead of one stack of Pairs; ..._DFS_Recursive is POSTORDER (a call adds
        //           its node after both child calls have returned).
        // ====================================================================================
        //
        // Classic algorithm: Iterative Depth-First Search (DFS), postorder, with an explicit
        // stack of (node, visited) pairs.
        // Main idea: in postorder a node is added only after both of its subtrees, so each
        // node is popped twice:
        //   - the first time (visited = false) it is not added. It goes back on the stack as
        //     Pair(node, true), and then its right child and its left child are pushed on
        //     top of it, each with visited = false.
        //   - the second time (visited = true) both of its subtrees are done, because
        //     everything pushed above it has been popped, so its value is added now.
        // A missing child is pushed as Pair(null, false) and simply skipped when popped
        // (node == null).
        // Every node comes after all the nodes below it, and the root is always last (Test 7).
        // Time: O(n): each node is pushed twice (once with false, once with true) and each
        // missing child once (at most n + 1 nulls), and each pass does O(1) work.
        // Space: O(h), h = the tree's height: for each node on the current path from the root,
        // the stack holds at most that node (true) and its right child, plus the entries just
        // pushed: O(log n) for a balanced tree, O(n) for a chain (Test 8).
        // The result list res itself takes O(n).
        public List<Integer> postorderTraversal(TreeNode root) {
            // Java note: collections hold objects, so the list holds Integer, not int.
            List<Integer> res = new ArrayList<>();
            System.out.println("List<Integer> res = new ArrayList<>()");
            System.out.println("  res starts empty: " + res);

            // Java note: ArrayDeque throws NullPointerException on push(null), and this code
            // does push missing children (null). It still works: what goes on the stack is
            // always a Pair object, never null itself; the null sits inside it as node().
            // (Lc145_..._DFS_Iterative pushes bare nodes, so its stack must be a LinkedList.)
            Deque<Pair> stack = new ArrayDeque<>();
            System.out.println("Deque<Pair> stack = new ArrayDeque<>()");
            System.out.println("  each entry is Pair(node, visited): visited = true when the node's"
                    + " subtrees are already done");
            printTree("whole tree:", root);

            // Original-code quirk: root is pushed even when it is null (an empty tree), and
            // below, missing children are pushed as Pair(null, false) too. This is still
            // correct: a popped null node fails if (node != null), so it is skipped, and it is
            // never pushed again, so the loop still ends. It costs one extra pass per null.
            // Usual interview form (push only real nodes):
            //     if (root != null) {
            //         stack.push(new Pair(root, false));
            //     }
            //     ...
            //     if (node.right != null) {
            //         stack.push(new Pair(node.right, false));
            //     }
            // (and the same for node.left), which makes the node != null check unnecessary.
            stack.push(new Pair(root, false));
            System.out.println("stack.push(new Pair(root, false))");
            if (root != null) {
                System.out.println("  pushed node " + root.val + " (the root) with visited = false:"
                        + " its subtrees are not done yet");
            } else {
                System.out.println("  pushed null (the tree is empty) with visited = false");
            }
            System.out.println("  stack (top first) [node (visited)]: " + stackToString(stack));

            System.out.println("while (!stack.isEmpty()) {");
            System.out.println("  each pass pops one Pair: visited = true -> add its node;"
                    + " visited = false -> push the node back as true, then its right and left children");
            while (!stack.isEmpty()) {
                System.out.println("\n=== stack (top first) [node (visited)]: " + stackToString(stack) + " ===");
                System.out.println("  res = " + res);

                Pair current = stack.pop();
                System.out.println("Pair current = stack.pop()");
                System.out.println("  current = " + pairToString(current) + ", taken off the top");
                System.out.println("  stack (top first) [node (visited)]: " + stackToString(stack));

                TreeNode node = current.node();
                System.out.println("TreeNode node = current.node()");
                System.out.println("  node = " + nodeName(node));

                // Original-code quirk: Boolean, not boolean (see the record Pair above). Still
                // correct: current.visited() is never null. Usual interview form:
                //     boolean visited = current.visited();
                Boolean visited = current.visited();
                System.out.println("Boolean visited = current.visited()");
                System.out.println("  visited = " + visited);

                if (node != null) {
                    System.out.println("node != null");
                    // Java note: if (visited) unboxes the Boolean into a boolean. Safe here,
                    // because visited is never null.
                    if (visited) {
                        System.out.println("visited");
                        System.out.println("  second time node " + node.val + " is popped: everything pushed above"
                                + " it (its left and right subtrees) has been handled");

                        // >>> POSTORDER VISIT: the node is added here, after both of its subtrees <<<
                        res.add(node.val);
                        System.out.println("res.add(node.val)");
                        System.out.println("  added " + node.val + ": its left subtree (if any) and right subtree"
                                + " (if any) are already in res");
                        System.out.println("  res: " + res.subList(0, res.size() - 1) + " -> " + res);
                    } else {
                        System.out.println("!visited");
                        System.out.println("  first time node " + node.val + " is popped: its subtrees are not"
                                + " done yet, so it cannot be added now");
                        printTree("subtree at node = " + node.val + ":", node);

                        // Put the node back underneath, marked true: it is popped again only
                        // after both of its subtrees (pushed above it) are finished.
                        stack.push(new Pair(node, true));
                        System.out.println("stack.push(new Pair(node, true))");
                        System.out.println("  node " + node.val + " goes back on the stack with visited = true:"
                                + " it is added after both of its subtrees");
                        System.out.println("  stack (top first) [node (visited)]: " + stackToString(stack));

                        // !!! RIGHT is pushed FIRST, so LEFT is ON TOP and popped FIRST:
                        // !!! LEFT -> RIGHT -> NODE (usual postorder)
                        stack.push(new Pair(node.right, false));
                        System.out.println("stack.push(new Pair(node.right, false))");
                        if (node.right != null) {
                            System.out.println("  pushed node " + node.right.val + " (node " + node.val
                                    + "'s right child) with visited = false: handled after the left subtree");
                        } else {
                            System.out.println("  pushed null: node " + node.val
                                    + " has no right child (popped and skipped later)");
                        }
                        System.out.println("  stack (top first) [node (visited)]: " + stackToString(stack));

                        stack.push(new Pair(node.left, false));
                        System.out.println("stack.push(new Pair(node.left, false))");
                        if (node.left != null) {
                            System.out.println("  pushed node " + node.left.val + " (node " + node.val
                                    + "'s left child) with visited = false: on top, so it is handled next");
                        } else {
                            System.out.println("  pushed null: node " + node.val
                                    + " has no left child (popped and skipped next pass)");
                        }
                        System.out.println("  stack (top first) [node (visited)]: " + stackToString(stack));
                    }
                } else {
                    // Print-only: why nothing happens this pass. The Pair holding null was
                    // already popped at the top of the pass, so there is nothing left to pop,
                    // add or push.
                    System.out.println("node == null");
                    if (root == null) {
                        System.out.println("  the null root (empty tree) was already popped above:"
                                + " nothing to add or push");
                    } else {
                        System.out.println("  this missing child was already popped above: nothing to add or push");
                    }
                }

                System.out.println("  end of pass: stack (top first) [node (visited)]: "
                        + stackToString(stack) + ", res = " + res);
            }
            // Print-only: why the loop ended
            System.out.println("stack.isEmpty()");
            if (root == null) {
                System.out.println("  the only entry held the null root: the tree is empty, res stays []");
            } else {
                System.out.println("  every entry has been popped: the last pass added the root (" + root.val
                        + "), after all the nodes below it");
            }
            printTree("whole tree (never changed by the traversal):", root);

            System.out.println("return res");
            System.out.println("  postorderTraversal returns res = " + res);
            return res;
        }
    }

    /*
    // Java Solution
    class Solution {
        record Pair(TreeNode node, Boolean visited) {}

        public List<Integer> postorderTraversal(TreeNode root) {
            List<Integer> res = new ArrayList<>();
            Deque<Pair> stack = new ArrayDeque<>();

            stack.push(new Pair(root, false));
            while (!stack.isEmpty()) {
                Pair current = stack.pop();
                TreeNode node = current.node();
                Boolean visited = current.visited();

                if (node != null) {
                    if (visited) {
                        res.add(node.val);
                    } else {
                        stack.push(new Pair(node, true));
                        stack.push(new Pair(node.right, false));
                        stack.push(new Pair(node.left, false));
                    }
                }
            }
            return res;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def postorderTraversal(self, root: Optional[TreeNode]) -> List[int]:
            res = []
            stack = [(root, False)]

            while stack:
                node, visited = stack.pop()

                if node:
                    if visited:
                        res.append(node.val)
                    else:
                        stack.append((node, True))
                        stack.append((node.right, False))
                        stack.append((node.left, False))

            return res
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2, 1, 3, 7, 8, 6, 5, 4 <<<

        // Test 1 hits every branch: node == null (the missing children of 2, 3, 4 and 5),
        // node != null with !visited (each node's first pop) and with visited (each node's
        // second pop); pushes of a real right child (1 -> 3, 3 -> 5) and of null (2, 4, 5),
        // and of a real left child (1 -> 2, 2 -> 4) and of null (3, 4, 5).
        // The empty-tree case (the null root is the only entry) is in Test 5.
        //
        //           1
        //        /     \
        //     2           3
        //   /               \
        //  4                 5
        TreeNode root1 = buildTree(1, 2, 3, 4, null, null, 5);
        System.out.println("Test 1 input:  " + treeToString(root1));
        List<Integer> result1 = solution.postorderTraversal(root1);
        System.out.println("Test 1 output: " + result1);    // [4, 2, 5, 3, 1]
        System.out.println("-----------------");

        // // Test 2. Best test to start with: the smallest tree that shows a node popped twice
        // // (node 1: first with visited = false, last with visited = true), two leaves and the
        // // skipped nulls of their missing children.
        // //
        // //     1
        // //   /   \
        // //  2     3
        // TreeNode root2 = buildTree(1, 2, 3);
        // System.out.println("Test 2 input:  " + treeToString(root2));
        // List<Integer> result2 = solution.postorderTraversal(root2);
        // System.out.println("Test 2 output: " + result2);    // [2, 3, 1]
        // System.out.println("-----------------");

        // // Test 3. LeetCode Example 1. Right child only at node 1, left child only at node 2
        // //
        // //           1
        // //              \
        // //                 2
        // //               /
        // //              3
        // TreeNode root3 = buildTree(1, null, 2, 3);
        // System.out.println("Test 3 input:  " + treeToString(root3));
        // List<Integer> result3 = solution.postorderTraversal(root3);
        // System.out.println("Test 3 output: " + result3);    // [3, 2, 1]
        // System.out.println("-----------------");

        // // Test 4. LeetCode Example 2. A bigger tree with 4 levels
        // //
        // //                       1
        // //                 /           \
        // //           2                       3
        // //        /     \                       \
        // //     4           5                       8
        // //               /   \                   /
        // //              6     7                 9
        // TreeNode root4 = buildTree(1, 2, 3, 4, 5, null, 8, null, null, 6, 7, 9);
        // System.out.println("Test 4 input:  " + treeToString(root4));
        // List<Integer> result4 = solution.postorderTraversal(root4);
        // System.out.println("Test 4 output: " + result4);    // [4, 6, 7, 5, 2, 9, 8, 3, 1]
        // System.out.println("-----------------");

        // // Test 5. LeetCode Example 3. Empty tree: the loop runs once, pops Pair(null, false)
        // // and skips it, so res stays []
        // //
        // // (empty tree)
        // TreeNode root5 = buildTree();
        // System.out.println("Test 5 input:  " + treeToString(root5));
        // List<Integer> result5 = solution.postorderTraversal(root5);
        // System.out.println("Test 5 output: " + result5);    // []
        // System.out.println("-----------------");

        // // Test 6. LeetCode Example 4. Single node: 1 is popped with false, its two null
        // // children are skipped, then 1 is popped with true and added
        // //
        // //  1
        // TreeNode root6 = buildTree(1);
        // System.out.println("Test 6 input:  " + treeToString(root6));
        // List<Integer> result6 = solution.postorderTraversal(root6);
        // System.out.println("Test 6 output: " + result6);    // [1]
        // System.out.println("-----------------");

        // // Test 7. Full tree with 3 levels: every node comes after both of its children,
        // // and the root (1) comes last
        // //
        // //           1
        // //        /     \
        // //     2           3
        // //   /   \       /   \
        // //  4     5     6     7
        // TreeNode root7 = buildTree(1, 2, 3, 4, 5, 6, 7);
        // System.out.println("Test 7 input:  " + treeToString(root7));
        // List<Integer> result7 = solution.postorderTraversal(root7);
        // System.out.println("Test 7 output: " + result7);    // [4, 5, 2, 6, 7, 3, 1]
        // System.out.println("-----------------");

        // // Test 8. A chain of left children: each node waits on the stack (visited = true)
        // // under its left child, so the stack grows with the depth (the O(n) worst case of
        // // the space bound)
        // //
        // //           3
        // //        /
        // //     2
        // //   /
        // //  1
        // TreeNode root8 = buildTree(3, 2, null, 1);
        // System.out.println("Test 8 input:  " + treeToString(root8));
        // List<Integer> result8 = solution.postorderTraversal(root8);
        // System.out.println("Test 8 output: " + result8);    // [1, 2, 3]
        // System.out.println("-----------------");
    }
}
