// Run: java Lc252_MeetingRooms_WrongAttempt1.java
// (This file does NOT compile on purpose: running it shows the compile error below.)

import java.util.*;

public class Lc252_MeetingRooms_WrongAttempt1 {

    // ------------------------------------------------------------------
    // Interval class (given by the problem, implemented here so the file
    // only fails on the line of my attempt). Each meeting has a start time
    // and an end time.
    // ------------------------------------------------------------------
    static class Interval {
        int start;
        int end;

        Interval(int start, int end) {
            this.start = start;
            this.end = end;
        }
    }

    // LeetCode 252. Meeting Rooms
    // Given meeting time intervals, return true if one person could attend all of them
    // (no two meetings overlap).
    //
    // ===================== MY WRONG ATTEMPT (does not compile) =====================
    // The code below is kept exactly as I wrote it. Only comments were added.
    // There are no test cases or print logs, because the file cannot compile.
    //
    // Pattern I was going for: Sorting + Scanning Adjacent Intervals.
    //   1. Sort the meetings by start time.
    //   2. Compare each meeting with the one right before it; if the previous one
    //      ends after the current one starts, they overlap -> return false.
    //
    // THE BUG: `Arrays.sort` on a `List`.
    //   Arrays.sort only accepts arrays (T[]), e.g. Arrays.sort(Interval[] arr, comparator).
    //   intervals is a List<Interval>, not an Interval[], so no version of Arrays.sort
    //   fits and the compiler stops with:
    //
    //     error: no suitable method found for sort(List<Interval>,(a,b)->Int[...]tart))
    //         Arrays.sort(intervals, (a, b) -> Integer.compare(a.start, b.start));
    //               ^
    //       method Arrays.<T#1>sort(T#1[],Comparator<? super T#1>) is not applicable
    //         (argument mismatch; List<Interval> cannot be converted to T#1[])
    //
    //   In short: arrays are sorted with Arrays.sort, Lists are sorted with List.sort
    //   (or Collections.sort).
    //
    // Everything else is already right: the loop correctly treats intervals as a List
    // (intervals.size() and intervals.get(i), not .length and [i]), and the overlap check
    // `end > start` correctly lets back-to-back meetings like [5, 10] and [10, 15] pass.
    //
    // THE FIX: sort the List with its own sort method:
    //     intervals.sort((a, b) -> Integer.compare(a.start, b.start));
    // (Collections.sort(intervals, (a, b) -> Integer.compare(a.start, b.start)); also works.)
    // Java note: List.sort sorts in place, so the List must be modifiable
    // (an ArrayList works; List.of(...) would throw UnsupportedOperationException).
    // Time (fixed version): O(n log n): the sort, then one O(n) scan. Space: O(1) extra
    // (besides what the sort uses internally).
    // =================================================================================
    static class Solution {
        public boolean canAttendMeetings(List<Interval> intervals) {
            // BUG: Arrays.sort only takes an array (T[]), but intervals is a List<Interval>,
            // so this line does not compile. See THE FIX above: intervals.sort(...).
            Arrays.sort(intervals, (a, b) -> Integer.compare(a.start, b.start));
            for(int i = 1; i < intervals.size(); i++){
                // Previous meeting ends after the current one starts -> overlap.
                // end == start (back-to-back) is not an overlap, so > (not >=) is right.
                if(intervals.get(i - 1).end > intervals.get(i).start){
                    return false;
                }
            }
            return true;
        }
    }
}
