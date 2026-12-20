// Run: java Lc144_BinaryTreePreorderTraversal_DFS_Iterative.java

import java.util.*;

public class Lc144_BinaryTreePreorderTraversal_DFS_Iterative {

    // Print-only helper: names a node by its value, or "null" when there is no node,
    // e.g. 4 or null.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String nodeName(TreeNode node) {
        if (node == null) {
            return "null";
        }
        return String.valueOf(node.val);
    }

    // Print-only helper: shows the entries on the stack by node value, top of the stack first,
    // with null for a null entry, e.g. [null, 3]. An empty stack shows as [].
    // It does NOT take part in the solution logic; it only builds text to print.
    // Java note: push adds to the front of the deque, so iterating it gives the top first.
    private static String stackToString(Deque<TreeNode> stack) {
        List<String> vals = new ArrayList<>();
        for (TreeNode node : stack) {
            vals.add(nodeName(node));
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

        // LeetCode 144. Binary Tree Preorder Traversal
        // Given the root of a binary tree, return the values of its nodes in preorder:
        // the node itself, then its left subtree, then its right subtree.
        //
        // In the comments and the log, "node 4" means the node whose value is 4
        // (every test uses distinct values, so each name points to exactly one node).
        //
        // Classic algorithm: Iterative Depth-First Search (DFS), preorder, with an explicit stack.
        // Main idea: preorder adds a node as soon as it is reached, then goes left. So cur
        // simply walks down to the left, adding every node on the way, and the only thing to
        // remember is each node's right child, which must wait until the whole left subtree
        // is done. Those right children go on the stack.
        // Each pass of the loop does one of two things:
        //   - cur != null: add cur's value (the node comes first in preorder), push its right
        //     child for later, and move cur to its left child.
        //   - cur == null: the walk to the left has ended, so pop the right child saved most
        //     recently. It belongs to the deepest node whose left subtree is now finished,
        //     which is exactly the subtree that comes next in preorder.
        // The loop runs while there is a subtree to walk (cur != null) or a saved right child
        // left to pop (!stack.isEmpty()).
        // Preorder finishes the whole left subtree before the right one, so it is not the same
        // as level order (Test 7).
        // Time: O(n): each node is added once and pushes exactly one entry (its right child,
        // or null), so there are n pushes and n pops, 2n passes in total.
        // Space: O(h), h = the tree's height: the stack holds at most one saved right child
        // (or null) per node on the current path from the root, so O(log n) for a balanced
        // tree and O(n) for a chain (Test 8). The result list res itself takes O(n).
        public List<Integer> preorderTraversal(TreeNode root) {
            // Java note: collections hold objects, so the list holds Integer, not int.
            List<Integer> res = new ArrayList<>();
            System.out.println("List<Integer> res = new ArrayList<>()");
            System.out.println("  res starts empty: " + res);

            // Original code: Stack<TreeNode> stack = new Stack<>();
            // Java note: Stack is an old class built on Vector (every method synchronized, so
            // slower, and it allows access by index), so Java's docs recommend a Deque for a
            // stack. ArrayDeque would be the usual pick, but it throws NullPointerException on
            // push(null), and this code pushes null (cur.right of a node with no right child).
            // LinkedList also implements Deque, has the same push / pop / isEmpty, and accepts
            // null, so the algorithm runs exactly as before.
            Deque<TreeNode> stack = new LinkedList<>();
            System.out.println("Deque<TreeNode> stack = new LinkedList<>()");
            System.out.println("  stack (top first): " + stackToString(stack)
                    + " (right children saved for later, null for a missing one)");

            TreeNode cur = root;
            System.out.println("TreeNode cur = root");
            if (cur != null) {
                System.out.println("  cur = " + cur.val + " (the next subtree to walk: the whole tree)");
            } else {
                System.out.println("  cur = null (the tree is empty: nothing to walk)");
            }
            printTree("whole tree:", root);

            System.out.println("while (cur != null || !stack.isEmpty()) {");
            System.out.println("  each pass either adds cur, saves its right child and goes left,"
                    + " or (when cur is null) pops the right child saved most recently");
            while (cur != null || !stack.isEmpty()) {
                System.out.println("\n=== cur = " + nodeName(cur) + ", stack (top first): " + stackToString(stack)
                        + " ===");
                System.out.println("  res = " + res);

                // Print-only: why the loop runs this pass. || stops at the first true part.
                System.out.println("cur != null || !stack.isEmpty()");
                if (cur != null) {
                    System.out.println("  cur != null is true (cur = " + cur.val + ": a node to add)");
                    System.out.println("  !stack.isEmpty() is not checked: || stops at the first true part");
                } else {
                    System.out.println("  cur != null is false (cur = null: the walk to the left has ended)");
                    System.out.println("  !stack.isEmpty() is true (top = " + nodeName(stack.peek())
                            + ": a saved entry to pop)");
                }

                if (cur != null) {
                    System.out.println("cur != null");
                    printTree("subtree at cur = " + cur.val + ":", cur);

                    // Preorder: the node itself comes before anything in its subtrees.
                    res.add(cur.val);
                    System.out.println("res.add(cur.val)");
                    System.out.println("  added " + cur.val + " first: nothing in its subtrees comes before it");
                    System.out.println("  res: " + res.subList(0, res.size() - 1) + " -> " + res);

                    // Original-code quirk: cur.right is pushed even when it is null. This is still
                    // correct: a popped null just makes cur null again, so the next pass pops the
                    // next entry, and every null pushed is popped once, so the loop still ends.
                    // It costs one extra pass per missing right child, and it needs a stack that
                    // accepts null (see the Java note on the stack above).
                    // Usual interview form (push only real nodes):
                    //     if (cur.right != null) {
                    //         stack.push(cur.right);
                    //     }
                    // The left child is not saved: cur moves to it right away.
                    stack.push(cur.right);
                    System.out.println("stack.push(cur.right)");
                    if (cur.right != null) {
                        System.out.println("  saved node " + cur.right.val + " (node " + cur.val
                                + "'s right child): its subtree comes after node " + cur.val + "'s whole left subtree");
                    } else {
                        System.out.println("  pushed null: node " + cur.val
                                + " has no right child (popping it later just leads to another pop)");
                    }
                    System.out.println("  stack (top first): " + stackToString(stack));

                    // Print-only: cur's value before it moves down. The solution logic never reads it.
                    int curBefore = cur.val;
                    cur = cur.left;
                    System.out.println("cur = cur.left");
                    if (cur != null) {
                        System.out.println("  cur: " + curBefore + " -> " + cur.val + " (down to node "
                                + curBefore + "'s left child, added next pass)");
                    } else {
                        System.out.println("  cur: " + curBefore + " -> null (node " + curBefore
                                + " has no left child: next pass pops the entry just pushed or an older one)");
                    }
                } else {
                    System.out.println("cur == null");

                    cur = stack.pop();
                    System.out.println("cur = stack.pop()");
                    if (cur != null) {
                        System.out.println("  cur: null -> " + cur.val + " (popped node " + cur.val
                                + ": every subtree before it in preorder is done, so walk its subtree next)");
                    } else if (!stack.isEmpty()) {
                        System.out.println("  cur: null -> null (popped null: it was saved for a node with no right child,"
                                + " so nothing to walk; next pass pops again)");
                    } else {
                        System.out.println("  cur: null -> null (popped null: it was saved for a node with no right child,"
                                + " and the stack is now empty)");
                    }
                    System.out.println("  stack (top first): " + stackToString(stack));
                }

                System.out.println("  end of pass: cur = " + nodeName(cur) + ", stack (top first): "
                        + stackToString(stack) + ", res = " + res);
            }
            // Print-only: why the loop ended.
            // NOT (cur != null || !stack.isEmpty())  ->  cur == null && stack.isEmpty()
            System.out.println("cur == null && stack.isEmpty()");
            if (root == null) {
                System.out.println("  cur == null (cur = root = null: the tree is empty)");
                System.out.println("  stack.isEmpty() is true (nothing was ever pushed): the loop never ran");
            } else {
                // The last node in preorder has no right child (else that child would come after it),
                // so its pushed null is the last entry popped: the loop always ends on a popped null.
                System.out.println("  cur == null (the last pass popped null: the last node added has no right child)");
                System.out.println("  stack.isEmpty() is true (every saved right child has been popped)");
            }
            printTree("whole tree (never changed by the traversal):", root);

            System.out.println("return res");
            System.out.println("  preorderTraversal returns res = " + res);
            return res;
        }
    }

    /*
    // Java Solution
    class Solution {
        public List<Integer> preorderTraversal(TreeNode root) {
            List<Integer> res = new ArrayList<>();
            Deque<TreeNode> stack = new LinkedList<>();
            TreeNode cur = root;

            while (cur != null || !stack.isEmpty()) {
                if (cur != null) {
                    res.add(cur.val);
                    stack.push(cur.right);
                    cur = cur.left;
                } else {
                    cur = stack.pop();
                }
            }

            return res;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def preorderTraversal(self, root: Optional[TreeNode]) -> List[int]:
            res = []
            stack = []
            cur = root

            while cur or stack:
                if cur:
                    res.append(cur.val)
                    stack.append(cur.right)
                    cur = cur.left
                else:
                    cur = stack.pop()

            return res
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2, 1, 3, 7, 8, 6, 5, 4 <<<

        // // Test 1 hits every branch: cur != null (|| stops there) and cur == null with entries
        // // left on the stack; stack.push(cur.right) with a node (1 -> 3, 3 -> 5) and with null
        // // (after 2, 4 and 5); cur = cur.left to a child (1 -> 2, 2 -> 4) and to null (from 4,
        // // 3 and 5); stack.pop() giving a node (3, 5), null with entries still left (the nulls
        // // of 4 and 2), and null that empties the stack (the null of 5, the last pass).
        // // The loop's "never ran" exit (empty tree) is in Test 5.
        // TreeNode root1 = buildTree(1, 2, 3, 4, null, null, 5);
        // System.out.println("Test 1 input:  " + treeToString(root1));
        // List<Integer> result1 = solution.preorderTraversal(root1);
        // System.out.println("Test 1 output: " + result1);    // [1, 2, 4, 3, 5]
        // System.out.println("-----------------");

        // // Test 2. Best test to start with: the smallest tree that shows both branches and
        // // both kinds of push: 1 is added and saves 3, 2 is added and saves null, then the
        // // null of 2 is popped, then 3 is popped and added.
        // TreeNode root2 = buildTree(1, 2, 3);
        // System.out.println("Test 2 input:  " + treeToString(root2));
        // List<Integer> result2 = solution.preorderTraversal(root2);
        // System.out.println("Test 2 output: " + result2);    // [1, 2, 3]
        // System.out.println("-----------------");

        // // Test 3. LeetCode Example 1. Node 1 has no left child, so its saved right child 2
        // // is popped at once
        // TreeNode root3 = buildTree(1, null, 2, 3);
        // System.out.println("Test 3 input:  " + treeToString(root3));
        // List<Integer> result3 = solution.preorderTraversal(root3);
        // System.out.println("Test 3 output: " + result3);    // [1, 2, 3]
        // System.out.println("-----------------");

        // // Test 4. LeetCode Example 2. A bigger tree with 4 levels
        // TreeNode root4 = buildTree(1, 2, 3, 4, 5, null, 8, null, null, 6, 7, 9);
        // System.out.println("Test 4 input:  " + treeToString(root4));
        // List<Integer> result4 = solution.preorderTraversal(root4);
        // System.out.println("Test 4 output: " + result4);    // [1, 2, 4, 5, 6, 7, 3, 8, 9]
        // System.out.println("-----------------");

        // // Test 5. LeetCode Example 3. Empty tree: cur = root = null and the stack is empty,
        // // so the loop never runs and res stays []
        // TreeNode root5 = buildTree();
        // System.out.println("Test 5 input:  " + treeToString(root5));
        // List<Integer> result5 = solution.preorderTraversal(root5);
        // System.out.println("Test 5 output: " + result5);    // []
        // System.out.println("-----------------");

        // // Test 6. LeetCode Example 4. Single node: 1 is added and saves null, then the
        // // null is popped and the stack is empty
        // TreeNode root6 = buildTree(1);
        // System.out.println("Test 6 input:  " + treeToString(root6));
        // List<Integer> result6 = solution.preorderTraversal(root6);
        // System.out.println("Test 6 output: " + result6);    // [1]
        // System.out.println("-----------------");

        // Test 7. Full tree with 3 levels: preorder finishes the whole left subtree (2, 4, 5)
        // before it pops 3, so it is not level order [1, 2, 3, 4, 5, 6, 7]
        TreeNode root7 = buildTree(1, 2, 3, 4, 5, 6, 7);
        System.out.println("Test 7 input:  " + treeToString(root7));
        List<Integer> result7 = solution.preorderTraversal(root7);
        System.out.println("Test 7 output: " + result7);    // [1, 2, 4, 5, 3, 6, 7]
        System.out.println("-----------------");

        // // Test 8. A chain of left children: every node pushes null, so the stack ends up
        // // holding 3 nulls, one per node (the O(n) worst case of the space bound)
        // TreeNode root8 = buildTree(3, 2, null, 1);
        // System.out.println("Test 8 input:  " + treeToString(root8));
        // List<Integer> result8 = solution.preorderTraversal(root8);
        // System.out.println("Test 8 output: " + result8);    // [3, 2, 1]
        // System.out.println("-----------------");
    }
}
