// Run: java Lc105_ConstructBinaryTreeFromPreorderAndInorderTraversal_DFS_Recursive.java

import java.util.*;

public class Lc105_ConstructBinaryTreeFromPreorderAndInorderTraversal_DFS_Recursive {

    // Print-only helper: shows arr[from..to] with indexes, e.g. [1]=20  [2]=70.
    // An empty part (from > to) shows as (none).
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String indexedPart(int[] arr, int from, int to) {
        if (from > to) {
            return "(none)";
        }
        StringBuilder view = new StringBuilder();
        for (int k = from; k <= to; k++) {
            if (k > from) {
                view.append("  ");
            }
            view.append("[" + k + "]=" + arr[k]);
        }
        return view.toString();
    }

    // Print-only helper: shows inOrder[from..to] with indexes, in the same form as indexedPart.
    // splitTree does not receive inOrder, only the map, so the values are read back from the map
    // (value -> index).
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String inOrderPart(Map<Integer, Integer> inOrderIndexMap, int from, int to) {
        int[] inOrder = new int[inOrderIndexMap.size()];
        for (Map.Entry<Integer, Integer> entry : inOrderIndexMap.entrySet()) {
            inOrder[entry.getValue()] = entry.getKey();
        }
        return indexedPart(inOrder, from, to);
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

        // LeetCode 105. Construct Binary Tree from Preorder and Inorder Traversal
        // Given the preorder and the inorder traversal of the same binary tree, build the tree and
        // return its root. All values are unique.
        //
        // In the comments and the log, "node 20" means the node whose value is 20. The tree is NOT
        // a binary search tree: the values are in no special order.
        // [i]=v means: the value v is at index i.
        //
        // ================ !!! WHAT EACH ARRAY TELLS US !!! ================
        //   preOrder = root, left subtree, right subtree   -> WHICH node is the root: the FIRST one
        //   inOrder  = left subtree, root, right subtree   -> HOW MANY nodes are on each side of it
        // Test 2:
        //                  3
        //               /       \
        //          9               20
        //                         /   \
        //                      15      7
        //                root    left    right
        //     preOrder:  [0]=3 | [1]=9 | [2]=20 [3]=15 [4]=7
        //                left    root    right
        //     inOrder:   [0]=9 | [1]=3 | [2]=15 [3]=20 [4]=7
        // The left part and the right part are smaller versions of the same problem.
        // ==================================================================
        //
        // ========= !!! THE RIGHT ROOT INDEX: rootIndex + (mid - left) + 1 !!! =========
        //   mid  = the root's index in inOrder. The left subtree is inOrder[left..mid - 1], so it
        //          has mid - left nodes.
        //   In preOrder, the root comes first, then those mid - left nodes, then the right subtree.
        //   So the right subtree's root is found by skipping the root (+ 1) and the whole left
        //   subtree (+ mid - left).
        //   Test 5, node 2 (rootIndex = 1, left = 0, mid = 1):
        //          1 + (1 - 0) + 1 = 3 -> preOrder[3] = 5, the right child of 2.   CORRECT
        // !!! COMMON MISTAKE: using mid + 1 as the right root's index. !!!
        //   mid is a position in inOrder, but the root index is a position in preOrder. The same
        //   node has different positions in the two arrays. Only a SIZE (mid - left) can be used
        //   in both.
        //   Test 5, node 2: mid + 1 = 2 -> preOrder[2] = 4, which is the LEFT child of 2.   WRONG
        //   It is easy to miss, because mid + 1 is right for the root of the whole tree
        //   (rootIndex and left are both 0 there).
        // ==============================================================================
        //
        // ================== TRAVERSAL: DFS, recursive, PREORDER ==================
        //   Search: Depth-First Search (DFS): build one path all the way down before
        //           starting the next one.
        //   Style:  recursive: each call builds one subtree and returns its root.
        //   Order:  PREORDER: a node is created BEFORE its children. Test 1 creates
        //           50, 20, 70, 90, 10, the same order as preOrder.
        //           The links (root.left, root.right) are set on the way UP, after each call
        //           returns.
        //   Does the order matter here? The root must come first, because its mid splits the range.
        //           Left before right does not matter: each call gets its own rootIndex, left and
        //           right, so the two calls do not depend on each other.
        // ==========================================================================
        //
        // Classic algorithm: Divide and Conquer + Hash Map lookup.
        // Main idea: the first value of the preorder part is the root. Its position in the inorder
        // part splits the other nodes into a left and a right subtree. Build each one the same way.
        // The map gives a value's index in inOrder in O(1), instead of searching the array each time.
        // Time: O(n): the map is built in one loop, and each node is created by one call that does
        // O(1) work. (Searching inOrder in every call would make it O(n^2) for a chain like Test 4.)
        // Space: O(n) for the map, plus O(h) for the call stack, h = the tree's height.
        public TreeNode buildTree(int[] preOrder, int[] inOrder) {
            System.out.println("preOrder: " + indexedPart(preOrder, 0, preOrder.length - 1) + "   (root, left subtree, right subtree)");
            System.out.println("inOrder:  " + indexedPart(inOrder, 0, inOrder.length - 1) + "   (left subtree, root, right subtree)");

            // Maps each value to its index in inOrder. This works because all values are unique.
            // Python: inorder_index_map = {}
            // Java note: Java names use camelCase, so Python's inorder_index_map becomes
            // inOrderIndexMap (the original Python writes preOrder, inOrder and inOrderIndexMap; its
            // names are shown in snake_case here, and preorder / inorder as LeetCode writes them).
            Map<Integer, Integer> inOrderIndexMap = new HashMap<>();
            System.out.println("Map<Integer, Integer> inOrderIndexMap = new HashMap<>()");
            System.out.println("  inOrderIndexMap (value -> index in inOrder) = " + inOrderIndexMap);

            System.out.println("\n=== building inOrderIndexMap: the index of every value in inOrder ===");
            System.out.println("for (int i = 0; i < inOrder.length; i++) {");
            System.out.println("  each pass stores one value of inOrder with its index");
            for (int i = 0; i < inOrder.length; i++) {
                System.out.println("--- i = " + i + " ---");
                inOrderIndexMap.put(inOrder[i], i);
                System.out.println("inOrderIndexMap.put(inOrder[i], i)");
                System.out.println("  value " + inOrder[i] + " is at index " + i + " in inOrder");
                System.out.println("  inOrderIndexMap = " + inOrderIndexMap);
            }
            // Print-only: why the loop ended
            System.out.println("i >= inOrder.length");
            System.out.println("  all " + inOrder.length + " value(s) of inOrder are stored");

            // The whole tree: its root is the first preorder value (index 0), and its nodes are the
            // whole inOrder array, from index 0 to the last index.
            // Original code: return splitTree(preOrder, inOrderIndexMap, 0, 0, inOrder.length - 1);
            // preOrder and inOrderIndexMap are the same in every call, so the log leaves them out.
            System.out.println("return splitTree(preOrder, inOrderIndexMap, 0, 0, inOrder.length - 1)");
            System.out.println("  first the call runs: splitTree(rootIndex = 0, left = 0, right = " + (inOrder.length - 1) + ")");
            TreeNode result = splitTree(preOrder, inOrderIndexMap, 0, 0, inOrder.length - 1);

            System.out.println("\n--- back in buildTree ---");
            printTree("whole tree:", result);
            System.out.println("return splitTree(preOrder, inOrderIndexMap, 0, 0, inOrder.length - 1)");
            System.out.println("  buildTree returns node " + result.val + " (the root of the whole tree)");
            return result;
        }

        // Builds the subtree whose root is preOrder[rootIndex] and whose nodes are
        // inOrder[left..right], and returns its root.
        // !!! rootIndex is an index in PREORDER. left, right and mid are indexes in INORDER. !!!
        // !!! left / right are indexes (ints). root.left / root.right are children (nodes).  !!!
        //
        // Original-code quirk: there is no base case such as "if (left > right) return null". It is
        // not needed: the two ifs below make a call only when that side has at least one node, and a
        // side with no nodes keeps the null that a new TreeNode starts with. (Two empty arrays would
        // crash at preOrder[0], but LeetCode gives at least 1 node.)
        // Usual interview form: a base case at the top, and both calls made without any if:
        //     if (left > right) {
        //         return null;
        //     }
        private TreeNode splitTree(int[] preOrder, Map<Integer, Integer> inOrderIndexMap, int rootIndex, int left, int right) {
            System.out.println("\n=== Entering splitTree(rootIndex = " + rootIndex + ", left = " + left + ", right = "
                    + right + ") ===");
            // This subtree has right - left + 1 nodes, and they sit next to each other in both arrays.
            System.out.println("  this subtree in preOrder: " + indexedPart(preOrder, rootIndex, rootIndex + right - left));
            System.out.println("  this subtree in inOrder:  " + inOrderPart(inOrderIndexMap, left, right));

            // The first preorder value of a subtree is its root.
            // >>> PREORDER VISIT: the node is created here, before any node below it <<<
            TreeNode root = new TreeNode(preOrder[rootIndex]);
            System.out.println("TreeNode root = new TreeNode(preOrder[rootIndex])");
            System.out.println("  preOrder[" + rootIndex + "] = " + root.val + " is the first one in preOrder -> node "
                    + root.val + " is the root of this subtree");

            // Where the root sits in inOrder: this splits the range into left part, root, right part.
            // Java note: get returns an Integer, which is unboxed into an int. It is never null here:
            // both arrays hold the same values.
            int mid = inOrderIndexMap.get(preOrder[rootIndex]);
            System.out.println("int mid = inOrderIndexMap.get(preOrder[rootIndex])");
            System.out.println("  mid = " + mid + " (node " + root.val + " is at index " + mid + " in inOrder)");
            System.out.println("  left subtree  = inOrder[left..mid - 1]:  " + inOrderPart(inOrderIndexMap, left, mid - 1)
                    + " -> mid - left = " + mid + " - " + left + " = " + (mid - left) + " node(s)");
            System.out.println("  right subtree = inOrder[mid + 1..right]: " + inOrderPart(inOrderIndexMap, mid + 1, right)
                    + " -> right - mid = " + right + " - " + mid + " = " + (right - mid) + " node(s)");

            // > (not >=) matters when mid == left:
            //  - It means that nothing is before the root in the range: there is no left subtree.
            //  - With >=, a call would be made for 0 nodes. Test 3 ([-1]) would read preOrder[1] and
            //    crash (ArrayIndexOutOfBoundsException).
            if (mid > left) {
                System.out.println("mid > left");
                System.out.println("  mid = " + mid + " > left = " + left + ": node " + root.val + " has a left subtree");

                // In preOrder, the left subtree starts right after the root, so its root is at
                // rootIndex + 1. In inOrder, it is everything before mid.
                System.out.println("root.left = splitTree(preOrder, inOrderIndexMap, rootIndex + 1, left, mid - 1)");
                System.out.println("  the left root comes right after the root in preOrder: rootIndex + 1 = " + (rootIndex + 1)
                        + " -> node " + preOrder[rootIndex + 1]);
                System.out.println("  1. first the call runs: splitTree(rootIndex = " + (rootIndex + 1) + ", left = " + left
                        + ", right = " + (mid - 1) + ")");
                System.out.println("  2. then the node it returns is assigned to root.left (" + root.val
                        + ".left, which is null for now)");
                root.left = splitTree(preOrder, inOrderIndexMap, rootIndex + 1, left, mid - 1);
                System.out.println("\n--- back in splitTree(rootIndex = " + rootIndex + ", left = " + left + ", right = "
                        + right + "), root = " + root.val + " ---");
                System.out.println("root.left = splitTree(preOrder, inOrderIndexMap, rootIndex + 1, left, mid - 1)");
                System.out.println("  the call returned node " + root.left.val + " -> assign it to root.left");
                System.out.println("  " + root.val + ".left: null -> " + root.left.val);
                printTree("subtree at root = " + root.val + " so far:", root);
            } else {
                // Print-only: why there is no left call
                System.out.println("mid == left");
                System.out.println("  mid = " + mid + " == left = " + left + ": node " + root.val
                        + " has no left subtree, " + root.val + ".left stays null");
            }

            // < (not <=) matters when mid == right: nothing is after the root in the range, so there
            // is no right subtree. With <=, Test 3 would crash in the same way.
            if (mid < right) {
                System.out.println("mid < right");
                System.out.println("  mid = " + mid + " < right = " + right + ": node " + root.val + " has a right subtree");

                // !!! Skip the root (+ 1) and the whole left subtree (+ mid - left). NOT mid + 1. !!!
                int rightRootIndex = rootIndex + mid - left + 1;
                System.out.println("int rightRootIndex = rootIndex + mid - left + 1");
                System.out.println("  " + rootIndex + " + " + mid + " - " + left + " + 1 = " + rightRootIndex
                        + " (from index " + rootIndex + ", skip the root and " + (mid - left)
                        + " left node(s) in preOrder) -> node " + preOrder[rightRootIndex]);

                System.out.println("root.right = splitTree(preOrder, inOrderIndexMap, rightRootIndex, mid + 1, right)");
                System.out.println("  1. first the call runs: splitTree(rootIndex = " + rightRootIndex + ", left = " + (mid + 1)
                        + ", right = " + right + ")");
                System.out.println("  2. then the node it returns is assigned to root.right (" + root.val
                        + ".right, which is null for now)");
                root.right = splitTree(preOrder, inOrderIndexMap, rightRootIndex, mid + 1, right);
                System.out.println("\n--- back in splitTree(rootIndex = " + rootIndex + ", left = " + left + ", right = "
                        + right + "), root = " + root.val + " ---");
                System.out.println("root.right = splitTree(preOrder, inOrderIndexMap, rightRootIndex, mid + 1, right)");
                System.out.println("  the call returned node " + root.right.val + " -> assign it to root.right");
                System.out.println("  " + root.val + ".right: null -> " + root.right.val);
                printTree("subtree at root = " + root.val + " so far:", root);
            } else {
                // Print-only: why there is no right call
                System.out.println("mid == right");
                System.out.println("  mid = " + mid + " == right = " + right + ": node " + root.val
                        + " has no right subtree, " + root.val + ".right stays null");
            }

            System.out.println("return root");
            System.out.println("  splitTree(rootIndex = " + rootIndex + ", left = " + left + ", right = " + right
                    + ") returns node " + root.val + " (its subtree is finished: " + (right - left + 1) + " node(s))");
            return root;
        }
    }

    /*
    // Java Solution
    class Solution {
        public TreeNode buildTree(int[] preOrder, int[] inOrder) {
            Map<Integer, Integer> inOrderIndexMap = new HashMap<>();

            for (int i = 0; i < inOrder.length; i++) {
                inOrderIndexMap.put(inOrder[i], i);
            }

            return splitTree(preOrder, inOrderIndexMap, 0, 0, inOrder.length - 1);
        }

        // builds the subtree with root preOrder[rootIndex] and nodes inOrder[left..right]; returns its root
        private TreeNode splitTree(int[] preOrder, Map<Integer, Integer> inOrderIndexMap, int rootIndex, int left, int right) {
            TreeNode root = new TreeNode(preOrder[rootIndex]);
            int mid = inOrderIndexMap.get(preOrder[rootIndex]);

            if (mid > left) {
                root.left = splitTree(preOrder, inOrderIndexMap, rootIndex + 1, left, mid - 1);
            }

            if (mid < right) {
                int rightRootIndex = rootIndex + mid - left + 1;
                root.right = splitTree(preOrder, inOrderIndexMap, rightRootIndex, mid + 1, right);
            }

            return root;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def buildTree(self, preorder: List[int], inorder: List[int]) -> Optional[TreeNode]:
            inorder_index_map = {}

            for i in range(len(inorder)):
                inorder_index_map[inorder[i]] = i

            return self.split_tree(preorder, inorder_index_map, 0, 0, len(inorder) - 1)

        # builds the subtree with root preorder[root_index] and nodes inorder[left..right]; returns its root
        def split_tree(self, preorder: List[int], inorder_index_map: Dict[int, int],
                       root_index: int, left: int, right: int) -> Optional[TreeNode]:
            root = TreeNode(preorder[root_index])
            mid = inorder_index_map[preorder[root_index]]

            if mid > left:
                root.left = self.split_tree(preorder, inorder_index_map, root_index + 1, left, mid - 1)

            if mid < right:
                right_root_index = root_index + mid - left + 1
                root.right = self.split_tree(preorder, inorder_index_map, right_root_index, mid + 1, right)

            return root
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2, 5 (the rightRootIndex formula), 1, 3, 4, 6 <<<

        // // Test 1 hits every branch: a node with both subtrees (50), with only a left one (20), with only a
        // // right one (90), and with none (70 and 10). Only the root 50 has nodes to skip on its left
        // // (rightRootIndex = 0 + 2 - 0 + 1 = 3). A right child inside a LEFT subtree, where mid + 1 would be
        // // wrong, is in Test 5.
        // //
        // //              50
        // //           /       \
        // //      20              90
        // //     /                   \
        // //  70                      10
        // int[] preOrder1 = {50, 20, 70, 90, 10};
        // int[] inOrder1 = {70, 20, 50, 90, 10};
        // System.out.println("Test 1 input:  preOrder = " + Arrays.toString(preOrder1) + ", inOrder = " + Arrays.toString(inOrder1));
        // TreeNode result1 = solution.buildTree(preOrder1, inOrder1);
        // System.out.println("Test 1 output: " + treeToString(result1));    // [50, 20, 90, 70, null, null, 10]
        // System.out.println("-----------------");

        // Test 2. Best test to start with (LeetCode Example 1): 3 is the root, 9 is on its left, and
        // 20, 15, 7 are on its right
        //
        //              3
        //           /       \
        //      9               20
        //                     /   \
        //                  15      7
        int[] preOrder2 = {3, 9, 20, 15, 7};
        int[] inOrder2 = {9, 3, 15, 20, 7};
        System.out.println("Test 2 input:  preOrder = " + Arrays.toString(preOrder2) + ", inOrder = " + Arrays.toString(inOrder2));
        TreeNode result2 = solution.buildTree(preOrder2, inOrder2);
        System.out.println("Test 2 output: " + treeToString(result2));    // [3, 9, 20, null, null, 15, 7]
        System.out.println("-----------------");

        // // Test 3. LeetCode Example 2. Single node: mid == left and mid == right, so no call is made. With
        // // >= or <= in the two ifs, this test would crash.
        // //
        // //  -1
        // int[] preOrder3 = {-1};
        // int[] inOrder3 = {-1};
        // System.out.println("Test 3 input:  preOrder = " + Arrays.toString(preOrder3) + ", inOrder = " + Arrays.toString(inOrder3));
        // TreeNode result3 = solution.buildTree(preOrder3, inOrder3);
        // System.out.println("Test 3 output: " + treeToString(result3));    // [-1]
        // System.out.println("-----------------");

        // // Test 4. A chain to the left: mid is always the last index of the range, so there is never a right
        // // subtree
        // //
        // //                       1
        // //                 /
        // //           2
        // //        /
        // //     3
        // //   /
        // //  4
        // int[] preOrder4 = {1, 2, 3, 4};
        // int[] inOrder4 = {4, 3, 2, 1};
        // System.out.println("Test 4 input:  preOrder = " + Arrays.toString(preOrder4) + ", inOrder = " + Arrays.toString(inOrder4));
        // TreeNode result4 = solution.buildTree(preOrder4, inOrder4);
        // System.out.println("Test 4 output: " + treeToString(result4));    // [1, 2, null, 3, null, 4]
        // System.out.println("-----------------");

        // // Test 5. The test for the rightRootIndex formula. Full tree with 3 levels: three nodes need it.
        // //  - node 1: 0 + 3 - 0 + 1 = 4 -> preOrder[4] = 3   (mid + 1 = 4 is the same here)
        // //  - node 2: 1 + 1 - 0 + 1 = 3 -> preOrder[3] = 5   (mid + 1 = 2 is WRONG: node 4 again,
        // //    and the calls would never end: StackOverflowError)
        // //  - node 3: 4 + 5 - 4 + 1 = 6 -> preOrder[6] = 7   (mid + 1 = 6 is the same here)
        // //
        // //           1
        // //        /     \
        // //     2           3
        // //   /   \       /   \
        // //  4     5     6     7
        // int[] preOrder5 = {1, 2, 4, 5, 3, 6, 7};
        // int[] inOrder5 = {4, 2, 5, 1, 6, 3, 7};
        // System.out.println("Test 5 input:  preOrder = " + Arrays.toString(preOrder5) + ", inOrder = " + Arrays.toString(inOrder5));
        // TreeNode result5 = solution.buildTree(preOrder5, inOrder5);
        // System.out.println("Test 5 output: " + treeToString(result5));    // [1, 2, 3, 4, 5, 6, 7]
        // System.out.println("-----------------");

        // // Test 6. A chain to the right: preOrder and inOrder are the same, and mid is always the first index
        // // of the range, so there is never a left subtree
        // //
        // //           1
        // //              \
        // //                 2
        // //                   \
        // //                    3
        // int[] preOrder6 = {1, 2, 3};
        // int[] inOrder6 = {1, 2, 3};
        // System.out.println("Test 6 input:  preOrder = " + Arrays.toString(preOrder6) + ", inOrder = " + Arrays.toString(inOrder6));
        // TreeNode result6 = solution.buildTree(preOrder6, inOrder6);
        // System.out.println("Test 6 output: " + treeToString(result6));    // [1, null, 2, null, 3]
        // System.out.println("-----------------");
    }
}
