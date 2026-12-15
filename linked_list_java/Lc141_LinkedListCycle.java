// Run: java Lc141_LinkedListCycle.java

import java.util.*;

public class Lc141_LinkedListCycle {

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

    // Print-only helper: printList with two pointers, e.g. printList("...", head, "slow", slow, "fast", fast).
    private static void printList(String label, ListNode head,
                                  String name1, ListNode target1, String name2, ListNode target2) {
        printList(label, head, new String[]{name1, name2}, new ListNode[]{target1, target2});
    }

    // Input helper: builds a linked list from values and, like LeetCode's pos, links the
    // last node back to the node at index pos (pos = -1: no cycle, the list ends in null),
    // e.g. buildCycleList(new int[]{3, 2, 0, -4}, 1) -> 3 -> 2 -> 0 -> -4 -> (back to 2).
    // It does NOT take part in the solution logic; it only builds test input.
    private static ListNode buildCycleList(int[] vals, int pos) {
        ListNode dummy = new ListNode(0);
        ListNode tail = dummy;
        ListNode loopTarget = null;
        for (int k = 0; k < vals.length; k++) {
            tail.next = new ListNode(vals[k]);
            tail = tail.next;
            if (k == pos) {
                loopTarget = tail;
            }
        }
        // pos = -1 leaves loopTarget null, so the last node keeps next = null
        tail.next = loopTarget;
        return dummy.next;
    }

    // LeetCode's definition of a singly linked list node for this problem.
    static class ListNode {
        int val;
        ListNode next;

        ListNode(int x) {
            val = x;
            next = null;
        }
    }

    static class Solution {

        // LeetCode 141. Linked List Cycle
        // Return true if some node in the linked list can be reached again by following next
        // (the list loops back on itself), and false if the list ends in null.
        //
        // In the comments and the log, "node 3" means the node whose value is 3
        // (every test uses distinct values, so each name points to exactly one node).
        //
        // Classic algorithm: Floyd's Cycle Detection (Tortoise and Hare), a Fast & Slow
        // Pointers pattern.
        // Main idea: slow moves one node per step, fast moves two. Both start at head.
        //   - No cycle: fast is ahead of slow and reaches the end (null) first, so checking
        //     only fast is enough to know the list has ended.
        //   - Cycle: both pointers end up going round the loop. Each step, fast moves 2 and
        //     slow moves 1, so the distance from fast forward to slow shrinks by exactly 1.
        //     It goes 3, 2, 1, 0 and can never jump from 1 to -1, so fast cannot skip past
        //     slow: they land on the same node, within one lap of slow.
        // Why it works here: a list with a cycle never reaches null, so "fast meets slow"
        // and "fast reaches null" are the only two ways the loop can end, one per kind of list.
        // Time: O(n): before meeting, slow takes at most about n steps (the part before the
        // loop, plus less than one lap), and fast does twice the work, still O(n).
        // Space: O(1): only two pointers, no set of visited nodes.
        // (The other common solution stores every visited node in a HashSet<ListNode> and
        // returns true when a node is seen twice: also O(n) time, but O(n) space.)
        public boolean hasCycle(ListNode head) {
            System.out.println("hasCycle(head = " + nodeName(head) + ")");

            ListNode fast = head;
            System.out.println("ListNode fast = head");
            System.out.println("  fast starts at the first node -> fast = " + nodeName(fast));
            ListNode slow = head;
            System.out.println("ListNode slow = head");
            System.out.println("  slow starts at the first node too -> slow = " + nodeName(slow));
            printList("list (from head):", head, "slow", slow, "fast", fast);

            // Print-only: counts the loop passes for the iteration header.
            // The solution logic never reads it.
            int step = 0;

            // fast moves two nodes at a time, so both fast and fast.next must exist:
            // fast.next.next would throw a NullPointerException if fast.next were null.
            // Only fast is checked, because slow is always at or behind fast.
            while (fast != null && fast.next != null) {
                step++;
                System.out.println("\n=== step " + step + " ===");
                System.out.println("fast != null && fast.next != null");
                System.out.println("  fast = " + fast.val + " (not null: fast is on a node)");
                System.out.println("  fast.next = " + fast.next.val
                        + " (not null: fast can take two steps)");
                printList("list (from head):", head, "slow", slow, "fast", fast);

                // Print-only: fast's path for this step, built before fast moves.
                // The solution logic never reads it.
                String fastPath = fast.val + " -> " + fast.next.val + " -> " + nodeName(fast.next.next);

                // The hare: two nodes per step.
                fast = fast.next.next;
                System.out.println("fast = fast.next.next");
                System.out.println("  fast moves two nodes: " + fastPath);
                printList("list (from head):", head, "slow", slow, "fast", fast);

                // Print-only: slow's value before it moves. The solution logic never reads it.
                int slowBefore = slow.val;

                // The tortoise: one node per step.
                // slow.next is never null here: slow was at or behind fast, and fast.next
                // existed, so the node after slow exists too.
                slow = slow.next;
                System.out.println("slow = slow.next");
                System.out.println("  slow moves one node: " + slowBefore + " -> " + slow.val);
                printList("list (from head):", head, "slow", slow, "fast", fast);

                // Java note: == on objects compares references: true only when fast and slow
                // are the SAME node object, not two nodes that happen to hold equal values.
                // That is exactly what is needed here (Python would use "is").
                if (fast == slow) {
                    System.out.println("fast == slow");
                    System.out.println("  fast and slow are on the same node (node " + slow.val
                            + ") -> fast went round a loop and caught up with slow:"
                            + " the list has a cycle");
                    System.out.println("return true");
                    return true;
                } else {
                    // Print-only: explain why the pointers have not met yet
                    System.out.println("fast != slow");
                    System.out.println("  slow is on node " + slow.val + ", fast is on node "
                            + nodeName(fast) + " -> not met yet");
                }
            }

            // Print-only: explain why the loop ended.
            // NOT (fast != null && fast.next != null)  ->  fast == null || fast.next == null
            System.out.println();
            if (fast == null) {
                System.out.println("fast == null");
                if (step == 0) {
                    System.out.println("  head is null: the list is empty");
                } else {
                    System.out.println("  fast jumped from the second-to-last node past the last"
                            + " node: the list has an even number of nodes");
                }
                System.out.println("  fast.next != null is not checked: && stops at the first false part");
            } else {
                System.out.println("fast != null && fast.next == null");
                System.out.println("  fast = " + fast.val + " (not null)");
                System.out.println("  fast.next = null (fast is on the last node:"
                        + " the list has an odd number of nodes)");
            }

            System.out.println("return false");
            System.out.println("  fast reached the end (null) -> a list with an end has no cycle");
            return false;
        }
    }

    /*
    // Java Solution
    class Solution {
        public boolean hasCycle(ListNode head) {
            ListNode fast = head;
            ListNode slow = head;

            while (fast != null && fast.next != null) {
                fast = fast.next.next;
                slow = slow.next;
                if (fast == slow) {
                    return true;
                }
            }
            return false;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def hasCycle(self, head: Optional[ListNode]) -> bool:
            fast = head
            slow = head

            while fast and fast.next:
                fast = fast.next.next
                slow = slow.next
                if fast is slow:
                    return True
            return False
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2, 4, 5 (the two ways the loop ends without a cycle), 1, 3, 7, 6, 8 <<<

        // Test 1 hits: the loop condition holding, fast != slow (steps 1 and 2),
        // fast == slow -> return true (step 3), and fast going round the loop.
        // It does not reach the end of the loop: a list with a cycle never does. The two ways
        // the loop ends are fast == null (Test 4) and fast.next == null (Test 5).
        // LeetCode Example 1
        ListNode head1 = buildCycleList(new int[]{3, 2, 0, -4}, 1);
        System.out.println("Test 1 input: head = [3, 2, 0, -4], pos = 1");
        System.out.println("Test 1: " + solution.hasCycle(head1));    // true
        System.out.println("-----------------");

        // // Best test to start with: the smallest cycle where fast has to go round the loop
        // // to catch slow (step 1: fast lands back on node 1, behind slow; step 2: they meet).
        // // LeetCode Example 2
        // ListNode head2 = buildCycleList(new int[]{1, 2}, 0);
        // System.out.println("Test 2 input: head = [1, 2], pos = 0");
        // System.out.println("Test 2: " + solution.hasCycle(head2));    // true
        // System.out.println("-----------------");

        // // LeetCode Example 3. Single node, no cycle: the loop never runs, fast.next == null
        // ListNode head3 = buildCycleList(new int[]{1}, -1);
        // System.out.println("Test 3 input: head = [1], pos = -1");
        // System.out.println("Test 3: " + solution.hasCycle(head3));    // false
        // System.out.println("-----------------");

        // How the loop ends without a cycle depends on the number of nodes:
        //  - even: fast lands on the second-to-last node, then jumps past the end -> fast == null
        //  - odd:  fast lands exactly on the last node -> fast != null && fast.next == null
        // Every cycle test returns true from inside the loop, so it reaches neither.

        // // Even number of nodes: at step 2 fast jumps 3 -> 4 -> null, the loop ends with fast == null
        // ListNode head4 = buildCycleList(new int[]{1, 2, 3, 4}, -1);
        // System.out.println("Test 4 input: head = [1, 2, 3, 4], pos = -1");
        // System.out.println("Test 4: " + solution.hasCycle(head4));    // false
        // System.out.println("-----------------");

        // // Odd number of nodes: at step 1 fast lands on node 3, the last node -> fast.next == null
        // ListNode head5 = buildCycleList(new int[]{1, 2, 3}, -1);
        // System.out.println("Test 5 input: head = [1, 2, 3], pos = -1");
        // System.out.println("Test 5: " + solution.hasCycle(head5));    // false
        // System.out.println("-----------------");

        // // Empty list: fast == null at the start, the loop never runs
        // ListNode head6 = buildCycleList(new int[]{}, -1);
        // System.out.println("Test 6 input: head = [], pos = -1");
        // System.out.println("Test 6: " + solution.hasCycle(head6));    // false
        // System.out.println("-----------------");

        // // Single node linked to itself: at step 1 fast goes 1 -> 1 -> 1, slow goes 1 -> 1, they meet
        // ListNode head7 = buildCycleList(new int[]{1}, 0);
        // System.out.println("Test 7 input: head = [1], pos = 0");
        // System.out.println("Test 7: " + solution.hasCycle(head7));    // true
        // System.out.println("-----------------");

        // // Longer list with a 4-node loop (3 -> 4 -> 5 -> 6 -> back to 3) after a 2-node lead-in:
        // // slow enters the loop at step 2, fast goes round it at step 3 (5 -> 6 -> 3),
        // // and catches slow at step 4 on node 5
        // ListNode head8 = buildCycleList(new int[]{1, 2, 3, 4, 5, 6}, 2);
        // System.out.println("Test 8 input: head = [1, 2, 3, 4, 5, 6], pos = 2");
        // System.out.println("Test 8: " + solution.hasCycle(head8));    // true
        // System.out.println("-----------------");
    }
}
