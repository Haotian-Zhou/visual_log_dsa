// Run: java Lc435_NonOverlappingIntervals.java
import java.util.*;

public class Lc435_NonOverlappingIntervals {

    // Print-only helper: shows each interval with its index, e.g. [0]=[1, 4]  [1]=[2, 3]  [2]=[3, 6],
    // so i can be read off directly.
    // It does NOT take part in the solution logic; it only builds text to print.
    // (Same idea as the int[] indexedView, but each element is an interval.)
    private static String indexedView(int[][] arr) {
        StringBuilder view = new StringBuilder();
        for (int k = 0; k < arr.length; k++) {
            if (k > 0) {
                view.append("  ");
            }
            view.append("[" + k + "]=" + Arrays.toString(arr[k]));
        }
        return view.toString();
    }

    static class Solution {
        // LeetCode 435. Non-overlapping Intervals
        // Return the minimum number of intervals to remove so that the rest do not overlap.
        // Intervals that only touch (like [1, 2] and [2, 3]) do NOT overlap in this problem.
        public int eraseOverlapIntervals(int[][] intervals) {
            // Classic algorithm: Greedy Algorithm (Interval Scheduling).
            // Main idea:
            //   1. Sort the intervals by start time.
            //   2. Walk through them left to right, remembering prevEnd = the end of the
            //      last interval we decided to KEEP.
            //   3. If the current interval starts at or after prevEnd, it does not overlap
            //      -> keep it.
            //   4. If it overlaps, one of the two must be removed (res += 1). Greedily keep
            //      the one that ENDS EARLIER, because it leaves the most room for the
            //      intervals that come after it.
            // Why it works: every later interval starts at or after the current one (sorted),
            // so the only thing that matters about the kept interval is where it ends. Keeping
            // the earlier end is never worse than keeping the later end, so making this choice
            // at every overlap gives the minimum number of removals overall.
            // This is the classic Activity Selection problem (keep as many non-overlapping
            // intervals as possible) in reverse: answer = n - (most intervals that can be kept).
            // The textbook version sorts by END; this one sorts by start and makes up for it
            // with Math.min(end, prevEnd) at each overlap.
            //
            // Time:  O(n log n): the sort; the loop after it is O(n), one step per interval.
            // Space: O(n) for the sort (Java's object sort, TimSort, can use extra memory);
            //        the loop itself only keeps res and prevEnd, O(1).

            System.out.println("=== start ===");
            System.out.println("  input intervals [start, end]: " + Arrays.deepToString(intervals));

            // Sort by start; when two starts tie, sort by end.
            // Python: intervals.sort()
            // Java note: Python sorts lists element by element automatically. Java's int[] has no
            // natural order, so the comparator compares index 0 first, then index 1 (the same
            // order Python uses). Integer.compare is used instead of a[0] - b[0], which can overflow.
            // Java note: same as Arrays.sort(intervals, Comparator.comparingInt((int[] a) -> a[0]).thenComparingInt(a -> a[1]))
            // Java note: Arrays.sort sorts in place, so the caller's array changes too.
            // The tie-break by end only copies Python's sort; this algorithm returns the same res
            // either way (see Test 7).
            Arrays.sort(intervals, (a, b) -> a[0] != b[0]
                    ? Integer.compare(a[0], b[0])
                    : Integer.compare(a[1], b[1]));
            System.out.println("Arrays.sort(intervals, (a, b) -> a[0] != b[0] ? Integer.compare(a[0], b[0]) : Integer.compare(a[1], b[1]))");
            System.out.println("  sorted by start (then by end when starts tie)");
            System.out.println("  intervals (sorted): " + indexedView(intervals));

            // res = how many intervals we have removed so far.
            int res = 0;

            // prevEnd = end of the last interval we are keeping.
            // We always start by keeping the first interval (the smallest start).
            // LeetCode guarantees at least one interval, so intervals[0] exists.
            int prevEnd = intervals[0][1];
            System.out.println("int prevEnd = intervals[0][1]");
            System.out.println("  keep the first interval " + Arrays.toString(intervals[0])
                    + " -> prevEnd = " + prevEnd);
            System.out.println("  res = " + res + ", prevEnd = " + prevEnd);

            // Look at every interval after the first one.
            // Python: for start, end in intervals[1:]:
            // Java note: Python's intervals[1:] copies the list from index 1.
            // A plain index loop starting at 1 visits the same intervals without the copy.
            for (int i = 1; i < intervals.length; i++) {
                System.out.println("\n=== i = " + i + " ===");
                System.out.println("  intervals: " + indexedView(intervals));
                System.out.println("  intervals[i] = intervals[" + i + "] = " + Arrays.toString(intervals[i]));
                System.out.println("  res = " + res + ", prevEnd = " + prevEnd);

                // Java note: Java has no tuple unpacking, so read start and end by index.
                int start = intervals[i][0];
                int end = intervals[i][1];
                System.out.println("int start = intervals[i][0], int end = intervals[i][1]");
                System.out.println("  start = " + start + ", end = " + end);

                // Print-only: prevEnd at the start of this pass, so its change can be shown as before -> after.
                int prevEndBefore = prevEnd;

                // No overlap: the current interval starts at or after the last kept interval ends.
                //
                // >= (not >) matters when start == prevEnd:
                //  - That happens when the current interval starts exactly where the last kept
                //    interval ends, e.g. [1, 2] and [2, 3].
                //  - This problem says touching intervals do NOT overlap, so both can stay.
                //    With >=, this case takes the keep branch and counts no removal.
                //  - With >, [[1, 2], [2, 3]] would count [2, 3] as an overlap and return 1
                //    (correct is 0).
                //
                // Two situations reach this branch (last kept interval = [1, 4], prevEnd = 4):
                //                          0123456789   (time)
                //   last kept    = [1, 4]   ====
                //   current      = [4, 6]      ===      touches: starts where it ends  -> keep, prevEnd 4 -> 6
                //   current      = [6, 8]        ===    gap after it                   -> keep, prevEnd 4 -> 8
                // Either way the current interval is kept, so it becomes the last kept interval
                // and prevEnd = end.
                if (start >= prevEnd) {
                    System.out.println("start >= prevEnd");

                    // Print-only: name which situation this is (the two in the drawing above)
                    if (start == prevEnd) {
                        System.out.println("  start = " + start + " == prevEnd = " + prevEnd + " -> "
                                + Arrays.toString(intervals[i]) + " starts exactly where the last kept interval ends"
                                + " -> touching is not an overlap here");
                    } else {
                        System.out.println("  start = " + start + " > prevEnd = " + prevEnd
                                + " -> there is a gap after the last kept interval, no overlap");
                    }

                    // The current interval becomes the last kept interval.
                    prevEnd = end;
                    System.out.println("prevEnd = end");
                    System.out.println("  keep " + Arrays.toString(intervals[i])
                            + " -> it is now the last kept interval -> prevEnd: " + prevEndBefore + " -> " + prevEnd);
                } else {
                    // Reached only when NOT (start >= prevEnd)  ->  start < prevEnd:
                    // the current interval starts before the last kept interval ends, so they
                    // overlap and only one of them can stay.
                    //
                    // Because of the sort, the current interval never starts before the last kept
                    // interval starts. So when they overlap, it can only look like one of these
                    // (last kept interval = [1, 6], prevEnd = 6; only its end is stored):
                    //                          0123456789   (time)
                    //   last kept    = [1, 6]   ======
                    //   current      = [2, 4]    ===        inside, ends earlier       -> keep current,   prevEnd 6 -> 4
                    //   current      = [3, 6]     ====      same end                   -> either one,     prevEnd stays 6
                    //   current      = [4, 9]      ======   starts inside, ends later  -> keep last kept, prevEnd stays 6
                    // (Identical intervals, like [1, 6] and [1, 6], are the "same end" shape.)
                    // One removal is counted in every shape (res += 1), and one line picks which
                    // interval stays: Math.min(end, prevEnd) keeps whichever ends first, which
                    // leaves the most room for the intervals after it.
                    System.out.println("start < prevEnd");
                    System.out.println("  start = " + start + " < prevEnd = " + prevEnd + " -> "
                            + Arrays.toString(intervals[i]) + " starts before the last kept interval ends"
                            + " -> they overlap, one of them must go");

                    // Print-only: name which shape of overlap this is (the shapes in the drawing above)
                    if (end == prevEnd) {
                        System.out.println("  end = " + end + " == prevEnd = " + prevEnd
                                + " -> both end at the same time -> either one can go, prevEnd stays " + prevEnd);
                    } else if (end < prevEnd) {
                        System.out.println("  end = " + end + " < prevEnd = " + prevEnd + " -> "
                                + Arrays.toString(intervals[i]) + " lies inside the last kept interval and ends earlier"
                                + " -> keep " + Arrays.toString(intervals[i]) + ", remove the last kept interval");
                    } else {
                        System.out.println("  end = " + end + " > prevEnd = " + prevEnd + " -> "
                                + Arrays.toString(intervals[i]) + " starts inside the last kept interval and ends later"
                                + " -> the last kept interval stays, remove " + Arrays.toString(intervals[i]));
                    }

                    // Count one removal.
                    res += 1;
                    System.out.println("res += 1");
                    System.out.println("  counted one removal -> res: " + (res - 1) + " -> " + res);

                    // Greedy choice: keep whichever interval ends first.
                    prevEnd = Math.min(end, prevEnd);
                    System.out.println("prevEnd = Math.min(end, prevEnd)");
                    if (prevEnd != prevEndBefore) {
                        System.out.println("  Math.min(" + end + ", " + prevEndBefore + ") = " + prevEnd
                                + " -> prevEnd: " + prevEndBefore + " -> " + prevEnd);
                    } else {
                        System.out.println("  Math.min(" + end + ", " + prevEndBefore + ") = " + prevEnd
                                + " -> prevEnd stays " + prevEnd);
                    }
                }

                System.out.println("end of i = " + i + ":");
                System.out.println("  res = " + res + ", prevEnd = " + prevEnd);
            }

            // Print-only: why the main loop ended
            System.out.println("\ni >= intervals.length");
            System.out.println("  every interval after intervals[0] was either kept or counted as removed");

            System.out.println("\n=== done ===");
            System.out.println("  removed " + res + " interval(s) so no two remaining intervals overlap");
            System.out.println("return res");
            return res;
        }
    }

    /*
    // Java Solution
    class Solution {
        public int eraseOverlapIntervals(int[][] intervals) {
            Arrays.sort(intervals, (a, b) -> a[0] != b[0]
                    ? Integer.compare(a[0], b[0])
                    : Integer.compare(a[1], b[1]));

            int res = 0;
            int prevEnd = intervals[0][1];
            for (int i = 1; i < intervals.length; i++) {
                int start = intervals[i][0];
                int end = intervals[i][1];
                if (start >= prevEnd) {
                    prevEnd = end;
                } else {
                    res += 1;
                    prevEnd = Math.min(end, prevEnd);
                }
            }
            return res;
        }
    }
    */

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
        // >>> SUGGESTED ORDER: 2, 6 (touching + same end), 1, 3, 4, 5, 7, 8, 9, 10 <<<

        // Test 1 hits every branch: after the sort [[1, 4], [2, 3], [3, 6], [4, 6], [5, 8], [7, 9]],
        // [1, 4] is kept first (prevEnd = 4); then
        // i = 1: [2, 3] lies inside and ends earlier (end 3 < prevEnd 4) -> res 0 -> 1, prevEnd 4 -> 3,
        // i = 2: [3, 6] touches (start 3 == prevEnd 3) -> kept, prevEnd 3 -> 6,
        // i = 3: [4, 6] has the same end (end 6 == prevEnd 6) -> res 1 -> 2, prevEnd stays 6,
        // i = 4: [5, 8] ends later (end 8 > prevEnd 6) -> res 2 -> 3, prevEnd stays 6,
        // i = 5: [7, 9] starts after a gap (start 7 > prevEnd 6) -> kept, prevEnd 6 -> 9.
        // The main loop can only end one way (i >= intervals.length).
        int[][] intervals1 = {{5, 8}, {1, 4}, {7, 9}, {3, 6}, {2, 3}, {4, 6}};
        System.out.println("Test 1: " + solution.eraseOverlapIntervals(intervals1));    // 3
        System.out.println("-----------------");

        // // Smallest test with both branches: after the sort, [2, 3] lies inside [1, 4]
        // // (keep [2, 3], prevEnd 4 -> 3), then [5, 6] starts after a gap
        // int[][] intervals2 = {{5, 6}, {1, 4}, {2, 3}};
        // System.out.println("Test 2: " + solution.eraseOverlapIntervals(intervals2));    // 1
        // System.out.println("-----------------");

        // // LeetCode example 1: [1, 3] overlaps [1, 2] and ends later, then [2, 3] and [3, 4] touch
        // int[][] intervals3 = {{1, 2}, {2, 3}, {3, 4}, {1, 3}};
        // System.out.println("Test 3: " + solution.eraseOverlapIntervals(intervals3));    // 1
        // System.out.println("-----------------");

        // // LeetCode example 2: identical intervals -> the "same end" shape twice
        // int[][] intervals4 = {{1, 2}, {1, 2}, {1, 2}};
        // System.out.println("Test 4: " + solution.eraseOverlapIntervals(intervals4));    // 2
        // System.out.println("-----------------");

        // // LeetCode example 3: touching intervals both stay (start 2 == prevEnd 2; with > it would return 1)
        // int[][] intervals5 = {{1, 2}, {2, 3}};
        // System.out.println("Test 5: " + solution.eraseOverlapIntervals(intervals5));    // 0
        // System.out.println("-----------------");

        // Rare branches: start == prevEnd (touching) fires only when an interval starts at exactly
        // the time the last kept one ends, and end == prevEnd (same end) fires only when an
        // overlapping interval ends at exactly the same time as the last kept one. Random inputs
        // rarely line up like that. Touching is the case that decides >= vs >: it must be kept,
        // not counted as a removal.

        // // Best test to start with: both rare branches, one step each. After the sort
        // // [[1, 3], [2, 3], [3, 4]]:
        // // at i = 1, [2, 3] has the same end as [1, 3] (end 3 == prevEnd 3) -> res 0 -> 1, prevEnd stays 3;
        // // at i = 2, [3, 4] touches (start 3 == prevEnd 3) -> kept, prevEnd 3 -> 4.
        // // With > it would return 2.
        // int[][] intervals6 = {{3, 4}, {1, 3}, {2, 3}};
        // System.out.println("Test 6: " + solution.eraseOverlapIntervals(intervals6));    // 1
        // System.out.println("-----------------");

        // // Same start: the sort puts [1, 2] before [1, 3] (tie broken by end), then [1, 3] ends later.
        // // Sorted the other way ([1, 3] first), [1, 2] would lie inside it: res is 1 either way.
        // int[][] intervals7 = {{1, 3}, {1, 2}};
        // System.out.println("Test 7: " + solution.eraseOverlapIntervals(intervals7));    // 1
        // System.out.println("-----------------");

        // // Greedy switch: [1, 10] blocks three short intervals; keeping [2, 3] instead
        // // (prevEnd 10 -> 3) lets [4, 5] and [6, 7] stay
        // int[][] intervals8 = {{1, 10}, {2, 3}, {4, 5}, {6, 7}};
        // System.out.println("Test 8: " + solution.eraseOverlapIntervals(intervals8));    // 1
        // System.out.println("-----------------");

        // // Only one interval: the main loop never runs
        // int[][] intervals9 = {{5, 10}};
        // System.out.println("Test 9: " + solution.eraseOverlapIntervals(intervals9));    // 0
        // System.out.println("-----------------");

        // // Longer input: [1, 100] and [2, 12] both end after [1, 11] and are removed, then [11, 22] touches
        // int[][] intervals10 = {{1, 100}, {11, 22}, {1, 11}, {2, 12}};
        // System.out.println("Test 10: " + solution.eraseOverlapIntervals(intervals10));    // 2
        // System.out.println("-----------------");
    }
}
