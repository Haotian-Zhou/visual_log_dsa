// Run: java Lc450_DeleteNodeInABST_DFS_Recursive.java

import java.util.*;

public class Lc450_DeleteNodeInABST_DFS_Recursive {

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

    // Print-only helper: explains what storing a returned node did to a link, e.g.
    // "3.right: 4 -> null (node 4 was a leaf: it is removed, nothing takes its place)".
    // before is the node the link held, beforeName its value at that time (the value can change
    // when that node is overwritten), after is the node the link holds now.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String linkChange(String link, TreeNode before, String beforeName, TreeNode after) {
        String change = link + ": " + beforeName + " -> " + nodeName(after);
        if (before == null) {
            return change + " (this spot was empty: nothing was deleted)";
        }
        if (after == null) {
            return change + " (node " + beforeName + " was a leaf: it is removed, nothing takes its place)";
        }
        if (before != after) {
            return change + " (node " + beforeName + " is removed: its only child, node " + after.val
                    + ", takes its place)";
        }
        if (beforeName.equals(nodeName(after))) {
            return change + " (the same node came back: this link does not change)";
        }
        return change + " (the same node came back, but it now holds " + after.val + " instead of "
                + beforeName + ")";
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

        // LeetCode 450. Delete Node in a BST
        // Given the root of a binary search tree (BST) and a value key, delete the node whose
        // value is key (if there is one) so that the tree is still a BST, and return the root.
        //
        // In the comments and the log, "node 4" means the node whose value is 4
        // (every test uses distinct values, so each name points to exactly one node).
        // One exception: deleting a node with two children overwrites its value, so for a short
        // time two nodes hold the same value. The log says so when it happens.
        //
        // ======= TRAVERSAL: DFS, recursive, PREORDER + POSTORDER (ONE PATH DOWN, THEN BACK UP) =======
        //   Search: Depth-First Search (DFS) along a single path: each node sends the search to
        //           one side only, and the other side is never visited.
        //   Style:  recursive: the call stack remembers the nodes on the path, so each one can
        //           store the result of its call on the way back up.
        //   Order:  on the way DOWN (PREORDER work, before the call): compare key with the node
        //           and pick a side.
        //           On the way UP (POSTORDER work, after the call): store the returned node in
        //           root.left or root.right.
        //   Path:   Test 1 goes down 5, 11, 7 and finds key 7, then goes down 9, 8 to delete
        //           the old 8, and comes back up 9, 7 (now holding 8), 11, 5.
        //   Does the order matter here? Yes: the side must be picked before the call, and the
        //           link can only be stored after the call has returned what goes there.
        // =============================================================================================
        //
        // Classic algorithm: delete from a Binary Search Tree (BST).
        // BST rule: every value in a node's left subtree is SMALLER than the node's value, and
        // every value in its right subtree is BIGGER.
        // Main idea: each call means "delete key from the subtree at root, and return the root of
        // what is left". First search for key (bigger -> right, smaller -> left). Once found,
        // there are four cases:
        //   1. leaf (no children):     return null: nothing takes its place         (Test 3)
        //   2. only a right child:     return root.right: that child moves up       (Test 4)
        //   3. only a left child:      return root.left: that child moves up        (Test 5)
        //   4. two children:           one spot cannot hold two children, so keep the node and
        //                              replace its VALUE with the smallest value of its right
        //                              subtree, then delete that value down there   (Tests 1, 2, 6, 7)
        // !!! WHY THE SMALLEST VALUE OF THE RIGHT SUBTREE (the "inorder successor"): !!!
        //   It is the next bigger value after key. It comes from the right side, so it is bigger
        //   than everything on the left, and it is the smallest there, so everything else on the
        //   right is bigger than it. It fits in the deleted node's spot without moving any other
        //   node. (The biggest value of the LEFT subtree would work the same way. LeetCode
        //   accepts any valid BST.)
        // !!! WHY THE SECOND DELETE IS EASY: the smallest node has NO LEFT CHILD. !!!
        //   A left child would be smaller still. So the second delete always ends in case 1 or
        //   case 2, never in case 4 again.
        // Time: O(h), h = the tree's height: walk down to key, then down to the smallest node
        // twice (findMin, then the second delete). O(log n) for a balanced tree, O(n) for a chain.
        // Space: O(h) for the call stack.
        public TreeNode deleteNode(TreeNode root, int key) {
            // Nothing here: the tree is empty, or the search ran past the bottom, so key is not
            // in the tree. There is nothing to delete.
            if (root == null) {
                System.out.println("\n=== Entering deleteNode(root = null, key = " + key
                        + ") === root == null -> return null");
                System.out.println("  deleteNode(null, " + key + ") returns null (this spot is empty: " + key
                        + " is not in the tree, nothing to delete)");
                return null;
            } else {
                // Print-only: the full header of a call that does more than its base case
                System.out.println("\n=== Entering deleteNode(root = " + root.val + ", key = " + key + ") ===");
                printTree("subtree at root = " + root.val + " (before the delete):", root);
                System.out.println("root != null");
                System.out.println("  compare key = " + key + " with node " + root.val);
            }

            // Print-only: root's value now. Case 4 below overwrites it. The solution logic never reads it.
            int rootValBefore = root.val;

            // !!! root is NOT NULL here: the if above already returned when root == null. !!!
            // So reading root.val is safe.
            // >>> PREORDER VISIT (way down): compare with the node and pick a side, before the call <<<
            if (key > root.val) {
                System.out.println("key > root.val");
                System.out.println("  key = " + key + " > root.val = " + root.val + ": " + key
                        + " can only be in the right subtree of node " + root.val);

                // !!! WHY root.right = ... and not just the call: !!!
                // The call returns what belongs in this spot AFTER the delete: null, the deleted
                // node's child, or the same node as before. Storing it is what really removes the
                // node from the tree: its parent stops pointing to it.
                // Java note: root.right is passed by value (a copy of the reference), so the
                // call cannot change this node's link from the inside.
                // Print-only: the link before the call. The solution logic never reads these.
                TreeNode rightBefore = root.right;
                String rightBeforeName = nodeName(rightBefore);
                System.out.println("root.right = deleteNode(root.right, key)");
                System.out.println("  1. first the call runs: deleteNode(" + rightBeforeName + ", " + key + ")");
                System.out.println("  2. then the node it returns is assigned to root.right (" + root.val
                        + ".right, which is " + rightBeforeName + " for now)");
                // >>> POSTORDER VISIT (way up): the link is stored after the call returns <<<
                root.right = deleteNode(root.right, key);
                System.out.println("\n--- back in deleteNode(root = " + root.val + ", key = " + key + ") ---");
                System.out.println("root.right = deleteNode(root.right, key)");
                System.out.println("  the call returned " + nodeName(root.right) + " -> assign it to root.right ("
                        + root.val + ".right)");
                System.out.println("  " + linkChange(root.val + ".right", rightBefore, rightBeforeName, root.right));
            } else if (key < root.val) {
                System.out.println("key < root.val");
                System.out.println("  key = " + key + " < root.val = " + root.val + ": " + key
                        + " can only be in the left subtree of node " + root.val);

                // The same as above, for the left link.
                // Print-only: the link before the call. The solution logic never reads these.
                TreeNode leftBefore = root.left;
                String leftBeforeName = nodeName(leftBefore);
                System.out.println("root.left = deleteNode(root.left, key)");
                System.out.println("  1. first the call runs: deleteNode(" + leftBeforeName + ", " + key + ")");
                System.out.println("  2. then the node it returns is assigned to root.left (" + root.val
                        + ".left, which is " + leftBeforeName + " for now)");
                // >>> POSTORDER VISIT (way up): the link is stored after the call returns <<<
                root.left = deleteNode(root.left, key);
                System.out.println("\n--- back in deleteNode(root = " + root.val + ", key = " + key + ") ---");
                System.out.println("root.left = deleteNode(root.left, key)");
                System.out.println("  the call returned " + nodeName(root.left) + " -> assign it to root.left ("
                        + root.val + ".left)");
                System.out.println("  " + linkChange(root.val + ".left", leftBefore, leftBeforeName, root.left));
            } else {
                // Not bigger and not smaller: key == root.val. This is the node to delete.
                System.out.println("key == root.val");
                System.out.println("  found it: node " + root.val + " is the node to delete");

                // Original-code quirk: this leaf check is not needed. For a leaf, the next if
                // (root.left == null) is also true, and it returns root.right, which is null: the
                // same answer. Writing it out is still correct, and it names the case clearly.
                // Usual interview form (two checks cover cases 1, 2 and 3):
                //     if (root.left == null) return root.right;    // leaf or only a right child
                //     if (root.right == null) return root.left;    // only a left child
                if (root.left == null && root.right == null) {
                    System.out.println("root.left == null && root.right == null");
                    System.out.println("  case 1: node " + root.val + " has no left child and no right child: it is a leaf");
                    System.out.println("return null");
                    System.out.println("  deleteNode(" + root.val + ", " + key + ") returns null: nothing takes the place of node "
                            + root.val);
                    return null;
                } else {
                    // Print-only: why this is not a leaf
                    System.out.println("NOT (root.left == null && root.right == null)");
                    if (root.left != null) {
                        System.out.println("  not a leaf: node " + root.val + " has a left child, " + root.left.val);
                    } else {
                        System.out.println("  not a leaf: node " + root.val + " has a right child, " + root.right.val);
                    }
                }

                // !!! root is NOT A LEAF here: the if above already returned for a leaf. !!!
                // So if the left child is missing, there must be a right child, and the other
                // way around.
                if (root.left == null) {
                    System.out.println("root.left == null");
                    System.out.println("  case 2: node " + root.val + " has only a right child, " + root.right.val);
                    printTree("the right subtree, which moves up:", root.right);
                    System.out.println("return root.right");
                    System.out.println("  deleteNode(" + root.val + ", " + key + ") returns node " + root.right.val
                            + ": it takes the place of node " + root.val + ", with everything below it");
                    return root.right;
                } else {
                    // Print-only: why it goes on
                    System.out.println("root.left != null");
                    System.out.println("  node " + root.val + " has a left child, " + root.left.val);
                }
                if (root.right == null) {
                    System.out.println("root.right == null");
                    System.out.println("  case 3: node " + root.val + " has only a left child, " + root.left.val);
                    printTree("the left subtree, which moves up:", root.left);
                    System.out.println("return root.left");
                    System.out.println("  deleteNode(" + root.val + ", " + key + ") returns node " + root.left.val
                            + ": it takes the place of node " + root.val + ", with everything below it");
                    return root.left;
                } else {
                    // Print-only: why it goes on
                    System.out.println("root.right != null");
                    System.out.println("  case 4: node " + root.val + " has two children, " + root.left.val + " and "
                            + root.right.val + ": replace its value, then delete that value below");
                }

                // !!! root has TWO CHILDREN here: every if above has already returned. !!!
                // So root.right is not null, and findMin can safely read node.left.
                System.out.println("TreeNode minNode = findMin(root.right)");
                System.out.println("  calling findMin(" + root.right.val + "): the smallest value in the right subtree");
                TreeNode minNode = findMin(root.right);
                System.out.println("\n--- back in deleteNode(root = " + root.val + ", key = " + key + ") ---");
                System.out.println("TreeNode minNode = findMin(root.right)");
                System.out.println("  minNode = node " + minNode.val + " (the next bigger value after " + key + ")");

                // Only the VALUE is copied. The node itself stays, and so do its two links.
                root.val = minNode.val;
                System.out.println("root.val = minNode.val");
                System.out.println("  root.val: " + rootValBefore + " -> " + root.val + " (" + rootValBefore
                        + " is gone, but " + root.val + " is now in the tree twice)");
                printTree("subtree at root (the old " + root.val + " is still in the right subtree):", root);

                // Delete the old copy of that value from the right subtree. It has no left child,
                // so this second delete ends in case 1 or 2.
                // Print-only: the link before the call. The solution logic never reads these.
                TreeNode rightBefore = root.right;
                String rightBeforeName = nodeName(rightBefore);
                System.out.println("root.right = deleteNode(root.right, minNode.val)");
                System.out.println("  1. first the call runs: deleteNode(" + rightBeforeName + ", " + minNode.val
                        + "), to remove the old " + minNode.val);
                System.out.println("  2. then the node it returns is assigned to root.right (which is "
                        + rightBeforeName + " for now)");
                root.right = deleteNode(root.right, minNode.val);
                System.out.println("\n--- back in deleteNode(root = " + rootValBefore + ", key = " + key
                        + "), root now holds " + root.val + " ---");
                System.out.println("root.right = deleteNode(root.right, minNode.val)");
                System.out.println("  the call returned " + nodeName(root.right) + " -> assign it to root.right ("
                        + root.val + ".right)");
                System.out.println("  " + linkChange(root.val + ".right", rightBefore, rightBeforeName, root.right));
            }
            printTree("subtree at root = " + root.val + " (after the delete):", root);

            // root is still the top of this subtree: what was deleted was below it, or (case 4)
            // only its value was replaced.
            System.out.println("return root");
            if (root.val == rootValBefore) {
                System.out.println("  deleteNode(" + rootValBefore + ", " + key + ") returns root = " + root.val
                        + " (still the root of this subtree)");
            } else {
                System.out.println("  deleteNode(" + rootValBefore + ", " + key + ") returns root = " + root.val
                        + " (the same node, now holding " + root.val + " instead of " + rootValBefore + ")");
            }
            return root;
        }

        // Returns the node with the smallest value in the subtree at node (node is not null).
        // In a BST smaller values are always on the left, so walk left until there is no left
        // child. That last node is the smallest.
        private TreeNode findMin(TreeNode node) {
            System.out.println("\n=== Entering findMin(node = " + node.val + ") ===");
            printTree("subtree at node = " + node.val + ":", node);
            System.out.println("while (node.left != null) {");
            System.out.println("  each pass moves one node to the left, to a smaller value");
            while (node.left != null) {
                System.out.println("--- node = " + node.val + " ---");
                // Print-only: node's value before it moves. The solution logic never reads it.
                int nodeBefore = node.val;
                node = node.left;
                System.out.println("node = node.left");
                System.out.println("  node: " + nodeBefore + " -> " + node.val);
            }
            // Print-only: why the loop ended
            System.out.println("node.left == null");
            System.out.println("  node " + node.val + " has no left child: nothing here is smaller");

            System.out.println("return node");
            System.out.println("  findMin returns node " + node.val);
            return node;
        }
    }

    /*
    // Java Solution
    class Solution {
        public TreeNode deleteNode(TreeNode root, int key) {
            if(root == null) return null;
            if(key > root.val){
                root.right = deleteNode(root.right, key);
            }else if(key < root.val){
                root.left = deleteNode(root.left, key);
            }else{
                if(root.left == null && root.right == null){
                    return null;
                }

                if(root.left == null) return root.right;
                if(root.right == null) return root.left;

                TreeNode minNode = findMin(root.right);
                root.val = minNode.val;

                root.right = deleteNode(root.right, minNode.val);
            }
            return root;
        }

        // returns the node with the smallest value in the subtree at node
        private TreeNode findMin(TreeNode node){
            while(node.left != null){
                node = node.left;
            }
            return node;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def deleteNode(self, root: Optional[TreeNode], key: int) -> Optional[TreeNode]:
            if not root:
                return None
            if key > root.val:
                root.right = self.deleteNode(root.right, key)
            elif key < root.val:
                root.left = self.deleteNode(root.left, key)
            else:
                if not root.left and not root.right:
                    return None

                if not root.left:
                    return root.right
                if not root.right:
                    return root.left

                min_node = self.find_min(root.right)
                root.val = min_node.val

                root.right = self.deleteNode(root.right, min_node.val)
            return root

        # returns the node with the smallest value in the subtree at node
        def find_min(self, node: TreeNode) -> TreeNode:
            while node.left:
                node = node.left
            return node
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 3 (leaf), 4, 5 (one child), 2, 6, 1 (two children), 7, 8, 10, 9 <<<

        // Test 1 goes through the most branches: the search goes right at 5 and left at 11, then
        // finds node 7, which has two children (case 4). The right subtree of 7 holds 8, 9 and 10:
        // findMin moves once (9 -> 8) and picks 8, the smallest, and 7 is overwritten with 8. The
        // second delete goes left at 9 and finds the old 8, a leaf (case 1): 9.left: 8 -> null.
        // Node 10 stays where it is. So this run reaches key > root.val, key < root.val,
        // key == root.val, case 4, case 1 and the findMin loop.
        // Not reached (each delete ends in one case): case 2, only a right child (Tests 4 and 6),
        // case 3, only a left child (Test 5), and key not in the tree (Test 8).
        //
        //                                                              5
        //                                               /                               \
        //                              3                                                               11
        //                                                                                       /
        //                                                                              7
        //                                                                           /       \
        //                                                                      6               9
        //                                                                                     /   \
        //                                                                                  8       10
        TreeNode root1 = buildTree(5, 3, 11, null, null, 7, null, 6, 9, null, null, 8, 10);
        System.out.println("Test 1 input:  root = " + treeToString(root1) + ", key = 7");
        TreeNode result1 = solution.deleteNode(root1, 7);
        System.out.println("Test 1 output: " + treeToString(result1));    // [5, 3, 11, null, null, 8, null, 6, 9, null, null, null, 10]
        System.out.println("-----------------");

        // // Test 2. Best test to start with: the smallest tree with a two-children delete (case 4).
        // // Node 3 is the smallest on the right, so 2 is overwritten with 3, and the old 3, a leaf,
        // // is deleted (case 1). The findMin loop never runs: 3 has no left child.
        // //
        // //     2
        // //   /   \
        // //  1     3
        // TreeNode root2 = buildTree(2, 1, 3);
        // System.out.println("Test 2 input:  root = " + treeToString(root2) + ", key = 2");
        // TreeNode result2 = solution.deleteNode(root2, 2);
        // System.out.println("Test 2 output: " + treeToString(result2));    // [3, 1]
        // System.out.println("-----------------");

        // // Test 3. Case 1, a leaf: 2.right: 3 -> null. The smallest full run: search, find, remove
        // //
        // //     2
        // //   /   \
        // //  1     3
        // TreeNode root3 = buildTree(2, 1, 3);
        // System.out.println("Test 3 input:  root = " + treeToString(root3) + ", key = 3");
        // TreeNode result3 = solution.deleteNode(root3, 3);
        // System.out.println("Test 3 output: " + treeToString(result3));    // [2, 1]
        // System.out.println("-----------------");

        // // Test 4. Case 2, only a right child: node 4 moves up into node 3's place
        // //
        // //           2
        // //        /     \
        // //     1           3
        // //                   \
        // //                    4
        // TreeNode root4 = buildTree(2, 1, 3, null, null, null, 4);
        // System.out.println("Test 4 input:  root = " + treeToString(root4) + ", key = 3");
        // TreeNode result4 = solution.deleteNode(root4, 3);
        // System.out.println("Test 4 output: " + treeToString(result4));    // [2, 1, 4]
        // System.out.println("-----------------");

        // // Test 5. Case 3, only a left child: node 1 moves up into node 2's place
        // //
        // //           3
        // //        /
        // //     2
        // //   /
        // //  1
        // TreeNode root5 = buildTree(3, 2, null, 1);
        // System.out.println("Test 5 input:  root = " + treeToString(root5) + ", key = 2");
        // TreeNode result5 = solution.deleteNode(root5, 2);
        // System.out.println("Test 5 output: " + treeToString(result5));    // [3, 1]
        // System.out.println("-----------------");

        // // Test 6. Case 4 where the smallest node on the right has a child of its own: 5 is
        // // overwritten with 7, and the old 7 has a right child, so the second delete ends in case 2
        // // (not case 1): 9.left: 7 -> 8. Node 8 is not lost, it moves up.
        // //
        // //                       5
        // //                 /           \
        // //           3                       9
        // //                                /
        // //                             7
        // //                               \
        // //                                8
        // TreeNode root6 = buildTree(5, 3, 9, null, null, 7, null, null, 8);
        // System.out.println("Test 6 input:  root = " + treeToString(root6) + ", key = 5");
        // TreeNode result6 = solution.deleteNode(root6, 5);
        // System.out.println("Test 6 output: " + treeToString(result6));    // [7, 3, 9, null, null, 8]
        // System.out.println("-----------------");

        // // Test 7. LeetCode Example 1. Case 4 below the root: node 3 is overwritten with 4, then the
        // // old 4 (a leaf) is deleted. LeetCode also accepts [5, 2, 6, null, 4, null, 7]
        // //
        // //           5
        // //        /     \
        // //     3           6
        // //   /   \           \
        // //  2     4           7
        // TreeNode root7 = buildTree(5, 3, 6, 2, 4, null, 7);
        // System.out.println("Test 7 input:  root = " + treeToString(root7) + ", key = 3");
        // TreeNode result7 = solution.deleteNode(root7, 3);
        // System.out.println("Test 7 output: " + treeToString(result7));    // [5, 4, 6, 2, null, null, 7]
        // System.out.println("-----------------");

        // // Test 8. LeetCode Example 2. 0 is not in the tree: the search goes 5, 3, 2 and then null,
        // // and every link gets back what it had, so nothing changes
        // //
        // //           5
        // //        /     \
        // //     3           6
        // //   /   \           \
        // //  2     4           7
        // TreeNode root8 = buildTree(5, 3, 6, 2, 4, null, 7);
        // System.out.println("Test 8 input:  root = " + treeToString(root8) + ", key = 0");
        // TreeNode result8 = solution.deleteNode(root8, 0);
        // System.out.println("Test 8 output: " + treeToString(result8));    // [5, 3, 6, 2, 4, null, 7]
        // System.out.println("-----------------");

        // // Test 9. LeetCode Example 3. Empty tree: the first call returns null at once
        // //
        // // (empty tree)
        // TreeNode root9 = buildTree();
        // System.out.println("Test 9 input:  root = " + treeToString(root9) + ", key = 0");
        // TreeNode result9 = solution.deleteNode(root9, 0);
        // System.out.println("Test 9 output: " + treeToString(result9));    // []
        // System.out.println("-----------------");

        // // Test 10. The only node is deleted: a leaf (case 1), so the result is an empty tree
        // //
        // //  1
        // TreeNode root10 = buildTree(1);
        // System.out.println("Test 10 input:  root = " + treeToString(root10) + ", key = 1");
        // TreeNode result10 = solution.deleteNode(root10, 1);
        // System.out.println("Test 10 output: " + treeToString(result10));    // []
        // System.out.println("-----------------");
    }
}
