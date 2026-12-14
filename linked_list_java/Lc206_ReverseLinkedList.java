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
            System.out.println("  list from head (not reversed yet): " + listToString(head));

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
                // call set it), so it has no cycle and can be printed.
                System.out.println("  reversed part (from newHead): " + listToString(newHead));
                System.out.println("  " + head.val + ".next = " + head.next.val
                        + " (node " + head.val + " still points to node " + head.next.val
                        + ", which is now the LAST node of the reversed part)");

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
                System.out.println("  for a moment " + head.val + ".next = " + head.next.val
                        + " and " + head.next.val + ".next = " + head.val
                        + " point at each other (a cycle) -> the next line breaks it");

                // The current node is now at the end of the reversed list,
                // so its next pointer must become null.
                // Python: head.next = None
                head.next = null;
                System.out.println("head.next = null");
                System.out.println("  node " + head.val + " is the new last node -> it must point to null");
                System.out.println("  " + head.val + ".next: " + oldNextVal + " -> null");
                // The cycle is gone, so the reversed part can be printed again.
                System.out.println("  reversed part (from newHead): " + listToString(newHead));
            } else {
                // Print-only: explain why there is nothing to recurse on
                System.out.println("head.next == null");
                System.out.println("  node " + head.val
                        + " is the last node -> nothing after it to reverse;"
                        + " it becomes the head of the reversed list");
            }

            // Return the head of the fully reversed linked list.
            System.out.println("return newHead");
            System.out.println("  reverseList(" + head.val + ") returns newHead = " + newHead.val
                    + " (reversed part: " + listToString(newHead) + ")");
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

        // // LeetCode Example 3. Empty list: hits head == null at the first call -> return null
        // ListNode head4 = buildList();
        // System.out.println("Test 4 input:  " + listToString(head4));
        // ListNode result4 = solution.reverseList(head4);
        // System.out.println("Test 4 output: " + listToString(result4));    // null
        // System.out.println("-----------------");
    }
}
