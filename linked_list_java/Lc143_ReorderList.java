// Run: java Lc143_ReorderList.java

import java.util.*;

public class Lc143_ReorderList {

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

    // Print-only helper: printList with one pointer, e.g. printList("...", prev, "prev", prev).
    private static void printList(String label, ListNode head, String name, ListNode target) {
        printList(label, head, new String[]{name}, new ListNode[]{target});
    }

    // Print-only helper: printList with two pointers, e.g. printList("...", head, "slow", slow, "fast", fast).
    private static void printList(String label, ListNode head,
                                  String name1, ListNode target1, String name2, ListNode target2) {
        printList(label, head, new String[]{name1, name2}, new ListNode[]{target1, target2});
    }

    // Print-only helper: printList with three pointers, e.g.
    // printList("...", head, "first", first, "second", second, "tmp2", tmp2).
    private static void printList(String label, ListNode head, String name1, ListNode target1,
                                  String name2, ListNode target2, String name3, ListNode target3) {
        printList(label, head, new String[]{name1, name2, name3},
                new ListNode[]{target1, target2, target3});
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

        // LeetCode 143. Reorder List
        // Reorder L0 -> L1 -> ... -> Ln-1 -> Ln into L0 -> Ln -> L1 -> Ln-1 -> L2 -> Ln-2 -> ...
        // in place (by changing links, not values), e.g. 1 2 3 4 5 -> 1 5 2 4 3.
        //
        // In the comments and the log, "node 3" means the node whose value is 3
        // (every test uses distinct values, so each name points to exactly one node).
        //
        // Classic pattern: three classic linked-list steps in a row.
        //   Part 1. Fast & Slow Pointers: slow moves 1 node, fast moves 2, so when fast runs out,
        //           slow is in the middle (LeetCode 876, Middle of the Linked List).
        //   Part 2. In-place reversal of the second half (LeetCode 206, Reverse Linked List).
        //   Part 3. Weave the two halves together, one node from each in turn (like merging two
        //           lists, LeetCode 21, but taking nodes alternately instead of by value).
        // Why it works here: the answer takes nodes alternately from the front (L0, L1, ...) and
        // from the back (Ln, Ln-1, ...). A singly linked list cannot walk backwards, but once the
        // second half is reversed, "from the back" becomes "from the front of the reversed half",
        // so both halves can be walked forwards at the same time.
        // Time: O(n): each part walks at most the whole list once.
        // Space: O(1): only a few pointers; the nodes are relinked in place.
        public void reorderList(ListNode head) {
            // LeetCode guarantees at least 1 node, so head is never null and head.next is safe to read.
            System.out.println("reorderList(head = " + head.val + ")");
            printList("list (from head):", head, "head", head);

            System.out.println("\n=== Part 1: find the last node of the first half (slow moves 1, fast moves 2) ===");
            ListNode slow = head;
            System.out.println("ListNode slow = head");
            System.out.println("  slow starts at node " + slow.val);

            // fast starts one node AHEAD of slow (head.next, not head). Then, when fast runs out,
            // slow is on the LAST node of the first half:
            //  - even n: both halves have n / 2 nodes, e.g. 1 2 | 3 4 (slow stops at 2)
            //  - odd n:  the first half gets the extra middle node, e.g. 1 2 3 | 4 5 (slow stops at 3)
            // So the first half is never shorter than the second, which Part 3 relies on.
            ListNode fast = head.next;
            System.out.println("ListNode fast = head.next");
            System.out.println("  fast starts one node ahead -> fast = " + nodeName(fast));
            printList("list (from head):", head, "slow", slow, "fast", fast);

            // fast moves two nodes, so fast and fast.next must both exist:
            // fast.next.next would throw a NullPointerException if fast.next were null.
            while (fast != null && fast.next != null) {
                System.out.println("--- slow = " + slow.val + ", fast = " + fast.val + " ---");
                System.out.println("fast != null && fast.next != null");
                System.out.println("  fast = " + fast.val + " (not null: fast is on a node)");
                System.out.println("  fast.next = " + fast.next.val
                        + " (not null: fast can take two steps)");

                // Print-only: slow's value before it moves. The solution logic never reads it.
                int slowBefore = slow.val;
                slow = slow.next;
                System.out.println("slow = slow.next");
                System.out.println("  slow moves one node: " + slowBefore + " -> " + slow.val);

                // Print-only: fast's path for this step, built before fast moves.
                // The solution logic never reads it.
                String fastPath = fast.val + " -> " + fast.next.val + " -> " + nodeName(fast.next.next);
                fast = fast.next.next;
                System.out.println("fast = fast.next.next");
                System.out.println("  fast moves two nodes: " + fastPath);
                printList("list (from head):", head, "slow", slow, "fast", fast);
            }

            // Print-only: explain why the loop ended.
            // NOT (fast != null && fast.next != null)  ->  fast == null || fast.next == null
            if (fast == null) {
                System.out.println("fast == null");
                if (slow == head) {
                    System.out.println("  fast = head.next = null: the list has only one node,"
                            + " so the loop never ran");
                } else {
                    System.out.println("  fast jumped past the last node: the list has an odd number"
                            + " of nodes, so the first half gets the middle node");
                }
                System.out.println("  fast.next != null is not checked: && stops at the first false part");
            } else {
                System.out.println("fast != null && fast.next == null");
                System.out.println("  fast = " + fast.val + " (not null)");
                System.out.println("  fast.next = null (fast is on the last node: the list has an"
                        + " even number of nodes, so the two halves are the same size)");
            }
            System.out.println("  -> slow = " + slow.val + " is the last node of the first half");

            System.out.println("\n=== Part 2: cut the list after slow, then reverse the second half ===");
            // Save the start of the second half BEFORE cutting: after slow.next = null,
            // nothing else points to it.
            ListNode second = slow.next;
            System.out.println("ListNode second = slow.next");
            if (second != null) {
                // Print-only: name the start of the second half
                System.out.println("  second = " + second.val + " (the first node of the second half,"
                        + " saved before the link to it is cut)");
            } else {
                // Print-only: only a 1-node list has no second half
                System.out.println("  second = null: the second half is empty (the list has one node)");
            }

            // Original code (chained assignment): ListNode prev = slow.next = null;
            // In Java an assignment is also an expression whose value is the value assigned, and a
            // chain runs right to left: first slow.next = null, then prev gets that value (null).
            // Split into two statements, in the same order:
            slow.next = null;
            System.out.println("slow.next = null");
            if (second != null) {
                // Print-only: the link that was cut (second is slow's old next)
                System.out.println("  cut the list after node " + slow.val + ": " + slow.val
                        + ".next: " + second.val + " -> null (the first half now ends at node "
                        + slow.val + ")");
            } else {
                // Print-only: nothing to cut
                System.out.println("  " + slow.val + ".next was already null: nothing to cut");
            }
            ListNode prev = null;
            System.out.println("ListNode prev = null");
            System.out.println("  nothing of the second half is reversed yet -> prev = null");
            printList("first half (from head):", head, "head", head, "slow", slow);
            printList("reversed part (from prev):", prev, "prev", prev);
            printList("not reversed (from second):", second, "second", second);

            // Reverse the second half in place: the same loop as LeetCode 206, with second as cur.
            while (second != null) {
                System.out.println("--- second = " + second.val + " ---");
                System.out.println("second != null");
                System.out.println("  node " + second.val + " still needs reversing");

                // Save the rest before the link to it is overwritten.
                ListNode tmp = second.next;
                System.out.println("ListNode tmp = second.next");
                System.out.println("  save the node after " + second.val + " before its link is"
                        + " overwritten -> tmp = " + nodeName(tmp));

                // Turn the link around: point back to the reversed part.
                second.next = prev;
                System.out.println("second.next = prev");
                System.out.println("  node " + second.val + " now points back to the reversed part");
                System.out.println("  " + second.val + ".next: " + nodeName(tmp) + " -> " + nodeName(prev));
                printList("reversed part (from second):", second, "second", second, "prev", prev);
                printList("rest (from tmp):", tmp, "tmp", tmp);

                prev = second;
                System.out.println("prev = second");
                // The old prev is second.next now (set by second.next = prev just above).
                System.out.println("  node " + second.val + " is the new head of the reversed part");
                System.out.println("  prev: " + nodeName(second.next) + " -> " + prev.val);

                second = tmp;
                System.out.println("second = tmp");
                // The old second is prev now (set by prev = second just above).
                System.out.println("  second: " + prev.val + " -> " + nodeName(second));

                System.out.println("  end of this step:");
                printList("reversed part (from prev):", prev, "prev", prev);
                printList("not reversed (from second):", second, "second", second, "tmp", tmp);
            }

            // Print-only: explain why the loop ended
            System.out.println("second == null");
            if (prev != null) {
                System.out.println("  every node of the second half is reversed -> prev = " + prev.val
                        + " is its new head (the old last node)");
            } else {
                System.out.println("  the second half was empty -> prev = null, nothing was reversed");
            }
            printList("first half (from head):", head, "head", head);
            printList("reversed half (from prev):", prev, "prev", prev);

            System.out.println("\n=== Part 3: weave the halves together, one node from each in turn ===");
            ListNode first = head;
            System.out.println("ListNode first = head");
            System.out.println("  first walks the first half: first = " + first.val);
            second = prev;
            System.out.println("second = prev");
            System.out.println("  second walks the reversed second half: second: null -> " + nodeName(second));
            printList("list (from head):", head, "first", first);
            printList("second half (from second):", second, "second", second);

            // The loop runs once per node of the second half. The first half is never shorter
            // (Part 1), so first is never null inside the loop.
            while (second != null) {
                System.out.println("--- first = " + first.val + ", second = " + second.val + " ---");
                System.out.println("second != null");
                System.out.println("  node " + second.val + " of the second half still needs a place");

                // Save both "next" links before they are overwritten.
                ListNode tmp1 = first.next;
                System.out.println("ListNode tmp1 = first.next");
                if (tmp1 != null) {
                    // Print-only: name the next node of the first half
                    System.out.println("  save the node after " + first.val + " in the first half -> tmp1 = "
                            + tmp1.val);
                } else {
                    // Print-only: first is the last node of the first half
                    System.out.println("  tmp1 = null: node " + first.val
                            + " is the last node of the first half");
                }
                ListNode tmp2 = second.next;
                System.out.println("ListNode tmp2 = second.next");
                if (tmp2 != null) {
                    // Print-only: name the next node of the reversed second half
                    System.out.println("  save the node after " + second.val
                            + " in the reversed second half -> tmp2 = " + tmp2.val);
                } else {
                    // Print-only: second is the last node of the reversed second half
                    System.out.println("  tmp2 = null: node " + second.val
                            + " is the last node of the reversed second half");
                }
                printList("list (from head):", head, "first", first, "tmp1", tmp1);
                printList("second half (from second):", second, "second", second, "tmp2", tmp2);

                // Put second right after first.
                first.next = second;
                System.out.println("first.next = second");
                System.out.println("  node " + first.val + " now points to node " + second.val);
                System.out.println("  " + first.val + ".next: " + nodeName(tmp1) + " -> " + second.val);
                printList("list (from head):", head, "first", first, "second", second, "tmp2", tmp2);
                printList("first rest (from tmp1):", tmp1, "tmp1", tmp1);
                System.out.println("  (for now the list from head runs into the rest of the second half;"
                        + " the next line fixes that)");

                // Put the rest of the first half right after second.
                second.next = tmp1;
                System.out.println("second.next = tmp1");
                System.out.println("  node " + second.val + " now points to the rest of the first half");
                System.out.println("  " + second.val + ".next: " + nodeName(tmp2) + " -> " + nodeName(tmp1));
                printList("list (from head):", head, "first", first, "second", second, "tmp1", tmp1);
                printList("second rest (from tmp2):", tmp2, "tmp2", tmp2);

                // Print-only: first's and second's values before they move.
                // The solution logic never reads them.
                int firstBefore = first.val;
                int secondBefore = second.val;

                first = tmp1;
                System.out.println("first = tmp1");
                System.out.println("  first: " + firstBefore + " -> " + nodeName(first));
                second = tmp2;
                System.out.println("second = tmp2");
                System.out.println("  second: " + secondBefore + " -> " + nodeName(second));

                System.out.println("  end of this step:");
                printList("list (from head):", head, "first", first);
                printList("second half (from second):", second, "second", second);
            }

            // Print-only: explain why the loop ended
            System.out.println("second == null");
            System.out.println("  every node of the second half has been woven in");
            if (first != null) {
                System.out.println("  first = " + first.val + ": the middle node (odd length) is already"
                        + " last, and its next is null (slow.next = null in Part 2)");
            } else {
                System.out.println("  first = null: the first half is used up too (even length)");
            }
            printList("reordered (from head):", head, "head", head);
        }
    }

    /*
    // Java Solution
    class Solution {
        public void reorderList(ListNode head) {
            ListNode slow = head;
            ListNode fast = head.next;
            while (fast != null && fast.next != null) {
                slow = slow.next;
                fast = fast.next.next;
            }

            ListNode second = slow.next;
            slow.next = null;
            ListNode prev = null;
            while (second != null) {
                ListNode tmp = second.next;
                second.next = prev;
                prev = second;
                second = tmp;
            }

            ListNode first = head;
            second = prev;
            while (second != null) {
                ListNode tmp1 = first.next;
                ListNode tmp2 = second.next;
                first.next = second;
                second.next = tmp1;
                first = tmp1;
                second = tmp2;
            }
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def reorderList(self, head: Optional[ListNode]) -> None:
            slow = head
            fast = head.next
            while fast and fast.next:
                slow = slow.next
                fast = fast.next.next

            second = slow.next
            slow.next = None
            prev = None
            while second:
                tmp = second.next
                second.next = prev
                prev = second
                second = tmp

            first = head
            second = prev
            while second:
                tmp1 = first.next
                tmp2 = second.next
                first.next = second
                second.next = tmp1
                first = tmp1
                second = tmp2
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 1, 2 (the other way Part 1 ends: odd length), 5, 4, 3, 6, 7 <<<

        // // Best test to start with: the smallest list where every part does real work
        // // (Part 1 moves once, Part 2 reverses 2 nodes, Part 3 weaves twice).
        // // Test 1 hits: both loops of Part 2 and Part 3 running, tmp1 / tmp2 both set and both null,
        // // and Part 1 ending with fast.next == null (even length). Part 1 ends one way per run:
        // // fast == null (odd length) is reached by Test 2.
        // // LeetCode Example 1
        // ListNode head1 = buildList(1, 2, 3, 4);
        // System.out.println("Test 1 input:  " + listToString(head1));
        // solution.reorderList(head1);
        // System.out.println("Test 1 output: " + listToString(head1));    // 1 -> 4 -> 2 -> 3 -> null
        // System.out.println("-----------------");

        // LeetCode Example 2. Odd length: Part 1 ends with fast == null, and the middle node 3 ends up last
        ListNode head2 = buildList(1, 2, 3, 4, 5);
        System.out.println("Test 2 input:  " + listToString(head2));
        solution.reorderList(head2);
        System.out.println("Test 2 output: " + listToString(head2));    // 1 -> 5 -> 2 -> 4 -> 3 -> null
        System.out.println("-----------------");

        // // Single node: fast = head.next = null, Part 1 never loops, the second half is empty,
        // // Parts 2 and 3 never loop
        // ListNode head3 = buildList(1);
        // System.out.println("Test 3 input:  " + listToString(head3));
        // solution.reorderList(head3);
        // System.out.println("Test 3 output: " + listToString(head3));    // 1 -> null
        // System.out.println("-----------------");

        // // Two nodes: Part 1 never loops (fast.next == null at once), one reverse step, one weave step
        // ListNode head4 = buildList(1, 2);
        // System.out.println("Test 4 input:  " + listToString(head4));
        // solution.reorderList(head4);
        // System.out.println("Test 4 output: " + listToString(head4));    // 1 -> 2 -> null
        // System.out.println("-----------------");

        // // Smallest odd length with a real move: Part 1 moves once and ends with fast == null
        // ListNode head5 = buildList(1, 2, 3);
        // System.out.println("Test 5 input:  " + listToString(head5));
        // solution.reorderList(head5);
        // System.out.println("Test 5 output: " + listToString(head5));    // 1 -> 3 -> 2 -> null
        // System.out.println("-----------------");

        // // Longer, even length
        // ListNode head6 = buildList(1, 2, 3, 4, 5, 6);
        // System.out.println("Test 6 input:  " + listToString(head6));
        // solution.reorderList(head6);
        // System.out.println("Test 6 output: " + listToString(head6));    // 1 -> 6 -> 2 -> 5 -> 3 -> 4 -> null
        // System.out.println("-----------------");

        // // Longer, odd length
        // ListNode head7 = buildList(1, 2, 3, 4, 5, 6, 7);
        // System.out.println("Test 7 input:  " + listToString(head7));
        // solution.reorderList(head7);
        // System.out.println("Test 7 output: " + listToString(head7));    // 1 -> 7 -> 2 -> 6 -> 3 -> 5 -> 4 -> null
        // System.out.println("-----------------");
    }
}
