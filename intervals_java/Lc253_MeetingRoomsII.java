// Run: java Lc253_MeetingRoomsII.java
import java.util.*;

public class Lc253_MeetingRoomsII {

    // Print-only helper: shows each value with its index, e.g. [0]=0  [1]=5  [2]=10,
    // so pointers such as s and e can be read off directly.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String indexedView(int[] arr) {
        StringBuilder view = new StringBuilder();
        for (int k = 0; k < arr.length; k++) {
            if (k > 0) {
                view.append("  ");
            }
            view.append("[" + k + "]=" + arr[k]);
        }
        return view.toString();
    }

    // LeetCode-style Interval class. The original solution reads i.start and i.end,
    // so each meeting is an Interval object (older LeetCode 253 / LintCode version).
    static class Interval {
        int start;
        int end;

        Interval(int start, int end) {
            this.start = start;
            this.end = end;
        }

        // Makes intervals print nicely, e.g. (0, 30)
        @Override
        public String toString() {
            return "(" + start + ", " + end + ")";
        }
    }

    static class Solution {
        // LeetCode 253. Meeting Rooms II
        // Given meeting time intervals, return the minimum number of rooms needed so that
        // no two meetings share a room at the same time.
        public int minMeetingRooms(List<Interval> intervals) {
            // ---------------------------------------------------------------
            // Classic pattern: Two Pointers over sorted start/end times
            // (a simple "Sweep Line" technique: process events in time order).
            //
            // Main idea:
            //   Walk along the timeline from left to right.
            //   - Every time a meeting STARTS, we need one more room (count++).
            //   - Every time a meeting ENDS, one room becomes free (count--).
            //   The largest count at any moment is the answer (res).
            //
            // Why it works here:
            //   We don't care WHICH meeting uses WHICH room, only HOW MANY
            //   meetings overlap at the same time. So we can split the start
            //   times and end times into two separate arrays, sort each one,
            //   and use one pointer per array to visit the events in time order:
            //   s points at the next start time, e at the earliest end time not
            //   processed yet, and the smaller of start[s] and end[e] happens first.
            //
            // Time: O(n log n): the two sorts; the scan is O(n), since each step moves s or e.
            // Space: O(n): the two arrays start and end.
            // ---------------------------------------------------------------

            System.out.println("Input intervals: " + intervals);

            // Pull out all start times and all end times into two separate arrays.
            // Python: start = sorted([i.start for i in intervals])
            // Python: end = sorted([i.end for i in intervals])
            // Java note: Python builds these with a list comprehension. Here we create
            // int arrays and fill them with a plain for loop. A compact alternative you
            // may see is intervals.stream().mapToInt(x -> x.start).toArray().
            int[] start = new int[intervals.size()];
            int[] end = new int[intervals.size()];
            System.out.println("int[] start = new int[intervals.size()], int[] end = new int[intervals.size()]");
            System.out.println("  two empty arrays of length " + intervals.size()
                    + " -> start = " + Arrays.toString(start) + ", end = " + Arrays.toString(end));

            System.out.println("\n=== copy each meeting's start and end time into the arrays ===");
            for (int i = 0; i < intervals.size(); i++) {
                System.out.println("--- i = " + i + ": intervals.get(i) = " + intervals.get(i) + " ---");

                start[i] = intervals.get(i).start;
                System.out.println("start[i] = intervals.get(i).start");
                System.out.println("  start[" + i + "] = " + start[i]);
                System.out.println("  start = " + Arrays.toString(start));

                end[i] = intervals.get(i).end;
                System.out.println("end[i] = intervals.get(i).end");
                System.out.println("  end[" + i + "] = " + end[i]);
                System.out.println("  end   = " + Arrays.toString(end));
            }
            // Print-only: why the copy loop ended
            System.out.println("i >= intervals.size()");
            System.out.println("  all " + intervals.size() + " meeting(s) copied");
            System.out.println("start = " + Arrays.toString(start) + "  (start times, not sorted yet)");
            System.out.println("end   = " + Arrays.toString(end) + "  (end times, not sorted yet)");

            // Sort each array on its own. After sorting, start[k] and end[k] usually
            // belong to DIFFERENT meetings. That's fine: we only need the order of
            // events on the timeline, not which meeting each time came from.
            // Java note: Python's sorted() returns a new list, while Arrays.sort
            // sorts in place. Since these arrays are brand new, the result is the same.
            Arrays.sort(start);
            System.out.println("\nArrays.sort(start)");
            System.out.println("  sorted the start times -> start = " + Arrays.toString(start));

            Arrays.sort(end);
            System.out.println("Arrays.sort(end)");
            System.out.println("  sorted the end times -> end = " + Arrays.toString(end));

            // Print-only: index-labelled views of the sorted arrays, so s and e can be read off
            String startWithIndex = indexedView(start);
            String endWithIndex = indexedView(end);

            // res   = the maximum number of rooms used at the same time (the answer)
            // count = how many rooms are in use right now
            // Python: res, count = 0, 0
            int res = 0;
            int count = 0;

            // s = pointer into start (the next meeting that will start)
            // e = pointer into end   (the earliest end time not processed yet)
            // Python: s, e = 0, 0
            int s = 0;
            int e = 0;

            System.out.println("Initial state: s = " + s + ", e = " + e
                    + ", count = " + count + ", res = " + res);

            // Keep going until every meeting has started.
            // After the last meeting starts, count can only go down,
            // so res can never get bigger. That's why we can stop here.
            // end[e] never goes out of bounds: a meeting ends only after it starts
            // (LeetCode guarantees start < end), so the else branch never frees more
            // rooms than were taken. count never drops below 0, which keeps e <= s < n.
            // Java note: Python's len(list) is list.size() in Java
            // (arrays use .length, Strings use .length()).
            while (s < intervals.size()) {
                System.out.println("\n=== s = " + s + ", e = " + e + " ===");
                System.out.println("start: " + startWithIndex + "  ->  start[s] = start[" + s + "] = "
                        + start[s] + " (next meeting to start)");
                System.out.println("end:   " + endWithIndex + "  ->  end[e] = end[" + e + "] = "
                        + end[e] + " (earliest end time not processed yet)");
                System.out.println("count = " + count + " (rooms in use), res = " + res + " (most rooms so far)");

                // < (not <=) matters when start[s] == end[e]:
                //  - That happens when a meeting starts at the exact time another one ends,
                //    e.g. (5, 10) ends at 10 and (10, 15) starts at 10.
                //  - The else branch frees the room at time 10 first, then the next step gives
                //    it to the meeting starting at 10. The two meetings do not overlap, so
                //    sharing one room is right.
                //  - With <=, [(5, 10), (10, 15)] would take a new room for the start at 10
                //    before freeing the one ending at 10, and return 2 (correct is 1).
                if (start[s] < end[e]) {
                    // The next meeting starts BEFORE the earliest ongoing meeting ends.
                    // No room has been freed yet, so we need one more room.
                    System.out.println("start[s] < end[e]");
                    System.out.println("  start[" + s + "] = " + start[s] + " < end[" + e + "] = " + end[e]
                            + " -> a meeting starts before any room frees up -> need a new room");

                    s++;
                    System.out.println("s++");
                    System.out.println("  meeting starting at time " + start[s - 1] + " is handled");
                    System.out.println("  s: " + (s - 1) + " -> " + s + ", e = " + e);

                    count++;
                    System.out.println("count++");
                    System.out.println("  took a room -> count (rooms in use): " + (count - 1) + " -> " + count);
                } else {
                    // The earliest-ending meeting finishes at or before the next start.
                    // Handle the ending first, which frees up one room.
                    System.out.println("start[s] >= end[e]");

                    // Print-only: explain which of the two "not smaller" cases happened
                    if (start[s] == end[e]) {
                        System.out.println("  start[" + s + "] = " + start[s] + " == end[" + e + "] = " + end[e]
                                + " -> a meeting ends exactly when the next one starts");
                        System.out.println("  because the check is < (not <=), the end is handled first"
                                + " -> the freed room can be reused at time " + start[s]);
                    } else {
                        System.out.println("  start[" + s + "] = " + start[s] + " > end[" + e + "] = " + end[e]
                                + " -> a meeting ended before the next one starts -> free its room first");
                    }

                    e++;
                    System.out.println("e++");
                    System.out.println("  meeting ending at time " + end[e - 1] + " is handled");
                    System.out.println("  e: " + (e - 1) + " -> " + e + ", s = " + s);

                    count--;
                    System.out.println("count--");
                    System.out.println("  freed a room -> count (rooms in use): " + (count + 1) + " -> " + count);
                }

                // Print-only: explain whether this step sets a new record before Math.max runs
                if (count > res) {
                    System.out.println("count > res");
                    System.out.println("  count = " + count + " > res = " + res
                            + " -> the most rooms in use at once so far");
                } else {
                    System.out.println("count <= res");
                    System.out.println("  count = " + count + " <= res = " + res + " -> res stays " + res);
                }

                // Remember the most rooms ever in use at the same moment.
                res = Math.max(res, count);
                System.out.println("res = Math.max(res, count)");
                System.out.println("  res = " + res);

                System.out.println("end of step: s = " + s + ", e = " + e
                        + ", count = " + count + ", res = " + res);
            }

            // Print-only: why the main loop ended
            System.out.println("\ns >= intervals.size() (" + s + " >= " + intervals.size() + ")");
            System.out.println("  every meeting has started -> count can only go down from here, so res cannot grow");
            System.out.println("Answer: the busiest moment used " + res + " room(s) -> minimum rooms needed = " + res);
            return res;
        }
    }

    /*
    // Java Solution
    class Solution {
        public int minMeetingRooms(List<Interval> intervals) {
            int[] start = new int[intervals.size()];
            int[] end = new int[intervals.size()];
            for (int i = 0; i < intervals.size(); i++) {
                start[i] = intervals.get(i).start;
                end[i] = intervals.get(i).end;
            }
            Arrays.sort(start);
            Arrays.sort(end);

            int res = 0;
            int count = 0;
            int s = 0;
            int e = 0;
            while (s < intervals.size()) {
                if (start[s] < end[e]) {
                    s++;
                    count++;
                } else {
                    e++;
                    count--;
                }
                res = Math.max(res, count);
            }
            return res;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def minMeetingRooms(self, intervals):
            start = sorted([i.start for i in intervals])
            end = sorted([i.end for i in intervals])

            res, count = 0, 0
            s, e = 0, 0
            while s < len(intervals):
                if start[s] < end[e]:
                    s += 1
                    count += 1
                else:
                    e += 1
                    count -= 1
                res = max(res, count)
            return res
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 3, 4 (the start[s] == end[e] tie), 1, 2, 5, 6, 7, 8, 9 <<<

        // Java note: List.of(...) makes an unmodifiable list. That's fine here, because the
        // solution only reads intervals and copies the times into its own arrays.

        // // Test 1 hits every branch: start[s] < end[e], start[s] == end[e] (room reused at 10),
        // // start[s] > end[e] (room freed at 20 before the start at 25), count > res and count <= res.
        // // The main loop can only end one way (s >= intervals.size()), which every test reaches.
        // List<Interval> intervals1 = List.of(
        //         new Interval(0, 30), new Interval(5, 10), new Interval(10, 20), new Interval(25, 35));
        // System.out.println("Test 1: " + solution.minMeetingRooms(intervals1));    // 2
        // System.out.println("-----------------");

        // // LeetCode example 1
        // List<Interval> intervals2 = List.of(new Interval(0, 30), new Interval(5, 10), new Interval(15, 20));
        // System.out.println("Test 2: " + solution.minMeetingRooms(intervals2));    // 2
        // System.out.println("-----------------");

        // // LeetCode example 2: input not sorted; the start at 7 comes after the end at 4,
        // // so start[s] > end[e] frees the room first, and one room is enough
        // List<Interval> intervals3 = List.of(new Interval(7, 10), new Interval(2, 4));
        // System.out.println("Test 3: " + solution.minMeetingRooms(intervals3));    // 1
        // System.out.println("-----------------");

        // Rare branch: start[s] == end[e]. It fires only when a meeting starts at exactly
        // the time another one ends. Random times rarely line up like that, yet it is the
        // case that decides between < and <=: the end must be handled first, so the freed
        // room is reused instead of a new room being taken.

        // // Best test to start with: the tie happens while another meeting is still running.
        // // At s = 2, e = 0: start[2] = 10 == end[0] = 10 -> (5, 10) frees its room at 10 and
        // // (10, 15) reuses it, so (0, 30) and (10, 15) need only 2 rooms. With <= it would be 3.
        // List<Interval> intervals4 = List.of(new Interval(0, 30), new Interval(5, 10), new Interval(10, 15));
        // System.out.println("Test 4: " + solution.minMeetingRooms(intervals4));    // 2
        // System.out.println("-----------------");

        // // Smallest tie: back-to-back meetings share one room
        // // At s = 1, e = 0: start[1] = 5 == end[0] = 5 -> room freed, then reused (with <= it would be 2)
        // List<Interval> intervals5 = List.of(new Interval(1, 5), new Interval(5, 10));
        // System.out.println("Test 5: " + solution.minMeetingRooms(intervals5));    // 1
        // System.out.println("-----------------");

        // Every meeting starts before any meeting ends: only start[s] < end[e] runs,
        // e never moves, and count grows on every step
        List<Interval> intervals6 = List.of(new Interval(1, 10), new Interval(2, 9), new Interval(3, 8));
        System.out.println("Test 6: " + solution.minMeetingRooms(intervals6));    // 3
        System.out.println("-----------------");

        // // Only one meeting: one step, one room
        // List<Interval> intervals7 = List.of(new Interval(4, 9));
        // System.out.println("Test 7: " + solution.minMeetingRooms(intervals7));    // 1
        // System.out.println("-----------------");

        // // Outside LeetCode's constraints (no meetings): the main loop never runs, so res stays 0
        // List<Interval> intervals8 = List.of();
        // System.out.println("Test 8: " + solution.minMeetingRooms(intervals8));    // 0
        // System.out.println("-----------------");

        // // Longer input: 4 meetings overlap at time 3 ((0, 10), (1, 5), (2, 7), (3, 4))
        // List<Interval> intervals9 = List.of(
        //         new Interval(0, 10), new Interval(1, 5), new Interval(2, 7), new Interval(3, 4),
        //         new Interval(6, 9), new Interval(8, 12), new Interval(11, 15));
        // System.out.println("Test 9: " + solution.minMeetingRooms(intervals9));    // 4
        // System.out.println("-----------------");
    }
}
