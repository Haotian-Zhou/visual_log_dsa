// Run: java Lc206_ReverseLinkedList_2.java

import java.util.*;

public class Lc206_ReverseLinkedList_2 {

    // Print-only helper: names a node by its value, or "null" when there is no node,
    // e.g. 3 or null.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String nodeName(ListNode node) {
        if (node == null) {
            return "null";
        }
        return String.valueOf(node.val);
    }

    // Print-only helper: shows a linked list from the given node, e.g. 2 -> 1 -> null.
    // An empty list (node == null) shows as just null.
    // It does NOT take part in the solution logic; it only builds text to print.
    // The lists from prev, cur and nxt never contain a cycle in this solution
    // (each link is turned around exactly once), so the loop always ends.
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
        // Classic algorithm: Iterative in-place reversal with two pointers (prev, cur)
        // plus a saved next pointer (nxt).
        // Main idea: walk the list once from the front. At every node, turn its one
        // link around so it points to the node BEFORE it instead of the node after it.
        // The list is always split into two separate lists:
        //   - prev: the head of the part already reversed (it ends in null),
        //   - cur:  the head of the part not reversed yet (it also ends in null).
        // Each step moves one node, cur, from the front of the "not reversed" list to the
        // front of the "reversed" list. When cur becomes null, everything is reversed and
        // prev is the old last node, the new head.
        // Why nxt is needed: cur.next = prev overwrites the only link to the rest of the
        // list, so the node after cur must be saved first, or the rest would be lost.
        // Time: O(n): each node is visited once, with O(1) work per node.
        // Space: O(1): only three pointers, no matter how long the list is
        // (the recursive version, Lc206_ReverseLinkedList.java, needs O(n) call stack).
        public ListNode reverseList(ListNode head) {
            System.out.println("reverseList(head = " + nodeName(head) + ")");
            printList("input list:", head, "head", head);

            // prev = head of the reversed part (empty at the start),
            // cur  = head of the part not reversed yet (the whole list at the start).
            // Python: prev, cur = None, head
            // Java note: Java has no tuple assignment, so each variable gets its own line.
            // Java note: Python's None is null in Java.
            ListNode prev = null;
            System.out.println("ListNode prev = null");
            System.out.println("  nothing is reversed yet -> prev = null");
            ListNode cur = head;
            System.out.println("ListNode cur = head");
            System.out.println("  cur starts at the first node -> cur = " + nodeName(cur));
            printList("reversed part (from prev):", prev, "prev", prev);
            printList("not reversed yet (from cur):", cur, "cur", cur);

            // Python: while cur:
            // Java note: Java does not treat an object as true / false like Python does,
            // so "while cur" must be written as an explicit null check.
            while (cur != null) {
                System.out.println("\n=== cur = " + cur.val + " ===");
                printList("reversed part (from prev):", prev, "prev", prev);
                printList("not reversed yet (from cur):", cur, "cur", cur);

                // Save the rest of the list before the link to it is overwritten.
                ListNode nxt = cur.next;
                System.out.println("ListNode nxt = cur.next");
                System.out.println("  save the node after " + cur.val + " before its link is"
                        + " overwritten -> nxt = " + nodeName(nxt));
                printList("reversed part (from prev):", prev, "prev", prev);
                printList("not reversed yet (from cur):", cur, "cur", cur, "nxt", nxt);

                // Turn cur's link around: point it back to the reversed part.
                cur.next = prev;
                System.out.println("cur.next = prev");
                System.out.println("  node " + cur.val + " now points back to the reversed part");
                System.out.println("  " + cur.val + ".next: " + nodeName(nxt) + " -> " + nodeName(prev));
                printList("reversed part (from cur):", cur, "cur", cur, "prev", prev);
                printList("rest of the list (from nxt):", nxt, "nxt", nxt);
                if (nxt != null) {
                    // Print-only: the rest of the list is now reachable only through nxt
                    System.out.println("  (the link " + cur.val + " -> " + nxt.val
                            + " is gone: only nxt still reaches the rest of the list)");
                } else {
                    // Print-only: cur was the last node, so no rest of the list was cut off
                    System.out.println("  (node " + cur.val + " was the last node: there is no rest"
                            + " of the list, nxt = null)");
                }

                // cur is now the front of the reversed part.
                prev = cur;
                System.out.println("prev = cur");
                // The old prev is cur.next now (set by cur.next = prev just above).
                System.out.println("  node " + cur.val + " is the new head of the reversed part");
                System.out.println("  prev: " + nodeName(cur.next) + " -> " + prev.val);
                printList("reversed part (from prev):", prev, "prev", prev, "cur", cur);
                printList("rest of the list (from nxt):", nxt, "nxt", nxt);

                // Step to the next node that still needs reversing.
                cur = nxt;
                System.out.println("cur = nxt");
                System.out.println("  move on to the next node not reversed yet");
                // The old cur is prev now (set by prev = cur just above).
                System.out.println("  cur: " + prev.val + " -> " + nodeName(cur));

                System.out.println("  end of this step:");
                printList("reversed part (from prev):", prev, "prev", prev);
                printList("not reversed yet (from cur):", cur, "cur", cur, "nxt", nxt);
            }

            // Print-only: explain why the loop ended
            System.out.println("\ncur == null");
            System.out.println("  no nodes left to reverse -> the whole list is reversed");

            System.out.println("return prev");
            if (prev != null) {
                // Print-only: describe the returned head
                System.out.println("  prev = " + prev.val + " is the old last node, the new head");
                printList("reversed list (from prev):", prev, "prev", prev);
            } else {
                // Print-only: prev is still null only when the loop never ran
                System.out.println("  prev = null: the list was empty, so there is nothing to return");
            }
            return prev;
        }
    }

    /*
    // Java Solution
    class Solution {
        public ListNode reverseList(ListNode head) {
            ListNode prev = null;
            ListNode cur = head;
            while (cur != null) {
                ListNode nxt = cur.next;
                cur.next = prev;
                prev = cur;
                cur = nxt;
            }
            return prev;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def reverseList(self, head: Optional[ListNode]) -> Optional[ListNode]:
            prev, cur = None, head
            while cur:
                nxt = cur.next
                cur.next = prev
                prev = cur
                cur = nxt
            return prev
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2, 1, 3, 4 <<<

        // Test 1 hits every branch: the loop body for nodes 1..5 (the last pass sets cur = null),
        // and the loop ends with cur == null. The loop has no other way to end.
        // There are no rare branches: the loop body has no if, so every pass runs the same
        // four lines. The only edge case is an empty list, where the loop never runs (Test 4).
        // LeetCode Example 1
        ListNode head1 = buildList(1, 2, 3, 4, 5);
        System.out.println("Test 1 input:  " + listToString(head1));
        ListNode result1 = solution.reverseList(head1);
        System.out.println("Test 1 output: " + listToString(result1));    // 5 -> 4 -> 3 -> 2 -> 1 -> null
        System.out.println("-----------------");

        // // Best test to start with: the smallest list that shows one full pass
        // // (save nxt, turn the link, move prev, move cur) and a last pass where nxt = null.
        // // LeetCode Example 2
        // ListNode head2 = buildList(1, 2);
        // System.out.println("Test 2 input:  " + listToString(head2));
        // ListNode result2 = solution.reverseList(head2);
        // System.out.println("Test 2 output: " + listToString(result2));    // 2 -> 1 -> null
        // System.out.println("-----------------");

        // // Single node: one pass, 1.next stays null, the node is returned as is
        // ListNode head3 = buildList(1);
        // System.out.println("Test 3 input:  " + listToString(head3));
        // ListNode result3 = solution.reverseList(head3);
        // System.out.println("Test 3 output: " + listToString(result3));    // 1 -> null
        // System.out.println("-----------------");

        // // LeetCode Example 3. Empty list: the loop never runs, prev = null is returned
        // ListNode head4 = buildList();
        // System.out.println("Test 4 input:  " + listToString(head4));
        // ListNode result4 = solution.reverseList(head4);
        // System.out.println("Test 4 output: " + listToString(result4));    // null
        // System.out.println("-----------------");
    }
}
