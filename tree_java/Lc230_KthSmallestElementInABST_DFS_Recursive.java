// Run: java Lc230_KthSmallestElementInABST_DFS_Recursive.java

import java.util.*;

public class Lc230_KthSmallestElementInABST_DFS_Recursive {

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

        // LeetCode 230. Kth Smallest Element in a BST
        // Given the root of a binary search tree (BST) and an integer k, return the k-th smallest
        // value in the tree. k starts at 1: k = 1 means the smallest value.
        //
        // In the comments and the log, "node 40" means the node whose value is 40
        // (every test uses distinct values, so each name points to exactly one node).
        //
        // ============ !!! INORDER OF A BST = VALUES IN ASCENDING ORDER !!! ============
        // Inorder means: left subtree, then the node, then the right subtree. In a BST everything on
        // the left is SMALLER and everything on the right is BIGGER, so the smaller values always come
        // first. The k-th node in inorder is therefore the k-th smallest value.
        // Test 1, k = 3:
        //                                  40
        //                           /               \
        //                  30                              50
        //               /
        //          10
        //             \
        //              20
        //     inorder:  10, 20, 30, 40, 50
        //     number:    1   2   3   4   5     -> k = 3 gives 30
        // =============================================================================
        //
        // ================== TRAVERSAL: DFS, recursive, INORDER ==================
        //   Search: Depth-First Search (DFS): follow one path all the way down before
        //           trying the next one.
        //   Style:  recursive: the call stack remembers where to come back to. All calls share
        //           one array, tmp.
        //   Order:  INORDER: a node is counted AFTER the call on its left child and BEFORE the
        //           call on its right child. Test 1 counts 10, 20, 30 and stops there: 40 and 50
        //           are never counted.
        //   Does the order matter here? YES: only left, node, right visits a BST in ascending order.
        //           PREORDER and POSTORDER are usually not sorted. The mirror (right, node, left) is
        //           descending order: it would give the k-th LARGEST value.
        //   Compare: ..._DFS_Iterative is INORDER too and counts the same nodes, with its own
        //           stack instead of Java's call stack.
        // =========================================================================
        //
        // ============ !!! WHY tmp IS AN int[], NOT TWO int VARIABLES !!! ============
        // tmp holds two numbers that ALL the calls must share:
        //     tmp[0] = how many nodes are still to be counted (starts at k)
        //     tmp[1] = the answer (0 until it is found)
        // Java copies an int when it is passed to a method. With dfs(TreeNode node, int k), every
        // call would count down its OWN copy, and its caller would never see the change:
        //     int k:      dfs(node.left, k) counts its copy 3 -> 2.   Back here, k is still 3.  WRONG
        //     int[] tmp:  dfs(node.left, tmp) counts tmp[0] 3 -> 2.   Back here, tmp[0] is 2.   CORRECT
        // For an array, Java copies only the reference, so every call reads and writes the SAME
        // array.
        // Another common form uses two fields instead of the array:
        //     private int count;    // same job as tmp[0]
        //     private int res;      // same job as tmp[1]
        // ============================================================================
        //
        // Classic algorithm: Recursive Depth-First Search (DFS), inorder, that stops early.
        // It is LeetCode 94 (inorder traversal) with one change: instead of adding each value to a
        // list, it counts tmp[0] down by 1. The node that brings tmp[0] to 0 is the answer.
        // Time: O(h + k), h = the tree's height: first the calls down to the smallest value, then
        // k nodes are counted. After that, every open call returns at once. That is O(n) at worst.
        // Space: O(h) for the call stack: O(log n) for a balanced tree, O(n) for a chain (Test 5).
        // LeetCode's follow-up (the tree changes often and k-th smallest is asked often): store in each
        // node the number of nodes in its left subtree. Comparing k with that number says whether to go
        // left, stop, or go right, so one search takes O(h).
        public int kthSmallest(TreeNode root, int k) {
            printTree("whole tree (k = " + k + "):", root);

            // Java note: a new int[] is filled with 0, so tmp[1] starts at 0.
            int[] tmp = new int[2];
            System.out.println("int[] tmp = new int[2]");
            System.out.println("  tmp = " + Arrays.toString(tmp) + " -> [nodes still to count, answer]");
            tmp[0] = k;
            System.out.println("tmp[0] = k");
            System.out.println("  tmp[0]: 0 -> " + tmp[0] + " (" + tmp[0] + " node(s) to count), tmp = " + Arrays.toString(tmp));

            System.out.println("  calling dfs(root, tmp) = dfs(" + nodeName(root) + ", " + Arrays.toString(tmp) + ")");
            dfs(root, tmp);
            System.out.println("\n--- back in kthSmallest ---");
            System.out.println("dfs(root, tmp)");
            System.out.println("  tmp = " + Arrays.toString(tmp) + " (the calls changed this same array)");

            // Original-code quirk: when k is bigger than the number of nodes, tmp[0] never reaches
            // 0 and this returns the default 0, which could also be a real value (Test 7). It is
            // fine on LeetCode, where k is at most the number of nodes. The iterative version
            // returns -1 in that case.
            // Usual interview form when k may be too big:
            //     if (tmp[0] != 0) {
            //         return -1;
            //     }
            System.out.println("return tmp[1]");
            if (tmp[0] == 0) {
                System.out.println("  kthSmallest returns " + tmp[1] + " (number " + k + " in ascending order)");
            } else {
                System.out.println("  kthSmallest returns " + tmp[1] + ", the default value: tmp[0] = " + tmp[0]
                        + " is not 0, so the tree has no value number " + k);
            }
            return tmp[1];
        }

        // Counts the nodes of the subtree at node in ascending order, tmp[0] going down by 1 for
        // each. When tmp[0] reaches 0, it stores that node's value in tmp[1] and stops.
        private void dfs(TreeNode node, int[] tmp) {
            // Base case: an empty subtree has nothing to count.
            if (node == null) {
                System.out.println("\n=== Entering dfs(node = null, tmp = " + Arrays.toString(tmp)
                        + ") === node == null -> return");
                System.out.println("  dfs(null) returns (empty subtree: nothing to count)");
                return;
            } else {
                // Print-only: the full header of a call that does more than its base case
                System.out.println("\n=== Entering dfs(node = " + node.val + ", tmp = " + Arrays.toString(tmp) + ") ===");
                printTree("subtree at node = " + node.val + ":", node);
                System.out.println("node != null");
                System.out.println("  smaller values are on the left, so node " + node.val
                        + " must wait until its left subtree (if any) is counted");
            }

            // 1. Left subtree first: all of its values are smaller than node.val.
            System.out.println("  calling dfs(node.left, tmp) = dfs(" + nodeName(node.left) + ", " + Arrays.toString(tmp) + ")");
            dfs(node.left, tmp);
            System.out.println("\n--- back in dfs(node = " + node.val + ") ---");
            System.out.println("dfs(node.left, tmp)");
            if (node.left != null) {
                System.out.println("  the call on the left child " + node.left.val + " is finished: tmp = " + Arrays.toString(tmp));
            } else {
                System.out.println("  node.left is null -> the call returned at once: tmp = " + Arrays.toString(tmp));
            }

            // !!! STOP EARLY: tmp[0] == 0 here means the answer was found in the LEFT subtree. !!!
            // This node and its right subtree hold only bigger values, so there is nothing to do.
            // Every call still open above does the same check and returns too.
            // This check saves time, it does not change the answer: without it, tmp[0] would go
            // from 0 to -1, -2, ... and never be 0 again, so tmp[1] would stay correct, but the
            // walk would go on through all the nodes that are left: O(n) instead of O(h + k).
            if (tmp[0] == 0) {
                System.out.println("tmp[0] == 0");
                System.out.println("  the answer was already found in the left subtree: tmp[1] = " + tmp[1]);
                System.out.println("return");
                System.out.println("  dfs(" + node.val + ") returns early: node " + node.val
                        + " is not counted, and its right subtree (if any) is skipped");
                return;
            } else {
                // Print-only: why this node is counted now
                System.out.println("tmp[0] != 0");
                System.out.println("  " + tmp[0] + " more node(s) to count, and node " + node.val
                        + " is the next one in ascending order");
            }

            // 2. The node itself, now that everything smaller below it is counted.
            // >>> INORDER VISIT: the node is counted here, between its left and right subtrees <<<
            tmp[0] -= 1;
            System.out.println("tmp[0] -= 1");
            System.out.println("  tmp[0]: " + (tmp[0] + 1) + " -> " + tmp[0] + " (node " + node.val + " is counted), tmp = "
                    + Arrays.toString(tmp));

            // !!! The SAME check as above, but with a different meaning: tmp[0] was not 0 before the !!!
            // !!! count, so 0 now means THIS node is the answer.                                     !!!
            if (tmp[0] == 0) {
                System.out.println("tmp[0] == 0");
                System.out.println("  no more nodes to count: node " + node.val + " is the answer");
                tmp[1] = node.val;
                System.out.println("tmp[1] = node.val");
                System.out.println("  the answer is stored: tmp[1] = " + tmp[1] + ", tmp = " + Arrays.toString(tmp));
                System.out.println("return");
                System.out.println("  dfs(" + node.val + ") returns: its right subtree (if any) is skipped");
                return;
            } else {
                // Print-only: why the search goes on
                System.out.println("tmp[0] != 0");
                System.out.println("  " + tmp[0] + " more node(s) to count: node " + node.val + " is not the answer");
            }

            // 3. Right subtree last: all of its values are bigger than node.val.
            System.out.println("  calling dfs(node.right, tmp) = dfs(" + nodeName(node.right) + ", " + Arrays.toString(tmp) + ")");
            dfs(node.right, tmp);
            System.out.println("\n--- back in dfs(node = " + node.val + ") ---");
            System.out.println("dfs(node.right, tmp)");
            if (node.right != null) {
                System.out.println("  the call on the right child " + node.right.val + " is finished: tmp = " + Arrays.toString(tmp));
            } else {
                System.out.println("  node.right is null -> the call returned at once: tmp = " + Arrays.toString(tmp));
            }
            // No tmp[0] == 0 check is needed here: the method ends anyway.
            if (tmp[0] == 0) {
                System.out.println("  dfs(" + node.val + ") returns: the answer was found in its right subtree, tmp[1] = " + tmp[1]);
            } else {
                System.out.println("  dfs(" + node.val + ") returns: its whole subtree is counted, " + tmp[0]
                        + " more node(s) to count");
            }
        }
    }

    /*
    // Java Solution
    class Solution {
        public int kthSmallest(TreeNode root, int k) {
            int[] tmp = new int[2];
            tmp[0] = k;
            dfs(root, tmp);
            return tmp[1];
        }

        // counts nodes in ascending order; tmp[0] = nodes still to count, tmp[1] = the answer
        private void dfs(TreeNode node, int[] tmp) {
            if (node == null) {
                return;
            }

            dfs(node.left, tmp);
            if (tmp[0] == 0) {
                return;
            }

            tmp[0] -= 1;
            if (tmp[0] == 0) {
                tmp[1] = node.val;
                return;
            }

            dfs(node.right, tmp);
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def kthSmallest(self, root: Optional[TreeNode], k: int) -> int:
            tmp = [0] * 2
            tmp[0] = k
            self.dfs(root, tmp)
            return tmp[1]

        # counts nodes in ascending order; tmp[0] = nodes still to count, tmp[1] = the answer
        def dfs(self, node: Optional[TreeNode], tmp: List[int]) -> None:
            if not node:
                return

            self.dfs(node.left, tmp)
            if tmp[0] == 0:
                return

            tmp[0] -= 1
            if tmp[0] == 0:
                tmp[1] = node.val
                return

            self.dfs(node.right, tmp)
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2, 1 (stops early), 3, 4, 5, 6, 7, 9, 8 <<<
        // Except for the LeetCode examples, values are 10, 20, 30, ... so k is not mistaken for a value.

        // Test 1 hits every branch: the base case (null children), a node that is counted but is not the
        // answer (10 and 20), the node that is the answer (30), and the early return because the answer
        // was found in the left subtree (40). Nodes 40 and 50 are never counted.
        //
        //                              40
        //                       /               \
        //              30                              50
        //           /
        //      10
        //         \
        //          20
        TreeNode root1 = buildTree(40, 30, 50, 10, null, null, null, null, 20);
        System.out.println("Test 1 input:  " + treeToString(root1) + ", k = 3");
        System.out.println("Test 1 output: " + solution.kthSmallest(root1, 3));    // 30
        System.out.println("-----------------");

        // // Test 2. Best test to start with: the smallest tree where the left child, the root and the right
        // // child are all counted. The answer is found in the right subtree.
        // //
        // //      20
        // //     /   \
        // //  10      30
        // TreeNode root2 = buildTree(20, 10, 30);
        // System.out.println("Test 2 input:  " + treeToString(root2) + ", k = 3");
        // System.out.println("Test 2 output: " + solution.kthSmallest(root2, 3));    // 30
        // System.out.println("-----------------");

        // // Test 3. LeetCode Example 1. k = 1: the first node counted is the answer, the leftmost node
        // //
        // //           3
        // //        /     \
        // //     1           4
        // //       \
        // //        2
        // TreeNode root3 = buildTree(3, 1, 4, null, 2);
        // System.out.println("Test 3 input:  " + treeToString(root3) + ", k = 1");
        // System.out.println("Test 3 output: " + solution.kthSmallest(root3, 1));    // 1
        // System.out.println("-----------------");

        // // Test 4. LeetCode Example 2. The answer 3 is found before its right child 4 is visited
        // //
        // //                       5
        // //                 /           \
        // //           3                       6
        // //        /     \
        // //     2           4
        // //   /
        // //  1
        // TreeNode root4 = buildTree(5, 3, 6, 2, 4, null, null, 1);
        // System.out.println("Test 4 input:  " + treeToString(root4) + ", k = 3");
        // System.out.println("Test 4 output: " + solution.kthSmallest(root4, 3));    // 3
        // System.out.println("-----------------");

        // // Test 5. A chain to the left: the calls on 30, 20 and 10 are all open before the first node is
        // // counted. Node 30 returns early.
        // //
        // //              30
        // //           /
        // //      20
        // //     /
        // //  10
        // TreeNode root5 = buildTree(30, 20, null, 10);
        // System.out.println("Test 5 input:  " + treeToString(root5) + ", k = 2");
        // System.out.println("Test 5 output: " + solution.kthSmallest(root5, 2));    // 20
        // System.out.println("-----------------");

        // // Test 6. A chain to the right: there is nothing on the left, so each node is counted right after its
        // // null left call
        // //
        // //              10
        // //                   \
        // //                      20
        // //                         \
        // //                          30
        // TreeNode root6 = buildTree(10, null, 20, null, 30);
        // System.out.println("Test 6 input:  " + treeToString(root6) + ", k = 2");
        // System.out.println("Test 6 output: " + solution.kthSmallest(root6, 2));    // 20
        // System.out.println("-----------------");

        // // Test 7. Single node with value 0: tmp[1] is 0 before and after the answer is stored. tmp[0] == 0
        // // is what says that the answer was found, not tmp[1].
        // //
        // //  0
        // TreeNode root7 = buildTree(0);
        // System.out.println("Test 7 input:  " + treeToString(root7) + ", k = 1");
        // System.out.println("Test 7 output: " + solution.kthSmallest(root7, 1));    // 0
        // System.out.println("-----------------");

        // // Test 8. Full tree with 3 levels: 10, 20, 30, 40, 50 are counted, in ascending order. The answer is
        // // in the left part of the right subtree, so nodes 60 and 70 are never counted.
        // //
        // //              40
        // //           /       \
        // //      20              60
        // //     /   \           /   \
        // //  10      30      50      70
        // TreeNode root8 = buildTree(40, 20, 60, 10, 30, 50, 70);
        // System.out.println("Test 8 input:  " + treeToString(root8) + ", k = 5");
        // System.out.println("Test 8 output: " + solution.kthSmallest(root8, 5));    // 50
        // System.out.println("-----------------");

        // // Test 9. Outside LeetCode's constraints (k is at most the number of nodes): k = 5 with 3 nodes.
        // // tmp[0] stops at 2, so tmp[1] is still the default 0. The iterative version returns -1 here.
        // //
        // //      20
        // //     /   \
        // //  10      30
        // TreeNode root9 = buildTree(20, 10, 30);
        // System.out.println("Test 9 input:  " + treeToString(root9) + ", k = 5");
        // System.out.println("Test 9 output: " + solution.kthSmallest(root9, 5));    // 0
        // System.out.println("-----------------");
    }
}
