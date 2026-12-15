// Run: java Lc206_ReverseLinkedList.java

import java.util.*;

public class Lc206_ReverseLinkedList {

    // Print-only helper: names a node by its value, or "null" when there is no node,
    // e.g. 3 or null.
    // It does NOT take part in the solution logic; it only builds text to print.
    // Python: head.val if head else 'None'
    private static String nodeName(ListNode node) {
        if (node == null) {
            return "null";
        }
        return String.valueOf(node.val);
    }

    // Print-only helper: shows a linked list from the given node, e.g. 5 -> 4 -> 3 -> null.
    // An empty list (node == null) shows as just null.
    // It does NOT take part in the solution logic; it only builds text to print.
    // It is only called where the list from that node has no cycle (see the comments
    // in reverseList), so the loop always ends.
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

    // Print-only: every box printed by printList starts at this column, so the boxes and
    // the pointer markers inside them line up from one print to the next.
    private static final int LABEL_WIDTH = 31;

    // Print-only helper: shows a list in a box, with a marker under each node a pointer
    // points to. The label stays outside the box, on the list's line, e.g.
    //                                ┌─────────────────────────┐
    //   not reversed yet (from cur): │ 1 -> 2 -> 3 -> null     │
    //                                │ ↑    ↑                  │
    //                                │ cur  nxt                │
    //                                └─────────────────────────┘
    // A pointer that is null gets its marker under the trailing null. Two pointers on the
    // same node share one ↑ and their names are stacked on separate lines (e.g. prev above cur).
    // Pointers must be given left to right (in list order).
    // It does NOT take part in the solution logic; it only displays the state.
    private static void printList(String label, ListNode head, String[] names, ListNode[] targets) {
        // Rows inside the box: the list, the ↑ line, then one or more name lines
        List<StringBuilder> rows = new ArrayList<>();

        // Build the list text and remember the column where each pointer's node starts
        // (-1 = the pointer's node is not in this list)
        StringBuilder text = new StringBuilder();
        int[] cols = new int[names.length];
        Arrays.fill(cols, -1);
        ListNode node = head;
        while (node != null) {
            for (int k = 0; k < targets.length; k++) {
                if (targets[k] == node) {
                    cols[k] = text.length();
                }
            }
            text.append(node.val).append(" -> ");
            node = node.next;
        }
        for (int k = 0; k < targets.length; k++) {
            if (targets[k] == null) {
                cols[k] = text.length();
            }
        }
        text.append("null");
        rows.add(text);

        // Arrow line: one ↑ under each node that a pointer points to
        StringBuilder arrows = new StringBuilder();
        for (int k = 0; k < cols.length; k++) {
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
        for (int k = 0; k < cols.length; k++) {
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
            String pad = r == 0 ? labelPad.toString() : blankPad;
            String row = rows.get(r).toString();
            System.out.println(pad + "│ " + row + " ".repeat(inner - row.length()) + " │");
        }
        System.out.println(blankPad + "└" + "─".repeat(inner + 2) + "┘");
    }

    // Print-only helper: printList with one pointer, e.g. printList("...", prev, "prev", prev).
    private static void printList(String label, ListNode head, String name, ListNode target) {
        printList(label, head, new String[]{name}, new ListNode[]{target});
    }

    // Print-only helper: printList with two pointers, given left to right.
    private static void printList(String label, ListNode head,
                                  String name1, ListNode target1, String name2, ListNode target2) {
        printList(label, head, new String[]{name1, name2}, new ListNode[]{target1, target2});
    }

    // Input helper: builds a linked list from values, e.g. buildList(1, 2, 3) -> 1 -> 2 -> 3.
    // buildList() with no values returns null (an empty list).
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

        // LeetCode 206. Reverse Linked List
        // Given the head of a singly linked list, reverse the list and return the new head.
        //
        // In the comments and the log, "node 3" means the node whose value is 3
        // (every test uses distinct values, so each name points to exactly one node).
        //
        // Classic algorithm: Recursion (reverse the rest, then fix one link).
        // Main idea: to reverse head -> A -> B -> ... -> Z, first reverse everything
        // after head (A -> B -> ... -> Z becomes Z -> ... -> B -> A), then hook head
        // onto the end of that reversed part. The end of the reversed part is node A,
        // and head still points to it (head.next == A), so:
        //     head.next.next = head;   // A now points back to head
        //     head.next = null;        // head is the new last node
        // Why it works here: the smaller problem (reverse the rest of the list) has
        // exactly the same shape as the whole problem, and a single node (or no node)
        // is already reversed, which stops the recursion.
        // The head of the reversed list (the old last node, Z) is found at the bottom
        // of the recursion and passed back up unchanged by every call.
        // Time: O(n): each node is visited by exactly one call, and each call does O(1) work.
        // Space: O(n): the recursion goes n calls deep, one call-stack frame per node.
        // Java note: LeetCode allows up to 5000 nodes, so the recursion is at most 5000 calls
        // deep, which fits in Java's default call stack.
        public ListNode reverseList(ListNode head) {
            System.out.println("\n=== Entering reverseList(head = " + nodeName(head) + ") ===");
            // The list from head has not been touched yet (the callers only change their
            // own links after this call returns), so it has no cycle and can be printed.
            printList("not reversed (from head):", head, "head", head);

            // If there is no node, there is nothing to reverse.
            // Python: if not head:
            // Java note: Java does not treat an object as true / false like Python does,
            // so "not head" must be written as an explicit null check.
            if (head == null) {
                System.out.println("head == null");
                System.out.println("  empty list -> nothing to reverse");
                System.out.println("return null");
                return null;
            } else {
                // Print-only: explain why we did not return early
                System.out.println("head != null");
                System.out.println("  node " + head.val + " exists -> keep going");
            }

            // Original-code quirk: the original sets newHead = head first and only recurses
            // when there is a next node, instead of returning early for the last node.
            // This is still correct: for the last node (head.next == null) the if below
            // is skipped, so newHead stays head and the last node is returned as the new
            // head, exactly what the usual early return does.
            // Usual interview form (one base case that covers both null and the last node):
            //     if (head == null || head.next == null) {
            //         return head;
            //     }
            //     ListNode newHead = reverseList(head.next);
            //     head.next.next = head;
            //     head.next = null;
            //     return newHead;
            //
            // Start by assuming the current node is the new head.
            ListNode newHead = head;
            System.out.println("ListNode newHead = head");
            System.out.println("  start by assuming node " + head.val
                    + " is the new head (true if it is the last node)");
            System.out.println("  newHead = " + head.val);
            // Still the untouched list from head (no cycle), as at the start of this call.
            printList("not reversed (from head):", head, "head", head, "newHead", newHead);

            // If there is another node after the current node,
            // recursively reverse the rest of the linked list.
            // Python: if head.next:
            if (head.next != null) {
                System.out.println("head.next != null");
                System.out.println("  " + head.val + ".next = " + head.next.val
                        + " -> first reverse the rest of the list, starting at node "
                        + head.next.val);
                System.out.println("  calling reverseList(head.next) = reverseList("
                        + head.next.val + ")");

                newHead = reverseList(head.next);

                System.out.println("\n--- back in reverseList(head = " + head.val + ") ---");
                System.out.println("newHead = reverseList(head.next)");
                System.out.println("  reverseList(" + head.next.val + ") returned node "
                        + newHead.val + " (the old last node, head of the reversed part)");
                System.out.println("  newHead: " + head.val + " -> " + newHead.val);
                // The reversed part ends at node head.next, whose next is null (the deeper
                // call set it), so it has no cycle and can be printed. The list from head is
                // just head -> head.next -> null, so it has no cycle either.
                printList("reversed (from newHead):", newHead, "newHead", newHead, "head.next", head.next);
                System.out.println("  " + head.val + ".next = " + head.next.val
                        + " (node " + head.val + " still points to node " + head.next.val
                        + ", which is now the LAST node of the reversed part)");
                printList("list from head:", head, "head", head, "head.next", head.next);

                // Print-only: head.next is cleared below, so keep its value for the
                // before -> after line. The solution logic never reads it.
                int oldNextVal = head.next.val;

                // The next node is now the last node of the reversed part, and its next
                // pointer is null: either it was the original last node, or the deeper
                // call just did head.next = null on it. Point it back to the current node.
                head.next.next = head;
                System.out.println("head.next.next = head");
                System.out.println("  node " + head.next.val
                        + " (end of the reversed part) now points back to node " + head.val);
                System.out.println("  " + head.next.val + ".next: null -> " + head.val);
                // No printList here: the list from head or newHead has a cycle right now,
                // so printing it would loop forever.
                System.out.println("  for a moment " + head.val + ".next = " + head.next.val
                        + " and " + head.next.val + ".next = " + head.val
                        + " point at each other (a cycle) -> no box printed;"
                        + " the next line breaks it");

                // The current node is now at the end of the reversed list,
                // so its next pointer must become null.
                // Python: head.next = None
                head.next = null;
                System.out.println("head.next = null");
                System.out.println("  node " + head.val + " is the new last node -> it must point to null");
                System.out.println("  " + head.val + ".next: " + oldNextVal + " -> null");
                // The cycle is gone, so the reversed part can be printed again.
                printList("reversed (from newHead):", newHead, "newHead", newHead, "head", head);
            } else {
                // Print-only: explain why there is nothing to recurse on
                System.out.println("head.next == null");
                System.out.println("  node " + head.val
                        + " is the last node -> nothing after it to reverse;"
                        + " it becomes the head of the reversed list");
                // A single node is already reversed: the list from newHead is just newHead -> null.
                printList("reversed (from newHead):", newHead, "newHead", newHead);
            }

            // Return the head of the fully reversed linked list.
            System.out.println("return newHead");
            System.out.println("  reverseList(" + head.val + ") returns newHead = " + newHead.val
                    + " (the reversed list shown just above)");
            return newHead;
        }
    }

    /*
    // Java Solution
    class Solution {
        public ListNode reverseList(ListNode head) {
            if (head == null) {
                return null;
            }

            ListNode newHead = head;

            if (head.next != null) {
                newHead = reverseList(head.next);
                head.next.next = head;
                head.next = null;
            }

            return newHead;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def reverseList(self, head: ListNode) -> ListNode:
            if not head:
                return None

            newHead = head

            if head.next:
                newHead = self.reverseList(head.next)
                head.next.next = head
                head.next = None

            return newHead
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2, 4 (the rare head == null branch), 1, 3 <<<

        // Test 1 hits: head != null, head.next != null (nodes 1, 2, 3, 4),
        // head.next == null (node 5, the bottom of the recursion).
        // It does not hit head == null: the code only recurses when head.next != null,
        // so a call never receives null unless the whole list is empty (Test 4).
        // LeetCode Example 1
        ListNode head1 = buildList(1, 2, 3, 4, 5);
        System.out.println("Test 1 input:  " + listToString(head1));
        ListNode result1 = solution.reverseList(head1);
        System.out.println("Test 1 output: " + listToString(result1));    // 5 -> 4 -> 3 -> 2 -> 1 -> null
        System.out.println("-----------------");

        // // Best test to start with: the smallest list that runs one full reversal step
        // // (recurse, head.next.next = head, head.next = null) and the head.next == null base case.
        // // LeetCode Example 2
        // ListNode head2 = buildList(1, 2);
        // System.out.println("Test 2 input:  " + listToString(head2));
        // ListNode result2 = solution.reverseList(head2);
        // System.out.println("Test 2 output: " + listToString(result2));    // 2 -> 1 -> null
        // System.out.println("-----------------");

        // // Single node: head.next == null right away, no recursion, the node is returned as is
        // ListNode head3 = buildList(1);
        // System.out.println("Test 3 input:  " + listToString(head3));
        // ListNode result3 = solution.reverseList(head3);
        // System.out.println("Test 3 output: " + listToString(result3));    // 1 -> null
        // System.out.println("-----------------");

        // Rare branch:
        //  - head == null fires only when the caller passes an empty list. Inside the
        //    recursion it never fires, because reverseList(head.next) is only called when
        //    head.next != null, so any non-empty input never reaches it.

        // LeetCode Example 3. Empty list: hits head == null at the first call -> return null
        ListNode head4 = buildList();
        System.out.println("Test 4 input:  " + listToString(head4));
        ListNode result4 = solution.reverseList(head4);
        System.out.println("Test 4 output: " + listToString(result4));    // null
        System.out.println("-----------------");
    }
}
