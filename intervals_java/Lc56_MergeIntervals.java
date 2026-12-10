// Run: java Lc56_MergeIntervals.java
import java.util.*;

public class Lc56_MergeIntervals {

    // Print-only helper: shows each interval with its index, e.g. [0]=[1, 3]  [1]=[1, 4]  [2]=[2, 3],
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
        // LeetCode 56. Merge Intervals
        // Merge all overlapping intervals and return the non-overlapping intervals that cover
        // the same times.
        public int[][] merge(int[][] intervals) {
            // Classic pattern: Sorting + Greedy Interval Merging (a left-to-right "sweep").
            // Main idea:
            //   1. Sort the intervals by their start value.
            //   2. Walk through them once, keeping a list of merged intervals (output).
            //   3. Compare each interval only with the LAST merged interval:
            //        - overlap    (start <= lastEnd) -> stretch the last merged interval's end
            //        - no overlap (start > lastEnd)  -> the current interval starts a new merged interval
            // Why it works for this problem:
            //   After sorting, overlapping intervals sit next to each other.
            //   Every later interval starts at or after the current one, so the only
            //   merged interval that could still overlap is the most recent one.
            //   That's why one greedy pass is enough.
            //
            // Time:  O(n log n): the sort; the loop after it is O(n), one step per interval.
            // Space: O(n): output (and the returned array) hold up to n intervals.

            System.out.println("=== start ===");
            System.out.println("  input intervals: " + Arrays.deepToString(intervals));

            // Step 1: Sort by the start value of each interval -> O(n log n).
            // Python: intervals.sort(key = lambda i : i[0])
            // Java note: Integer.compare is used instead of a[0] - b[0], because subtraction can overflow.
            // Java note: same as Arrays.sort(intervals, Comparator.comparingInt(a -> a[0]))
            // Java note: Arrays.sort on an array of objects (int[] rows) is stable, just like Python's sort.
            Arrays.sort(intervals, (a, b) -> Integer.compare(a[0], b[0]));
            System.out.println("Arrays.sort(intervals, (a, b) -> Integer.compare(a[0], b[0]))");
            System.out.println("  sorted by start -> overlapping intervals now sit next to each other");
            System.out.println("  intervals (sorted by start): " + indexedView(intervals));

            // Step 2: The first interval (smallest start) is always the first merged interval.
            // Python: output = [intervals[0]]
            // Java note: Python's list becomes an ArrayList. Like Python, this stores the SAME
            // array object as intervals[0] (not a copy), so changing output's last interval
            // later also changes the matching row of intervals (watch the intervals line in the log).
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
            // Python: for start, end in intervals[1:]:
            // Java note: Python's intervals[1:] copies the list from index 1.
            // A plain index loop starting at 1 visits the same intervals without the copy.
            for (int i = 1; i < intervals.length; i++) {
                System.out.println("\n=== i = " + i + " ===");
                System.out.println("  intervals: " + indexedView(intervals));
                System.out.println("  intervals[i] = intervals[" + i + "] = " + Arrays.toString(intervals[i]));
                System.out.println("  output (merged intervals): " + Arrays.deepToString(output.toArray()));

                // Java note: Java has no tuple unpacking, so read start and end by index.
                int start = intervals[i][0];
                int end = intervals[i][1];
                System.out.println("int start = intervals[i][0], int end = intervals[i][1]");
                System.out.println("  start = " + start + ", end = " + end);

                // The end of the most recently merged interval.
                // Java note: Python's output[-1] becomes output.get(output.size() - 1).
                int lastEnd = output.get(output.size() - 1)[1];
                System.out.println("int lastEnd = output.get(output.size() - 1)[1]");
                System.out.println("  lastEnd = " + lastEnd + " (end of the last merged interval "
                        + Arrays.toString(output.get(output.size() - 1)) + ")");

                // Overlap check: the current interval begins before (or exactly when)
                // the last merged interval ends.
                //
                // <= (not <) matters when start == lastEnd:
                //  - That happens when the current interval starts exactly where the last merged
                //    interval ends, e.g. [1, 4] and [4, 5].
                //  - LeetCode counts touching intervals as overlapping, so they must merge into
                //    [1, 5]. With <=, this case takes the merge branch.
                //  - With <, [[1, 4], [4, 5]] would return [[1, 4], [4, 5]] (correct is [[1, 5]]).
                //
                // Because of the sort, the current interval never starts before the last merged
                // interval starts. So when they overlap, it can only look like one of these
                // (with the last merged interval = [2, 6]):
                //                          0123456789   (time)
                //   last merged  = [2, 6]    =====
                //   current      = [6, 8]        ===    touches: starts where it ends    -> [2, 8]
                //   current      = [3, 5]     ===       inside the last merged interval  -> [2, 6]
                //   current      = [2, 8]    =======    same start, reaches further      -> [2, 8]
                //   current      = [4, 8]      =====    starts inside, ends after        -> [2, 8]
                // One line handles all of them: the start stays (it is already the smaller one,
                // thanks to the sort), and the end becomes the larger of the two ends:
                //   - inside ([3, 5] in [2, 6]): max(6, 5) = 6 -> the end stays 6.
                //   - every other shape: the current end is larger -> the end grows to 8.
                if (start <= lastEnd) {
                    System.out.println("start <= lastEnd");
                    System.out.println("  start = " + start + " <= lastEnd = " + lastEnd + " -> "
                            + Arrays.toString(intervals[i]) + " overlaps the last merged interval "
                            + Arrays.toString(output.get(output.size() - 1)));

                    // Print-only: name which shape of overlap this is (the shapes in the drawing above)
                    if (start == lastEnd) {
                        System.out.println("  start = " + start + " == lastEnd = " + lastEnd
                                + " -> touches: starts exactly where the last merged interval ends"
                                + " -> touching counts as overlap");
                    } else if (end <= lastEnd) {
                        System.out.println("  end = " + end + " <= lastEnd = " + lastEnd + " -> "
                                + Arrays.toString(intervals[i]) + " lies inside the last merged interval "
                                + Arrays.toString(output.get(output.size() - 1)) + " -> its end will not change");
                    } else if (start == output.get(output.size() - 1)[0]) {
                        System.out.println("  same start " + start + " as the last merged interval "
                                + Arrays.toString(output.get(output.size() - 1)) + ", and end = " + end
                                + " > lastEnd = " + lastEnd + " -> it covers the last merged interval and reaches further");
                    } else {
                        System.out.println("  starts inside the last merged interval "
                                + Arrays.toString(output.get(output.size() - 1)) + " and end = " + end
                                + " > lastEnd = " + lastEnd + " -> it reaches further");
                    }

                    // Merge: keep the start of the last interval and extend its end.
                    // We use max() because the current interval might sit completely
                    // inside the last one (e.g. [1, 10] and [2, 3]); then the end must stay 10.
                    // Python: output[-1][1] = max(lastEnd, end)
                    // Java note: output's last interval is the same int[] as one row of intervals,
                    // so that row of intervals changes too.
                    output.get(output.size() - 1)[1] = Math.max(lastEnd, end);
                    System.out.println("output.get(output.size() - 1)[1] = Math.max(lastEnd, end)");
                    System.out.println("  Math.max(" + lastEnd + ", " + end + ") = " + output.get(output.size() - 1)[1]);
                    System.out.println("  last merged interval: [" + output.get(output.size() - 1)[0] + ", " + lastEnd
                            + "] -> " + Arrays.toString(output.get(output.size() - 1)));
                    System.out.println("  output (merged intervals): " + Arrays.deepToString(output.toArray()));
                } else {
                    System.out.println("start > lastEnd");
                    System.out.println("  start = " + start + " > lastEnd = " + lastEnd
                            + " -> there is a gap after the last merged interval, no overlap");

                    // No overlap: this interval begins a new merged group.
                    // output.add(new int[]{start, end});
                    int[] newInterval = new int[]{start, end};
                    output.add(newInterval);
                    System.out.println("output.add(new int[]{start, end})");
                    System.out.println("  added " + Arrays.toString(newInterval) + " as a new merged interval");
                    System.out.println("  output (merged intervals): " + Arrays.deepToString(output.toArray()));
                }

                System.out.println("end of i = " + i + ":");
                System.out.println("  output (merged intervals): " + Arrays.deepToString(output.toArray()));
            }

            // Print-only: why the main loop ended
            System.out.println("\ni >= intervals.length");
            System.out.println("  every interval after intervals[0] was merged into the last one or added as a new one");

            System.out.println("return output.toArray(new int[output.size()][])");
            System.out.println("  converted output (List<int[]>) into the int[][] LeetCode expects");
            System.out.println("\n=== done ===");
            System.out.println("  " + output.size() + " merged interval(s): " + Arrays.deepToString(output.toArray()));

            // LeetCode's Java signature returns int[][], so convert the List<int[]> into an array.
            // Java note: toArray copies the list into the array it is given. new int[output.size()][]
            // is an int[][] with output.size() empty rows, and toArray puts each int[] from output
            // into one row (the same int[] objects, not copies). output.toArray(new int[0][]) also works.
            return output.toArray(new int[output.size()][]);
            // Traditional alternative (explicit loop), same result:
            //     int[][] result = new int[output.size()][];
            //     for (int i = 0; i < output.size(); i++) {
            //         result[i] = output.get(i);
            //     }
            //     return result;
        }
    }

    /*
    // Java Solution
    class Solution {
        public int[][] merge(int[][] intervals) {
            Arrays.sort(intervals, (a, b) -> Integer.compare(a[0], b[0]));
            List<int[]> output = new ArrayList<>();
            output.add(intervals[0]);

            for (int i = 1; i < intervals.length; i++) {
                int start = intervals[i][0];
                int end = intervals[i][1];
                int lastEnd = output.get(output.size() - 1)[1];

                if (start <= lastEnd) {
                    output.get(output.size() - 1)[1] = Math.max(lastEnd, end);
                } else {
                    output.add(new int[]{start, end});
                }
            }
            return output.toArray(new int[output.size()][]);
        }
    }
    */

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
        // >>> SUGGESTED ORDER: 2, 6 (touching + same start), 1, 3, 4, 5, 7, 8, 9, 10 <<<

        // Test 1 hits every branch: after the sort, [1, 3] starts output; then
        // i = 1: [1, 4] has the same start and reaches further (end 3 -> 4),
        // i = 2: [2, 3] lies inside [1, 4] (end stays 4),
        // i = 3: [4, 6] touches [1, 4] (start 4 == lastEnd 4, end 4 -> 6),
        // i = 4: [5, 8] starts inside [1, 6] and ends after it (end 6 -> 8),
        // i = 5: [10, 12] starts after lastEnd 8 -> start > lastEnd, added as a new interval.
        // The main loop can only end one way (i >= intervals.length). Watch intervals[0] grow
        // [1, 3] -> [1, 8] in the log: output's first interval is that same int[].
        int[][] intervals1 = {{4, 6}, {1, 3}, {10, 12}, {2, 3}, {1, 4}, {5, 8}};
        System.out.println("Test 1: " + Arrays.deepToString(solution.merge(intervals1)));    // [[1, 8], [10, 12]]
        System.out.println("-----------------");

        // // Smallest test with both branches: [2, 6] reaches further, [3, 4] lies inside [1, 6],
        // // then [8, 10] starts after the gap
        // int[][] intervals2 = {{8, 10}, {1, 3}, {2, 6}, {3, 4}};
        // System.out.println("Test 2: " + Arrays.deepToString(solution.merge(intervals2)));    // [[1, 6], [8, 10]]
        // System.out.println("-----------------");

        // // LeetCode example 1
        // int[][] intervals3 = {{1, 3}, {2, 6}, {8, 10}, {15, 18}};
        // System.out.println("Test 3: " + Arrays.deepToString(solution.merge(intervals3)));    // [[1, 6], [8, 10], [15, 18]]
        // System.out.println("-----------------");

        // // LeetCode example 2: touching intervals merge (start 4 == lastEnd 4; with < it would be [[1, 4], [4, 5]])
        // int[][] intervals4 = {{1, 4}, {4, 5}};
        // System.out.println("Test 4: " + Arrays.deepToString(solution.merge(intervals4)));    // [[1, 5]]
        // System.out.println("-----------------");

        // // LeetCode example 3: input not sorted; after the sort [1, 4] comes first and [4, 7] touches it
        // int[][] intervals5 = {{4, 7}, {1, 4}};
        // System.out.println("Test 5: " + Arrays.deepToString(solution.merge(intervals5)));    // [[1, 7]]
        // System.out.println("-----------------");

        // Rare branches inside the merge: start == lastEnd (touching) fires only when one interval
        // starts at exactly the time the last merged one ends, and "same start" fires only when two
        // intervals start at the same time. Random inputs rarely line up like that. Touching is the
        // case that decides <= vs <: it must merge, not start a new interval.

        // // Best test to start with: after the sort [[1, 3], [1, 4], [4, 6]]:
        // // at i = 1, [1, 4] has the same start as [1, 3] and reaches further (end 3 -> 4);
        // // at i = 2, start 4 == lastEnd 4 -> touching still merges (end 4 -> 6).
        // // With < it would return [[1, 4], [4, 6]].
        // int[][] intervals6 = {{4, 6}, {1, 3}, {1, 4}};
        // System.out.println("Test 6: " + Arrays.deepToString(solution.merge(intervals6)));    // [[1, 6]]
        // System.out.println("-----------------");

        // // Every later interval lies inside the first: the end never changes (Math.max keeps 10)
        // int[][] intervals7 = {{1, 10}, {2, 3}, {4, 5}};
        // System.out.println("Test 7: " + Arrays.deepToString(solution.merge(intervals7)));    // [[1, 10]]
        // System.out.println("-----------------");

        // // No overlaps: only start > lastEnd; the zero-length [0, 0] (start == end is allowed) sorts first
        // int[][] intervals8 = {{1, 4}, {0, 0}};
        // System.out.println("Test 8: " + Arrays.deepToString(solution.merge(intervals8)));    // [[0, 0], [1, 4]]
        // System.out.println("-----------------");

        // // Only one interval: the main loop never runs
        // int[][] intervals9 = {{5, 6}};
        // System.out.println("Test 9: " + Arrays.deepToString(solution.merge(intervals9)));    // [[5, 6]]
        // System.out.println("-----------------");

        // // Longer input: [1, 10] swallows 4 intervals, [11, 12] and [12, 15] touch, [18, 21] and [20, 25] overlap
        // int[][] intervals10 = {{2, 3}, {4, 5}, {6, 7}, {8, 9}, {1, 10}, {11, 12}, {12, 15}, {20, 25}, {18, 21}};
        // System.out.println("Test 10: " + Arrays.deepToString(solution.merge(intervals10)));    // [[1, 10], [11, 15], [18, 25]]
        // System.out.println("-----------------");
    }
}
