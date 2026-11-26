from typing import List


class Solution:
    def eraseOverlapIntervals(self, intervals: List[List[int]]) -> int:
        # ------------------------------------------------------------------
        # LeetCode 435: Non-overlapping Intervals
        # Goal: find the MINIMUM number of intervals to remove so that the
        # rest of the intervals do not overlap each other.
        #
        # Classic algorithm: Greedy Algorithm (Interval Scheduling).
        # Main idea:
        #   1. Sort the intervals by their start time.
        #   2. Walk through them left to right, remembering the end of the
        #      last interval we decided to KEEP (prevEnd).
        #   3. If the current interval starts at or after prevEnd, there is
        #      no overlap, so we keep it.
        #   4. If it overlaps, one of the two must be removed. We greedily
        #      keep the one that ENDS EARLIER, because an interval that ends
        #      earlier leaves more room for the intervals that come after it.
        # Why it works here: each local choice ("keep the one that ends first")
        # never makes the future worse, so making that choice every time
        # gives the minimum number of removals overall.
        # ------------------------------------------------------------------

        print(f"Input intervals:  {intervals}")

        # Sort the intervals. Python sorts lists of lists by the first
        # element (start), and by the second element (end) if starts tie.
        intervals.sort()
        print(f"Sorted intervals: {intervals}")
        print()

        # res counts how many intervals we have removed so far.
        res = 0

        # prevEnd is the end of the last interval we are keeping.
        # We always start by keeping the first interval.
        prevEnd = intervals[0][1]
        print(f"Keep the first interval {intervals[0]} -> prevEnd = {prevEnd}")
        print()

        # Look at every interval after the first one.
        for start, end in intervals[1:]:
            print(f"Current interval: [{start}, {end}] | prevEnd = {prevEnd} | removed so far = {res}")

            # Case 1: no overlap.
            # The current interval starts at or after the previous one ends.
            # Note: touching at a point (like [1, 2] and [2, 3]) is NOT an
            # overlap in this problem, which is why we use ">=".
            if start >= prevEnd:
                print(f"  start {start} >= prevEnd {prevEnd} -> NO overlap, keep this interval")
                # The current interval becomes the latest kept interval.
                prevEnd = end
                print(f"  prevEnd is now {prevEnd}")

            # Case 2: overlap.
            # The current interval starts before the previous one ends,
            # so we must remove one of them.
            else:
                print(f"  start {start} < prevEnd {prevEnd} -> OVERLAP, must remove one interval")
                print(f"  Greedy choice: remove the one ending later (end = {max(end, prevEnd)}), "
                      f"keep the one ending earlier (end = {min(end, prevEnd)})")
                # Count one removal.
                res += 1
                # Keep whichever interval ends first, since it leaves
                # the most space for the upcoming intervals.
                prevEnd = min(end, prevEnd)
                print(f"  removed count = {res}, prevEnd is now {prevEnd}")

            print()

        print(f"Total intervals removed: {res}")
        return res


"""
// Java Solution
class Solution {
    public int eraseOverlapIntervals(int[][] intervals) {
        java.util.Arrays.sort(intervals, (a, b) -> a[0] != b[0] ? Integer.compare(a[0], b[0]) : Integer.compare(a[1], b[1]));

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
"""
if __name__ == "__main__":
    solution = Solution()

    intervals1 = [[1, 2], [2, 3], [3, 4], [1, 3]]
    print(f"Test 1: {solution.eraseOverlapIntervals(intervals1)}")    # 1
    print("-----------------")

    intervals2 = [[1, 2], [1, 2], [1, 2]]
    print(f"Test 2: {solution.eraseOverlapIntervals(intervals2)}")    # 2
    print("-----------------")

    intervals3 = [[1, 2], [2, 3]]
    print(f"Test 3: {solution.eraseOverlapIntervals(intervals3)}")    # 0
    print("-----------------")

    intervals4 = [[1, 100], [11, 22], [1, 11], [2, 12]]
    print(f"Test 4: {solution.eraseOverlapIntervals(intervals4)}")    # 2
    print("-----------------")

    intervals5 = [[0, 2], [1, 3], [2, 4], [3, 5], [4, 6]]
    print(f"Test 5: {solution.eraseOverlapIntervals(intervals5)}")    # 2
    print("-----------------")

    intervals6 = [[5, 10]]
    print(f"Test 6: {solution.eraseOverlapIntervals(intervals6)}")    # 0
    print("-----------------")