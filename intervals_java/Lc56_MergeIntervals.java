// Run: java Lc56_MergeIntervals.java
import java.util.*;

public class Lc56_MergeIntervals {

    static class Solution {
        public int[][] merge(int[][] intervals) {
            // Classic pattern: Sorting + Greedy Interval Merging (a left-to-right "sweep").
            // Main idea:
            //   1. Sort the intervals by their start value.
            //   2. Walk through them once, keeping a list of merged intervals.
            //   3. Compare each interval only with the LAST merged interval:
            //        - overlap    -> stretch the last merged interval's end
            //        - no overlap -> the current interval starts a new merged interval
            // Why it works for this problem:
            //   After sorting, overlapping intervals sit next to each other.
            //   Every later interval starts at or after the current one, so the only
            //   merged interval that could still overlap is the most recent one.
            //   That's why one greedy pass is enough.
            //
            // Time:  O(n log n) because of the sort (the loop itself is O(n)).
            // Space: O(n) for the output list.

            System.out.println("=== start ===");
            System.out.println("  input intervals: " + Arrays.deepToString(intervals));

            // Step 1: Sort by the start value of each interval -> O(n log n).
            // Java note: Integer.compare is used instead of a[0] - b[0], because subtraction can overflow.
            // Java note: same as Arrays.sort(intervals, Comparator.comparingInt(a -> a[0]))
            // Java note: Arrays.sort on an array of objects (int[] rows) is stable, just like Python's sort.
            Arrays.sort(intervals, (a, b) -> Integer.compare(a[0], b[0]));
            System.out.println("Arrays.sort(intervals, (a, b) -> Integer.compare(a[0], b[0]))");
            System.out.println("  sorted by start -> overlapping intervals now sit next to each other");
            System.out.println("  intervals (sorted by start): " + Arrays.deepToString(intervals));

            // Step 2: The first interval (smallest start) is always the first merged interval.
            // Java note: Python's list becomes an ArrayList. Like Python, this stores the SAME
            // array object as intervals[0] (not a copy), so changing output's last interval
            // later also changes intervals[0].
            List<int[]> output = new ArrayList<>();
            output.add(intervals[0]);
            System.out.println("output.add(intervals[0])");
            System.out.println("  the interval with the smallest start " + Arrays.toString(intervals[0])
                    + " begins the merged list");
            // Java note: printing a List<int[]> directly shows addresses like [I@1b6d3586.
            // output.toArray() gives an Object[] of int[] rows, and Arrays.deepToString
            // prints each int[] row properly, e.g. [[1, 6], [8, 10]].
            System.out.println("  output (merged intervals): " + Arrays.deepToString(output.toArray()));

            // Step 3: Process every remaining interval from left to right.
            // Java note: Python's "for start, end in intervals[1:]" copies the list from index 1.
            // A plain index loop starting at 1 visits the same intervals without the copy.
            for (int i = 1; i < intervals.length; i++) {
                System.out.println("\n=== i = " + i + " ===");
                System.out.println("  current interval: " + Arrays.toString(intervals[i]));
                System.out.println("  output (merged intervals): " + Arrays.deepToString(output.toArray()));

                // Java note: Java has no tuple unpacking, so read start and end by index.
                int start = intervals[i][0];
                int end = intervals[i][1];

                // The end of the most recently merged interval.
                // Java note: Python's output[-1] becomes output.get(output.size() - 1).
                int lastEnd = output.get(output.size() - 1)[1];
                System.out.println("  start = " + start + ", end = " + end + ", lastEnd = " + lastEnd
                        + " (end of last merged interval " + Arrays.toString(output.get(output.size() - 1)) + ")");

                // Overlap check: the current interval begins before (or exactly when)
                // the last merged interval ends.
                // Touching intervals like [1, 4] and [4, 5] also count as overlapping.
                if (start <= lastEnd) {
                    System.out.println("start <= lastEnd");
                    System.out.println("  " + start + " <= " + lastEnd + " -> " + Arrays.toString(intervals[i])
                            + " overlaps the last merged interval " + Arrays.toString(output.get(output.size() - 1)));

                    // Merge: keep the start of the last interval and extend its end.
                    // We use max() because the current interval might sit completely
                    // inside the last one (e.g. [1, 10] and [2, 3]); then the end must stay 10.
                    output.get(output.size() - 1)[1] = Math.max(lastEnd, end);
                    System.out.println("output.get(output.size() - 1)[1] = Math.max(lastEnd, end)");
                    if (end > lastEnd) {
                        // Print-only: the current interval reaches further, so the end grows
                        System.out.println("  end grew: " + lastEnd + " -> max(" + lastEnd + ", " + end + ") = "
                                + output.get(output.size() - 1)[1]);
                    } else {
                        // Print-only: the current interval fits inside, so the end does not change
                        System.out.println("  end stayed: " + lastEnd + " -> max(" + lastEnd + ", " + end + ") = "
                                + output.get(output.size() - 1)[1] + " (current interval fits inside)");
                    }
                    System.out.println("  output (merged intervals): " + Arrays.deepToString(output.toArray()));
                } else {
                    System.out.println("start > lastEnd");
                    System.out.println("  " + start + " > " + lastEnd
                            + " -> there is a gap after the last merged interval, no overlap");

                    // No overlap: this interval begins a new merged group.
                    // output.add(new int[]{start, end});
                    int[] newInterval = new int[]{start, end};
                    output.add(newInterval);
                    System.out.println("output.add(new int[]{start, end})");
                    System.out.println("  added " + Arrays.toString(newInterval) + " as a new merged interval");
                    System.out.println("  output (merged intervals): " + Arrays.deepToString(output.toArray()));
                }

                System.out.println("--- end of i = " + i + " ---");
                System.out.println("  output (merged intervals): " + Arrays.deepToString(output.toArray()));
            }

            // LeetCode's Java signature returns int[][], so copy the list into an array.
            // Java note: same as output.toArray(new int[output.size()][])
            int[][] result = new int[output.size()][];
            for (int i = 0; i < output.size(); i++) {
                result[i] = output.get(i);
            }

            System.out.println("\n=== done ===");
            System.out.println("  every interval was merged or added -> " + output.size()
                    + " merged interval(s): " + Arrays.deepToString(result));
            return result;
        }
    }

    /*
    # Python Solution
    class Solution:
        def merge(self, intervals: List[List[int]]) -> List[List[int]]:
            intervals.sort(key = lambda i : i[0])
            output = [intervals[0]]

            for start, end in intervals[1:]:
                lastEnd = output[-1][1]

                if start <= lastEnd:
                    output[-1][1] = max(lastEnd, end)
                else:
                    output.append([start, end])
            return output
    */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[][] intervals1 = {{8, 10}, {1, 3}, {2, 6}, {3, 4}};
        System.out.println("Test 1: " + Arrays.deepToString(solution.merge(intervals1)));    // [[1, 6], [8, 10]]
        System.out.println("-----------------");

        // int[][] intervals2 = {{1, 3}, {2, 6}, {8, 10}, {15, 18}};
        // System.out.println("Test 2: " + Arrays.deepToString(solution.merge(intervals2)));    // [[1, 6], [8, 10], [15, 18]]
        // System.out.println("-----------------");

        // int[][] intervals3 = {{1, 4}, {4, 5}};
        // System.out.println("Test 3: " + Arrays.deepToString(solution.merge(intervals3)));    // [[1, 5]]
        // System.out.println("-----------------");

        // int[][] intervals4 = {{4, 7}, {1, 4}};
        // System.out.println("Test 4: " + Arrays.deepToString(solution.merge(intervals4)));    // [[1, 7]]
        // System.out.println("-----------------");

        // int[][] intervals5 = {{1, 4}, {0, 0}};
        // System.out.println("Test 5: " + Arrays.deepToString(solution.merge(intervals5)));    // [[0, 0], [1, 4]]
        // System.out.println("-----------------");

        // int[][] intervals6 = {{5, 6}};
        // System.out.println("Test 6: " + Arrays.deepToString(solution.merge(intervals6)));    // [[5, 6]]
        // System.out.println("-----------------");
    }
}