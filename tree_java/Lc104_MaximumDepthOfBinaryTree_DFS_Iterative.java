// Run: java Lc104_MaximumDepthOfBinaryTree_DFS_Iterative.java

import java.util.*;

public class Lc104_MaximumDepthOfBinaryTree_DFS_Iterative {

    // Print-only helper: names a node by its value, or "null" when there is no node,
    // e.g. 4 or null.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String nodeName(TreeNode node) {
        if (node == null) {
            return "null";
        }
        return String.valueOf(node.val);
    }

    // Print-only helper: shows one (node, depth) pair by node value, e.g. (4, 3), or
    // (null, 3) for a missing child.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String pairText(TreeNode node, int depth) {
        return "(" + nodeName(node) + ", " + depth + ")";
    }

    // Print-only helper: shows the stack of (node, depth) pairs, top of the stack first,
    // e.g. [(3, 2), (2, 2)]. An empty stack shows as [].
    // It does NOT take part in the solution logic; it only builds text to print.
    // Java note: push adds to the front of an ArrayDeque, so iterating it gives the top first.
    private static String stackToString(Deque<Pair> stack) {
        List<String> items = new ArrayList<>();
        for (Pair p : stack) {
            items.add(pairText(p.node(), p.depth()));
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

    // A (node, depth) pair for the stack: node, and the depth it is on (the root is on depth 1).
    // A record is a one-line class that only holds values: Java writes the constructor
    // new Pair(node, depth), the read methods node() and depth(), and equals / hashCode /
    // toString for it. node may be null (a missing child).
    // Java note: records are standard Java 16+. The original code used javafx.util.Pair
    // (Pair<TreeNode, Integer>, read with getKey() / getValue()), which only LeetCode's Java
    // judge provides; it is the alternative to this record. The record names its fields and
    // keeps depth a primitive int, so there is no boxing.
    record Pair(TreeNode node, int depth) {}

    static class Solution {
        // LeetCode 104. Maximum Depth of Binary Tree
        // Given the root of a binary tree, return its maximum depth: the number of nodes on
        // the longest path from the root down to a leaf.
        //
        // In the comments and the log, "node 4" means the node whose value is 4
        // (every test uses distinct values, so each name points to exactly one node).
        // A pair is written (node, depth), e.g. (4, 3) is node 4 on depth 3, and (null, 3) a
        // missing child that would be on depth 3.
        //
        // ========= TRAVERSAL: DFS, iterative, PREORDER (MIRRORED: NODE, RIGHT, LEFT) =========
        //   Search: Depth-First Search (DFS): follow one path all the way down before
        //           trying the next one.
        //   Style:  iterative: an explicit stack of (node, depth) pairs does the job of
        //           the recursion's call stack.
        //   Order:  PREORDER: a node is handled (res = max(res, depth)) as soon as it is
        //           popped, BEFORE any node below it.
        //
        //   !!! MIRRORED PREORDER: NODE -> RIGHT SUBTREE -> LEFT SUBTREE !!!
        //   !!! NOT THE USUAL PREORDER (NODE -> LEFT -> RIGHT)            !!!
        //   A stack is LAST IN, FIRST OUT:
        //       stack.push(new Pair(node.left,  depth + 1));   // pushed FIRST -> sits UNDER
        //       stack.push(new Pair(node.right, depth + 1));   // pushed LAST  -> ON TOP -> popped NEXT
        //   So the right child is popped first, and its whole subtree is finished (its children
        //   go on top) before the left child, still waiting underneath, is popped.
        //   Test 1 [1,2,3,4,null,null,5]:      1
        //                                    /   \
        //                                   2     3
        //                                  /       \
        //                                 4         5
        //       THIS CODE (mirrored preorder): 1, 3, 5, 2, 4
        //       USUAL PREORDER:                1, 2, 4, 3, 5
        //   USUAL PREORDER ALTERNATIVE: swap the two pushes, so the LEFT child is on top:
        //       stack.push(new Pair(node.right, depth + 1));   // pushed FIRST -> sits UNDER
        //       stack.push(new Pair(node.left,  depth + 1));   // pushed LAST  -> ON TOP -> popped NEXT
        //   RULE: push the child you want visited FIRST, LAST.
        //   Side note: node, right, left read backwards is left, right, node = POSTORDER. One
        //   common iterative postorder does this mirrored preorder, then reverses the result.
        //   !!! ======================================================================== !!!
        //
        //   Does the order matter here? No: res is a max over all nodes and every node is
        //           popped exactly once, so any visit order gives the same answer.
        //   Compare: ..._DFS_Recursive is POSTORDER (a node needs its children's depths
        //           first); ..._BFS_Iterative is LEVEL ORDER (one whole level per pass).
        // ==========================================================================
        //
        // Classic algorithm: Iterative Depth-First Search (DFS), preorder, with an explicit stack
        // of (node, depth) pairs.
        // Main idea: instead of asking each subtree for its depth (the recursive version), every
        // node carries its own depth with it on the stack: the root has depth 1, and a child has
        // its parent's depth + 1. res keeps the largest depth seen so far, so once every node
        // has been popped, res is the depth of the deepest node: the maximum depth.
        // Each pass pops one pair:
        //   - a real node: res = max(res, depth), then push both children with depth + 1,
        //   - null (a missing child): skip it.
        // Time: O(n): each node is pushed and popped once, plus one pair per missing child
        // (at most n + 1 of them), each in O(1).
        // Space: O(h), h = the tree's height: the stack holds the pairs waiting on the path
        // from the root (at most about one waiting left child per level, plus the two just
        // pushed): O(log n) for a balanced tree, O(n) for a chain of right children (Test 9).
        public int maxDepth(TreeNode root) {
            // Original code: Stack<Pair<TreeNode, Integer>> stack = new Stack<>();
            // (javafx's generic Pair<TreeNode, Integer> became the record Pair, which takes no <...>.)
            // Java note: Stack is an old class built on Vector (every method synchronized, so
            // slower, and it allows access by index), so Java's docs recommend Deque /
            // ArrayDeque for a stack: push, pop and isEmpty work the same. ArrayDeque rejects
            // null, which is fine here: the stack holds Pair objects, never null (only the node
            // inside a pair can be null).
            Deque<Pair> stack = new ArrayDeque<>();
            System.out.println("Deque<Pair> stack = new ArrayDeque<>()");
            System.out.println("  stack (top first): " + stackToString(stack) + " (pairs of (node, depth))");
            printTree("whole tree:", root);

            // Original-code quirk: the root is pushed even when it is null (an empty tree), and
            // below, missing children are pushed as (null, depth + 1) too. This is still correct:
            // a popped null fails if (node != null) and is skipped, and it is never pushed again,
            // so the loop still ends. It costs one extra pass per null.
            // Usual interview form (push only real nodes):
            //     if (root == null) {
            //         return 0;
            //     }
            //     stack.push(new Pair(root, 1));
            //     ...
            //     if (node.left != null) {
            //         stack.push(new Pair(node.left, depth + 1));
            //     }
            // (and the same for node.right), which makes the node != null check unnecessary.
            // Original code: stack.push(new Pair<>(root, 1));
            // With the record, as one line: stack.push(new Pair(root, 1));
            Pair rootPair = new Pair(root, 1);
            stack.push(rootPair);
            System.out.println("stack.push(new Pair(root, 1))");
            if (root != null) {
                System.out.println("  pushed " + pairText(root, 1) + ": the root is on depth 1");
            } else {
                System.out.println("  pushed " + pairText(root, 1) + ": the tree is empty, this pair is popped and skipped");
            }
            System.out.println("  stack (top first): " + stackToString(stack));

            int res = 0;
            System.out.println("int res = 0");
            System.out.println("  res = 0 (the deepest depth seen so far: none yet)");

            System.out.println("while (!stack.isEmpty()) {");
            System.out.println("  each pass pops one (node, depth) pair: a real node updates res and pushes its"
                    + " two children with depth + 1; a null is skipped");
            while (!stack.isEmpty()) {
                System.out.println("\n=== res = " + res + ", stack (top first): " + stackToString(stack) + " ===");

                // Original code: Pair<TreeNode, Integer> current = stack.pop();
                Pair current = stack.pop();
                // Original code: TreeNode node = current.getKey();
                TreeNode node = current.node();
                // Original code: int depth = current.getValue();
                // Java note: the record's depth is already a primitive int, so nothing is unboxed
                // (javafx's getValue() returned an Integer object that Java had to unbox).
                int depth = current.depth();
                System.out.println("Pair current = stack.pop()");
                System.out.println("TreeNode node = current.node()");
                System.out.println("int depth = current.depth()");
                System.out.println("  current = " + pairText(node, depth) + ": node = " + nodeName(node)
                        + ", depth = " + depth);
                System.out.println("  stack (top first): " + stackToString(stack));

                if (node != null) {
                    System.out.println("node != null");

                    // >>> PREORDER VISIT: the node is handled here, before any node below it <<<
                    // res keeps the deepest depth seen so far.
                    // Print-only: res before the update. The solution logic never reads it.
                    int resBefore = res;
                    res = Math.max(res, depth);
                    System.out.println("res = Math.max(res, depth)");
                    System.out.println("  Math.max(" + resBefore + ", " + depth + ") = " + res);
                    if (depth > resBefore) {
                        System.out.println("  res: " + resBefore + " -> " + res + " (node " + node.val + " on depth "
                                + depth + " is the deepest node so far)");
                    } else if (depth == resBefore) {
                        System.out.println("  res stays " + res + " (node " + node.val + " on depth " + depth
                                + " is as deep as the deepest so far)");
                    } else {
                        System.out.println("  res stays " + res + " (node " + node.val + " on depth " + depth
                                + " is not as deep as the deepest so far)");
                    }

                    // Both children go one level deeper.
                    // !!! MIRRORED PREORDER: LEFT is pushed FIRST, RIGHT is pushed LAST, so RIGHT is
                    // !!! ON TOP and popped FIRST: the visit order is NODE -> RIGHT -> LEFT.
                    // !!! USUAL PREORDER (NODE -> LEFT -> RIGHT): swap these two pushes (right first,
                    // !!! then left). Either order gives the same max depth (see TRAVERSAL above).
                    // Original code: stack.push(new Pair<>(node.left, depth + 1));
                    // With the record, as one line: stack.push(new Pair(node.left, depth + 1));
                    Pair leftPair = new Pair(node.left, depth + 1);
                    stack.push(leftPair);
                    System.out.println("stack.push(new Pair(node.left, depth + 1))");
                    if (node.left != null) {
                        System.out.println("  pushed " + pairText(node.left, depth + 1) + ": node " + node.val
                                + "'s left child, one level deeper");
                    } else {
                        System.out.println("  pushed " + pairText(node.left, depth + 1) + ": node " + node.val
                                + " has no left child (popped and skipped later)");
                    }
                    System.out.println("  stack (top first): " + stackToString(stack));

                    // Original code: stack.push(new Pair<>(node.right, depth + 1));
                    // With the record, as one line: stack.push(new Pair(node.right, depth + 1));
                    Pair rightPair = new Pair(node.right, depth + 1);
                    stack.push(rightPair);
                    System.out.println("stack.push(new Pair(node.right, depth + 1))");
                    if (node.right != null) {
                        System.out.println("  pushed " + pairText(node.right, depth + 1) + ": node " + node.val
                                + "'s right child, one level deeper (on top: popped next)");
                    } else {
                        System.out.println("  pushed " + pairText(node.right, depth + 1) + ": node " + node.val
                                + " has no right child (on top: popped and skipped next)");
                    }
                    System.out.println("  stack (top first): " + stackToString(stack));
                } else {
                    // Print-only: why nothing happens this pass. The null was already popped at
                    // the top of the pass, so there is nothing left to pop, update or push.
                    System.out.println("node == null");
                    if (root == null) {
                        System.out.println("  the null root (empty tree) was already popped above:"
                                + " nothing to update or push");
                    } else {
                        System.out.println("  this missing child was already popped above: nothing to update or push");
                    }
                }

                System.out.println("  end of pass: res = " + res + ", stack (top first): " + stackToString(stack));
            }
            // Print-only: why the loop ended
            System.out.println("stack.isEmpty()");
            if (root == null) {
                System.out.println("  the only pair was (null, 1): the tree is empty, res stays 0");
            } else {
                System.out.println("  every pair has been popped: every node's depth has been compared with res");
            }
            printTree("whole tree (never changed by the traversal):", root);

            System.out.println("return res");
            System.out.println("  maxDepth returns res = " + res + " (the depth of the deepest node)");
            return res;
        }
    }

    /*
    // Java Solution
    record Pair(TreeNode node, int depth) {}

    class Solution {
        public int maxDepth(TreeNode root) {
            Deque<Pair> stack = new ArrayDeque<>();
            stack.push(new Pair(root, 1));
            int res = 0;

            while (!stack.isEmpty()) {
                Pair current = stack.pop();
                TreeNode node = current.node();
                int depth = current.depth();

                if (node != null) {
                    res = Math.max(res, depth);
                    stack.push(new Pair(node.left, depth + 1));
                    stack.push(new Pair(node.right, depth + 1));
                }
            }
            return res;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def maxDepth(self, root: Optional[TreeNode]) -> int:
            stack = [[root, 1]]
            res = 0

            while stack:
                node, depth = stack.pop()

                if node:
                    res = max(res, depth)
                    stack.append([node.left, depth + 1])
                    stack.append([node.right, depth + 1])
            return res
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2, 1, 3, 4, 8, 7, 9, 6, 5 <<<

        // // Test 1 hits every branch: node != null and node == null (the missing children), res
        // // growing (nodes 1, 3, 5), staying because the node is not as deep (node 2: depth 2 < 3)
        // // and staying because it is as deep (node 4: depth 3 == 3); pushes of a real left child
        // // (1 -> 2, 2 -> 4) and of null (3, 4, 5), of a real right child (1 -> 3, 3 -> 5) and of
        // // null (2, 4, 5).
        // // The empty-tree case (the null root is the only pair) is in Test 5.
        // //
        // //           1
        // //        /     \
        // //     2           3
        // //   /               \
        // //  4                 5
        // TreeNode root1 = buildTree(1, 2, 3, 4, null, null, 5);
        // System.out.println("Test 1 input:  " + treeToString(root1));
        // System.out.println("Test 1 output: " + solution.maxDepth(root1));    // 3
        // System.out.println("-----------------");

        // Test 2. Best test to start with: a small tree where the right side is popped first
        // (res goes 1 -> 2 at node 3), res then stays at node 2 (as deep), and grows to 3
        // only when the deeper left node 4 is popped last.
        //
        //           1
        //        /     \
        //     2           3
        //   /
        //  4
        TreeNode root2 = buildTree(1, 2, 3, 4);
        System.out.println("Test 2 input:  " + treeToString(root2));
        System.out.println("Test 2 output: " + solution.maxDepth(root2));    // 3
        System.out.println("-----------------");

        // // Test 3. LeetCode Example 1. The right side (node 20) is popped first and holds
        // // the deepest nodes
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

        // // Test 4. LeetCode Example 2. Right child only: the left null is pushed and waits
        // // at the bottom of the stack until the end
        // //
        // //     1
        // //       \
        // //        2
        // TreeNode root4 = buildTree(1, null, 2);
        // System.out.println("Test 4 input:  " + treeToString(root4));
        // System.out.println("Test 4 output: " + solution.maxDepth(root4));    // 2
        // System.out.println("-----------------");

        // // Test 5. Empty tree (LeetCode allows 0 nodes): (null, 1) is the only pair, it is
        // // popped and skipped, and res stays 0
        // //
        // // (empty tree)
        // TreeNode root5 = buildTree();
        // System.out.println("Test 5 input:  " + treeToString(root5));
        // System.out.println("Test 5 output: " + solution.maxDepth(root5));    // 0
        // System.out.println("-----------------");

        // // Test 6. Single node: res 0 -> 1, then its two null children are skipped
        // //
        // //  1
        // TreeNode root6 = buildTree(1);
        // System.out.println("Test 6 input:  " + treeToString(root6));
        // System.out.println("Test 6 output: " + solution.maxDepth(root6));    // 1
        // System.out.println("-----------------");

        // // Test 7. A chain of left children: each node's null right child is pushed on top and
        // // popped at once, so the stack never holds more than 2 pairs here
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

        // // Test 8. Full tree with 3 levels: res reaches 3 at the first leaf (node 7), and every
        // // other node is as deep or less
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

        // // Test 9. A chain of right children: each node's null LEFT child waits under the
        // // right child, so the stack grows by one pair per level, up to 4 pairs (the O(h)
        // // worst case of the space bound)
        // //
        // //           1
        // //              \
        // //                 2
        // //                   \
        // //                    3
        // TreeNode root9 = buildTree(1, null, 2, null, 3);
        // System.out.println("Test 9 input:  " + treeToString(root9));
        // System.out.println("Test 9 output: " + solution.maxDepth(root9));    // 3
        // System.out.println("-----------------");
    }
}
