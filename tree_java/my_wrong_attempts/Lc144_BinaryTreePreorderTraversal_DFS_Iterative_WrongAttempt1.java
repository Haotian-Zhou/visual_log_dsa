// Run: java Lc144_BinaryTreePreorderTraversal_DFS_Iterative_WrongAttempt1.java

import java.util.*;

public class Lc144_BinaryTreePreorderTraversal_DFS_Iterative_WrongAttempt1 {

    // Print-only helper: names a node by its value, or "null" when there is no node,
    // e.g. 4 or null.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String nodeName(TreeNode node) {
        if (node == null) {
            return "null";
        }
        return String.valueOf(node.val);
    }

    // Print-only helper: shows the entries of the deque from its FRONT to its BACK, by node
    // value, with null for a null entry, e.g. [3, 4]. An empty deque shows as [].
    // pop takes the first entry shown; add puts a new entry after the last one shown.
    // It does NOT take part in the solution logic; it only builds text to print.
    // Java note: iterating a Deque goes from the front (head) to the back (tail).
    private static String stackToString(Deque<TreeNode> stack) {
        List<String> vals = new ArrayList<>();
        for (TreeNode node : stack) {
            vals.add(nodeName(node));
        }
        return vals.toString();
    }

    // Print-only helper: the real (non-null) nodes waiting in the deque, front first,
    // e.g. [3, 4] for the deque [3, null, 4]. The nulls are left out.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static List<Integer> realNodes(Deque<TreeNode> stack) {
        List<Integer> vals = new ArrayList<>();
        for (TreeNode node : stack) {
            if (node != null) {
                vals.add(node.val);
            }
        }
        return vals;
    }

    // Print-only check helper (for the log only): the correct preorder of the tree below
    // node, added to out, e.g. [1, 2, 4, 3] for [1, 2, 3, null, 4]. The log compares res
    // with it after every add. The solution never calls it.
    private static void preorderOf(TreeNode node, List<Integer> out) {
        if (node == null) {
            return;
        }
        out.add(node.val);
        preorderOf(node.left, out);
        preorderOf(node.right, out);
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
        // ===== TRAVERSAL: DFS, iterative, PREORDER (MEANT) -> BROKEN: add + pop = FIRST IN, FIRST OUT =====
        //   Search: Depth-First Search (DFS): follow one path all the way down before
        //           trying the next one.
        //   Style:  iterative: cur walks down the left children, and a Deque saves each
        //           node's right child (or null) for later, doing the job of the
        //           recursion's call stack.
        //   Order:  PREORDER is what the code means to do: a node is added
        //           (res.add(cur.val)) as soon as cur reaches it, BEFORE any node below it.
        //           That part is right. But the saved right children come back in the
        //           wrong order (see the !!! lines below), so the REAL visit order is NOT
        //           preorder. Test 1 visits 1, 2, 3, 4 (preorder: 1, 2, 4, 3).
        //   !!! THE "STACK" IS REALLY A QUEUE: add PUTS AT THE BACK, pop TAKES FROM THE FRONT !!!
        //   !!! FIRST IN, FIRST OUT -> NOT PREORDER (NODE -> LEFT -> RIGHT)                    !!!
        //   A Deque has two ends. push and pop both work at the FRONT; add works at the BACK:
        //       stack.add(cur.right);   // goes to the BACK    -> behind everything saved earlier
        //       cur = stack.pop();      // comes from the FRONT -> the EARLIEST saved entry
        //   So the right child saved FIRST (the highest one up the tree) comes out first, but
        //   preorder needs the one saved LAST (the deepest): its subtree is the next one.
        //   Test 1 [1,2,3,null,4]:     1
        //                            /   \
        //                           2     3
        //                            \
        //                             4
        //       THIS CODE (first in, first out): 1, 2, 3, 4
        //       USUAL PREORDER:                  1, 2, 4, 3
        //       (1, 2, 3, 4 happens to be level order here, but it is not level order either:
        //       Test 3 visits 1, 2, 4, 3, 6, 5, 7.)
        //   USUAL PREORDER ALTERNATIVE (= THE FIX): save at the FRONT, the end pop takes from:
        //       stack.push(cur.right);  // goes to the FRONT -> ON TOP -> popped NEXT
        //       cur = stack.pop();      // comes from the FRONT
        //   RULE: on a Deque used as a stack, use push and pop (both at the front), never add.
        //   !!! ================================================================================ !!!
        //   Does the order matter here? Yes: the answer IS the visit order, so a wrong order
        //           is a wrong answer.
        //   Compare: Lc144_..._DFS_Recursive is PREORDER (the call stack comes back to the
        //           deepest node first); Lc144_..._DFS_Iterative is this same loop with
        //           stack.push: real PREORDER.
        // ==================================================================================================
        //
        // ===================== MY WRONG ATTEMPT (fails on LeetCode) =====================
        // The code below is kept exactly as I wrote it. Only comments and prints were added,
        // so the trace shows where and why it goes wrong.
        //
        // Pattern I was going for: iterative Depth-First Search (DFS), preorder, with a stack.
        // cur walks down the left children, adding every node it reaches (a node comes first
        // in preorder), and saves each node's right child on the stack for later. When the
        // walk to the left ends (cur == null), it pops the right child saved MOST RECENTLY:
        // it belongs to the deepest node whose left subtree is finished, which is exactly the
        // subtree that comes next in preorder.
        //
        // THE BUG: stack.add(cur.right) instead of stack.push(cur.right).
        //   On a Deque, add is addLast: it puts the entry at the BACK. pop is removeFirst: it
        //   takes the entry at the FRONT. Used together they make a queue (first in, first
        //   out), not a stack (last in, first out). So when two real right children are
        //   waiting at the same time, the one saved EARLIER (higher up the tree) comes out
        //   first, while preorder needs the one saved LATER (deeper down) first.
        //   Smallest failing input, [1, 2, 3, null, 4] (Test 1):
        //     cur = 1:    add 1, add(3)    -> stack (front -> back) [3],       cur = 2
        //     cur = 2:    add 2, add(4)    -> stack [3, 4] (4 goes BEHIND 3),  cur = null
        //     cur = null: pop takes the FRONT -> cur = 3, stack [4]
        //                 (but node 4, node 2's right child, comes next in preorder)
        //     cur = 3:    add 3 (WRONG: preorder has 4 here), add(null) -> [4, null], cur = null
        //     cur = null: pop -> cur = 4, stack [null]
        //     cur = 4:    add 4, add(null) -> [null, null], cur = null
        //     cur = null: pop -> null, then pop -> null: the stack is empty and the loop ends
        //   The code returns [1, 2, 3, 4], but the real answer is [1, 2, 4, 3].
        //   In short: add and pop work at opposite ends of the Deque, so node 3 (saved by
        //   node 1) jumps ahead of node 4 (saved later by node 2), whose subtree comes first.
        //
        // ========== !!! Java stack.add(x) is NOT Python's stack.append(x) !!! ==========
        //   Python:  stack = []; stack.append(x); stack.pop()
        //            append adds at the END of the list, and pop() takes from the END too:
        //            the same end -> last in, first out -> a real stack.
        //            -> the usual Python preorder (the Python block of
        //               Lc144_..._DFS_Iterative) is correct.
        //   Java:    Deque<TreeNode> stack = new LinkedList<>(); stack.add(x); stack.pop()
        //            add is addLast: it adds at the BACK. pop is removeFirst: it takes from
        //            the FRONT. Opposite ends -> first in, first out -> a queue.
        //            -> this is the bug in this file.
        //   The Java that matches Python's append + pop works at one end:
        //       stack.push(x);   ...   stack.pop();            // both at the FRONT (usual)
        //       stack.addLast(x); ...  stack.removeLast();     // or both at the BACK
        //   And the Python that matches this buggy Java takes from the other end:
        //       stack = deque(); stack.append(x); stack.popleft()
        //   (That is why the Python block below uses deque and popleft, not a list and pop():
        //   pop() would quietly fix the bug.)
        //   Easy trap when translating Python's stack.append to Java: on a Deque, append is push.
        // ==============================================================================
        //
        // Why many tests still pass (including LeetCode Examples 1, 3 and 4):
        //   The answer goes wrong exactly when two real (non-null) right children are waiting
        //   at the same time (checked on all 23,714 tree shapes with up to 10 nodes). With at
        //   most one real node waiting, the others are nulls: popping a null only makes cur
        //   null again, so that one real node is the next node walked, whichever end it sits at.
        //   - LeetCode Example 1 [1, null, 2, 3] (Test 5): node 1 saves node 2, which is popped
        //     before anything else is saved; then only nulls wait.
        //   - [1, 2, 3] (Test 8): node 2 has no right child, so node 3 is the only real node
        //     ever waiting.
        //   - A chain of left children (Test 9), one node (LeetCode Example 4, Test 7) and the
        //     empty tree (LeetCode Example 3, Test 6): only nulls are ever saved.
        //   - Every tree with up to 3 nodes passes, and Test 1 is the only 4-node tree that
        //     fails. 2,585 of the 6,918 tree shapes with up to 9 nodes pass.
        //   It fails as soon as a node with a right child sits in the left subtree of another
        //   node with a right child: LeetCode Example 2 (Test 4) fails.
        //
        // THE FIX: push the right child, so it goes to the FRONT, where pop takes from:
        //     stack.push(cur.right);
        // push is addFirst, so the entry saved last is popped first (last in, first out). The
        // most recently saved right child belongs to the deepest node whose left subtree is
        // finished, which is exactly the subtree that comes next in preorder.
        // Time (fixed version): O(n): each node is added once and saves exactly one entry
        // (its right child, or null), so there are n saves and n pops, 2n passes in total.
        // Space: O(h), h = the tree's height: the stack holds at most one saved entry per node
        // on the current path from the root. The result list res itself takes O(n).
        // =================================================================================
        public List<Integer> preorderTraversal(TreeNode root) {
            // Print-only: the correct preorder, for the OK / WRONG check after each add.
            // The solution logic never reads it.
            List<Integer> expected = new ArrayList<>();
            preorderOf(root, expected);

            // Java note: collections hold objects, so the list holds Integer, not int.
            List<Integer> res = new ArrayList<>();
            System.out.println("List<Integer> res = new ArrayList<>()");
            System.out.println("  res starts empty: " + res);

            // Java note: ArrayDeque would throw NullPointerException on add(null), and this
            // code saves null (cur.right of a node with no right child). LinkedList also
            // implements Deque and accepts null.
            Deque<TreeNode> stack = new LinkedList<>();
            System.out.println("Deque<TreeNode> stack = new LinkedList<>()");
            System.out.println("  stack (front -> back): " + stackToString(stack)
                    + " (right children saved for later, null for a missing one;"
                    + " add puts at the BACK, pop takes from the FRONT)");

            TreeNode cur = root;
            System.out.println("TreeNode cur = root");
            if (cur != null) {
                System.out.println("  cur = " + cur.val + " (the next subtree to walk: the whole tree)");
            } else {
                System.out.println("  cur = null (the tree is empty: nothing to walk)");
            }
            printTree("whole tree:", root);
            System.out.println("  correct preorder (print-only check): " + expected);

            System.out.println("while(cur != null || !stack.isEmpty()){");
            System.out.println("  each pass either adds cur, saves its right child and goes left,"
                    + " or (when cur is null) pops a saved entry");
            while(cur != null || !stack.isEmpty()){
                System.out.println("\n=== cur = " + nodeName(cur) + ", stack (front -> back): "
                        + stackToString(stack) + " ===");
                System.out.println("  res = " + res);

                // Print-only: why the loop runs this pass. || stops at the first true part.
                System.out.println("cur != null || !stack.isEmpty()");
                if (cur != null) {
                    System.out.println("  cur != null is true (cur = " + cur.val + ": a node to add)");
                    System.out.println("  !stack.isEmpty() is not checked: || stops at the first true part");
                } else {
                    System.out.println("  cur != null is false (cur = null: the walk to the left has ended)");
                    System.out.println("  !stack.isEmpty() is true (front = " + nodeName(stack.peekFirst())
                            + ": a saved entry to pop)");
                }

                if(cur != null){
                    System.out.println("cur != null");
                    printTree("subtree at cur = " + cur.val + ":", cur);

                    // Preorder: the node itself comes before anything in its subtrees.
                    // >>> PREORDER VISIT: the node is added here, before any node below it <<<
                    res.add(cur.val);
                    System.out.println("res.add(cur.val)");
                    System.out.println("  res: " + res.subList(0, res.size() - 1) + " -> " + res);
                    // Print-only check: does res still match the start of the correct preorder?
                    if (res.equals(expected.subList(0, res.size()))) {
                        System.out.println("  OK: res matches the start of the preorder " + expected);
                    } else if (res.subList(0, res.size() - 1).equals(expected.subList(0, res.size() - 1))) {
                        System.out.println("  WRONG: res = " + res + ", but the preorder starts "
                                + expected.subList(0, res.size()) + " -> node " + cur.val + " is where preorder has node "
                                + expected.get(res.size() - 1) + ": the stack handed out the wrong saved node");
                    } else {
                        System.out.println("  WRONG: res = " + res + ", but the preorder starts "
                                + expected.subList(0, res.size()) + " -> res already went wrong at an earlier add,"
                                + " so it cannot match again");
                    }

                    // Print-only: what add is about to do. The solution logic never reads these.
                    List<Integer> waiting = realNodes(stack);
                    if (cur.right == null) {
                        System.out.println("  next: add null at the BACK (node " + cur.val
                                + " has no right child): harmless, popping it later does nothing");
                    } else if (waiting.isEmpty()) {
                        System.out.println("  next: add node " + cur.right.val + " at the BACK: no other real node"
                                + " is waiting, so front or back makes no difference yet");
                    } else {
                        System.out.println("  BUG AHEAD: node " + cur.right.val + " goes to the BACK, behind "
                                + waiting + " (saved earlier). pop takes from the front, so it hands out " + waiting
                                + " first, but node " + cur.right.val
                                + " is deeper: its subtree comes first in preorder");
                    }

                    // BUG: add puts cur.right at the BACK of the deque, but pop below takes from
                    // the FRONT, so the saved right children come out oldest first (a queue), not
                    // newest first (a stack).
                    // !!! Unlike Python's stack.append, which goes on the same end stack.pop() takes from. !!!
                    // See THE FIX (stack.push(cur.right)).
                    // Original-code quirk (not the bug): cur.right is saved even when it is null.
                    // That is fine: a popped null just makes cur null again, so the next pass pops
                    // again, and every null is popped once, so the loop still ends. It needs a
                    // Deque that accepts null (see the Java note on the stack above).
                    // Usual interview form (with the fix): if (cur.right != null) stack.push(cur.right);
                    stack.add(cur.right);
                    System.out.println("stack.add(cur.right)");
                    System.out.println("  stack (front -> back): " + stackToString(stack));
                    if (cur.right != null && !waiting.isEmpty()) {
                        System.out.println("  node " + cur.right.val + " is now LAST in line, but it is the one"
                                + " preorder needs FIRST among " + realNodes(stack));
                    }

                    // Print-only: cur's value before it moves down. The solution logic never reads it.
                    int curBefore = cur.val;
                    cur = cur.left;
                    System.out.println("cur = cur.left");
                    if (cur != null) {
                        System.out.println("  cur: " + curBefore + " -> " + cur.val + " (down to node "
                                + curBefore + "'s left child, added next pass)");
                    } else {
                        System.out.println("  cur: " + curBefore + " -> null (node " + curBefore
                                + " has no left child: next pass pops)");
                    }
                } else {
                    System.out.println("cur == null");

                    // Print-only: what pop is about to take. The solution logic never reads these.
                    TreeNode front = stack.peekFirst();
                    List<Integer> waiting = realNodes(stack);
                    if (front != null && waiting.size() > 1) {
                        System.out.println("  BUG: pop takes node " + front.val + " from the FRONT (saved earliest),"
                                + " but " + waiting.subList(1, waiting.size()) + " (saved later, deeper) is still"
                                + " waiting and comes first in preorder");
                    } else if (front != null) {
                        System.out.println("  OK here: node " + front.val + " is the only real node waiting,"
                                + " so front or back gives the same node");
                    } else {
                        System.out.println("  the front entry is null: popping it does nothing");
                    }

                    // The other half of the bug: pop takes from the FRONT, where the EARLIEST
                    // added entry sits (add put every entry at the back).
                    cur = stack.pop();
                    System.out.println("cur = stack.pop()");
                    if (cur != null) {
                        System.out.println("  cur: null -> " + cur.val + " (popped node " + cur.val
                                + " from the front: walk its subtree next)");
                    } else if (!stack.isEmpty()) {
                        System.out.println("  cur: null -> null (popped null: it was saved for a node with no"
                                + " right child, so nothing to walk; next pass pops again)");
                    } else {
                        System.out.println("  cur: null -> null (popped null: it was saved for a node with no"
                                + " right child, and the stack is now empty)");
                    }
                    System.out.println("  stack (front -> back): " + stackToString(stack));
                }

                System.out.println("  end of pass: cur = " + nodeName(cur) + ", stack (front -> back): "
                        + stackToString(stack) + ", res = " + res);
            }
            // Print-only: why the loop ended.
            // NOT (cur != null || !stack.isEmpty())  ->  cur == null && stack.isEmpty()
            System.out.println("cur == null && stack.isEmpty()");
            if (root == null) {
                System.out.println("  cur == null (cur = root = null: the tree is empty)");
                System.out.println("  stack.isEmpty() is true (nothing was ever saved): the loop never ran");
            } else {
                // A pass that adds a node also saves an entry, so the stack is not empty after
                // it: the loop always ends on a pass that pops the last entry, a null.
                System.out.println("  cur == null (the last pass popped null)");
                System.out.println("  stack.isEmpty() is true (every saved entry has been popped)");
            }
            printTree("whole tree (never changed by the traversal):", root);

            System.out.println("return res");
            if (res.equals(expected)) {
                System.out.println("Final result: " + res + " (what this wrong attempt returns; correct here)");
            } else {
                System.out.println("Final result: " + res + " (what this wrong attempt returns; WRONG: the preorder is "
                        + expected + ")");
            }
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

            while(cur != null || !stack.isEmpty()){
                if(cur != null){
                    res.add(cur.val);
                    stack.add(cur.right);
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
            stack = deque()
            cur = root

            while cur or stack:
                if cur:
                    res.append(cur.val)
                    stack.append(cur.right)
                    cur = cur.left
                else:
                    cur = stack.popleft()
            return res
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 1, 2, 3, 4, 5, 8, 9, 7, 6 <<<

        // Test 1. Best test to start with: the smallest failing input, and it reaches every
        // branch. Node 1 saves node 3 (no other real node waiting), node 2 saves node 4
        // behind it (BUG AHEAD), so pop hands out node 3 first (BUG) and res goes WRONG at 3.
        // Branches reached: cur != null and cur == null; OK (1, 2) and WRONG (3, 4); add of a
        // real node alone (3), behind another (4) and of null (3, 4); cur = cur.left to a
        // child (1 -> 2) and to null (2, 3, 4); pop of a node with a later one behind it (3),
        // of the only real node (4), of null with entries left and of the last null.
        // Not reached: the empty tree, where the loop never runs (Test 6).
        //
        //           1
        //        /     \
        //     2           3
        //       \
        //        4
        TreeNode root1 = buildTree(1, 2, 3, null, 4);
        System.out.println("Test 1 input:  " + treeToString(root1));
        List<Integer> result1 = solution.preorderTraversal(root1);
        System.out.println("Test 1 output: " + result1);    // [1, 2, 3, 4]  (WRONG: correct is [1, 2, 4, 3])
        System.out.println("-----------------");

        // // Test 2. Node 4, node 2's left child, is still in the right place (cur walks to it
        // // at once, it is never saved), but node 2's saved right child 5 waits behind
        // // node 3, so 3 comes out before 5.
        // //
        // //           1
        // //        /     \
        // //     2           3
        // //   /   \
        // //  4     5
        // TreeNode root2 = buildTree(1, 2, 3, 4, 5);
        // System.out.println("Test 2 input:  " + treeToString(root2));
        // List<Integer> result2 = solution.preorderTraversal(root2);
        // System.out.println("Test 2 output: " + result2);    // [1, 2, 4, 3, 5]  (WRONG: correct is [1, 2, 4, 5, 3])
        // System.out.println("-----------------");

        // // Test 3. Full tree with 3 levels: the result is neither preorder [1, 2, 4, 5, 3, 6, 7]
        // // nor level order [1, 2, 3, 4, 5, 6, 7]. Each left chain is walked in order, but the
        // // saved right children come out oldest first.
        // //
        // //           1
        // //        /     \
        // //     2           3
        // //   /   \       /   \
        // //  4     5     6     7
        // TreeNode root3 = buildTree(1, 2, 3, 4, 5, 6, 7);
        // System.out.println("Test 3 input:  " + treeToString(root3));
        // List<Integer> result3 = solution.preorderTraversal(root3);
        // System.out.println("Test 3 output: " + result3);    // [1, 2, 4, 3, 6, 5, 7]  (WRONG: correct is [1, 2, 4, 5, 3, 6, 7])
        // System.out.println("-----------------");

        // // Test 4. LeetCode Example 2. FAILS: node 2 saves node 5 behind node 3, so the whole
        // // right side (3, 8, 9) gets mixed into node 2's subtree.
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
        // List<Integer> result4 = solution.preorderTraversal(root4);
        // System.out.println("Test 4 output: " + result4);    // [1, 2, 4, 3, 5, 6, 8, 9, 7]  (WRONG: correct is [1, 2, 4, 5, 6, 7, 3, 8, 9])
        // System.out.println("-----------------");

        // // Test 5. LeetCode Example 1. PASSES: node 1 saves node 2, which is popped at once
        // // (node 1 has no left child); after that only nulls are ever waiting.
        // //
        // //           1
        // //              \
        // //                 2
        // //               /
        // //              3
        // TreeNode root5 = buildTree(1, null, 2, 3);
        // System.out.println("Test 5 input:  " + treeToString(root5));
        // List<Integer> result5 = solution.preorderTraversal(root5);
        // System.out.println("Test 5 output: " + result5);    // [1, 2, 3]  (correct)
        // System.out.println("-----------------");

        // // Test 6. LeetCode Example 3. PASSES: empty tree: cur = root = null and the stack is
        // // empty, so the loop never runs and res stays []
        // //
        // // (empty tree)
        // TreeNode root6 = buildTree();
        // System.out.println("Test 6 input:  " + treeToString(root6));
        // List<Integer> result6 = solution.preorderTraversal(root6);
        // System.out.println("Test 6 output: " + result6);    // []  (correct)
        // System.out.println("-----------------");

        // // Test 7. LeetCode Example 4. PASSES: single node: 1 is added and saves null, then
        // // the null is popped and the stack is empty
        // //
        // //  1
        // TreeNode root7 = buildTree(1);
        // System.out.println("Test 7 input:  " + treeToString(root7));
        // List<Integer> result7 = solution.preorderTraversal(root7);
        // System.out.println("Test 7 output: " + result7);    // [1]  (correct)
        // System.out.println("-----------------");

        // // Test 8. PASSES even though the deque is a queue: node 2 has no right child, so
        // // node 3 is the only real node ever waiting, and it comes out next from either end.
        // //
        // //     1
        // //   /   \
        // //  2     3
        // TreeNode root8 = buildTree(1, 2, 3);
        // System.out.println("Test 8 input:  " + treeToString(root8));
        // List<Integer> result8 = solution.preorderTraversal(root8);
        // System.out.println("Test 8 output: " + result8);    // [1, 2, 3]  (correct)
        // System.out.println("-----------------");

        // // Test 9. PASSES: a chain of left children saves only nulls, so the order the
        // // entries come out in never matters.
        // //
        // //           3
        // //        /
        // //     2
        // //   /
        // //  1
        // TreeNode root9 = buildTree(3, 2, null, 1);
        // System.out.println("Test 9 input:  " + treeToString(root9));
        // List<Integer> result9 = solution.preorderTraversal(root9);
        // System.out.println("Test 9 output: " + result9);    // [3, 2, 1]  (correct)
        // System.out.println("-----------------");
    }
}
