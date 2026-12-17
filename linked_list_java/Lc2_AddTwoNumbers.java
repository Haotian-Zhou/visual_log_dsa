// Run: java Lc2_AddTwoNumbers.java

import java.util.*;

public class Lc2_AddTwoNumbers {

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

    // Print-only helper: printList with one pointer, e.g. printList("...", l1Head, "l1", l1).
    private static void printList(String label, ListNode head, String name, ListNode target) {
        printList(label, head, new String[]{name}, new ListNode[]{target});
    }

    // Print-only helper: printList with two pointers, e.g. printList("...", dummy, "dummy", dummy, "cur", cur).
    private static void printList(String label, ListNode head,
                                  String name1, ListNode target1, String name2, ListNode target2) {
        printList(label, head, new String[]{name1, name2}, new ListNode[]{target1, target2});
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

    // Print-only helper: reads a list of digits stored ones digit first as the number it
    // holds, e.g. 2 -> 4 -> 3 -> null gives "342".
    // It returns text, not an int, because a list can hold up to 100 digits.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String asNumber(ListNode head) {
        StringBuilder digits = new StringBuilder();
        ListNode node = head;
        while (node != null) {
            // Each later node is a higher digit, so it goes in front of the digits read so far
            digits.insert(0, node.val);
            node = node.next;
        }
        return digits.toString();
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

        // LeetCode 2. Add Two Numbers
        // Two non-negative numbers are stored as linked lists of digits, ones digit first
        // (reversed), e.g. 342 is 2 -> 4 -> 3. Return their sum as a list in the same form,
        // e.g. 2 4 3 + 5 6 4 -> 7 0 8 (342 + 465 = 807).
        //
        // Digits repeat (7 0 8 has a 0, 9 9 9 has three 9s), so nodes cannot be told apart by
        // value. Follow the pointers by their markers in the boxes instead. The dummy node is
        // created with value 0: in the result box it is the first node, marked "dummy".
        //
        // Classic pattern: grade-school addition (simulating column addition with a carry),
        // plus a Dummy Node to build the answer list.
        //  - Add the two ones digits, write down the last digit of the sum, and carry 1 to the
        //    next column when the sum is 10 or more. Repeat for tens, hundreds, ...
        //  - The lists already start at the ones digit, so walking them forwards visits the
        //    columns in exactly the order column addition needs. No reversing is required.
        //  - When one list runs out, its digit counts as 0. When both run out but a carry is
        //    left (e.g. 5 + 5 = 10), one more pass writes that carry as a new last digit.
        //  - The dummy is a placeholder in front of the answer, so the first digit is added
        //    with cur.next = ... like every other digit, and dummy.next is the answer's head.
        // Time: O(max(m, n)): one pass per column, where m and n are the list lengths (plus at
        // most one extra pass for a final carry).
        // Space: O(1) besides the answer list, which has max(m, n) or max(m, n) + 1 nodes.
        public ListNode addTwoNumbers(ListNode l1, ListNode l2) {
            // Print-only: the heads of the input lists. l1 and l2 move along their lists, so these
            // keep the whole lists for the boxes and the final check. The solution logic never reads them.
            ListNode l1Head = l1;
            ListNode l2Head = l2;
            System.out.println("addTwoNumbers(l1 = " + listToString(l1) + ", l2 = " + listToString(l2) + ")");
            System.out.println("  l1 holds " + asNumber(l1) + " and l2 holds " + asNumber(l2)
                    + " (digits stored ones digit first)");
            printList("l1 (ones digit first):", l1Head, "l1", l1);
            printList("l2 (ones digit first):", l2Head, "l2", l2);

            // Java note: this uses LeetCode's no-argument constructor ListNode(), so val is 0.
            ListNode dummy = new ListNode();
            System.out.println("ListNode dummy = new ListNode()");
            System.out.println("  a placeholder node (value 0) in front of the answer, so the first digit"
                    + " is added like every other digit");
            ListNode cur = dummy;
            System.out.println("ListNode cur = dummy");
            System.out.println("  cur is the last node of the answer so far: the dummy, as no digit is"
                    + " written yet");
            printList("result (from dummy):", dummy, "dummy", dummy, "cur", cur);

            int carry = 0;
            System.out.println("int carry = 0");
            System.out.println("  nothing to carry into the ones digit");

            System.out.println("\nwhile (l1 != null || l2 != null || carry != 0) {");
            System.out.println("  each pass adds one column: a digit from each list (0 for a list that has"
                    + " run out) plus carry, and writes one digit of the answer");
            // The loop goes on while there is anything left to add: a digit in l1, a digit in l2,
            // or a carry from the last column.
            while (l1 != null || l2 != null || carry != 0) {
                System.out.println("\n=== l1 = " + nodeName(l1) + ", l2 = " + nodeName(l2)
                        + ", carry = " + carry + " ===");
                // (The l1 / l2 / result boxes at the end of the last pass, or at the start, show
                // the state this pass starts from.)
                System.out.println("l1 != null || l2 != null || carry != 0");
                // Print-only: show each part of the condition. || stops at the first true part,
                // so the parts after it are never checked.
                if (l1 != null) {
                    System.out.println("  l1 != null is true (l1 = " + l1.val + ": l1 still has a digit)");
                    System.out.println("  l2 != null and carry != 0 are not checked: || stops at the"
                            + " first true part");
                } else if (l2 != null) {
                    System.out.println("  l1 != null is false (l1 has no digits left)");
                    System.out.println("  l2 != null is true (l2 = " + l2.val + ": l2 still has a digit)");
                    System.out.println("  carry != 0 is not checked: || stops at the first true part");
                } else {
                    System.out.println("  l1 != null is false (l1 has no digits left)");
                    System.out.println("  l2 != null is false (l2 has no digits left)");
                    System.out.println("  carry != 0 is true (carry = " + carry + ": the last column's"
                            + " carry still has to be written)");
                }

                // A list that has run out adds 0, like the missing digits of a shorter number
                // (e.g. 99 + 1 is 99 + 01).
                int v1 = (l1 != null) ? l1.val : 0;
                System.out.println("int v1 = (l1 != null) ? l1.val : 0");
                if (l1 != null) {
                    // Print-only: which side of the ternary was used
                    System.out.println("  l1 != null -> v1 = l1.val = " + v1);
                } else {
                    System.out.println("  l1 == null (l1 has no digits left) -> v1 = 0");
                }
                int v2 = (l2 != null) ? l2.val : 0;
                System.out.println("int v2 = (l2 != null) ? l2.val : 0");
                if (l2 != null) {
                    // Print-only: which side of the ternary was used
                    System.out.println("  l2 != null -> v2 = l2.val = " + v2);
                } else {
                    System.out.println("  l2 == null (l2 has no digits left) -> v2 = 0");
                }

                // Java note: val is at most 9 + 9 + 1 = 19, so an int is more than enough.
                int val = v1 + v2 + carry;
                System.out.println("int val = v1 + v2 + carry");
                System.out.println("  " + v1 + " + " + v2 + " + " + carry + " = " + val);

                // Java note: / between two ints drops the fraction (19 / 10 = 1). val is never
                // negative, so Java's / and % give the same results as Python's // and %.
                carry = val / 10;
                System.out.println("carry = val / 10");
                // The old carry is val - v1 - v2 (val was computed from it just above).
                System.out.println("  carry: " + (val - v1 - v2) + " -> " + carry + "  (" + val + " / 10 = "
                        + carry + ")");
                if (carry == 1) {
                    // Print-only: the column overflowed
                    System.out.println("  val = " + val + " is 10 or more: carry 1 into the next column");
                } else {
                    // Print-only: the column did not overflow
                    System.out.println("  val = " + val + " is less than 10: nothing to carry");
                }

                val = val % 10;
                System.out.println("val = val % 10");
                // The old val is carry * 10 + val (carry was just set to old val / 10).
                System.out.println("  val: " + (carry * 10 + val) + " -> " + val + "  (" + (carry * 10 + val)
                        + " % 10 = " + val + ", the digit written in this column)");

                cur.next = new ListNode(val);
                System.out.println("cur.next = new ListNode(val)");
                System.out.println("  " + nameWithDummy(cur, dummy) + ".next: null -> new node " + val);
                printList("result (from dummy):", dummy, "dummy", dummy, "cur", cur);

                // Print-only: cur's name before it moves. The solution logic never reads it.
                String curBefore = nameWithDummy(cur, dummy);
                cur = cur.next;
                System.out.println("cur = cur.next");
                System.out.println("  cur: " + curBefore + " -> " + cur.val + " (the new last node of the answer)");
                printList("result (from dummy):", dummy, "dummy", dummy, "cur", cur);

                // Print-only: l1 and l2 before they move, so the print can tell a move from
                // staying null. The solution logic never reads them.
                ListNode l1Before = l1;
                ListNode l2Before = l2;

                l1 = (l1 != null) ? l1.next : null;
                System.out.println("l1 = (l1 != null) ? l1.next : null");
                if (l1 != null) {
                    System.out.println("  l1 had a digit -> moves to its next digit: l1: " + l1Before.val
                            + " -> " + l1.val);
                } else if (l1Before != null) {
                    System.out.println("  l1 had its last digit -> l1: " + l1Before.val
                            + " -> null (no digits left)");
                } else {
                    System.out.println("  l1 was already null -> stays null");
                }
                printList("l1 (ones digit first):", l1Head, "l1", l1);

                l2 = (l2 != null) ? l2.next : null;
                System.out.println("l2 = (l2 != null) ? l2.next : null");
                if (l2 != null) {
                    System.out.println("  l2 had a digit -> moves to its next digit: l2: " + l2Before.val
                            + " -> " + l2.val);
                } else if (l2Before != null) {
                    System.out.println("  l2 had its last digit -> l2: " + l2Before.val
                            + " -> null (no digits left)");
                } else {
                    System.out.println("  l2 was already null -> stays null");
                }
                printList("l2 (ones digit first):", l2Head, "l2", l2);
            }

            // Print-only: explain why the loop ended.
            // NOT (l1 != null || l2 != null || carry != 0)  ->  l1 == null && l2 == null && carry == 0
            System.out.println("l1 == null && l2 == null && carry == 0");
            System.out.println("  l1 == null (l1 has no digits left)");
            System.out.println("  l2 == null (l2 has no digits left)");
            System.out.println("  carry == 0 (no carry left to write)");
            System.out.println("  -> every column is added");

            System.out.println("return dummy.next");
            // The loop always runs at least once (both lists have at least 1 node), so
            // dummy.next is never null here.
            System.out.println("  returns dummy.next = " + dummy.next.val
                    + ", the ones digit of the sum (the dummy is not part of the answer)");
            System.out.println("  check: " + asNumber(l1Head) + " + " + asNumber(l2Head) + " = "
                    + asNumber(dummy.next));
            printList("result (from dummy.next):", dummy.next, "dummy.next", dummy.next);
            return dummy.next;
        }
    }

    /*
    // Java Solution
    class Solution {
        public ListNode addTwoNumbers(ListNode l1, ListNode l2) {
            ListNode dummy = new ListNode();
            ListNode cur = dummy;

            int carry = 0;
            while (l1 != null || l2 != null || carry != 0) {
                int v1 = (l1 != null) ? l1.val : 0;
                int v2 = (l2 != null) ? l2.val : 0;

                int val = v1 + v2 + carry;
                carry = val / 10;
                val = val % 10;
                cur.next = new ListNode(val);

                cur = cur.next;
                l1 = (l1 != null) ? l1.next : null;
                l2 = (l2 != null) ? l2.next : null;
            }

            return dummy.next;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def addTwoNumbers(self, l1: Optional[ListNode], l2: Optional[ListNode]) -> Optional[ListNode]:
            dummy = ListNode()
            cur = dummy

            carry = 0
            while l1 or l2 or carry:
                v1 = l1.val if l1 else 0
                v2 = l2.val if l2 else 0

                val = v1 + v2 + carry
                carry = val // 10
                val = val % 10
                cur.next = ListNode(val)

                cur = cur.next
                l1 = l1.next if l1 else None
                l2 = l2.next if l2 else None

            return dummy.next
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 2, 5 (the rare carry-only pass), 1, 6, 3, 4 <<<

        // Test 1 hits: a column with no carry (2 + 1 = 3), columns that carry (5 + 5 = 10),
        // l1 running out first (v1 = 0, and the loop going on because l2 != null),
        // the extra pass for a final carry (l1 and l2 both null, carry != 0), and the loop exit.
        // Not reached: l2 running out first (v2 = 0, l2 == null while l1 != null): Tests 4 and 6.
        // 52 + 951 = 1003
        ListNode l1Test1 = buildList(2, 5);
        ListNode l2Test1 = buildList(1, 5, 9);
        System.out.println("Test 1 input:  l1 = " + listToString(l1Test1) + ", l2 = " + listToString(l2Test1));
        System.out.println("Test 1 output: " + listToString(solution.addTwoNumbers(l1Test1, l2Test1)));    // 3 -> 0 -> 0 -> 1 -> null
        System.out.println("-----------------");

        // // LeetCode Example 1. 342 + 465 = 807: same lengths, one carry in the middle column
        // ListNode l1Test2 = buildList(2, 4, 3);
        // ListNode l2Test2 = buildList(5, 6, 4);
        // System.out.println("Test 2 input:  l1 = " + listToString(l1Test2) + ", l2 = " + listToString(l2Test2));
        // System.out.println("Test 2 output: " + listToString(solution.addTwoNumbers(l1Test2, l2Test2)));    // 7 -> 0 -> 8 -> null
        // System.out.println("-----------------");

        // // LeetCode Example 2. 0 + 0 = 0: one pass, val = 0, no carry
        // ListNode l1Test3 = buildList(0);
        // ListNode l2Test3 = buildList(0);
        // System.out.println("Test 3 input:  l1 = " + listToString(l1Test3) + ", l2 = " + listToString(l2Test3));
        // System.out.println("Test 3 output: " + listToString(solution.addTwoNumbers(l1Test3, l2Test3)));    // 0 -> null
        // System.out.println("-----------------");

        // // LeetCode Example 3. 9999999 + 9999 = 10009998: l2 runs out first (v2 = 0), the carry
        // // runs through every column, and a final carry-only pass adds the last 1
        // ListNode l1Test4 = buildList(9, 9, 9, 9, 9, 9, 9);
        // ListNode l2Test4 = buildList(9, 9, 9, 9);
        // System.out.println("Test 4 input:  l1 = " + listToString(l1Test4) + ", l2 = " + listToString(l2Test4));
        // System.out.println("Test 4 output: " + listToString(solution.addTwoNumbers(l1Test4, l2Test4)));    // 8 -> 9 -> 9 -> 9 -> 0 -> 0 -> 0 -> 1 -> null
        // System.out.println("-----------------");

        // Rare branch: the loop runs only because carry != 0 (l1 == null and l2 == null).
        // It fires only on the very last pass, and only when the highest column carries
        // (its sum is 10 or more), so the answer is one digit longer than both inputs.
        // Ordinary inputs end without a carry and skip it. It is the reason the loop
        // condition has carry != 0: without it, the final 1 would be lost (5 + 5 would give 0).

        // // Best test to start with: the smallest input with the carry-only pass. Pass 1 adds
        // // 5 + 5 = 10 (write 0, carry 1), pass 2 has l1 == null, l2 == null, carry = 1 and writes the 1.
        // // 5 + 5 = 10
        // ListNode l1Test5 = buildList(5);
        // ListNode l2Test5 = buildList(5);
        // System.out.println("Test 5 input:  l1 = " + listToString(l1Test5) + ", l2 = " + listToString(l2Test5));
        // System.out.println("Test 5 output: " + listToString(solution.addTwoNumbers(l1Test5, l2Test5)));    // 0 -> 1 -> null
        // System.out.println("-----------------");

        // // l2 runs out first and nothing carries: in pass 2, v2 = 0 and l1's digit is copied as it is.
        // // 21 + 3 = 24
        // ListNode l1Test6 = buildList(1, 2);
        // ListNode l2Test6 = buildList(3);
        // System.out.println("Test 6 input:  l1 = " + listToString(l1Test6) + ", l2 = " + listToString(l2Test6));
        // System.out.println("Test 6 output: " + listToString(solution.addTwoNumbers(l1Test6, l2Test6)));    // 4 -> 2 -> null
        // System.out.println("-----------------");
    }
}
