// Run: java Lc253_MeetingRoomsII.java
import java.util.*;

public class Lc253_MeetingRoomsII {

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
        public int minMeetingRooms(List<Interval> intervals) {
            // ---------------------------------------------------------------
            // Classic pattern: Two Pointers over sorted start/end times
            // (a simple "Sweep Line" technique: process events in time order).
            //
            // Main idea:
            //   Walk along the timeline from left to right.
            //   - Every time a meeting STARTS, we need one more room.
            //   - Every time a meeting ENDS, one room becomes free.
            //   The largest number of rooms in use at any moment is the answer.
            //
            // Why it works here:
            //   We don't care WHICH meeting uses WHICH room, only HOW MANY
            //   meetings overlap at the same time. So we can split the start
            //   times and end times into two separate arrays, sort each one,
            //   and use one pointer per array to visit the events in time order.
            //
            // Time: O(n log n) for sorting. Space: O(n) for the two arrays.
            // ---------------------------------------------------------------

            System.out.println("Input intervals: " + intervals);

            // Pull out all start times and all end times into two separate arrays.
            // Java note: Python builds these with a list comprehension
            // ([i.start for i in intervals]). Here we create int arrays and fill
            // them with a plain for loop. A compact alternative you may see is
            // intervals.stream().mapToInt(x -> x.start).toArray().
            int[] start = new int[intervals.size()];
            int[] end = new int[intervals.size()];
            for (int i = 0; i < intervals.size(); i++) {
                start[i] = intervals.get(i).start;
                end[i] = intervals.get(i).end;
            }
            System.out.println("start = " + Arrays.toString(start) + "  (start times, not sorted yet)");
            System.out.println("end   = " + Arrays.toString(end) + "  (end times, not sorted yet)");

            // Sort each array on its own. After sorting, start[k] and end[k] usually
            // belong to DIFFERENT meetings. That's fine: we only need the order of
            // events on the timeline, not which meeting each time came from.
            // Java note: Python's sorted() returns a new list, while Arrays.sort
            // sorts in place. Since these arrays are brand new, the result is the same.
            Arrays.sort(start);
            System.out.println("Arrays.sort(start)");
            System.out.println("  sorted the start times -> start = " + Arrays.toString(start));

            Arrays.sort(end);
            System.out.println("Arrays.sort(end)");
            System.out.println("  sorted the end times -> end = " + Arrays.toString(end));

            // res   = the maximum number of rooms used at the same time (the answer)
            // count = how many rooms are in use right now
            // Java note: Java has no tuple assignment like "res, count = 0, 0",
            // but it can declare several variables of the same type on one line.
            int res = 0, count = 0;

            // s = pointer into start (the next meeting that will start)
            // e = pointer into end   (the earliest end time not processed yet)
            int s = 0, e = 0;

            System.out.println("Initial state: s = " + s + ", e = " + e
                    + ", count = " + count + ", res = " + res);

            // Keep going until every meeting has started.
            // After the last meeting starts, count can only go down,
            // so res can never get bigger. That's why we can stop here.
            // Java note: Python's len(list) is list.size() in Java
            // (arrays use .length, Strings use .length()).
            while (s < intervals.size()) {
                System.out.println("\n=== s = " + s + ", e = " + e + " ===");
                System.out.println("start = " + Arrays.toString(start)
                        + "  ->  start[s] = " + start[s] + " (next meeting to start)");
                System.out.println("end   = " + Arrays.toString(end)
                        + "  ->  end[e] = " + end[e] + " (earliest end time not processed yet)");
                System.out.println("count = " + count + " (rooms in use), res = " + res + " (best so far)");

                if (start[s] < end[e]) {
                    // The next meeting starts BEFORE the earliest ongoing meeting ends.
                    // No room has been freed yet, so we need one more room.
                    System.out.println("start[s] < end[e]");
                    System.out.println("  " + start[s] + " < " + end[e]
                            + " -> a meeting starts before any room frees up -> need a new room");

                    s++;
                    System.out.println("s++");
                    System.out.println("  meeting starting at time " + start[s - 1]
                            + " is handled -> s: " + (s - 1) + " -> " + s);

                    count++;
                    System.out.println("count++");
                    System.out.println("  took a room -> rooms in use: " + (count - 1) + " -> " + count);
                } else {
                    // The earliest-ending meeting finishes at or before the next start.
                    // Handle the ending first, which frees up one room.
                    // Note: the check above uses "<" (not "<="), so when
                    // start == end, the ending is processed first. That means a
                    // room freed at time t can be reused by a meeting starting at t.
                    System.out.println("start[s] >= end[e]");

                    // Print-only: explain which of the two "not smaller" cases happened
                    if (start[s] == end[e]) {
                        System.out.println("  " + start[s] + " == " + end[e]
                                + " -> a meeting ends exactly when the next one starts");
                        System.out.println("  because the check is < (not <=), the end is handled first"
                                + " -> the freed room can be reused");
                    } else {
                        System.out.println("  " + start[s] + " > " + end[e]
                                + " -> a meeting ended before the next one starts -> free its room first");
                    }

                    e++;
                    System.out.println("e++");
                    System.out.println("  meeting ending at time " + end[e - 1]
                            + " is handled -> e: " + (e - 1) + " -> " + e);

                    count--;
                    System.out.println("count--");
                    System.out.println("  freed a room -> rooms in use: " + (count + 1) + " -> " + count);
                }

                // Print-only: show the old best before Math.max overwrites it
                System.out.println("before update: res = " + res + ", count = " + count);

                // Remember the most rooms ever in use at the same moment.
                res = Math.max(res, count);
                System.out.println("res = Math.max(res, count)");
                System.out.println("  kept the larger of the old best and the rooms in use now -> res = " + res);

                System.out.println("end of step: s = " + s + ", e = " + e
                        + ", count = " + count + ", res = " + res);
            }

            System.out.println("\ns == intervals.size() (" + s + " == " + intervals.size() + ")");
            System.out.println("  every meeting has started -> count can only go down from here, so res cannot grow");
            System.out.println("Answer: the busiest moment used " + res + " room(s) -> minimum rooms needed = " + res);
            return res;
        }
    }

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

        // Covers: start < end, start == end (room reused), and start > end
        List<Interval> intervals1 = List.of(
                new Interval(0, 30), new Interval(5, 10), new Interval(10, 20), new Interval(25, 35));
        System.out.println("Test 1: " + solution.minMeetingRooms(intervals1));    // 2
        System.out.println("-----------------");

        // List<Interval> intervals2 = List.of(new Interval(0, 30), new Interval(5, 10), new Interval(15, 20));
        // System.out.println("Test 2: " + solution.minMeetingRooms(intervals2));    // 2
        // System.out.println("-----------------");

        // List<Interval> intervals3 = List.of(new Interval(7, 10), new Interval(2, 4));
        // System.out.println("Test 3: " + solution.minMeetingRooms(intervals3));    // 1
        // System.out.println("-----------------");

        // List<Interval> intervals4 = List.of(new Interval(1, 5), new Interval(5, 10));
        // System.out.println("Test 4: " + solution.minMeetingRooms(intervals4));    // 1
        // System.out.println("-----------------");

        // List<Interval> intervals5 = List.of(new Interval(1, 10), new Interval(2, 9), new Interval(3, 8));
        // System.out.println("Test 5: " + solution.minMeetingRooms(intervals5));    // 3
        // System.out.println("-----------------");

        // List<Interval> intervals6 = List.of(new Interval(4, 9));
        // System.out.println("Test 6: " + solution.minMeetingRooms(intervals6));    // 1
        // System.out.println("-----------------");
    }
}