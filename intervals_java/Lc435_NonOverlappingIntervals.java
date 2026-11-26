// Run: java Lc435_NonOverlappingIntervals.java
import java.util.*;

public class Lc435_NonOverlappingIntervals {

    static class Solution {
        public int eraseOverlapIntervals(int[][] intervals) {
            // ------------------------------------------------------------------
            // LeetCode 435: Non-overlapping Intervals
            // Goal: return the MINIMUM number of intervals to remove so that
            // the remaining intervals do not overlap each other.
            //
            // Classic algorithm: Greedy Algorithm (Interval Scheduling).
            // Main idea:
            //   1. Sort the intervals by start time.
            //   2. Walk through them left to right, remembering prevEnd =
            //      the end of the last interval we decided to KEEP.
            //   3. If the current interval starts at or after prevEnd, it does
            //      not overlap -> keep it.
            //   4. If it overlaps, one of the two must be removed. Greedily keep
            //      the one that ENDS EARLIER, because it leaves the most room
            //      for the intervals that come after it.
            // Why it works: keeping the earlier-ending interval is never worse
            // than keeping the later-ending one, so making this choice at every
            // overlap gives the minimum number of removals overall.
            // ------------------------------------------------------------------

            System.out.println("Input intervals [start, end]: " + Arrays.deepToString(intervals));

            // Sort by start; when two starts tie, sort by end.
            // Java note: Python sorts lists element by element automatically.
            // Java's int[] has no natural order, so we pass a comparator that
            // compares index 0 first, then index 1 (the same order Python uses).
            // Integer.compare is used instead of a[0] - b[0], which can overflow.
            // Java note: same as Comparator.comparingInt((int[] a) -> a[0]).thenComparingInt(a -> a[1])
            // Compact two-field version with a ternary
            // Arrays.sort(intervals, (a, b) -> a[0] != b[0] ? Integer.compare(a[0], b[0]) : Integer.compare(a[1], b[1]));
            Arrays.sort(intervals, (a, b) -> {
                if (a[0] != b[0]) {
                    return Integer.compare(a[0], b[0]);
                }
                return Integer.compare(a[1], b[1]);
            });
            System.out.println("Arrays.sort(intervals, (a, b) -> {...})");
            System.out.println("  sorted by start (then by end when starts tie)");
            System.out.println("  intervals [start, end]: " + Arrays.deepToString(intervals));

            // res = how many intervals we have removed so far.
            int res = 0;

            // prevEnd = end of the last interval we are keeping.
            // We always start by keeping the first interval.
            int prevEnd = intervals[0][1];
            System.out.println("int prevEnd = intervals[0][1]");
            System.out.println("  keep the first interval " + Arrays.toString(intervals[0])
                    + " -> prevEnd = " + prevEnd);
            System.out.println("Start state: res = " + res + ", prevEnd = " + prevEnd);

            // Look at every interval after the first one.
            // Java note: Python's intervals[1:] makes a copy that skips the first
            // interval (Java equivalent: Arrays.copyOfRange(intervals, 1, intervals.length)).
            // Starting the index loop at 1 visits exactly the same intervals in
            // the same order, without making the copy.
            for (int i = 1; i < intervals.length; i++) {
                System.out.println("\n=== i = " + i + " ===");

                int start = intervals[i][0];
                int end = intervals[i][1];
                System.out.println("current interval [start, end] = " + Arrays.toString(intervals[i]));
                System.out.println("res = " + res + ", prevEnd = " + prevEnd);

                if (start >= prevEnd) {
                    // No overlap: the current interval starts at or after the
                    // last kept interval ends.
                    // Touching at one point (like [1, 2] and [2, 3]) is NOT an
                    // overlap in this problem, which is why we use >=.
                    System.out.println("start >= prevEnd");
                    System.out.println("  " + start + " >= " + prevEnd + " -> no overlap, keep ["
                            + start + ", " + end + "]");

                    // The current interval becomes the last kept interval.
                    prevEnd = end;
                    System.out.println("prevEnd = end");
                    System.out.println("  last kept interval is now [" + start + ", " + end
                            + "] -> prevEnd = " + prevEnd);
                } else {
                    // Overlap: the current interval starts before the last kept
                    // interval ends, so one of the two must be removed.
                    System.out.println("start < prevEnd");
                    System.out.println("  " + start + " < " + prevEnd + " -> [" + start + ", " + end
                            + "] overlaps the last kept interval (which ends at " + prevEnd + ")");

                    // Count one removal.
                    res += 1;
                    System.out.println("res += 1");
                    System.out.println("  one of the two overlapping intervals must go -> res: "
                            + (res - 1) + " -> " + res);

                    // Greedy choice: keep whichever interval ends first,
                    // because it leaves the most room for the intervals after it.
                    prevEnd = Math.min(end, prevEnd);
                    System.out.println("prevEnd = Math.min(end, prevEnd)");
                    if (prevEnd == end) {
                        // Print-only: the current interval ends first (or at the same time)
                        System.out.println("  current interval ends first (end " + end
                                + " <= old prevEnd) -> keep [" + start + ", " + end
                                + "], remove the previously kept one -> prevEnd = " + prevEnd);
                    } else {
                        // Print-only: the previously kept interval ends first
                        System.out.println("  previously kept interval ends first (" + prevEnd
                                + " < end " + end + ") -> keep it, remove [" + start + ", " + end
                                + "] -> prevEnd stays " + prevEnd);
                    }
                }

                System.out.println("end of i = " + i + ": res = " + res + ", prevEnd = " + prevEnd);
            }

            System.out.println("\nDone: removed " + res
                    + " interval(s) so no two remaining intervals overlap -> return " + res);
            return res;
        }
    }

    /*
    # Python Solution
    class Solution:
        def eraseOverlapIntervals(self, intervals: List[List[int]]) -> int:
            intervals.sort()

            res = 0
            prevEnd = intervals[0][1]
            for start, end in intervals[1:]:
                if start >= prevEnd:
                    prevEnd = end
                else:
                    res += 1
                    prevEnd = min(end, prevEnd)
            return res
    */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[][] intervals1 = {{3, 6}, {1, 4}, {5, 8}, {2, 3}};
        System.out.println("Test 1: " + solution.eraseOverlapIntervals(intervals1));    // 2
        System.out.println("-----------------");

        // int[][] intervals2 = {{1, 2}, {2, 3}, {3, 4}, {1, 3}};
        // System.out.println("Test 2: " + solution.eraseOverlapIntervals(intervals2));    // 1
        // System.out.println("-----------------");

        // int[][] intervals3 = {{1, 2}, {1, 2}, {1, 2}};
        // System.out.println("Test 3: " + solution.eraseOverlapIntervals(intervals3));    // 2
        // System.out.println("-----------------");

        // int[][] intervals4 = {{1, 2}, {2, 3}};
        // System.out.println("Test 4: " + solution.eraseOverlapIntervals(intervals4));    // 0
        // System.out.println("-----------------");

        // int[][] intervals5 = {{1, 100}, {11, 22}, {1, 11}, {2, 12}};
        // System.out.println("Test 5: " + solution.eraseOverlapIntervals(intervals5));    // 2
        // System.out.println("-----------------");

        // int[][] intervals6 = {{5, 10}};
        // System.out.println("Test 6: " + solution.eraseOverlapIntervals(intervals6));    // 0
        // System.out.println("-----------------");
    }
}