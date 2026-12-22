// Run: java Lc235_LowestCommonAncestorOfABinarySearchTree_DFS_Iterative.java

import java.util.*;

public class Lc235_LowestCommonAncestorOfABinarySearchTree_DFS_Iterative {

    // Print-only helper: names a node by its value, or "null" when there is no node,
    // e.g. 4 or null.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String nodeName(TreeNode node) {
        if (node == null) {
            return "null";
        }
        return String.valueOf(node.val);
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

    // Input helper: returns the node with value val in the tree below node, or null if there
    // is none, e.g. findNode(root, 4). The tests use it to pass p and q as nodes of the tree,
    // as LeetCode does. It checks every node (it does not use the BST order), so it shares
    // no logic with the solution.
    private static TreeNode findNode(TreeNode node, int val) {
        if (node == null) {
            return null;
        }
        if (node.val == val) {
            return node;
        }
        TreeNode inLeft = findNode(node.left, val);
        if (inLeft != null) {
            return inLeft;
        }
        return findNode(node.right, val);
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

        // LeetCode 235. Lowest Common Ancestor of a Binary Search Tree
        // Given a binary search tree (BST) and two of its nodes p and q, return their lowest
        // common ancestor (LCA): the lowest node that has both p and q in its subtree
        // (a node counts as part of its own subtree, so p itself can be the answer).
        //
        // In the comments and the log, "node 4" means the node whose value is 4
        // (every test uses distinct values, so each name points to exactly one node).
        //
        // ================= TRAVERSAL: DFS, iterative (ONE PATH DOWN, NO STACK) =================
        //   Search: Depth-First Search (DFS) in its simplest form: follow one path down from
        //           the root, and never come back up. The BST order says which side holds
        //           both p and q, so the other side is skipped entirely.
        //   Style:  iterative: a single pointer cur. No stack is needed, because the walk
        //           never backtracks: there is nothing to come back to.
        //   Path:   no PREORDER / INORDER / POSTORDER here: each node on the path is visited
        //           once, top to bottom, and its value decides the next step (left, right, or
        //           stop). Test 1 visits 6, 2, 4.
        //   Does the order matter here? Yes: the path is the answer's search. Going to the
        //           wrong side would walk away from p and q, since nothing on that side holds
        //           them.
        // ========================================================================================
        //
        // Classic algorithm: walk down a Binary Search Tree (BST), like binary search on a
        // sorted array: each step drops one whole subtree.
        // BST rule: every value in a node's left subtree is SMALLER than the node's value, and
        // every value in its right subtree is BIGGER. So p.val alone says which side of cur p
        // is on (all values are unique).
        // Main idea: start at the root, which is an ancestor of every node. While p and q are
        // both on the same side of cur, that child is also a common ancestor and is lower,
        // so move there. The first node where they are NOT on the same side (they split to
        // different sides, or one of them is cur itself) is the lowest common ancestor:
        // below it, every subtree holds at most one of p and q.
        // Time: O(h), h = the tree's height: each pass moves one level down. O(log n) for a
        // balanced tree, O(n) for a chain.
        // Space: O(1): only the pointer cur (the recursive version would use O(h) call stack).
        public TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {
            System.out.println("p.val = " + p.val + ", q.val = " + q.val);
            printTree("whole tree:", root);

            TreeNode cur = root;
            System.out.println("TreeNode cur = root");
            System.out.println("  cur = " + nodeName(cur) + " (the root: an ancestor of every node)");

            System.out.println("while (cur != null) {");
            System.out.println("  each pass compares p and q with cur: both bigger -> go right,"
                    + " both smaller -> go left, otherwise cur is the answer");
            while (cur != null) {
                System.out.println("\n=== cur = " + cur.val + " ===");
                printTree("subtree at cur = " + cur.val + ":", cur);
                System.out.println("  p.val = " + p.val + ", q.val = " + q.val + ", cur.val = " + cur.val);

                // > and < (not >= and <=) matter when p or q IS cur:
                //  - p.val == cur.val always means p is cur: all values in a BST are unique.
                //  - Then both checks are false, and the else returns cur, which is right: the
                //    other node is below cur, so cur is the lowest node holding both.
                //  - With >= and <=, Test 3 (p = 2, q = 4) would move from node 2 (2 >= 2 and
                //    4 >= 2) on to 4, then 3, and return node 3 (wrong: the answer is 2).
                if (p.val > cur.val && q.val > cur.val) {
                    System.out.println("p.val > cur.val && q.val > cur.val");
                    System.out.println("  p.val = " + p.val + " > cur.val = " + cur.val + " (p is on cur's right side)");
                    System.out.println("  q.val = " + q.val + " > cur.val = " + cur.val + " (q is on cur's right side)");
                    System.out.println("  both are on the right: node " + cur.val
                            + "'s right child is also a common ancestor, and lower");

                    // Print-only: cur's value before it moves down. The solution logic never reads it.
                    int curBefore = cur.val;
                    cur = cur.right;
                    System.out.println("cur = cur.right");
                    if (cur != null) {
                        System.out.println("  cur: " + curBefore + " -> " + cur.val
                                + " (the left subtree of node " + curBefore + " is skipped: it holds neither p nor q)");
                    } else {
                        System.out.println("  cur: " + curBefore + " -> null (node " + curBefore
                                + " has no right child: p and q are not in this tree)");
                    }
                } else if (p.val < cur.val && q.val < cur.val) {
                    // Print-only: the if above was false. p alone decides it: p is smaller than cur here.
                    System.out.println("NOT (p.val > cur.val && q.val > cur.val)");
                    System.out.println("  not both bigger than " + cur.val + ": p.val = " + p.val + " is not");
                    System.out.println("p.val < cur.val && q.val < cur.val");
                    System.out.println("  p.val = " + p.val + " < cur.val = " + cur.val + " (p is on cur's left side)");
                    System.out.println("  q.val = " + q.val + " < cur.val = " + cur.val + " (q is on cur's left side)");
                    System.out.println("  both are on the left: node " + cur.val
                            + "'s left child is also a common ancestor, and lower");

                    // Print-only: cur's value before it moves down. The solution logic never reads it.
                    int curBefore = cur.val;
                    cur = cur.left;
                    System.out.println("cur = cur.left");
                    if (cur != null) {
                        System.out.println("  cur: " + curBefore + " -> " + cur.val
                                + " (the right subtree of node " + curBefore + " is skipped: it holds neither p nor q)");
                    } else {
                        System.out.println("  cur: " + curBefore + " -> null (node " + curBefore
                                + " has no left child: p and q are not in this tree)");
                    }
                } else {
                    // Both checks above were false:
                    //   NOT (p.val > cur.val && q.val > cur.val)  ->  not both on cur's right side
                    //   NOT (p.val < cur.val && q.val < cur.val)  ->  not both on cur's left side
                    // Together: p and q are NOT both on the same side of cur. With unique values
                    // and p != q, that happens in three situations:
                    //   1. They split: one is smaller than cur.val and the other bigger
                    //      (Test 1 at node 4: 3 < 4 < 5). p and q are in different subtrees of
                    //      cur, so no node below cur has both: cur is the lowest.
                    //   2. p.val == cur.val (Test 3: p = 2 at node 2): p is cur itself, and q
                    //      is below it. A node counts as its own descendant, so cur is the LCA.
                    //   3. q.val == cur.val (Test 4: q = 2 at node 2): the same with q.
                    // In all three, cur is the lowest node with both p and q in its subtree.
                    // Print-only: each check that was false, and the value that made it false
                    System.out.println("NOT (p.val > cur.val && q.val > cur.val)");
                    if (p.val <= cur.val) {
                        System.out.println("  not both bigger than " + cur.val + ": p.val = " + p.val + " is not");
                    } else {
                        System.out.println("  not both bigger than " + cur.val + ": q.val = " + q.val + " is not");
                    }
                    System.out.println("NOT (p.val < cur.val && q.val < cur.val)");
                    if (p.val >= cur.val) {
                        System.out.println("  not both smaller than " + cur.val + ": p.val = " + p.val + " is not");
                    } else {
                        System.out.println("  not both smaller than " + cur.val + ": q.val = " + q.val + " is not");
                    }
                    System.out.println("so p and q are NOT both on the same side of node " + cur.val);
                    if (p.val == cur.val) {
                        System.out.println("  p.val == cur.val = " + cur.val + ": p is node " + cur.val
                                + " itself, and q = " + q.val + " is below it");
                        System.out.println("  -> node " + cur.val + " is the LCA (a node counts as its own descendant)");
                    } else if (q.val == cur.val) {
                        System.out.println("  q.val == cur.val = " + cur.val + ": q is node " + cur.val
                                + " itself, and p = " + p.val + " is below it");
                        System.out.println("  -> node " + cur.val + " is the LCA (a node counts as its own descendant)");
                    } else if (p.val < cur.val) {
                        System.out.println("  p.val = " + p.val + " < cur.val = " + cur.val + " < q.val = " + q.val
                                + ": p is on cur's left side, q on its right");
                        System.out.println("  -> they split here: no node below " + cur.val
                                + " has both, so node " + cur.val + " is the LCA");
                    } else {
                        System.out.println("  q.val = " + q.val + " < cur.val = " + cur.val + " < p.val = " + p.val
                                + ": q is on cur's left side, p on its right");
                        System.out.println("  -> they split here: no node below " + cur.val
                                + " has both, so node " + cur.val + " is the LCA");
                    }
                    printTree("whole tree (never changed by the search):", root);
                    System.out.println("return cur");
                    System.out.println("  lowestCommonAncestor returns node " + cur.val);
                    return cur;
                }
                System.out.println("  end of pass: cur = " + nodeName(cur));
            }
            // Print-only: why the loop ended
            System.out.println("cur == null");
            System.out.println("  walked off the bottom of the tree without finding a node where p and q"
                    + " are not on the same side");

            // Only reached when p or q is not in the tree, which LeetCode's constraints rule
            // out (Test 8). Java still needs a return statement after the loop.
            printTree("whole tree (never changed by the search):", root);
            System.out.println("return null");
            System.out.println("  lowestCommonAncestor returns null: p or q is not in the tree"
                    + " (outside LeetCode's constraints)");
            return null;
        }
    }

    /*
    // Java Solution
    class Solution {
        public TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {
            TreeNode cur = root;

            while (cur != null) {
                if (p.val > cur.val && q.val > cur.val) {
                    cur = cur.right;
                } else if (p.val < cur.val && q.val < cur.val) {
                    cur = cur.left;
                } else {
                    return cur;
                }
            }
            return null;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def lowestCommonAncestor(self, root: 'TreeNode', p: 'TreeNode', q: 'TreeNode') -> 'TreeNode':
            cur = root

            while cur:
                if p.val > cur.val and q.val > cur.val:
                    cur = cur.right
                elif p.val < cur.val and q.val < cur.val:
                    cur = cur.left
                else:
                    return cur
            return None
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2, 3 (p is the answer itself), 4 (q is the answer itself), 1, 5, 6, 7, 8 <<<

        // Test 1 hits every branch: both on the left at node 6 (the if is false at its first
        // part, 3 > 6), both on the right at node 2, then a split at node 4 (3 < 4 < 5).
        // Not reached: p or q being cur itself (Tests 3, 4 and 5), and the loop ending with
        // cur == null (Test 8, outside LeetCode's constraints). The loop ends in one way per
        // run, so no single test reaches both.
        //
        //                       6
        //                 /           \
        //           2                       8
        //        /     \                 /     \
        //     0           4           7           9
        //               /   \
        //              3     5
        TreeNode root1 = buildTree(6, 2, 8, 0, 4, 7, 9, null, null, 3, 5);
        TreeNode p1 = findNode(root1, 3);
        TreeNode q1 = findNode(root1, 5);
        System.out.println("Test 1 input:  root = " + treeToString(root1) + ", p = 3, q = 5");
        TreeNode result1 = solution.lowestCommonAncestor(root1, p1, q1);
        System.out.println("Test 1 output: " + nodeName(result1));    // 4
        System.out.println("-----------------");

        // // Test 2. LeetCode Example 1. The smallest run: p = 2 is left of the root and q = 8
        // // right of it, so they split at once and the root is the answer.
        // //
        // //                       6
        // //                 /           \
        // //           2                       8
        // //        /     \                 /     \
        // //     0           4           7           9
        // //               /   \
        // //              3     5
        // TreeNode root2 = buildTree(6, 2, 8, 0, 4, 7, 9, null, null, 3, 5);
        // TreeNode p2 = findNode(root2, 2);
        // TreeNode q2 = findNode(root2, 8);
        // System.out.println("Test 2 input:  root = " + treeToString(root2) + ", p = 2, q = 8");
        // TreeNode result2 = solution.lowestCommonAncestor(root2, p2, q2);
        // System.out.println("Test 2 output: " + nodeName(result2));    // 6
        // System.out.println("-----------------");

        // Rare branch: p or q IS cur (Tests 3, 4 and 5).
        // It fires only when one of the two nodes is an ancestor of the other: the walk then
        // reaches that node before the two split, and neither > nor < holds for it
        // (p.val == cur.val). Random pairs of nodes usually split somewhere above both, so
        // ordinary inputs rarely land here. It is the case that is easy to forget: the
        // answer is p (or q) itself, because a node counts as its own descendant.

        // // Test 3. LeetCode Example 2. Best test to start with: p is the answer itself.
        // // At node 6 both are smaller (go left); at node 2, p.val == cur.val (2 == 2), so
        // // neither check holds and node 2 is returned: q = 4 is below p.
        // //
        // //                       6
        // //                 /           \
        // //           2                       8
        // //        /     \                 /     \
        // //     0           4           7           9
        // //               /   \
        // //              3     5
        // TreeNode root3 = buildTree(6, 2, 8, 0, 4, 7, 9, null, null, 3, 5);
        // TreeNode p3 = findNode(root3, 2);
        // TreeNode q3 = findNode(root3, 4);
        // System.out.println("Test 3 input:  root = " + treeToString(root3) + ", p = 2, q = 4");
        // TreeNode result3 = solution.lowestCommonAncestor(root3, p3, q3);
        // System.out.println("Test 3 output: " + nodeName(result3));    // 2
        // System.out.println("-----------------");

        // // Test 4. q is the answer itself: Test 3 with p and q swapped. At node 2,
        // // q.val == cur.val (2 == 2), so node 2 is returned: p = 4 is below q.
        // //
        // //                       6
        // //                 /           \
        // //           2                       8
        // //        /     \                 /     \
        // //     0           4           7           9
        // //               /   \
        // //              3     5
        // TreeNode root4 = buildTree(6, 2, 8, 0, 4, 7, 9, null, null, 3, 5);
        // TreeNode p4 = findNode(root4, 4);
        // TreeNode q4 = findNode(root4, 2);
        // System.out.println("Test 4 input:  root = " + treeToString(root4) + ", p = 4, q = 2");
        // TreeNode result4 = solution.lowestCommonAncestor(root4, p4, q4);
        // System.out.println("Test 4 output: " + nodeName(result4));    // 2
        // System.out.println("-----------------");

        // // Test 5. LeetCode Example 3. p is the root itself: at node 2, p.val == cur.val
        // // (2 == 2) on the very first pass, so the root is returned without any move.
        // //
        // //     2
        // //   /
        // //  1
        // TreeNode root5 = buildTree(2, 1);
        // TreeNode p5 = findNode(root5, 2);
        // TreeNode q5 = findNode(root5, 1);
        // System.out.println("Test 5 input:  root = " + treeToString(root5) + ", p = 2, q = 1");
        // TreeNode result5 = solution.lowestCommonAncestor(root5, p5, q5);
        // System.out.println("Test 5 output: " + nodeName(result5));    // 2
        // System.out.println("-----------------");

        // // Test 6. Both on the right at the root, then a split at node 8 (7 < 8 < 9)
        // //
        // //                       6
        // //                 /           \
        // //           2                       8
        // //        /     \                 /     \
        // //     0           4           7           9
        // //               /   \
        // //              3     5
        // TreeNode root6 = buildTree(6, 2, 8, 0, 4, 7, 9, null, null, 3, 5);
        // TreeNode p6 = findNode(root6, 7);
        // TreeNode q6 = findNode(root6, 9);
        // System.out.println("Test 6 input:  root = " + treeToString(root6) + ", p = 7, q = 9");
        // TreeNode result6 = solution.lowestCommonAncestor(root6, p6, q6);
        // System.out.println("Test 6 output: " + nodeName(result6));    // 8
        // System.out.println("-----------------");

        // // Test 7. p and q at different depths: p = 0 is a child of node 2, q = 5 a grandchild.
        // // Both on the left at the root, then a split at node 2 (0 < 2 < 5).
        // //
        // //                       6
        // //                 /           \
        // //           2                       8
        // //        /     \                 /     \
        // //     0           4           7           9
        // //               /   \
        // //              3     5
        // TreeNode root7 = buildTree(6, 2, 8, 0, 4, 7, 9, null, null, 3, 5);
        // TreeNode p7 = findNode(root7, 0);
        // TreeNode q7 = findNode(root7, 5);
        // System.out.println("Test 7 input:  root = " + treeToString(root7) + ", p = 0, q = 5");
        // TreeNode result7 = solution.lowestCommonAncestor(root7, p7, q7);
        // System.out.println("Test 7 output: " + nodeName(result7));    // 2
        // System.out.println("-----------------");

        // // Test 8. Outside LeetCode's constraints (p and q must be nodes of the tree): p = 4
        // // and q = 5 are new nodes that are not in the tree. Both are bigger than 2 and then
        // // than 3, so cur walks off the bottom (cur == null), the loop ends, and the method
        // // returns null: the only test that reaches the line after the loop.
        // //
        // //     2
        // //   /   \
        // //  1     3
        // TreeNode root8 = buildTree(2, 1, 3);
        // TreeNode p8 = new TreeNode(4);
        // TreeNode q8 = new TreeNode(5);
        // System.out.println("Test 8 input:  root = " + treeToString(root8) + ", p = 4 (not in the tree), q = 5 (not in the tree)");
        // TreeNode result8 = solution.lowestCommonAncestor(root8, p8, q8);
        // System.out.println("Test 8 output: " + nodeName(result8));    // null
        // System.out.println("-----------------");
    }
}
