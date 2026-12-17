// Run: java Lc19_RemoveNthNodeFromEndOfList.java

import java.util.*;

public class Lc19_RemoveNthNodeFromEndOfList {

    // Print-only: every box printed by printList starts at this column, so the boxes and
    // the pointer markers inside them line up from one print to the next.
    private static final int LABEL_WIDTH = 31;

    // Print-only helper: names a node by its value, or "null" when there is no node,
    // e.g. 3 or null.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String nodeName(ListNode node) {
        if (node == null) {
            return "null";
        }
        return String.valueOf(node.val);
    }

    // Print-only helper: shows a linked list from the given node, e.g. 5 -> 4 -> 3 -> null.
    // An empty list (node == null) shows as just null.
    // It does NOT take part in the solution logic; it only builds text to print.
    // It follows next until null, so never call it on a list that may have a cycle
    // (use printList there, which stops at a node it has already shown).
    private static String listToString(ListNode head) {
        StringBuilder sb = new StringBuilder();
        ListNode cur = head;
        while (cur != null) {
            sb.append(cur.val).append(" -> ");
            cur = cur.next;
        }
        sb.append("null");
        return sb.toString();
    }

    // Print-only helper: shows a list that MAY have a cycle in a small box, with a marker
    // under each node a pointer points to. The label stays outside the box, on the list's line.
    // It walks the list once and stops at null or at the first node it has already shown,
    // so it always ends, even on a cycle. A cycle is drawn as a line from the last node
    // back up and over to the node it links to, e.g. for 3 -> 2 -> 0 -> -4 -> (back to 2):
    //                                ┌───────────────────────┐
    //                                │      ┌──────────────┐ │
    //                                │      ↓              │ │
    //   list (from head):            │ 3 -> 2 -> 0 -> -4 ──┘ │
    //                                │ ↑         ↑           │
    //                                │ slow      fast        │
    //                                └───────────────────────┘
    // A list without a cycle ends in null, and a pointer that is null gets its marker under it.
    // Two pointers on the same node share one ↑ and their names are stacked (slow above fast).
    // Pointers may be given in any order: once fast has gone round the loop it can be to the
    // left of slow, so the markers are sorted by column first.
    // It does NOT take part in the solution logic; it only displays the state.
    private static void printList(String label, ListNode head, String[] names, ListNode[] targets) {
        // Walk the list once, stopping at null or at the first node that is already shown.
        // Each shown node is written as "val -> ", and its starting column is remembered.
        // (Nodes are compared with ==, the same node object, never by value.)
        List<ListNode> shown = new ArrayList<>();
        List<Integer> shownCols = new ArrayList<>();
        StringBuilder text = new StringBuilder();
        int loopCol = -1;   // column of the node the last node links back to (-1 = no cycle)
        ListNode node = head;
        while (node != null) {
            int seenAt = -1;
            for (int i = 0; i < shown.size(); i++) {
                if (shown.get(i) == node) {
                    seenAt = i;
                }
            }
            if (seenAt >= 0) {
                loopCol = shownCols.get(seenAt);
                break;
            }
            shown.add(node);
            shownCols.add(text.length());
            text.append(node.val).append(" -> ");
            node = node.next;
        }

        int nullCol = -1;   // column of the trailing null (-1 = no null: the list loops)
        int endCol = -1;    // column of the ┘ where the link back starts (-1 = no cycle)
        if (loopCol < 0) {
            nullCol = text.length();
            text.append("null");
        } else {
            // Replace the last " -> " with a line that turns up, to go back to the loop node
            text.setLength(text.length() - 4);
            text.append(" ──┘");
            endCol = text.length() - 1;
        }

        // Column of each pointer's node (-1 = the pointer's node is not in this list)
        int[] cols = new int[targets.length];
        for (int k = 0; k < targets.length; k++) {
            cols[k] = -1;
            if (targets[k] == null) {
                cols[k] = nullCol;
            }
            for (int i = 0; i < shown.size(); i++) {
                if (shown.get(i) == targets[k]) {
                    cols[k] = shownCols.get(i);
                }
            }
        }

        // Pointer indexes sorted left to right by column (stable: on a tie, the given order
        // is kept, so names on the same node stack in the order they were passed)
        int[] order = new int[targets.length];
        for (int k = 0; k < order.length; k++) {
            int j = k;
            while (j > 0 && cols[order[j - 1]] > cols[k]) {
                order[j] = order[j - 1];
                j--;
            }
            order[j] = k;
        }

        // Rows inside the box: the two loop-back rows (only for a cycle), the list,
        // the ↑ line, then one or more name lines
        List<StringBuilder> rows = new ArrayList<>();
        if (loopCol >= 0) {
            StringBuilder top = new StringBuilder(" ".repeat(loopCol) + "┌");
            while (top.length() < endCol) {
                top.append('─');
            }
            top.append('┐');
            StringBuilder down = new StringBuilder(" ".repeat(loopCol) + "↓");
            while (down.length() < endCol) {
                down.append(' ');
            }
            down.append('│');
            rows.add(top);
            rows.add(down);
        }
        int listRow = rows.size();
        rows.add(text);

        // Arrow line: one ↑ under each node that a pointer points to
        StringBuilder arrows = new StringBuilder();
        for (int i = 0; i < order.length; i++) {
            int k = order[i];
            if (cols[k] < 0 || arrows.length() > cols[k]) {
                continue;
            }
            while (arrows.length() < cols[k]) {
                arrows.append(' ');
            }
            arrows.append('↑');
        }
        rows.add(arrows);

        // Name lines: each name goes on the first line where it fits under its ↑
        // with at least one space before it; otherwise it starts a new line below
        int firstNameRow = rows.size();
        for (int i = 0; i < order.length; i++) {
            int k = order[i];
            if (cols[k] < 0) {
                continue;
            }
            int row = firstNameRow;
            while (row < rows.size() && rows.get(row).length() + 1 > cols[k]) {
                row++;
            }
            if (row == rows.size()) {
                rows.add(new StringBuilder());
            }
            StringBuilder nameLine = rows.get(row);
            while (nameLine.length() < cols[k]) {
                nameLine.append(' ');
            }
            nameLine.append(names[k]);
        }

        // The box is as wide as its widest row
        int inner = 0;
        for (int r = 0; r < rows.size(); r++) {
            inner = Math.max(inner, rows.get(r).length());
        }

        // Pad the label so the box always starts at column LABEL_WIDTH
        StringBuilder labelPad = new StringBuilder("  " + label);
        while (labelPad.length() < LABEL_WIDTH) {
            labelPad.append(' ');
        }
        String blankPad = " ".repeat(LABEL_WIDTH);

        System.out.println(blankPad + "┌" + "─".repeat(inner + 2) + "┐");
        for (int r = 0; r < rows.size(); r++) {
            String pad = r == listRow ? labelPad.toString() : blankPad;
            String row = rows.get(r).toString();
            System.out.println(pad + "│ " + row + " ".repeat(inner - row.length()) + " │");
        }
        System.out.println(blankPad + "└" + "─".repeat(inner + 2) + "┘");
    }

    // Print-only helper: printList with one pointer, e.g. printList("...", head, "head", head).
    private static void printList(String label, ListNode head, String name, ListNode target) {
        printList(label, head, new String[]{name}, new ListNode[]{target});
    }

    // Print-only helper: printList with two pointers, e.g. printList("...", dummy, "dummy", dummy, "head", head).
    private static void printList(String label, ListNode head,
                                  String name1, ListNode target1, String name2, ListNode target2) {
        printList(label, head, new String[]{name1, name2}, new ListNode[]{target1, target2});
    }

    // Print-only helper: printList with three pointers, e.g.
    // printList("...", dummy, "dummy", dummy, "left", left, "right", right).
    private static void printList(String label, ListNode head, String name1, ListNode target1,
                                  String name2, ListNode target2, String name3, ListNode target3) {
        printList(label, head, new String[]{name1, name2, name3},
                new ListNode[]{target1, target2, target3});
    }

    // Print-only helper: names a node for the log, calling the dummy node "dummy" instead of
    // its value 0, e.g. dummy, 3 or null.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String nameWithDummy(ListNode node, ListNode dummy) {
        if (node == dummy) {
            return "dummy";
        }
        return nodeName(node);
    }

    // Input helper: builds a linked list from values, e.g. buildList(1, 2, 3) -> 1 -> 2 -> 3.
    // It does NOT take part in the solution logic; it only builds test input.
    private static ListNode buildList(int... vals) {
        ListNode dummy = new ListNode(0);
        ListNode tail = dummy;
        for (int k = 0; k < vals.length; k++) {
            tail.next = new ListNode(vals[k]);
            tail = tail.next;
        }
        return dummy.next;
    }

    // LeetCode's definition of a singly linked list node.
    static class ListNode {
        int val;
        ListNode next;

        ListNode() {
        }

        ListNode(int val) {
            this.val = val;
        }

        ListNode(int val, ListNode next) {
            this.val = val;
            this.next = next;
        }
    }

    static class Solution {

        // LeetCode 19. Remove Nth Node From End of List
        // Remove the n-th node counting from the end of the list (the last node is n = 1)
        // and return the head, e.g. 1 2 3 4 5 with n = 2 -> 1 2 3 5.
        //
        // In the comments and the log, "node 3" means the node whose value is 3
        // (every test uses distinct values, so each name points to exactly one node).
        // The dummy node is created with value 0, so in the boxes the 0 at the front is the
        // dummy (the tests never use 0 as a value, so 0 always means the dummy).
        //
        // Classic pattern: Two Pointers with a fixed gap, plus a Dummy Node.
        //   Part 1. right moves n nodes ahead, while left waits on the dummy.
        //   Part 2. left and right move together, one node per step, so the gap between them
        //           never changes, until right goes past the last node (right == null).
        //   Part 3. left is now right before the node to remove: skip it with
        //           left.next = left.next.next.
        // Why it works: count the dummy as position 0, the nodes as 1..L (L = list length) and
        // the null after the last node as position L + 1.
        //  - After Part 1, left is at 0 and right at 1 + n (head is 1, plus n steps):
        //    right is n + 1 steps ahead of left.
        //  - Part 2 ends with right at L + 1, so left is at L + 1 - (n + 1) = L - n.
        //  - The n-th node from the end is at position L - n + 1, which is exactly left.next.
        // Why the dummy: to remove a node you change the next of the node BEFORE it. The head
        // has no node before it, so without the dummy, removing the head (n == L) would need
        // its own special case. With the dummy, the head is just another node with a node
        // before it, and dummy.next is always the current head of the answer.
        // Time: O(L): right walks the list once (Parts 1 and 2 together), left walks part of it.
        // Space: O(1): only a few pointers; the node is removed by changing one link.
        public ListNode removeNthFromEnd(ListNode head, int n) {
            // LeetCode guarantees at least 1 node and 1 <= n <= L, so head is never null.
            System.out.println("removeNthFromEnd(head = " + head.val + ", n = " + n + ")");
            printList("list (from head):", head, "head", head);

            // Print-only: n as it was given. The loop below counts n down to 0, but the
            // explanations need the original value. The solution logic never reads it.
            int nGiven = n;

            System.out.println("\n=== Part 1: set up the pointers, then move right n = " + n + " node(s) ahead ===");
            // Java note: this uses LeetCode's two-argument constructor ListNode(int val, ListNode next).
            ListNode dummy = new ListNode(0, head);
            System.out.println("ListNode dummy = new ListNode(0, head)");
            System.out.println("  a new node with value 0 in front of head: dummy.next = " + head.val);
            printList("list (from dummy):", dummy, "dummy", dummy, "head", head);

            ListNode left = dummy;
            System.out.println("ListNode left = dummy");
            System.out.println("  left starts on the dummy, the node before head");

            // right starts on head, one step ahead of left. After n more steps it is
            // n + 1 steps ahead of left (see the position count at the top).
            ListNode right = head;
            System.out.println("ListNode right = head");
            System.out.println("  right starts on head = " + right.val + ", one step ahead of left");
            printList("list (from dummy):", dummy, "dummy", dummy, "left", left, "right", right);

            // Print-only: mark where the loop starts, before its first pass
            System.out.println("\nwhile (n > 0) {");
            System.out.println("  each pass moves right one node and counts n down by 1");

            // n <= L (LeetCode's constraint), so right is never null inside this loop and
            // right.next is safe to read. right can become null on the last step (when n == L).
            while (n > 0) {
                System.out.println("--- n = " + n + ", right = " + right.val + " ---");
                System.out.println("n > 0");
                System.out.println("  n = " + n + ": right still has " + n + " step(s) to take");

                // Print-only: right's value before it moves. The solution logic never reads it.
                int rightBefore = right.val;
                right = right.next;
                System.out.println("right = right.next");
                System.out.println("  right: " + rightBefore + " -> " + nodeName(right));
                printList("list (from dummy):", dummy, "dummy", dummy, "left", left, "right", right);

                // Java note: n is a parameter, and Java passes an int by value, so n-- changes
                // only this method's copy. The caller's n stays the same.
                n--;
                System.out.println("n--");
                System.out.println("  n: " + (n + 1) + " -> " + n);
            }

            // Print-only: explain why the loop ended.
            // NOT (n > 0)  ->  n <= 0. n starts at 1 or more and goes down by 1, so here n == 0.
            System.out.println("n <= 0");
            System.out.println("  n = 0: right took all " + nGiven + " step(s) from head -> right = "
                    + nodeName(right));
            if (right != null) {
                System.out.println("  right is on a node, " + (nGiven + 1)
                        + " steps ahead of left (left is still the dummy)");
            } else {
                System.out.println("  right = null: n = " + nGiven + " is the length of the list, so right"
                        + " went past the last node, " + (nGiven + 1) + " steps ahead of left (the dummy)");
            }
            // (The last box in the loop already shows the state Part 2 starts from.)

            System.out.println("\n=== Part 2: move left and right together until right goes past the last node ===");
            // Print-only: mark where the loop starts, before its first pass
            System.out.println("while (right != null) {");
            System.out.println("  each pass moves left and right one node each");

            // Both pointers move one node per pass, so right stays n + 1 steps ahead of left.
            while (right != null) {
                System.out.println("--- left = " + nameWithDummy(left, dummy) + ", right = " + right.val + " ---");
                System.out.println("right != null");
                System.out.println("  right = " + right.val + " is a node: right has not gone past the"
                        + " last node yet");

                // Print-only: left's name before it moves. The solution logic never reads it.
                String leftBefore = nameWithDummy(left, dummy);
                left = left.next;
                System.out.println("left = left.next");
                System.out.println("  left: " + leftBefore + " -> " + left.val);
                printList("list (from dummy):", dummy, "dummy", dummy, "left", left, "right", right);

                // Print-only: right's value before it moves. The solution logic never reads it.
                int rightBefore = right.val;
                right = right.next;
                System.out.println("right = right.next");
                System.out.println("  right: " + rightBefore + " -> " + nodeName(right));
                System.out.println("  both moved one node, so right is still " + (nGiven + 1)
                        + " steps ahead of left");
                printList("list (from dummy):", dummy, "dummy", dummy, "left", left, "right", right);
            }

            // Print-only: explain why the loop ended
            System.out.println("right == null");
            if (left == dummy) {
                // Print-only: left only leaves the dummy inside this loop
                System.out.println("  right was already null after Part 1 (n = length of the list),"
                        + " so this loop never ran and left is still on the dummy");
            }
            System.out.println("  right is past the last node, and left = " + nameWithDummy(left, dummy)
                    + " is " + (nGiven + 1) + " steps behind it");
            System.out.println("  -> left.next = node " + left.next.val + " is node n = " + nGiven
                    + " counting from the end (the last node counts as 1)");
            printList("list (from dummy):", dummy, "dummy", dummy, "left", left, "right", right);

            System.out.println("\n=== Part 3: remove the node after left ===");
            // Print-only: the value of the node being removed, saved before the link to it
            // is changed (after the change, no variable points to it). The solution logic never reads it.
            int removedVal = left.next.val;
            // left.next is the node to remove. Point left past it, to the node after it
            // (null when the removed node was the last one).
            left.next = left.next.next;
            System.out.println("left.next = left.next.next");
            System.out.println("  " + nameWithDummy(left, dummy) + ".next: " + removedVal + " -> "
                    + nodeName(left.next));
            System.out.println("  node " + removedVal + " is skipped: no node in the list points to it any more");
            if (left == dummy) {
                // Print-only: the head was removed, the case the dummy exists for
                System.out.println("  left is still the dummy: node " + removedVal + " was the head."
                        + " The dummy is the node before the head, so removing the head is an ordinary"
                        + " link change, with no special case");
            } else {
                // Print-only: a later node was removed, so the head stays the same
                System.out.println("  left = " + left.val + " is a real node: the head was not removed,"
                        + " so the list still starts at node " + dummy.next.val);
            }
            printList("list (from dummy):", dummy, "dummy", dummy, "left", left);

            System.out.println("return dummy.next");
            if (dummy.next != null) {
                System.out.println("  returns dummy.next = " + dummy.next.val
                        + ", the first node after the dummy (the dummy is not part of the answer)");
            } else {
                System.out.println("  returns dummy.next = null: the only node was removed, so the list is empty");
            }
            printList("result (from dummy.next):", dummy.next, "dummy.next", dummy.next);
            return dummy.next;
        }
    }

    /*
    // Java Solution
    class Solution {
        public ListNode removeNthFromEnd(ListNode head, int n) {
            ListNode dummy = new ListNode(0, head);
            ListNode left = dummy;
            ListNode right = head;

            while (n > 0) {
                right = right.next;
                n--;
            }

            while (right != null) {
                left = left.next;
                right = right.next;
            }

            left.next = left.next.next;
            return dummy.next;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def removeNthFromEnd(self, head: Optional[ListNode], n: int) -> Optional[ListNode]:
            dummy = ListNode(0, head)
            left = dummy
            right = head

            while n > 0:
                right = right.next
                n -= 1

            while right:
                left = left.next
                right = right.next

            left.next = left.next.next
            return dummy.next
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 5, 4 (the rare left == dummy case: removing the head), 1, 2, 3, 6 <<<

        // // Test 1 hits: both loops running, Part 1 ending with right on a node, Part 2 ending
        // // with right == null, and removing a middle node (left != dummy).
        // // Not reached: right == null already after Part 1 and left == dummy (removing the head):
        // // Tests 4 and 2. Returning null (the list becomes empty): Test 2.
        // // LeetCode Example 1
        // ListNode head1 = buildList(1, 2, 3, 4, 5);
        // System.out.println("Test 1 input:  head = " + listToString(head1) + ", n = 2");
        // System.out.println("Test 1 output: " + listToString(solution.removeNthFromEnd(head1, 2)));    // 1 -> 2 -> 3 -> 5 -> null
        // System.out.println("-----------------");

        // // LeetCode Example 2. Single node: the list becomes empty, so dummy.next = null is returned
        // ListNode head2 = buildList(1);
        // System.out.println("Test 2 input:  head = " + listToString(head2) + ", n = 1");
        // System.out.println("Test 2 output: " + listToString(solution.removeNthFromEnd(head2, 1)));    // null
        // System.out.println("-----------------");

        // // LeetCode Example 3. Removing the last node: left.next.next is null
        // ListNode head3 = buildList(1, 2);
        // System.out.println("Test 3 input:  head = " + listToString(head3) + ", n = 1");
        // System.out.println("Test 3 output: " + listToString(solution.removeNthFromEnd(head3, 1)));    // 1 -> null
        // System.out.println("-----------------");

        // Rare branch: left == dummy in Part 3 (the head is removed).
        // It fires only when n == L (n is the length of the list): Part 1 then walks right past
        // the last node, so Part 2 never runs and left never leaves the dummy. Any n < L moves
        // left onto a real node, so ordinary inputs skip this case. It is the reason the dummy exists.

        // n == L: right is null right after Part 1, Part 2 never runs, left stays on the
        // dummy, and dummy.next: 1 -> 2 removes the head. (head4 itself still points to the
        // removed node 1, so the output is printed from the returned list, not from head4.)
        ListNode head4 = buildList(1, 2, 3);
        System.out.println("Test 4 input:  head = " + listToString(head4) + ", n = 3");
        System.out.println("Test 4 output: " + listToString(solution.removeNthFromEnd(head4, 3)));    // 2 -> 3 -> null
        System.out.println("-----------------");

        // // Best test to start with: the smallest list where both loops run (Part 1 moves right
        // // twice, Part 2 moves both pointers once) and a middle node is removed.
        // ListNode head5 = buildList(1, 2, 3);
        // System.out.println("Test 5 input:  head = " + listToString(head5) + ", n = 2");
        // System.out.println("Test 5 output: " + listToString(solution.removeNthFromEnd(head5, 2)));    // 1 -> 3 -> null
        // System.out.println("-----------------");

        // // Longer: the gap of n + 1 = 5 steps is kept over 3 passes of Part 2
        // ListNode head6 = buildList(1, 2, 3, 4, 5, 6, 7);
        // System.out.println("Test 6 input:  head = " + listToString(head6) + ", n = 4");
        // System.out.println("Test 6 output: " + listToString(solution.removeNthFromEnd(head6, 4)));    // 1 -> 2 -> 3 -> 5 -> 6 -> 7 -> null
        // System.out.println("-----------------");
    }
}
