# This solution uses the version of the problem where each meeting is an
# Interval object with .start and .end attributes (older LeetCode / LintCode).
# The class is included here so the file runs on its own.
class Interval(object):
    def __init__(self, start, end):
        self.start = start
        self.end = end

    def __repr__(self):
        # Makes intervals print nicely, e.g. (0, 30)
        return f"({self.start}, {self.end})"


class Solution:
    def minMeetingRooms(self, intervals):
        # ---------------------------------------------------------------
        # Classic pattern: Two Pointers over sorted start/end times
        # (a simple "Sweep Line" technique: process events in time order).
        #
        # Main idea:
        #   Imagine walking along a timeline from left to right.
        #   - Every time a meeting STARTS, we need one more room.
        #   - Every time a meeting ENDS, one room becomes free.
        #   The largest number of rooms in use at any moment is the answer.
        #
        # Why it works here:
        #   We don't care WHICH meeting uses WHICH room, only HOW MANY
        #   meetings overlap at the same time. So we can split the start
        #   times and end times into two separate lists, sort each one,
        #   and use one pointer per list to walk through the events in order.
        # ---------------------------------------------------------------

        # Pull out all start times and all end times, each sorted separately.
        start = sorted([i.start for i in intervals])
        end = sorted([i.end for i in intervals])

        print(f"Intervals:          {intervals}")
        print(f"Sorted start times: {start}")
        print(f"Sorted end times:   {end}")

        # res   = the maximum number of rooms used at the same time (the answer)
        # count = how many rooms are in use right now
        res, count = 0, 0

        # s = pointer into start (the next meeting that will start)
        # e = pointer into end   (the next meeting that will end)
        s, e = 0, 0

        # Keep going until every meeting has started.
        # After the last meeting starts, count can only go down,
        # so res can never get bigger. That's why we can stop here.
        while s < len(intervals):
            print(f"\ns={s} -> start[s]={start[s]} | e={e} -> end[e]={end[e]}")

            if start[s] < end[e]:
                # The next meeting starts BEFORE the earliest ongoing meeting ends.
                # No room has been freed yet, so we need one more room.
                print(f"  {start[s]} < {end[e]}: a meeting starts before any room frees up")
                s += 1
                count += 1
                print(f"  Take a room -> rooms in use: {count}")
            else:
                # The earliest-ending meeting finishes at or before the next start.
                # Handle the ending first, which frees up one room.
                # Note: the check above uses "<" (not "<="), so when
                # start == end, the ending is processed first. That means a
                # room freed at time t can be reused by a meeting starting at t.
                print(f"  {start[s]} >= {end[e]}: a meeting ends first, freeing a room")
                e += 1
                count -= 1
                print(f"  Free a room -> rooms in use: {count}")

            prev_res = res  # (debug only) remember the old best so we can show changes

            # Record the highest number of rooms used at any moment so far.
            res = max(res, count)

            if res > prev_res:
                print(f"  New maximum! res: {prev_res} -> {res}")
            else:
                print(f"  res stays {res}")

        print(f"\nAll meetings have started -> minimum rooms needed: {res}")
        return res


"""
// Java Solution
class Solution {
    public int minMeetingRooms(List<Interval> intervals) {
        int n = intervals.size();
        int[] start = new int[n];
        int[] end = new int[n];
        for (int i = 0; i < n; i++) {
            start[i] = intervals.get(i).start;
            end[i] = intervals.get(i).end;
        }
        Arrays.sort(start);
        Arrays.sort(end);

        int res = 0, count = 0;
        int s = 0, e = 0;
        while (s < n) {
            if (start[s] < end[e]) {
                s++;
                count++;
            } else {
                e++;
                count--;
            }
            res = Math.max(res, count);
        }
        return res;
    }
}
"""

if __name__ == "__main__":
    solution = Solution()

    intervals1 = [Interval(0, 30), Interval(5, 10), Interval(15, 20)]
    print(f"Test 1: {solution.minMeetingRooms(intervals1)}")    # 2
    print("-----------------")

    intervals2 = [Interval(7, 10), Interval(2, 4)]
    print(f"Test 2: {solution.minMeetingRooms(intervals2)}")    # 1
    print("-----------------")

    intervals3 = [Interval(1, 5), Interval(5, 10)]
    print(f"Test 3: {solution.minMeetingRooms(intervals3)}")    # 1 (back-to-back meetings share a room)
    print("-----------------")

    intervals4 = [Interval(1, 10), Interval(2, 9), Interval(3, 8)]
    print(f"Test 4: {solution.minMeetingRooms(intervals4)}")    # 3
    print("-----------------")

    intervals5 = [Interval(1, 5), Interval(8, 9), Interval(8, 9)]
    print(f"Test 5: {solution.minMeetingRooms(intervals5)}")    # 2
    print("-----------------")

    intervals6 = [Interval(4, 9)]
    print(f"Test 6: {solution.minMeetingRooms(intervals6)}")    # 1
    print("-----------------")