// Run: java Lc57_InsertInterval.java
import java.util.*;

public class Lc57_InsertInterval {

    static class Solution {
        public int[][] insert(int[][] intervals, int[] newInterval) {
            // Classic pattern: Interval Merging with a single Linear Scan (Greedy).
            // Main idea: walk through the intervals from left to right once.
            // For each existing interval, compare it with newInterval. There are
            // only three possibilities:
            //   1. newInterval is completely BEFORE the current interval
            //      -> place newInterval, then everything else stays as it is.
            //   2. newInterval is completely AFTER the current interval
            //      -> the current interval is safe to keep, so copy it to the result.
            //   3. They OVERLAP
            //      -> merge them into one bigger interval and keep going, because
            //         the bigger interval might also overlap the next ones.
            // Why this works here: the input intervals are already sorted by start
            // and do not overlap each other. So once newInterval fits before an
            // interval, every interval after it is also untouched, and we can stop.
            // Time: O(n), Space: O(n) for the result list.

            // res collects the answer from left to right.
            // Java note: Python's list becomes an ArrayList. We don't know the final
            // number of intervals in advance (merging can shrink it), so we fill a
            // List<int[]> first and convert it to the int[][] LeetCode expects at the end.
            List<int[]> res = new ArrayList<>();

            System.out.println("Start:");
            System.out.println("  intervals (sorted, non-overlapping) = " + Arrays.deepToString(intervals));
            System.out.println("  newInterval = " + Arrays.toString(newInterval));
            // Java note: printing a List<int[]> directly shows addresses like [I@1b6d3586.
            // res.toArray() gives an Object[] holding the int[]s, and Arrays.deepToString
            // prints each inner array properly.
            System.out.println("  res (answer built so far) = " + Arrays.deepToString(res.toArray()));

            for (int i = 0; i < intervals.length; i++) {
                System.out.println("\n=== i = " + i + " ===");
                System.out.println("  current interval intervals[i] = " + Arrays.toString(intervals[i]));
                System.out.println("  newInterval = " + Arrays.toString(newInterval));
                System.out.println("  res (answer built so far) = " + Arrays.deepToString(res.toArray()));

                // Case 1: newInterval ends before the current interval starts.
                // Example: newInterval = [1, 2], current = [3, 5].
                // No overlap, and because the list is sorted, newInterval must go
                // right here. All remaining intervals are added unchanged.
                if (newInterval[1] < intervals[i][0]) {
                    System.out.println("newInterval[1] < intervals[i][0]");
                    System.out.println("  newInterval ends at " + newInterval[1]
                            + ", before the current interval starts at " + intervals[i][0]
                            + " -> no overlap, newInterval goes BEFORE it");

                    res.add(newInterval);
                    System.out.println("res.add(newInterval)");
                    System.out.println("  placed newInterval " + Arrays.toString(newInterval) + " in the answer");
                    System.out.println("  res (answer built so far) = " + Arrays.deepToString(res.toArray()));

                    // Python: return res + intervals[i:]
                    // Every interval from i onward starts even later, so none of them
                    // can overlap newInterval. Copy them over unchanged.
                    // Java note: same as res.addAll(Arrays.asList(intervals).subList(i, intervals.length))
                    for (int j = i; j < intervals.length; j++) {
                        res.add(intervals[j]);
                        System.out.println("res.add(intervals[j])");
                        System.out.println("  j = " + j + " -> copied " + Arrays.toString(intervals[j])
                                + " unchanged (it starts after newInterval ends)");
                        System.out.println("  res (answer built so far) = " + Arrays.deepToString(res.toArray()));
                    }

                    // Convert the List<int[]> into the int[][] that LeetCode expects.
                    // Java note: same as res.toArray(new int[res.size()][])
                    int[][] result = new int[res.size()][];
                    for (int k = 0; k < res.size(); k++) {
                        result[k] = res.get(k);
                    }

                    System.out.println("\nEnd: newInterval was placed early and the rest was copied as is -> answer = "
                            + Arrays.deepToString(result));
                    return result;

                // Case 2: newInterval starts after the current interval ends.
                // Example: newInterval = [6, 8], current = [1, 3].
                // No overlap, and the current interval comes first, so keep it.
                } else if (newInterval[0] > intervals[i][1]) {
                    System.out.println("newInterval[0] > intervals[i][1]");
                    System.out.println("  newInterval starts at " + newInterval[0]
                            + ", after the current interval ends at " + intervals[i][1]
                            + " -> no overlap, current interval comes FIRST");

                    res.add(intervals[i]);
                    System.out.println("res.add(intervals[i])");
                    System.out.println("  kept " + Arrays.toString(intervals[i]) + " unchanged in the answer");
                    System.out.println("  res (answer built so far) = " + Arrays.deepToString(res.toArray()));

                // Case 3: the two intervals overlap.
                // Merge them: the new start is the smaller start and the new end
                // is the larger end. We do NOT add it to res yet, because the
                // merged interval might still overlap the next intervals.
                } else {
                    System.out.println("newInterval[1] >= intervals[i][0] && newInterval[0] <= intervals[i][1]");
                    System.out.println("  " + Arrays.toString(newInterval) + " and " + Arrays.toString(intervals[i])
                            + " OVERLAP -> merge: start = min(" + newInterval[0] + ", " + intervals[i][0]
                            + "), end = max(" + newInterval[1] + ", " + intervals[i][1] + ")");

                    // Java note: reassigning the parameter only changes our local
                    // reference; the caller's array is not modified, same as in Python.
                    newInterval = new int[]{Math.min(newInterval[0], intervals[i][0]), Math.max(newInterval[1], intervals[i][1])};
                    System.out.println("newInterval = new int[]{Math.min(newInterval[0], intervals[i][0]), Math.max(newInterval[1], intervals[i][1])}");
                    System.out.println("  merged -> newInterval is now " + Arrays.toString(newInterval)
                            + " (not added to res yet, it may keep growing)");
                }

                System.out.println("  end of i = " + i + ":");
                System.out.println("  newInterval = " + Arrays.toString(newInterval));
                System.out.println("  res (answer built so far) = " + Arrays.deepToString(res.toArray()));
            }

            // If the loop finishes without returning early, newInterval (possibly
            // merged) was never placed. That means it belongs at the very end.
            System.out.println("\nLoop finished without placing newInterval -> it goes at the end");
            res.add(newInterval);
            System.out.println("res.add(newInterval)");
            System.out.println("  placed newInterval " + Arrays.toString(newInterval) + " after all the other intervals");
            System.out.println("  res (answer built so far) = " + Arrays.deepToString(res.toArray()));

            // Convert the List<int[]> into the int[][] that LeetCode expects.
            // Java note: same as res.toArray(new int[res.size()][])
            int[][] result = new int[res.size()][];
            for (int k = 0; k < res.size(); k++) {
                result[k] = res.get(k);
            }

            System.out.println("\nEnd: every interval was checked and newInterval was added last -> answer = "
                    + Arrays.deepToString(result));
            return result;
        }
    }

    /*
    # Python Solution
    class Solution:
        def insert(self, intervals: List[List[int]], newInterval: List[int]) -> List[List[int]]:
            res = []

            for i in range(len(intervals)):
                if newInterval[1] < intervals[i][0]:
                    res.append(newInterval)
                    return res + intervals[i:]
                elif newInterval[0] > intervals[i][1]:
                    res.append(intervals[i])
                else:
                    newInterval = [min(newInterval[0], intervals[i][0]), max(newInterval[1], intervals[i][1])]

            res.append(newInterval)
            return res
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        int[][] intervals1 = {{1, 2}, {3, 5}, {8, 10}};
        int[] newInterval1 = {4, 6};
        System.out.println("Test 1: " + Arrays.deepToString(solution.insert(intervals1, newInterval1)));    // [[1, 2], [3, 6], [8, 10]]
        System.out.println("-----------------");

        // int[][] intervals2 = {{1, 3}, {6, 9}};
        // int[] newInterval2 = {2, 5};
        // System.out.println("Test 2: " + Arrays.deepToString(solution.insert(intervals2, newInterval2)));    // [[1, 5], [6, 9]]
        // System.out.println("-----------------");

        // int[][] intervals3 = {{1, 2}, {3, 5}, {6, 7}, {8, 10}, {12, 16}};
        // int[] newInterval3 = {4, 8};
        // System.out.println("Test 3: " + Arrays.deepToString(solution.insert(intervals3, newInterval3)));    // [[1, 2], [3, 10], [12, 16]]
        // System.out.println("-----------------");

        // int[][] intervals4 = {};
        // int[] newInterval4 = {5, 7};
        // System.out.println("Test 4: " + Arrays.deepToString(solution.insert(intervals4, newInterval4)));    // [[5, 7]]
        // System.out.println("-----------------");

        // int[][] intervals5 = {{1, 5}};
        // int[] newInterval5 = {6, 8};
        // System.out.println("Test 5: " + Arrays.deepToString(solution.insert(intervals5, newInterval5)));    // [[1, 5], [6, 8]]
        // System.out.println("-----------------");

        // int[][] intervals6 = {{1, 5}};
        // int[] newInterval6 = {2, 3};
        // System.out.println("Test 6: " + Arrays.deepToString(solution.insert(intervals6, newInterval6)));    // [[1, 5]]
        // System.out.println("-----------------");
    }
}