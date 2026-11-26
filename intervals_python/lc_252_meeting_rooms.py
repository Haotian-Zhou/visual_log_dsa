"""
LeetCode 252 - Meeting Rooms

Given an array of meeting time intervals (each with a start and an end),
determine if a person could attend all meetings (no two meetings overlap).
"""


# ------------------------------------------------------------------
# Interval class (given by the problem, implemented here so the file
# runs on its own). Each meeting has a start time and an end time.
# ------------------------------------------------------------------
class Interval(object):
    def __init__(self, start, end):
        self.start = start
        self.end = end

    # Print-only convenience: shows an Interval as [start, end] when printed,
    # instead of something like <__main__.Interval object at 0x...>.
    # It does NOT affect the solution logic.
    def __repr__(self):
        return f"[{self.start}, {self.end}]"


class Solution:
    """
    @param intervals: an array of meeting time intervals
    @return: if a person could attend all meetings
    """
    def canAttendMeetings(self, intervals):
        # Classic pattern: Sorting + Scanning Adjacent Intervals (interval overlap check).
        #
        # Main idea:
        #   1. Sort the meetings by start time, so they are in time order.
        #   2. Walk through the sorted list and compare each meeting ONLY with
        #      the meeting right before it.
        #
        # Why comparing neighbours is enough:
        #   After sorting, suppose meeting A overlaps some later meeting C.
        #   Any meeting B between them starts no later than C does, so B also
        #   starts before A ends. That means A and B (which are neighbours)
        #   overlap too. So if NO neighbouring pair overlaps, nothing overlaps.
        #
        # Time: O(n log n) for the sort + O(n) for the scan.
        # Space: O(1) extra (besides what the sort uses internally).

        print(f"Input intervals: {intervals}")

        # Step 1: Sort the meetings by their start time.
        # key = lambda i : i.start tells sort() to order Interval objects by .start
        intervals.sort(key = lambda i : i.start)
        print(f"Sorted by start: {intervals}")

        # Step 2: Compare every meeting with the previous one.
        # We start at index 1 because index 0 has no previous meeting.
        for i in range(1, len(intervals)):
            i1 = intervals[i - 1]   # previous meeting (starts earlier or same time)
            i2 = intervals[i]       # current meeting

            print(f"\ni = {i}: previous {i1} vs current {i2}")
            print(f"  Does previous end ({i1.end}) > current start ({i2.start})? {i1.end > i2.start}")

            # Overlap check: if the previous meeting ends AFTER the current one
            # starts, the person would need to be in two meetings at once.
            # Note: end == start (e.g. [5, 10] and [10, 15]) is NOT an overlap,
            # because one meeting finishes exactly when the next one begins.
            if i1.end > i2.start:
                print(f"  -> Overlap! {i1} and {i2} clash. Return False.")
                return False

            print("  -> No overlap, move on to the next pair.")

        # The loop finished without finding any overlap,
        # so the person can attend every meeting.
        print("\nNo overlapping pairs found. Return True.")
        return True


"""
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
"""

if __name__ == "__main__":
    solution = Solution()

    intervals1 = [Interval(0, 30), Interval(5, 10), Interval(15, 20)]
    print(f"Test 1: {solution.canAttendMeetings(intervals1)}")    # False
    print("-----------------")

    intervals2 = [Interval(7, 10), Interval(2, 4)]
    print(f"Test 2: {solution.canAttendMeetings(intervals2)}")    # True
    print("-----------------")

    intervals3 = [Interval(5, 10), Interval(10, 15)]
    print(f"Test 3: {solution.canAttendMeetings(intervals3)}")    # True (touching, not overlapping)
    print("-----------------")

    intervals4 = [Interval(1, 5), Interval(8, 10), Interval(4, 6)]
    print(f"Test 4: {solution.canAttendMeetings(intervals4)}")    # False ([1, 5] and [4, 6] overlap)
    print("-----------------")

    intervals5 = [Interval(3, 8)]
    print(f"Test 5: {solution.canAttendMeetings(intervals5)}")    # True (only one meeting)
    print("-----------------")

    intervals6 = []
    print(f"Test 6: {solution.canAttendMeetings(intervals6)}")    # True (no meetings)
    print("-----------------")