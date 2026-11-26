from typing import List


class Solution:
    def merge(self, intervals: List[List[int]]) -> List[List[int]]:
        # Classic pattern: Sorting + Greedy Interval Merging (a left-to-right "sweep").
        # Main idea:
        #   1. Sort the intervals by their start value.
        #   2. Walk through them in that order, keeping a list of merged intervals.
        #   3. Compare each interval only with the LAST merged interval:
        #        - if they overlap, stretch the last merged interval's end
        #        - otherwise, the current interval starts a brand-new merged interval
        # Why it works for this problem:
        #   After sorting, intervals that overlap end up next to each other.
        #   Every later interval starts at or after the current one, so the only
        #   merged interval that could still overlap is the most recent one (output[-1]).
        #   That's why we never need to look further back than output[-1].
        #
        # Time:  O(n log n) because of the sort (the loop itself is O(n)).
        # Space: O(n) for the output list.

        print(f"Input intervals: {intervals}")

        # Step 1: Sort by the start value of each interval.
        # O(nlogn)
        intervals.sort(key = lambda i : i[0])
        print(f"Sorted by start: {intervals}")

        # Step 2: The first interval (smallest start) is always the first merged interval.
        # Note: output[0] is the SAME list object as intervals[0] (not a copy),
        # so updating output[-1][1] later also changes that list inside intervals.
        output = [intervals[0]]
        print(f"Start output with the first interval: {output}")
        print()

        # Step 3: Process every remaining interval from left to right.
        for start, end in intervals[1:]:
            # The end of the most recently merged interval.
            lastEnd = output[-1][1]
            print(f"Current interval: [{start}, {end}] | last merged: {output[-1]} (lastEnd = {lastEnd})")

            # Overlap check: the current interval begins before (or exactly when)
            # the last merged interval ends.
            # Touching intervals like [1, 4] and [4, 5] also count as overlapping.
            if start <= lastEnd:
                print(f"  start {start} <= lastEnd {lastEnd} -> OVERLAP, merge them")

                # Merge: keep the start of the last interval and extend its end.
                # We use max() because the current interval might sit completely
                # inside the last one (e.g. [1, 10] and [2, 3]); then the end must stay 10.
                output[-1][1] = max(lastEnd, end)
                print(f"  new end = max({lastEnd}, {end}) = {output[-1][1]} -> merged interval is {output[-1]}")
            else:
                # No overlap: there is a gap between lastEnd and start,
                # so this interval begins a new merged group.
                output.append([start, end])
                print(f"  start {start} > lastEnd {lastEnd} -> NO overlap, add [{start}, {end}] as a new interval")

            print(f"  output now: {output}")
            print()

        print(f"Final merged intervals: {output}")
        return output


"""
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
"""
if __name__ == "__main__":
    solution = Solution()

    intervals1 = [[1, 3], [2, 6], [8, 10], [15, 18]]
    print(f"Test 1: {solution.merge(intervals1)}")    # [[1, 6], [8, 10], [15, 18]]
    print("-----------------")

    intervals2 = [[1, 4], [4, 5]]
    print(f"Test 2: {solution.merge(intervals2)}")    # [[1, 5]]
    print("-----------------")

    intervals3 = [[4, 7], [1, 4]]
    print(f"Test 3: {solution.merge(intervals3)}")    # [[1, 7]]
    print("-----------------")

    intervals4 = [[1, 10], [2, 3], [4, 5]]
    print(f"Test 4: {solution.merge(intervals4)}")    # [[1, 10]]
    print("-----------------")

    intervals5 = [[1, 4], [0, 0]]
    print(f"Test 5: {solution.merge(intervals5)}")    # [[0, 0], [1, 4]]
    print("-----------------")

    intervals6 = [[1, 4], [0, 2], [3, 5]]
    print(f"Test 6: {solution.merge(intervals6)}")    # [[0, 5]]
    print("-----------------")

    intervals7 = [[5, 6]]
    print(f"Test 7: {solution.merge(intervals7)}")    # [[5, 6]]
    print("-----------------")