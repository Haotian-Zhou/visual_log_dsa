// Run: java Lc57_InsertInterval.java
import java.util.*;

public class Lc57_InsertInterval {

    // Print-only helper: shows each interval with its index, e.g. [0]=[1, 2]  [1]=[3, 4]  [2]=[5, 6],
    // so i (and j in the copy loop) can be read off directly.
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
        // LeetCode 57. Insert Interval
        // Insert newInterval into intervals (sorted by start, non-overlapping), merging any
        // intervals it overlaps, so the result is still sorted and non-overlapping.
        public int[][] insert(int[][] intervals, int[] newInterval) {
            // Classic pattern: Interval Merging with a single Linear Scan (Greedy).
            // Main idea: walk through the intervals from left to right once.
            // For each existing interval, compare it with newInterval. There are
            // only three possibilities:
            //   1. newInterval is completely BEFORE the current interval
            //      (newInterval[1] < intervals[i][0])
            //      -> place newInterval, then everything else stays as it is.
            //   2. newInterval is completely AFTER the current interval
            //      (newInterval[0] > intervals[i][1])
            //      -> the current interval is safe to keep, so copy it to the result.
            //   3. They OVERLAP (anything else, including touching ends like [4, 6] and [6, 7])
            //      -> merge them into one bigger interval and keep going, because
            //         the bigger interval might also overlap the next ones.
            // Why this works here: the input intervals are already sorted by start
            // and do not overlap each other. So once newInterval fits before an
            // interval, every interval after it is also untouched, and we can stop.
            // Time: O(n): each interval is looked at once, in the main loop or the copy loop.
            // Space: O(n): res (and the result array) hold up to n + 1 intervals.

            // res collects the answer from left to right.
            // Java note: Python's list becomes an ArrayList. We don't know the final
            // number of intervals in advance (merging can shrink it), so we fill a
            // List<int[]> first and convert it to the int[][] LeetCode expects at the end.
            List<int[]> res = new ArrayList<>();

            // Print-only: index-labelled view of intervals (it never changes), so i can be read off
            String intervalsWithIndex = indexedView(intervals);

            System.out.println("Start:");
            System.out.println("  intervals (sorted, non-overlapping): " + intervalsWithIndex);
            System.out.println("  newInterval = " + Arrays.toString(newInterval));
            // Java note: printing a List<int[]> directly shows addresses like [I@1b6d3586.
            // res.toArray() gives an Object[] holding the int[]s, and Arrays.deepToString
            // prints each inner array properly.
            System.out.println("  res (answer built so far) = " + Arrays.deepToString(res.toArray()));

            for (int i = 0; i < intervals.length; i++) {
                System.out.println("\n=== i = " + i + " ===");
                System.out.println("  intervals: " + intervalsWithIndex);
                System.out.println("  intervals[i] = intervals[" + i + "] = " + Arrays.toString(intervals[i]));
                System.out.println("  newInterval = " + Arrays.toString(newInterval));
                System.out.println("  res (answer built so far) = " + Arrays.deepToString(res.toArray()));

                // Case 1: newInterval ends before the current interval starts.
                // Example: newInterval = [1, 2], current = [3, 5].
                // No overlap, and because the list is sorted, newInterval must go
                // right here. All remaining intervals are added unchanged.
                //
                // < (not <=) matters when newInterval[1] == intervals[i][0]:
                //  - That happens when newInterval ends exactly where intervals[i] starts,
                //    e.g. newInterval = [4, 6] and intervals[i] = [6, 7].
                //  - LeetCode counts touching intervals as overlapping, so they must merge into
                //    [4, 7]. With <, this case falls through to the merge in the else branch.
                //  - With <=, intervals = [[6, 7]], newInterval = [4, 6] would return
                //    [[4, 6], [6, 7]] (correct is [[4, 7]]).
                if (newInterval[1] < intervals[i][0]) {
                    System.out.println("newInterval[1] < intervals[i][0]");
                    System.out.println("  newInterval[1] = " + newInterval[1] + " < intervals[" + i + "][0] = "
                            + intervals[i][0] + " -> newInterval ends before intervals[" + i
                            + "] starts -> no overlap, newInterval goes BEFORE it");

                    res.add(newInterval);
                    System.out.println("res.add(newInterval)");
                    System.out.println("  placed newInterval " + Arrays.toString(newInterval) + " in the answer");
                    System.out.println("  res (answer built so far) = " + Arrays.deepToString(res.toArray()));

                    // Python: return res + intervals[i:]
                    // Every interval from i onward starts even later, so none of them
                    // can overlap newInterval. Copy them over unchanged.
                    // Java note: same as res.addAll(Arrays.asList(intervals).subList(i, intervals.length))
                    System.out.println("copy intervals[" + i + ".." + (intervals.length - 1) + "] to res unchanged:");
                    for (int j = i; j < intervals.length; j++) {
                        System.out.println("--- j = " + j + " (intervals[j] = " + Arrays.toString(intervals[j]) + ") ---");
                        res.add(intervals[j]);
                        System.out.println("res.add(intervals[j])");
                        System.out.println("  copied " + Arrays.toString(intervals[j])
                                + " unchanged (it starts after newInterval ends)");
                        System.out.println("  res (answer built so far) = " + Arrays.deepToString(res.toArray()));
                    }
                    // Print-only: why the copy loop ended
                    System.out.println("j >= intervals.length");
                    System.out.println("  every interval from i = " + i + " to the end is copied");

                    // return ends the method here, so the end-of-iteration print below never runs
                    System.out.println("return res.toArray(new int[res.size()][])");
                    System.out.println("  converted res (List<int[]>) into the int[][] LeetCode expects");
                    System.out.println("\nEnd: newInterval was placed early and the rest was copied as is -> answer = "
                            + Arrays.deepToString(res.toArray()));

                    // Convert the List<int[]> into the int[][] that LeetCode expects.
                    // Java note: toArray copies the list into the array it is given. new int[res.size()][] is an
                    // int[][] with res.size() empty rows, and toArray puts each int[] from res into one row
                    // (the same int[] objects, not copies). res.toArray(new int[0][]) also works.
                    return res.toArray(new int[res.size()][]);
                    // Traditional alternative (explicit loop), same result:
                    //     int[][] result = new int[res.size()][];
                    //     for (int k = 0; k < res.size(); k++) {
                    //         result[k] = res.get(k);
                    //     }
                    //     return result;

                // Case 2: newInterval starts after the current interval ends.
                // Example: newInterval = [6, 8], current = [1, 3].
                // No overlap, and the current interval comes first, so keep it.
                //
                // > (not >=) matters when newInterval[0] == intervals[i][1]:
                //  - That happens when intervals[i] ends exactly where newInterval starts,
                //    e.g. intervals[i] = [1, 3] and newInterval = [3, 5].
                //  - Touching counts as overlapping, so they must merge into [1, 5]. With >,
                //    this case falls through to the merge in the else branch.
                //  - With >=, intervals = [[1, 3]], newInterval = [3, 5] would return
                //    [[1, 3], [3, 5]] (correct is [[1, 5]]).
                } else if (newInterval[0] > intervals[i][1]) {
                    System.out.println("newInterval[0] > intervals[i][1]");
                    System.out.println("  newInterval[0] = " + newInterval[0] + " > intervals[" + i + "][1] = "
                            + intervals[i][1] + " -> newInterval starts after intervals[" + i
                            + "] ends -> no overlap, intervals[" + i + "] comes FIRST");

                    res.add(intervals[i]);
                    System.out.println("res.add(intervals[i])");
                    System.out.println("  kept " + Arrays.toString(intervals[i]) + " unchanged in the answer");
                    System.out.println("  res (answer built so far) = " + Arrays.deepToString(res.toArray()));

                // Case 3: the two intervals overlap.
                //
                // There is no if here: we get to else only when BOTH checks above were false.
                //   NOT (newInterval[1] < intervals[i][0])  ->  newInterval[1] >= intervals[i][0]
                //       newInterval does not end before intervals[i] starts
                //   NOT (newInterval[0] > intervals[i][1])  ->  newInterval[0] <= intervals[i][1]
                //       newInterval does not start after intervals[i] ends
                // Together: each interval starts before (or exactly when) the other one ends.
                // That is the standard test for "two intervals overlap", and it is the line
                // "newInterval[1] >= intervals[i][0] && newInterval[0] <= intervals[i][1]" in the log.
                //
                // This test catches EVERY way two intervals can overlap, including one interval
                // lying completely inside the other. With intervals[i] = [4, 8]:
                //                          0123456789   (time)
                //   intervals[i] = [4, 8]      =====
                //   newInterval  = [1, 5]   =====       starts first, ends inside          -> [1, 8]
                //   newInterval  = [6, 9]        ====   starts inside, ends after          -> [4, 9]
                //   newInterval  = [2, 9]    ========   covers all of intervals[i]         -> [2, 9]
                //   newInterval  = [5, 6]       ==      inside intervals[i]                -> [4, 8]
                //   newInterval  = [1, 4]   ====        touches: ends where it starts      -> [1, 8]
                //   newInterval  = [8, 9]          ==   touches: starts where it ends      -> [4, 9]
                // For example, newInterval = [2, 9] covering intervals[i] = [4, 8]
                // (newInterval[0] <= intervals[i][0] && newInterval[1] >= intervals[i][1]):
                //   newInterval[1] = 9 >= intervals[i][0] = 4  and  newInterval[0] = 2 <= intervals[i][1] = 8,
                //   so both checks above were false and we are here.
                // The two cases that do NOT get here: newInterval = [1, 3] ends before 4 (case 1),
                // and newInterval = [9, 9] starts after 8 (case 2).
                //
                // Merge them: the new start is the smaller start and the new end is the larger end.
                // That gives the smallest interval that holds both, so one formula is right for
                // every shape above, and no shape needs its own if:
                //   - newInterval covers intervals[i] ([2, 9] and [4, 8]): min(2, 4) = 2 and
                //     max(9, 8) = 9 both come from newInterval -> it stays [2, 9]
                //     (intervals[i] is swallowed).
                //   - intervals[i] covers newInterval ([5, 6] and [4, 8]): min(5, 4) = 4 and
                //     max(6, 8) = 8 both come from intervals[i] -> newInterval becomes [4, 8].
                //   - partial overlap ([1, 5] and [4, 8]): start 1 from newInterval, end 8 from
                //     intervals[i] -> [1, 8].
                // We do NOT add it to res yet, because the merged interval might still
                // overlap the next intervals.
                } else {
                    System.out.println("newInterval[1] >= intervals[i][0] && newInterval[0] <= intervals[i][1]");
                    System.out.println("  newInterval[1] = " + newInterval[1] + " >= intervals[" + i + "][0] = "
                            + intervals[i][0] + " (newInterval does not end before intervals[" + i + "] starts)");
                    System.out.println("  newInterval[0] = " + newInterval[0] + " <= intervals[" + i + "][1] = "
                            + intervals[i][1] + " (newInterval does not start after intervals[" + i + "] ends)");

                    // Print-only: explain which kind of overlap this is (the shapes in the drawing above)
                    if (newInterval[1] == intervals[i][0]) {
                        System.out.println("  newInterval[1] = " + newInterval[1] + " == intervals[" + i + "][0] = "
                                + intervals[i][0] + " -> newInterval ends exactly where intervals[" + i
                                + "] starts -> touching counts as overlap -> merge");
                    } else if (newInterval[0] == intervals[i][1]) {
                        System.out.println("  newInterval[0] = " + newInterval[0] + " == intervals[" + i + "][1] = "
                                + intervals[i][1] + " -> intervals[" + i
                                + "] ends exactly where newInterval starts -> touching counts as overlap -> merge");
                    } else if (newInterval[0] <= intervals[i][0] && newInterval[1] >= intervals[i][1]) {
                        System.out.println("  newInterval " + Arrays.toString(newInterval) + " covers all of intervals["
                                + i + "] " + Arrays.toString(intervals[i]) + " -> merge keeps newInterval as it is");
                    } else if (intervals[i][0] <= newInterval[0] && intervals[i][1] >= newInterval[1]) {
                        System.out.println("  newInterval " + Arrays.toString(newInterval) + " lies inside intervals["
                                + i + "] " + Arrays.toString(intervals[i]) + " -> merge makes newInterval = intervals[" + i + "]");
                    } else if (newInterval[0] < intervals[i][0]) {
                        System.out.println("  newInterval " + Arrays.toString(newInterval) + " starts first and ends inside intervals["
                                + i + "] " + Arrays.toString(intervals[i]) + " -> start from newInterval, end from intervals[" + i + "]");
                    } else {
                        System.out.println("  newInterval " + Arrays.toString(newInterval) + " starts inside intervals["
                                + i + "] " + Arrays.toString(intervals[i]) + " and ends after it -> start from intervals["
                                + i + "], end from newInterval");
                    }

                    // Print-only: keep the old newInterval so the change can be shown as before -> after
                    int[] oldNewInterval = newInterval;

                    // Java note: reassigning the parameter only changes our local
                    // reference; the caller's array is not modified, same as in Python.
                    newInterval = new int[]{Math.min(newInterval[0], intervals[i][0]), Math.max(newInterval[1], intervals[i][1])};
                    System.out.println("newInterval = new int[]{Math.min(newInterval[0], intervals[i][0]), Math.max(newInterval[1], intervals[i][1])}");
                    System.out.println("  start = Math.min(" + oldNewInterval[0] + ", " + intervals[i][0] + ") = "
                            + newInterval[0] + ", end = Math.max(" + oldNewInterval[1] + ", " + intervals[i][1]
                            + ") = " + newInterval[1]);
                    System.out.println("  newInterval: " + Arrays.toString(oldNewInterval) + " -> "
                            + Arrays.toString(newInterval) + " (not added to res yet, it may keep growing)");
                }

                System.out.println("end of i = " + i + ":");
                System.out.println("  newInterval = " + Arrays.toString(newInterval));
                System.out.println("  res (answer built so far) = " + Arrays.deepToString(res.toArray()));
            }

            // Print-only: why the main loop ended (the early return above never reaches here)
            System.out.println("\ni >= intervals.length");
            System.out.println("  every interval was checked and none starts after newInterval ends"
                    + " -> newInterval was never placed, so it goes at the end");

            // If the loop finishes without returning early, newInterval (possibly
            // merged) was never placed. That means it belongs at the very end.
            res.add(newInterval);
            System.out.println("res.add(newInterval)");
            System.out.println("  placed newInterval " + Arrays.toString(newInterval) + " after all the other intervals");
            System.out.println("  res (answer built so far) = " + Arrays.deepToString(res.toArray()));

            System.out.println("return res.toArray(new int[res.size()][])");
            System.out.println("  converted res (List<int[]>) into the int[][] LeetCode expects");
            System.out.println("\nEnd: every interval was checked and newInterval was added last -> answer = "
                    + Arrays.deepToString(res.toArray()));

            // Convert the List<int[]> into the int[][] that LeetCode expects
            // (same one-liner as in case 1 above; see the Java note there).
            return res.toArray(new int[res.size()][]);
            // Traditional alternative (explicit loop), same result:
            //     int[][] result = new int[res.size()][];
            //     for (int k = 0; k < res.size(); k++) {
            //         result[k] = res.get(k);
            //     }
            //     return result;
        }
    }

    /*
    // Java Solution
    class Solution {
        public int[][] insert(int[][] intervals, int[] newInterval) {
            List<int[]> res = new ArrayList<>();

            for (int i = 0; i < intervals.length; i++) {
                if (newInterval[1] < intervals[i][0]) {
                    res.add(newInterval);
                    for (int j = i; j < intervals.length; j++) {
                        res.add(intervals[j]);
                    }
                    return res.toArray(new int[res.size()][]);
                } else if (newInterval[0] > intervals[i][1]) {
                    res.add(intervals[i]);
                } else {
                    newInterval = new int[]{Math.min(newInterval[0], intervals[i][0]), Math.max(newInterval[1], intervals[i][1])};
                }
            }

            res.add(newInterval);
            return res.toArray(new int[res.size()][]);
        }
    }
    */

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
        // >>> SUGGESTED ORDER: 2, 5 (touching on both sides), 1, 3, 4, 6, 7, 8, 9, 10, 11, 13, 12, 14 <<<

        // Test 1 hits every solution branch: newInterval[0] > intervals[i][1] (i = 0, keep [1, 2]),
        // the merge with three kinds of overlap (i = 1: [3, 4] ends where newInterval [4, 7] starts;
        // i = 2: newInterval [3, 7] covers all of [5, 6]; i = 3: newInterval [3, 7] ends where
        // [7, 8] starts), newInterval[1] < intervals[i][0] (i = 4, place [3, 8], then the copy loop
        // copies [10, 11]), and the early return.
        // Not reached here (they cannot share one run with these):
        //  - the other overlap kinds. "newInterval lies inside intervals[i]" (Test 10) and
        //    "starts inside, ends after" (Tests 2, 3) need newInterval to start after intervals[i]
        //    starts, which only the first merge can do (a merged newInterval starts at or before
        //    an earlier interval). "Starts first, ends inside" (Test 13) can only be the last merge,
        //    just like the touch at i = 3.
        //  - the other way the main loop ends: this test returns early; Test 5 ends with
        //    i >= intervals.length and adds newInterval last.
        int[][] intervals1 = {{1, 2}, {3, 4}, {5, 6}, {7, 8}, {10, 11}};
        int[] newInterval1 = {4, 7};
        System.out.println("Test 1: " + Arrays.deepToString(solution.insert(intervals1, newInterval1)));    // [[1, 2], [3, 8], [10, 11]]
        System.out.println("-----------------");

        // // Smallest test with all three cases: keep [1, 2], merge with [3, 5] (they share 4..5),
        // // then place [3, 6] before [8, 10] and copy [8, 10]
        // int[][] intervals2 = {{1, 2}, {3, 5}, {8, 10}};
        // int[] newInterval2 = {4, 6};
        // System.out.println("Test 2: " + Arrays.deepToString(solution.insert(intervals2, newInterval2)));    // [[1, 2], [3, 6], [8, 10]]
        // System.out.println("-----------------");

        // // LeetCode example 1
        // int[][] intervals3 = {{1, 3}, {6, 9}};
        // int[] newInterval3 = {2, 5};
        // System.out.println("Test 3: " + Arrays.deepToString(solution.insert(intervals3, newInterval3)));    // [[1, 5], [6, 9]]
        // System.out.println("-----------------");

        // // LeetCode example 2: newInterval merges 3 intervals; at i = 3, [8, 10] touches
        // // newInterval's end (newInterval[1] = 8 == intervals[3][0] = 8), so it merges too
        // int[][] intervals4 = {{1, 2}, {3, 5}, {6, 7}, {8, 10}, {12, 16}};
        // int[] newInterval4 = {4, 8};
        // System.out.println("Test 4: " + Arrays.deepToString(solution.insert(intervals4, newInterval4)));    // [[1, 2], [3, 10], [12, 16]]
        // System.out.println("-----------------");

        // Rare branches: touching ends. newInterval[1] == intervals[i][0] (newInterval ends where
        // intervals[i] starts) and newInterval[0] == intervals[i][1] (intervals[i] ends where
        // newInterval starts) fire only when two end points are exactly equal. Ordinary inputs
        // rarely line up like that, yet these are the cases that decide < vs <= and > vs >=:
        // touching intervals must fall through to the merge, not be kept apart.

        // // Best test to start with: newInterval touches an interval on each side and joins all three.
        // // At i = 0: newInterval[0] = 3 == intervals[0][1] = 3 -> merge -> newInterval = [1, 5].
        // // At i = 1: newInterval[1] = 5 == intervals[1][0] = 5 -> merge -> newInterval = [1, 7].
        // // The loop then ends normally (i >= intervals.length) and [1, 7] is added last.
        // // With <= in case 1 it would return [[1, 5], [5, 7]]; with >= in case 2, [[1, 3], [3, 7]].
        // int[][] intervals5 = {{1, 3}, {5, 7}};
        // int[] newInterval5 = {3, 5};
        // System.out.println("Test 5: " + Arrays.deepToString(solution.insert(intervals5, newInterval5)));    // [[1, 7]]
        // System.out.println("-----------------");

        // // Touch on the left of intervals[0] only: at i = 0, newInterval[1] = 6 == intervals[0][0] = 6
        // // -> merge (with <= it would return [[4, 6], [6, 7]])
        // int[][] intervals6 = {{6, 7}};
        // int[] newInterval6 = {4, 6};
        // System.out.println("Test 6: " + Arrays.deepToString(solution.insert(intervals6, newInterval6)));    // [[4, 7]]
        // System.out.println("-----------------");

        // // Touch on the right of intervals[0] only: at i = 0, newInterval[0] = 3 == intervals[0][1] = 3
        // // -> merge (with >= it would return [[1, 3], [3, 5]])
        // int[][] intervals7 = {{1, 3}};
        // int[] newInterval7 = {3, 5};
        // System.out.println("Test 7: " + Arrays.deepToString(solution.insert(intervals7, newInterval7)));    // [[1, 5]]
        // System.out.println("-----------------");

        // // newInterval goes at the front: case 1 at i = 0, while res is still empty
        // int[][] intervals8 = {{3, 5}, {6, 8}};
        // int[] newInterval8 = {1, 2};
        // System.out.println("Test 8: " + Arrays.deepToString(solution.insert(intervals8, newInterval8)));    // [[1, 2], [3, 5], [6, 8]]
        // System.out.println("-----------------");

        // // newInterval goes at the end: case 2 for every interval, then added after the loop
        // int[][] intervals9 = {{1, 5}};
        // int[] newInterval9 = {6, 8};
        // System.out.println("Test 9: " + Arrays.deepToString(solution.insert(intervals9, newInterval9)));    // [[1, 5], [6, 8]]
        // System.out.println("-----------------");

        // // newInterval lies inside an existing interval: the merge keeps [1, 5] unchanged
        // int[][] intervals10 = {{1, 5}};
        // int[] newInterval10 = {2, 3};
        // System.out.println("Test 10: " + Arrays.deepToString(solution.insert(intervals10, newInterval10)));    // [[1, 5]]
        // System.out.println("-----------------");

        // // newInterval covers every interval: merges on every step, then is added last
        // int[][] intervals11 = {{2, 3}, {4, 5}, {6, 7}};
        // int[] newInterval11 = {1, 8};
        // System.out.println("Test 11: " + Arrays.deepToString(solution.insert(intervals11, newInterval11)));    // [[1, 8]]
        // System.out.println("-----------------");

        // // No intervals: the main loop never runs, so newInterval is the whole answer
        // int[][] intervals12 = {};
        // int[] newInterval12 = {5, 7};
        // System.out.println("Test 12: " + Arrays.deepToString(solution.insert(intervals12, newInterval12)));    // [[5, 7]]
        // System.out.println("-----------------");

        // // newInterval starts first and ends inside intervals[0]: at i = 0, start 1 comes from
        // // newInterval and end 8 from intervals[0] -> newInterval: [1, 5] -> [1, 8]
        // int[][] intervals13 = {{4, 8}};
        // int[] newInterval13 = {1, 5};
        // System.out.println("Test 13: " + Arrays.deepToString(solution.insert(intervals13, newInterval13)));    // [[1, 8]]
        // System.out.println("-----------------");

        // // Longer input: keep 2, merge 3 (touching [9, 10] at 9), then copy 2
        // int[][] intervals14 = {{0, 1}, {2, 3}, {5, 6}, {7, 8}, {9, 10}, {13, 15}, {17, 20}};
        // int[] newInterval14 = {4, 9};
        // System.out.println("Test 14: " + Arrays.deepToString(solution.insert(intervals14, newInterval14)));    // [[0, 1], [2, 3], [4, 10], [13, 15], [17, 20]]
        // System.out.println("-----------------");
    }
}
