// Run: java Lc252_MeetingRooms.java

import java.util.*;

public class Lc252_MeetingRooms {

    // ------------------------------------------------------------------
    // Interval class (given by the problem, implemented here so the file
    // runs on its own). Each meeting has a start time and an end time.
    // ------------------------------------------------------------------
    static class Interval {
        int start;
        int end;

        Interval(int start, int end) {
            this.start = start;
            this.end = end;
        }

        // Print-only convenience: shows an Interval as [start, end] when printed,
        // instead of something like Lc252_MeetingRooms$Interval@1b6d3586.
        // It does NOT affect the solution logic.
        @Override
        public String toString() {
            return "[" + start + ", " + end + "]";
        }
    }

    static class Solution {
        /**
         * @param intervals: an array of meeting time intervals
         * @return: if a person could attend all meetings
         */
        public boolean canAttendMeetings(List<Interval> intervals) {
            // Classic pattern: Sorting + Scanning Adjacent Intervals (interval overlap check).
            //
            // Main idea:
            //   1. Sort the meetings by start time, so they are in time order.
            //   2. Walk through the sorted list and compare each meeting ONLY with
            //      the meeting right before it.
            //
            // Why comparing neighbours is enough:
            //   After sorting, suppose meeting A overlaps some later meeting C.
            //   Any meeting B between them starts no later than C does, so B also
            //   starts before A ends. That means A and B (which are neighbours)
            //   overlap too. So if NO neighbouring pair overlaps, nothing overlaps.
            //
            // Time: O(n log n) for the sort + O(n) for the scan.
            // Space: O(1) extra (besides what the sort uses internally).

            // ---------- Start: show the input ----------
            System.out.println("Input intervals [start, end]: " + intervals);
            System.out.println("Number of meetings: " + intervals.size());

            // Step 1: Sort the meetings by their start time.
            // Java note: Python's key = lambda i : i.start becomes a comparator lambda.
            // We use Integer.compare instead of a.start - b.start, because the
            // subtraction can overflow for very large or very negative numbers.
            // Java note: same as intervals.sort(Comparator.comparingInt(iv -> iv.start)).
            // Java note: List.sort is stable for objects, just like Python's sort.
            intervals.sort((a, b) -> Integer.compare(a.start, b.start));
            System.out.println("intervals.sort((a, b) -> Integer.compare(a.start, b.start))");
            System.out.println("  ordered the meetings by start time, so earlier meetings come first");
            System.out.println("  intervals (sorted by start): " + intervals);

            // Step 2: Compare every meeting with the previous one.
            // We start at index 1 because index 0 has no previous meeting.
            // Java note: Python's len(intervals) becomes intervals.size().
            for (int i = 1; i < intervals.size(); i++) {
                System.out.println("\n=== i = " + i + " ===");
                System.out.println("  intervals (sorted): " + intervals);

                // Java note: Python's intervals[i - 1] becomes intervals.get(i - 1) for a List.
                Interval i1 = intervals.get(i - 1);   // previous meeting (starts earlier or same time)
                Interval i2 = intervals.get(i);       // current meeting
                System.out.println("i1 = intervals.get(i - 1)");
                System.out.println("  previous meeting (index " + (i - 1) + "): " + i1);
                System.out.println("i2 = intervals.get(i)");
                System.out.println("  current meeting (index " + i + "): " + i2);

                // Overlap check: if the previous meeting ends AFTER the current one
                // starts, the person would need to be in two meetings at once.
                // Note: end == start (e.g. [5, 10] and [10, 15]) is NOT an overlap,
                // because one meeting finishes exactly when the next one begins.
                if (i1.end > i2.start) {
                    System.out.println("i1.end > i2.start");
                    System.out.println("  " + i1.end + " > " + i2.start + " -> previous meeting " + i1
                            + " is still running when current meeting " + i2 + " starts -> overlap");
                    System.out.println("return false");
                    System.out.println("  Answer: false -> the person cannot attend both " + i1 + " and " + i2);
                    return false;
                } else {
                    // Print-only: explain why there is no overlap for this pair
                    System.out.println("i1.end <= i2.start");
                    if (i1.end == i2.start) {
                        System.out.println("  " + i1.end + " == " + i2.start
                                + " -> previous meeting ends exactly when the current one starts"
                                + " -> back-to-back, not an overlap");
                    } else {
                        System.out.println("  " + i1.end + " < " + i2.start + " -> free gap of "
                                + (i2.start - i1.end) + " time unit(s) between the meetings -> no overlap");
                    }
                }

                // ---------- End of iteration ----------
                System.out.println("  end of i = " + i + ": meetings at index 0.." + i + " fit with no overlap so far");
                System.out.println("  intervals (sorted): " + intervals);
            }

            // The loop finished without finding any overlap,
            // so the person can attend every meeting.
            System.out.println("\nLoop finished: no neighbouring pair overlaps");
            System.out.println("return true");
            System.out.println("  Answer: true -> every meeting ends before (or exactly when) the next one starts");
            return true;
        }
    }

    /*
    // Java Solution
    class Solution {
        public boolean canAttendMeetings(List<Interval> intervals) {
            intervals.sort((a, b) -> Integer.compare(a.start, b.start));

            for (int i = 1; i < intervals.size(); i++) {
                Interval i1 = intervals.get(i - 1);
                Interval i2 = intervals.get(i);

                if (i1.end > i2.start) {
                    return false;
                }
            }
            return true;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        """
        @param intervals: an array of meeting time intervals
        @return: if a person could attend all meetings
        """
        def canAttendMeetings(self, intervals):
            intervals.sort(key = lambda i : i.start)

            for i in range(1, len(intervals)):
                i1 = intervals[i - 1]
                i2 = intervals[i]

                if i1.end > i2.start:
                    return False
            return True
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        // Java note: the solution sorts the list in place, so the list must be modifiable.
        // List.of(...) is immutable and would throw UnsupportedOperationException on sort,
        // so we wrap the values in new ArrayList<>(Arrays.asList(...)).

        // Test 1 covers every branch: unsorted input, back-to-back meetings (end == start),
        // a gap between meetings (end < start), and finally an overlap (end > start).
        List<Interval> intervals1 = new ArrayList<>(Arrays.asList(
                new Interval(10, 15), new Interval(1, 5), new Interval(5, 8), new Interval(12, 20)));
        System.out.println("Test 1: " + solution.canAttendMeetings(intervals1));    // false
        System.out.println("-----------------");

        // List<Interval> intervals2 = new ArrayList<>(Arrays.asList(
        //         new Interval(0, 30), new Interval(5, 10), new Interval(15, 20)));
        // System.out.println("Test 2: " + solution.canAttendMeetings(intervals2));    // false
        // System.out.println("-----------------");

        // List<Interval> intervals3 = new ArrayList<>(Arrays.asList(
        //         new Interval(7, 10), new Interval(2, 4)));
        // System.out.println("Test 3: " + solution.canAttendMeetings(intervals3));    // true
        // System.out.println("-----------------");

        // List<Interval> intervals4 = new ArrayList<>(Arrays.asList(
        //         new Interval(5, 10), new Interval(10, 15)));
        // System.out.println("Test 4: " + solution.canAttendMeetings(intervals4));    // true (touching, not overlapping)
        // System.out.println("-----------------");

        // List<Interval> intervals5 = new ArrayList<>(Arrays.asList(
        //         new Interval(3, 8)));
        // System.out.println("Test 5: " + solution.canAttendMeetings(intervals5));    // true (only one meeting)
        // System.out.println("-----------------");

        // List<Interval> intervals6 = new ArrayList<>();
        // System.out.println("Test 6: " + solution.canAttendMeetings(intervals6));    // true (no meetings)
        // System.out.println("-----------------");
    }
}