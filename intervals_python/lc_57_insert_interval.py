from typing import List


class Solution:
    def insert(self, intervals: List[List[int]], newInterval: List[int]) -> List[List[int]]:
        # Classic pattern: Interval Merging with a single Linear Scan (Greedy).
        # Main idea: walk through the intervals from left to right once.
        # For each existing interval, compare it with newInterval. There are
        # only three possibilities:
        #   1. newInterval is completely BEFORE the current interval
        #      -> place newInterval, then everything else stays as it is.
        #   2. newInterval is completely AFTER the current interval
        #      -> the current interval is safe to keep, so copy it to the result.
        #   3. They OVERLAP
        #      -> merge them into one bigger interval and keep going, because
        #         the bigger interval might also overlap the next ones.
        # Why this works here: the input intervals are already sorted by start
        # and do not overlap each other. So once newInterval fits before an
        # interval, every interval after it is also untouched, and we can stop.
        # Time: O(n), Space: O(n) for the result list.

        # res collects the final answer, from left to right.
        res = []

        print(f"Start: intervals = {intervals}, newInterval = {newInterval}")

        for i in range(len(intervals)):
            print(f"\ni = {i}: current interval = {intervals[i]}, newInterval = {newInterval}")

            # Case 1: newInterval ends before the current interval starts.
            # Example: newInterval = [1, 2], current = [3, 5].
            # No overlap, and because the list is sorted, newInterval must go
            # right here. All remaining intervals are added unchanged.
            if newInterval[1] < intervals[i][0]:
                print(f"  newInterval end {newInterval[1]} < current start {intervals[i][0]} "
                      f"-> no overlap, newInterval goes BEFORE the current interval")
                res.append(newInterval)
                print(f"  added newInterval -> res = {res}")
                print(f"  attach the remaining intervals {intervals[i:]} unchanged and stop early")
                return res + intervals[i:]

            # Case 2: newInterval starts after the current interval ends.
            # Example: newInterval = [6, 8], current = [1, 3].
            # No overlap, and the current interval comes first, so keep it.
            elif newInterval[0] > intervals[i][1]:
                print(f"  newInterval start {newInterval[0]} > current end {intervals[i][1]} "
                      f"-> no overlap, current interval comes FIRST, keep it")
                res.append(intervals[i])
                print(f"  res = {res}")

            # Case 3: the two intervals overlap.
            # Merge them: the new start is the smaller start and the new end
            # is the larger end. We do NOT add it to res yet, because the
            # merged interval might still overlap the next intervals.
            else:
                print(f"  {newInterval} and {intervals[i]} OVERLAP -> merge them")
                newInterval = [min(newInterval[0], intervals[i][0]), max(newInterval[1], intervals[i][1])]
                print(f"  merged newInterval = {newInterval} (not added yet, it may keep growing)")

        # If the loop finishes without returning early, newInterval (possibly
        # merged) was never placed. That means it belongs at the very end.
        print(f"\nLoop finished -> newInterval {newInterval} goes at the end")
        res.append(newInterval)
        print(f"  final res = {res}")
        return res


"""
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
"""

if __name__ == "__main__":
    solution = Solution()

    intervals1 = [[1, 3], [6, 9]]
    newInterval1 = [2, 5]
    print(f"Test 1: {solution.insert(intervals1, newInterval1)}")    # [[1, 5], [6, 9]]
    print("-----------------")

    intervals2 = [[1, 2], [3, 5], [6, 7], [8, 10], [12, 16]]
    newInterval2 = [4, 8]
    print(f"Test 2: {solution.insert(intervals2, newInterval2)}")    # [[1, 2], [3, 10], [12, 16]]
    print("-----------------")

    intervals3 = []
    newInterval3 = [5, 7]
    print(f"Test 3: {solution.insert(intervals3, newInterval3)}")    # [[5, 7]]
    print("-----------------")

    intervals4 = [[1, 5]]
    newInterval4 = [6, 8]
    print(f"Test 4: {solution.insert(intervals4, newInterval4)}")    # [[1, 5], [6, 8]]
    print("-----------------")

    intervals5 = [[3, 5], [7, 9]]
    newInterval5 = [1, 2]
    print(f"Test 5: {solution.insert(intervals5, newInterval5)}")    # [[1, 2], [3, 5], [7, 9]]
    print("-----------------")

    intervals6 = [[1, 5]]
    newInterval6 = [2, 3]
    print(f"Test 6: {solution.insert(intervals6, newInterval6)}")    # [[1, 5]]
    print("-----------------")