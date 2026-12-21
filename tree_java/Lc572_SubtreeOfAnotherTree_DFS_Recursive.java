// Run: java Lc572_SubtreeOfAnotherTree_DFS_Recursive.java

import java.util.*;

public class Lc572_SubtreeOfAnotherTree_DFS_Recursive {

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
    // with / and \ for the links that exist, e.g. for [3, 4, 5, 1, 2]:
    //              3
    //           /     \
    //        4           5
    //      /   \
    //     1     2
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

        // LeetCode 572. Subtree of Another Tree
        // Given the roots of two binary trees root and subRoot, return true if root has a
        // subtree with the same shape and the same values as subRoot. A subtree of root is a
        // node of root together with ALL of the nodes below it (the whole tree counts too).
        //
        // In the comments and the log, "root's node 4" means the node of tree root whose value
        // is 4, and "subRoot's node 4" the node of tree subRoot with that value (every test
        // uses distinct values inside each tree, so each name points to exactly one node).
        //
        // ========== TRAVERSAL: DFS, recursive, PREORDER (two nested searches) ==========
        //   Search: two Depth-First Searches, one inside the other:
        //            - isSubtree walks root: at each node it asks "is the subtree starting
        //              here the same as subRoot?"
        //            - sameTree answers that: it walks the subtree at that node and subRoot
        //              together, in lockstep (left with left, right with right).
        //   Style:  recursive, both: each calls itself on the left, then on the right, and
        //           the call stack remembers where to come back to.
        //   Order:  PREORDER, both: isSubtree checks its own node (sameTree(root, subRoot))
        //           BEFORE searching the subtrees below it, and sameTree compares its own
        //           pair BEFORE the pairs below it.
        //           Test 1: isSubtree visits root's nodes 1, 2, 3, 4 and stops at 4, where
        //           sameTree compares (4, 4), then (6, 6), and finds a match.
        //   Does the order matter here? Not for the answer: every node of root is tried
        //           until a match is found, in any order. It matters for the work done: a
        //           match stops the search (|| skips the right subtree once the left one
        //           has it), and the first difference stops sameTree (&& skips the right
        //           pair once the left pair differs).
        // ================================================================================
        //
        // Classic algorithm: brute-force tree matching: run LeetCode 100 (Same Tree) at every
        // node of root, with a DFS over root to reach each node.
        // Main idea: subRoot is a subtree of root when it is the same tree as the subtree
        // starting at SOME node of root. So for each node (root itself first, then the left
        // subtree, then the right subtree), ask sameTree. The first yes ends the search.
        // sameTree must match all the way down to the missing children: a node of root that
        // matches subRoot's values but has extra nodes below is NOT a match (Test 2, Test 4).
        // Time: O(n * m), n and m = the sizes of root and subRoot: sameTree can run at each
        // of the n nodes and compare up to m pairs each time. In these tests the values in
        // root are distinct, so sameTree gets past its first pair at one node at most, but
        // trees with repeated values (e.g. all 1s) reach the full n * m. (Faster O(n + m)
        // solutions write both trees out as strings and search one in the other.)
        // Space: O(h1 + h2), h1 and h2 = the heights of root and subRoot: the recursion of
        // isSubtree (up to h1 deep), plus a sameTree recursion on top of it (up to h2 deep).
        public boolean isSubtree(TreeNode root, TreeNode subRoot) {
            // An empty tree is a subtree of every tree.
            // (LeetCode always gives subRoot at least one node, and subRoot is passed down
            // unchanged, so this only fires when the first call gets an empty subRoot: Test 9.)
            if (subRoot == null) {
                // Base case: one short block
                System.out.println("\n=== Entering isSubtree(root = " + nodeName(root)
                        + ", subRoot = null) === subRoot == null -> return true");
                System.out.println("  isSubtree(" + nodeName(root) + ", null) returns true (an empty tree is a subtree of every tree)");
                return true;
            }
            // !!! subRoot is NOT EMPTY here: the if above already returned when subRoot == null. !!!
            // So an empty root has no room for subRoot's nodes: subRoot cannot be found here.
            // (This is why the order of the two ifs matters: with both empty, the first if
            // returns true, since an empty tree is a subtree of an empty tree.)
            if (root == null) {
                // Base case: one short block, since it runs once for every missing child of root
                System.out.println("\n=== Entering isSubtree(root = null, subRoot = " + subRoot.val
                        + ") === subRoot != null (the if above checked it), root == null -> return false");
                System.out.println("  isSubtree(null, " + subRoot.val + ") returns false (an empty subtree of root cannot hold subRoot)");
                return false;
            } else {
                // Print-only: the full header of a call that does more than its base cases,
                // then why neither base case returned
                System.out.println("\n=== Entering isSubtree(root = " + root.val + ", subRoot = " + subRoot.val + ") ===");
                printTree("subtree at root = " + root.val + ":", root);
                printTree("subRoot:", subRoot);
                System.out.println("subRoot != null");
                System.out.println("root != null");
            }

            // Original code: if (sameTree(root, subRoot)) {
            // The call's result is stored in a local variable first, so it can be printed.
            // Same call, same result.
            // (The sameTree calls below draw nothing: the two trees they compare are drawn just above.)
            System.out.println("  calling sameTree(root, subRoot) = sameTree(" + root.val + ", " + subRoot.val + ")");
            boolean same = sameTree(root, subRoot);
            System.out.println("\n--- back in isSubtree(root = " + root.val + ", subRoot = " + subRoot.val + ") ---");
            System.out.println("boolean same = sameTree(root, subRoot)");
            if (same) {
                System.out.println("  same = true (the subtree starting at root's node " + root.val
                        + " is the same as subRoot)");
            } else {
                System.out.println("  same = false (the subtree starting at root's node " + root.val
                        + " is not the same as subRoot)");
            }

            // >>> PREORDER VISIT: this node is checked here, before any node below it <<<
            if (same) {
                System.out.println("same");
                System.out.println("return true");
                System.out.println("  isSubtree(" + root.val + ", " + subRoot.val + ") returns true (subRoot found at root's node "
                        + root.val + ")");
                return true;
            } else {
                System.out.println("!same");
                System.out.println("  not found at root's node " + root.val + " -> search the subtrees below it");
            }

            // Original code: return isSubtree(root.left, subRoot) ||
            //                       isSubtree(root.right, subRoot);
            // Split so each call's result can be printed. The right call is still written after
            // ||, so it still runs ONLY when inLeft is false, exactly as in the original line.
            System.out.println("  calling isSubtree(root.left, subRoot) = isSubtree(" + nodeName(root.left) + ", "
                    + subRoot.val + ")");
            boolean inLeft = isSubtree(root.left, subRoot);
            System.out.println("\n--- back in isSubtree(root = " + root.val + ", subRoot = " + subRoot.val + ") ---");
            System.out.println("boolean inLeft = isSubtree(root.left, subRoot)");
            if (inLeft) {
                System.out.println("  inLeft = true (subRoot was found in the left subtree of root's node " + root.val + ")");
            } else if (root.left != null) {
                System.out.println("  inLeft = false (subRoot is not in the left subtree of root's node " + root.val + ")");
            } else {
                System.out.println("  inLeft = false (root's node " + root.val + " has no left child)");
            }

            // Print-only: say whether || will make the right call
            if (inLeft) {
                System.out.println("  isSubtree(root.right, subRoot) is NOT called: || stops at the first true part");
            } else {
                System.out.println("  calling isSubtree(root.right, subRoot) = isSubtree(" + nodeName(root.right) + ", "
                        + subRoot.val + ")");
            }
            boolean result = inLeft || isSubtree(root.right, subRoot);
            if (inLeft) {
                System.out.println("boolean result = inLeft || isSubtree(root.right, subRoot)");
                System.out.println("  result = true (inLeft is true; the right subtree was never searched)");
            } else {
                System.out.println("\n--- back in isSubtree(root = " + root.val + ", subRoot = " + subRoot.val + ") ---");
                System.out.println("boolean result = inLeft || isSubtree(root.right, subRoot)");
                if (result) {
                    System.out.println("  result = false || true = true (subRoot was found in the right subtree)");
                } else if (root.right != null) {
                    System.out.println("  result = false || false = false (subRoot is not in the right subtree either)");
                } else {
                    System.out.println("  result = false || false = false (no right child either)");
                }
            }

            System.out.println("return result");
            if (result) {
                System.out.println("  isSubtree(" + root.val + ", " + subRoot.val + ") returns true (subRoot is somewhere below root's node "
                        + root.val + ")");
            } else {
                System.out.println("  isSubtree(" + root.val + ", " + subRoot.val + ") returns false (subRoot is nowhere in the subtree at root's node "
                        + root.val + ")");
            }
            return result;
        }

        // Returns true if the tree at root and the tree at subRoot are the same: same shape,
        // same values. This is LeetCode 100 (Same Tree), with the two trees named root and
        // subRoot (here root is the node of the big tree being tried, not its top).
        public boolean sameTree(TreeNode root, TreeNode subRoot) {
            // Two empty subtrees are the same.
            if (root == null && subRoot == null) {
                // Base case: one short block, since it runs once for every pair of missing children
                System.out.println("\n=== Entering sameTree(root = null, subRoot = null) === root == null && subRoot == null -> return true");
                System.out.println("  sameTree(null, null) returns true (two empty subtrees are the same)");
                return true;
            } else {
                // Print-only: the full header of a call that does more than its base case, then
                // why the first if is false:
                // NOT (root == null && subRoot == null)  ->  root != null || subRoot != null
                System.out.println("\n=== Entering sameTree(root = " + nodeName(root) + ", subRoot = " + nodeName(subRoot) + ") ===");
                System.out.println("root != null || subRoot != null");
                if (root != null) {
                    System.out.println("  root != null is true (root is node " + root.val + ")");
                    System.out.println("  subRoot != null is not checked: || stops at the first true part");
                } else {
                    System.out.println("  root != null is false (root is null)");
                    System.out.println("  subRoot != null is true (subRoot is node " + subRoot.val + ")");
                }
            }

            // Both nodes exist and hold the same value: this pair matches, so the answer
            // depends on the two pairs below it.
            // root.val == subRoot.val is checked last on purpose: && stops at the first false
            // part, so when one of them is null, .val is never read (NullPointerException).
            if (root != null && subRoot != null && root.val == subRoot.val) {
                System.out.println("root != null && subRoot != null && root.val == subRoot.val");
                System.out.println("  root != null (root is node " + root.val + ")");
                System.out.println("  subRoot != null (subRoot is node " + subRoot.val + ")");
                System.out.println("  root.val = " + root.val + " == subRoot.val = " + subRoot.val + " (same value: this pair matches)");

                // Original code: return sameTree(root.left, subRoot.left) &&
                //                       sameTree(root.right, subRoot.right);
                // Split so each call's result can be printed. The right call is still written
                // after &&, so it still runs ONLY when leftSame is true, exactly as in the
                // original line.
                System.out.println("  calling sameTree(root.left, subRoot.left) = sameTree(" + nodeName(root.left) + ", "
                        + nodeName(subRoot.left) + ")");
                boolean leftSame = sameTree(root.left, subRoot.left);
                System.out.println("\n--- back in sameTree(root = " + root.val + ", subRoot = " + subRoot.val + ") ---");
                System.out.println("boolean leftSame = sameTree(root.left, subRoot.left)");
                if (leftSame) {
                    System.out.println("  leftSame = true (the left subtrees of root's node " + root.val + " and subRoot's node "
                            + subRoot.val + " are the same)");
                } else {
                    System.out.println("  leftSame = false (the left subtrees of root's node " + root.val + " and subRoot's node "
                            + subRoot.val + " differ)");
                }

                // Print-only: say whether && will make the right call
                if (leftSame) {
                    System.out.println("  calling sameTree(root.right, subRoot.right) = sameTree(" + nodeName(root.right) + ", "
                            + nodeName(subRoot.right) + ")");
                } else {
                    System.out.println("  sameTree(root.right, subRoot.right) is NOT called: && stops at the first false part");
                }
                boolean result = leftSame && sameTree(root.right, subRoot.right);
                if (leftSame) {
                    System.out.println("\n--- back in sameTree(root = " + root.val + ", subRoot = " + subRoot.val + ") ---");
                    System.out.println("boolean result = leftSame && sameTree(root.right, subRoot.right)");
                    if (result) {
                        System.out.println("  result = true && true = true (the right subtrees are the same too)");
                    } else {
                        System.out.println("  result = true && false = false (the right subtrees differ)");
                    }
                } else {
                    System.out.println("boolean result = leftSame && sameTree(root.right, subRoot.right)");
                    System.out.println("  result = false (leftSame is false; the right pair was never compared)");
                }

                System.out.println("return result");
                if (result) {
                    System.out.println("  sameTree(" + root.val + ", " + subRoot.val + ") returns true (same shape, same values)");
                } else {
                    System.out.println("  sameTree(" + root.val + ", " + subRoot.val + ") returns false (they differ somewhere below)");
                }
                return result;
            } else {
                // Print-only: the if above is false:
                // NOT (root != null && subRoot != null && root.val == subRoot.val)
                //   ->  root == null || subRoot == null || root.val != subRoot.val
                // Together with the first if (not both null), that is exactly one of:
                //  - root == null (so subRoot != null): subRoot has a node where root has none
                //  - subRoot == null (so root != null): root has a node where subRoot has none
                //  - both exist, root.val != subRoot.val: same position, different value
                // Each one is a difference, so the code below returns false.
                if (root == null) {
                    System.out.println("root == null");
                    System.out.println("  root is null but subRoot is node " + subRoot.val
                            + ": subRoot has a node where root has none (the shapes differ)");
                    System.out.println("  subRoot != null and root.val == subRoot.val are not checked: && stops at the first false part");
                } else if (subRoot == null) {
                    System.out.println("root != null && subRoot == null");
                    System.out.println("  root is node " + root.val
                            + " but subRoot is null: root has a node where subRoot has none (extra nodes below a match)");
                    System.out.println("  root.val == subRoot.val is not checked: && stops at the first false part");
                } else {
                    System.out.println("root != null && subRoot != null && root.val != subRoot.val");
                    System.out.println("  root.val = " + root.val + " != subRoot.val = " + subRoot.val
                            + " (both nodes exist, in the same position, with different values)");
                }
            }
            // Reached only when the if above did not return: this pair is a difference.
            System.out.println("return false");
            System.out.println("  sameTree(" + nodeName(root) + ", " + nodeName(subRoot) + ") returns false");
            return false;
        }
    }

    /*
    // Java Solution
    class Solution {
        public boolean isSubtree(TreeNode root, TreeNode subRoot) {
            if (subRoot == null) {
                return true;
            }
            if (root == null) {
                return false;
            }

            if (sameTree(root, subRoot)) {
                return true;
            }
            return isSubtree(root.left, subRoot) ||
                   isSubtree(root.right, subRoot);
        }

        // returns true if the trees at root and subRoot are the same (LeetCode 100)
        public boolean sameTree(TreeNode root, TreeNode subRoot) {
            if (root == null && subRoot == null) {
                return true;
            }
            if (root != null && subRoot != null && root.val == subRoot.val) {
                return sameTree(root.left, subRoot.left) &&
                       sameTree(root.right, subRoot.right);
            }
            return false;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def isSubtree(self, root: Optional[TreeNode], subRoot: Optional[TreeNode]) -> bool:
            if not subRoot:
                return True
            if not root:
                return False

            if self.same_tree(root, subRoot):
                return True
            return (self.isSubtree(root.left, subRoot) or
                    self.isSubtree(root.right, subRoot))

        # returns True if the trees at root and sub_root are the same (LeetCode 100)
        def same_tree(self, root: Optional[TreeNode], sub_root: Optional[TreeNode]) -> bool:
            if not root and not sub_root:
                return True
            if root and sub_root and root.val == sub_root.val:
                return (self.same_tree(root.left, sub_root.left) and
                        self.same_tree(root.right, sub_root.right))
            return False
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2 (extra nodes below a match), 3, 1, 4, 5, 6, 7, 8, 10, 9 <<<

        // Test 1 hits every branch of isSubtree except subRoot == null (Test 9): root == null
        // (the missing children), root != null, same false (root's nodes 1, 2, 3), same true
        // (root's node 4: return true at once), inLeft false so the right subtree is searched
        // (root's nodes 1 and 2), inLeft true so it is skipped (root's node 3), result true
        // (root's node 1) and false (root's node 2).
        // In sameTree it reaches the base case, the matching pair branch, leftSame true, result
        // true and the difference "different values" (1 vs 4, 2 vs 4, 3 vs 4).
        // Not reached in sameTree, since root's values are distinct and so only root's node 4
        // gets past the first pair: leftSame false (Tests 2, 4), the differences "root has a
        // node where subRoot has none" (Tests 2, 4) and "subRoot has a node where root has
        // none" (Tests 5, 10). Also not reached: false at the top (Tests 2, 4, 5, 8, 10).
        //
        // root:
        //                       1
        //                 /           \
        //           2                       3
        //                                /     \
        //                             4           5
        //                           /
        //                          6
        //
        // subRoot:
        //     4
        //   /
        //  6
        TreeNode root1 = buildTree(1, 2, 3, null, null, 4, 5, 6);
        TreeNode subRoot1 = buildTree(4, 6);
        System.out.println("Test 1 input:  root = " + treeToString(root1) + ", subRoot = " + treeToString(subRoot1));
        System.out.println("Test 1 output: " + solution.isSubtree(root1, subRoot1));    // true
        System.out.println("-----------------");

        // // Test 2. Best test to start with: a match must include EVERYTHING below it. Root's
        // // node 2 has subRoot's value, but it has a child (3) where subRoot's node 2 has none,
        // // so sameTree(2, 2) is false. Root's node 3 is then tried too: false.
        // //
        // // root:
        // //           1
        // //        /
        // //     2
        // //   /
        // //  3
        // //
        // // subRoot:
        // //  2
        // TreeNode root2 = buildTree(1, 2, null, 3);
        // TreeNode subRoot2 = buildTree(2);
        // System.out.println("Test 2 input:  root = " + treeToString(root2) + ", subRoot = " + treeToString(subRoot2));
        // System.out.println("Test 2 output: " + solution.isSubtree(root2, subRoot2));    // false
        // System.out.println("-----------------");

        // // Test 3. LeetCode Example 1. Found at root's node 4, the root's left child
        // //
        // // root:
        // //           3
        // //        /     \
        // //     4           5
        // //   /   \
        // //  1     2
        // //
        // // subRoot:
        // //     4
        // //   /   \
        // //  1     2
        // TreeNode root3 = buildTree(3, 4, 5, 1, 2);
        // TreeNode subRoot3 = buildTree(4, 1, 2);
        // System.out.println("Test 3 input:  root = " + treeToString(root3) + ", subRoot = " + treeToString(subRoot3));
        // System.out.println("Test 3 output: " + solution.isSubtree(root3, subRoot3));    // true
        // System.out.println("-----------------");

        // // Test 4. LeetCode Example 2. Like Test 3, but root's node 2 has an extra child 0:
        // // sameTree(4, 4) fails at the pair (0, null)
        // //
        // // root:
        // //                       3
        // //                 /           \
        // //           4                       5
        // //        /     \
        // //     1           2
        // //               /
        // //              0
        // //
        // // subRoot:
        // //     4
        // //   /   \
        // //  1     2
        // TreeNode root4 = buildTree(3, 4, 5, 1, 2, null, null, null, null, 0);
        // TreeNode subRoot4 = buildTree(4, 1, 2);
        // System.out.println("Test 4 input:  root = " + treeToString(root4) + ", subRoot = " + treeToString(subRoot4));
        // System.out.println("Test 4 output: " + solution.isSubtree(root4, subRoot4));    // false
        // System.out.println("-----------------");

        // // Test 5. subRoot has a node where root has none: sameTree(4, 4) fails at the pair
        // // (null, 2), since root's node 4 has no right child
        // //
        // // root:
        // //           3
        // //        /     \
        // //     4           5
        // //   /
        // //  1
        // //
        // // subRoot:
        // //     4
        // //   /   \
        // //  1     2
        // TreeNode root5 = buildTree(3, 4, 5, 1);
        // TreeNode subRoot5 = buildTree(4, 1, 2);
        // System.out.println("Test 5 input:  root = " + treeToString(root5) + ", subRoot = " + treeToString(subRoot5));
        // System.out.println("Test 5 output: " + solution.isSubtree(root5, subRoot5));    // false
        // System.out.println("-----------------");

        // // Test 6. The whole tree is subRoot: found by the very first sameTree call
        // //
        // // root:
        // //     1
        // //   /   \
        // //  2     3
        // //
        // // subRoot:
        // //     1
        // //   /   \
        // //  2     3
        // TreeNode root6 = buildTree(1, 2, 3);
        // TreeNode subRoot6 = buildTree(1, 2, 3);
        // System.out.println("Test 6 input:  root = " + treeToString(root6) + ", subRoot = " + treeToString(subRoot6));
        // System.out.println("Test 6 output: " + solution.isSubtree(root6, subRoot6));    // true
        // System.out.println("-----------------");

        // // Test 7. subRoot is a single leaf, found in the right subtree after the left one
        // // fails
        // //
        // // root:
        // //     1
        // //   /   \
        // //  2     3
        // //
        // // subRoot:
        // //  3
        // TreeNode root7 = buildTree(1, 2, 3);
        // TreeNode subRoot7 = buildTree(3);
        // System.out.println("Test 7 input:  root = " + treeToString(root7) + ", subRoot = " + treeToString(subRoot7));
        // System.out.println("Test 7 output: " + solution.isSubtree(root7, subRoot7));    // true
        // System.out.println("-----------------");

        // // Test 8. subRoot's value is nowhere in root: every sameTree call fails at its first
        // // pair, and every node of root is tried
        // //
        // // root:
        // //     1
        // //   /   \
        // //  2     3
        // //
        // // subRoot:
        // //  4
        // TreeNode root8 = buildTree(1, 2, 3);
        // TreeNode subRoot8 = buildTree(4);
        // System.out.println("Test 8 input:  root = " + treeToString(root8) + ", subRoot = " + treeToString(subRoot8));
        // System.out.println("Test 8 output: " + solution.isSubtree(root8, subRoot8));    // false
        // System.out.println("-----------------");

        // // Test 9. Outside LeetCode's constraints (subRoot has at least 1 node): an empty
        // // subRoot is a subtree of every tree, so the first call returns true at once
        // //
        // // root:
        // //  1
        // //
        // // subRoot:
        // // (empty tree)
        // TreeNode root9 = buildTree(1);
        // TreeNode subRoot9 = buildTree();
        // System.out.println("Test 9 input:  root = " + treeToString(root9) + ", subRoot = " + treeToString(subRoot9));
        // System.out.println("Test 9 output: " + solution.isSubtree(root9, subRoot9));    // true
        // System.out.println("-----------------");

        // // Test 10. subRoot is bigger than root: the values match at the top, but subRoot has
        // // a node (2) where root has none
        // //
        // // root:
        // //  1
        // //
        // // subRoot:
        // //     1
        // //   /
        // //  2
        // TreeNode root10 = buildTree(1);
        // TreeNode subRoot10 = buildTree(1, 2);
        // System.out.println("Test 10 input:  root = " + treeToString(root10) + ", subRoot = " + treeToString(subRoot10));
        // System.out.println("Test 10 output: " + solution.isSubtree(root10, subRoot10));    // false
        // System.out.println("-----------------");
    }
}
