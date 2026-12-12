// Run: java Lc153_FindMinimumInRotatedSortedArray_WrongAttempt2.java

import java.util.*;

public class Lc153_FindMinimumInRotatedSortedArray_WrongAttempt2 {

    // Print-only helper: shows each value with its index, e.g. [0]=3  [1]=1  [2]=2,
    // so pointers such as l, r and m can be read off directly.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String indexedView(int[] arr) {
        StringBuilder view = new StringBuilder();
        for (int k = 0; k < arr.length; k++) {
            if (k > 0) {
                view.append("  ");
            }
            view.append("[" + k + "]=" + arr[k]);
        }
        return view.toString();
    }

    // Print-only helper: names one entry of nums with its value, e.g. nums[1] = 1.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String numsAt(int index, int value) {
        return "nums[" + index + "] = " + value;
    }

    // Print-only helper: the index of the smallest value in nums, e.g. 1 for [3, 1, 2].
    // It is only a check for the log, so the trace can say whether the minimum is still inside
    // the window. The solution never calls it.
    private static int minIndex(int[] nums) {
        int k = 0;
        for (int i = 1; i < nums.length; i++) {
            if (nums[i] < nums[k]) {
                k = i;
            }
        }
        return k;
    }

    // Print-only helper: checks whether the minimum nums[minIdx] is still inside the window
    // nums[l..r], e.g. "OK: the minimum nums[1] = 1 is inside the window nums[0..2]".
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String windowCheck(int[] nums, int l, int r, int minIdx) {
        String min = "the minimum " + numsAt(minIdx, nums[minIdx]);
        if (l <= minIdx && minIdx <= r) {
            return "OK: " + min + " is inside the window nums[" + l + ".." + r + "]";
        }
        return "WRONG: " + min + " is outside the window nums[" + l + ".." + r
                + "] -> it can never be returned now";
    }

    // LeetCode 153. Find Minimum in Rotated Sorted Array
    // nums is a sorted array of unique values that was rotated (e.g. [1,2,3,4,5] -> [3,4,5,1,2]).
    // Return its smallest value in O(log n) time.
    //
    // ===================== MY WRONG ATTEMPT (fails on LeetCode) =====================
    // The code below is kept exactly as I wrote it. Only comments and prints were added,
    // so the trace shows where and why it goes wrong.
    //
    // Pattern I was going for: Binary Search on a rotated sorted array (the same plan as
    // binary_search_java/Lc153_FindMinimumInRotatedSortedArray.java, but without res).
    //  - If the window nums[l..r] has no drop (nums[l] <= nums[r]), it is sorted -> return nums[l].
    //  - Otherwise look at nums[m]: nums[l] <= nums[m] means m is before the drop -> search
    //    right of m (l = m + 1); else m is after the drop -> search left of m (r = m - 1).
    //  ("Drop": the one place where a value is followed by a SMALLER value, e.g. 3 -> 1 in
    //   [3, 1, 2]. The value right after the drop is the minimum.)
    // Compared with WrongAttempt1, `<` became `<=` in the first check. That fixes part 1 of its
    // bug: a one-value window is now returned. Part 2 is still here.
    //
    // THE BUG: `r = m - 1` throws m away, but m can be the minimum itself.
    //   nums[l] > nums[m] means m is after the drop, so the minimum is nums[m] OR left of m.
    //   r = m - 1 keeps only the values left of m. When nums[m] IS the minimum, the window
    //   nums[l..m-1] that is left holds only values before the drop, which are all bigger. That
    //   window is sorted, so the next pass returns its nums[l].
    //   Smallest failing input: nums = [3, 1, 2].
    //     l = 0, r = 2: nums[0] = 3 <= nums[2] = 2 is false. m = 1: nums[0] = 3 > nums[1] = 1
    //     -> r = m - 1 = 0, which drops nums[1] = 1, the minimum.
    //     l = 0, r = 0: window [3]: nums[0] <= nums[0] -> returns 3, but the real answer is 1.
    //   In short: it fails exactly when some pass picks m = the index of the minimum (checked on
    //   every rotated array up to length 39), and then it always returns a too-big value.
    //
    // Why many tests still pass (including all 3 LeetCode examples):
    //   - m never lands on the minimum, so the search reaches a sorted window that starts with it:
    //     [3, 4, 5, 1, 2]: m = 2, nums[0] = 3 <= nums[2] = 5 -> l = 3; window [1, 2] returns 1
    //     (LeetCode example 1; example 2 works the same way; example 3 is sorted from the start).
    //   - r = m - 1 is safe when nums[m] is not the minimum (the minimum is then left of m):
    //     [5, 1, 2, 3, 4]: m = 2, nums[2] = 2 -> r = 1, and the minimum nums[1] = 1 stays.
    //   - With `<=`, a one-value window is returned: [2, 1]: l = 1, window [1] returns 1.
    //   The answer goes wrong only when some m lands on the minimum. In a sweep of every rotated
    //   array of length 1 to 9, 14 of 45 fail.
    //
    // Note (not a problem): `return -1` never runs. A one-value window always returns at the first
    // check, and the window never becomes empty before that: l = m + 1 runs only when l < r here
    // (so m < r and the new l is still <= r), and r = m - 1 runs only when m > l (nums[l] > nums[m]
    // means m != l). Java needs a return after the loop anyway.
    //
    // THE FIX: keep m, because it can be the minimum:
    //         r = m;
    // In that branch nums[l] > nums[m], so the minimum is nums[m] or left of m, and r = m keeps both.
    // m > l there, so the window still shrinks every pass. The minimum never leaves the window, and
    // the window always ends as a sorted window (one value or more) that starts with it, which the
    // `<=` check returns.
    // Time (fixed version): O(log n): each pass halves the window. Space: O(1): only l, r and m.
    // =================================================================================
    static class Solution {

        public int findMin(int[] nums) {
            // Print-only: index-labelled view of nums, so l, r and m can be read off directly
            String numsWithIndex = indexedView(nums);
            // Print-only: where the real minimum is (a check for the log only)
            int minIdx = minIndex(nums);
            System.out.println("Input: nums = " + Arrays.toString(nums));
            System.out.println("       " + numsWithIndex);
            System.out.println("  (check for the log) the real minimum is " + numsAt(minIdx, nums[minIdx]));

            int l = 0, r = nums.length - 1;
            System.out.println("int l = 0, r = nums.length - 1");
            System.out.println("  l = " + l + ", r = " + r + " -> the window is the whole array");

            while(l <= r){
                System.out.println("\n=== l = " + l + ", r = " + r + " ===");
                System.out.println("  " + numsWithIndex);
                System.out.println("  window nums[l..r] = " + Arrays.toString(Arrays.copyOfRange(nums, l, r + 1)));

                // If the window has no drop, it is sorted, so nums[l] is its smallest value.
                // <= (not <) matters when l == r: a one-value window is sorted, and nums[l] < nums[l]
                // would be false. With <, [1] would fall through, do l = m + 1 and return -1
                // (that is part 1 of WrongAttempt1's bug).
                if(nums[l] <= nums[r]){
                    System.out.println("nums[l] <= nums[r]");
                    if (l == r) {
                        System.out.println("  l == r -> one-value window [" + nums[l]
                                + "] -> nums[l] = " + nums[l] + " is its smallest value");
                    } else {
                        System.out.println("  " + numsAt(l, nums[l]) + " < " + numsAt(r, nums[r]) + " -> window nums["
                                + l + ".." + r + "] is sorted -> nums[l] = " + nums[l] + " is its smallest value");
                    }
                    System.out.println("return nums[l]");
                    // Print-only: is nums[l] really the minimum?
                    if (l == minIdx) {
                        System.out.println("  OK: nums[l] = " + nums[l] + " is the minimum");
                    } else {
                        System.out.println("  WRONG: returns " + nums[l] + ", but the minimum "
                                + numsAt(minIdx, nums[minIdx]) + " is outside this window"
                                + " (an earlier r = m - 1 dropped it)");
                    }
                    System.out.println("\nFinal result: " + nums[l] + " (what this wrong attempt returns)");
                    return nums[l];
                } else {
                    // Print-only: explain why the window is not returned
                    System.out.println("nums[l] > nums[r]");
                    System.out.println("  " + numsAt(l, nums[l]) + " > " + numsAt(r, nums[r])
                            + " -> the drop is inside this window -> check the middle");
                }

                // l + (r - l) / 2 is the overflow-safe form of (l + r) / 2: it never adds two big numbers.
                int m = l + (r - l) / 2;
                System.out.println("int m = l + (r - l) / 2");
                System.out.println("  " + l + " + (" + r + " - " + l + ") / 2 = " + l + " + " + (r - l)
                        + " / 2 = " + l + " + " + ((r - l) / 2) + " = " + m + " -> " + numsAt(m, nums[m]));

                // <= (not <) matters when m == l: nums[m] == nums[l] always means m == l (all values are
                // unique). In a two-value window [2, 1] (m == l), l = m + 1 keeps nums[r] = 1, the smaller
                // one; with < it would do r = m - 1 = -1 and lose it. This operator is not the bug.
                if(nums[l] <= nums[m]){
                    System.out.println("nums[l] <= nums[m]");
                    if (m == l) {
                        System.out.println("  m == l -> nums[m] == nums[l] (the same entry) -> search right of m");
                    } else {
                        System.out.println("  " + numsAt(l, nums[l]) + " < " + numsAt(m, nums[m])
                                + " -> nums[l..m] has no drop -> the minimum is right of m");
                    }
                    // Print-only: l before the move, to show before -> after
                    int prevL = l;
                    l = m + 1;
                    System.out.println("l = m + 1");
                    System.out.println("  l: " + prevL + " -> " + l + ", r = " + r);
                } else {
                    System.out.println("nums[l] > nums[m]");
                    System.out.println("  " + numsAt(l, nums[l]) + " > " + numsAt(m, nums[m])
                            + " -> m is after the drop -> the minimum is nums[m] or left of m");
                    // Print-only: is nums[m] the minimum that r = m - 1 is about to throw away?
                    if (m == minIdx) {
                        System.out.println("  BUG AHEAD: nums[m] = " + nums[m]
                                + " IS the minimum, but r = m - 1 throws m away");
                    } else {
                        System.out.println("  nums[m] = " + nums[m] + " is not the minimum (the minimum "
                                + numsAt(minIdx, nums[minIdx]) + " is left of m) -> dropping m is safe here");
                    }
                    // Print-only: r before the move, to show before -> after
                    int prevR = r;
                    // BUG: drops m, which can be the minimum. See THE FIX above: r = m.
                    r = m - 1;
                    System.out.println("r = m - 1");
                    System.out.println("  r: " + prevR + " -> " + r + ", l = " + l);
                }

                System.out.println("End of this pass: l = " + l + ", r = " + r);
                System.out.println("  " + windowCheck(nums, l, r, minIdx));
            }

            // Print-only: explain why the while loop ended. Never printed: every run returns inside
            // the loop (see the note in the header).
            System.out.println("\nl > r");
            System.out.println("  l = " + l + ", r = " + r + " -> the window is empty");
            System.out.println("return -1");
            System.out.println("\nFinal result: -1 (what this wrong attempt returns)");
            return -1;
        }
    }

    /*
    // Java Solution
    class Solution {
        public int findMin(int[] nums) {
            int l = 0, r = nums.length - 1;
            while(l <= r){
                if(nums[l] <= nums[r]){
                    return nums[l];
                }
                int m = l + (r - l) / 2;
                if(nums[l] <= nums[m]){
                    l = m + 1;
                } else {
                    r = m - 1;
                }
            }
            return -1;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def findMin(self, nums: List[int]) -> int:
            l, r = 0, len(nums) - 1
            while l <= r:
                if nums[l] <= nums[r]:
                    return nums[l]
                m = l + (r - l) // 2
                if nums[l] <= nums[m]:
                    l = m + 1
                else:
                    r = m - 1
            return -1
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 1 (the bug), 2 (safe and buggy r = m - 1), 3, 4, 5, 6, 7, 8, 9, 10, 11, 12 <<<

        // Best test to start with: the smallest failing input. At m = 1, nums[1] = 1 is the minimum,
        // and r = m - 1 drops it (BUG AHEAD, then WRONG); the one-value window [3] is returned.
        // Test 1 hits: nums[l] > nums[r], nums[l] > nums[m] with BUG AHEAD, the WRONG window check,
        // and the return of a one-value window with WRONG.
        // Not reached: a safe r = m - 1 (Test 2), l = m + 1 (Tests 4, 5, 8, 9), a return of a sorted
        // window of 2+ values (Test 3 wrong, Tests 5-7 right). The loop never ends on l > r (see the
        // note in the header), so no test reaches the lines after the loop.
        int[] nums1 = {3, 1, 2};
        System.out.println("Test 1: " + solution.findMin(nums1));    // 3  (WRONG: correct is 1)
        System.out.println("-----------------");

        // // Both cases of the r = m - 1 check in one trace: at m = 3, nums[3] = 3 is not the minimum
        // // -> safe; at m = 1, nums[1] = 1 IS the minimum -> dropped; then window [7] is returned
        // int[] nums2 = {7, 1, 2, 3, 4, 5, 6};
        // System.out.println("Test 2: " + solution.findMin(nums2));    // 7  (WRONG: correct is 1)
        // System.out.println("-----------------");

        // // The drop is followed by a sorted window of 2 values: at m = 2, r = m - 1 drops the
        // // minimum 1; window [4, 5] is sorted -> returns 4
        // int[] nums3 = {4, 5, 1, 2, 3};
        // System.out.println("Test 3: " + solution.findMin(nums3));    // 4  (WRONG: correct is 1)
        // System.out.println("-----------------");

        // // l moves first (at m = 2, l = 3), then m = 4 lands on the minimum and r = m - 1 drops it;
        // // window [6] is returned
        // int[] nums4 = {3, 4, 5, 6, 1, 2};
        // System.out.println("Test 4: " + solution.findMin(nums4));    // 6  (WRONG: correct is 1)
        // System.out.println("-----------------");

        // // LeetCode example 1 PASSES: at m = 2, l = 3; window [1, 2] is sorted. m never lands on 1.
        // int[] nums5 = {3, 4, 5, 1, 2};
        // System.out.println("Test 5: " + solution.findMin(nums5));    // 1  (correct)
        // System.out.println("-----------------");

        // // LeetCode example 2 PASSES: at m = 3, l = 4; window [0, 1, 2] is sorted
        // int[] nums6 = {4, 5, 6, 7, 0, 1, 2};
        // System.out.println("Test 6: " + solution.findMin(nums6));    // 0  (correct)
        // System.out.println("-----------------");

        // // LeetCode example 3 PASSES: not rotated -> sorted at the first check
        // int[] nums7 = {11, 13, 15, 17};
        // System.out.println("Test 7: " + solution.findMin(nums7));    // 11  (correct)
        // System.out.println("-----------------");

        // // PASSES even though r = m - 1 runs: at m = 2, nums[2] = 2 is not the minimum, so the
        // // minimum nums[1] = 1 stays; then at m == l = 0, l = 1 and window [1] is returned
        // int[] nums8 = {5, 1, 2, 3, 4};
        // System.out.println("Test 8: " + solution.findMin(nums8));    // 1  (correct)
        // System.out.println("-----------------");

        // // PASSES thanks to <=: at m == l = 0, l = 1; the one-value window [1] is returned
        // // (WrongAttempt1 returns -1 here)
        // int[] nums9 = {2, 1};
        // System.out.println("Test 9: " + solution.findMin(nums9));    // 1  (correct)
        // System.out.println("-----------------");

        // // One value: returned at the first check
        // int[] nums10 = {1};
        // System.out.println("Test 10: " + solution.findMin(nums10));    // 1  (correct)
        // System.out.println("-----------------");

        // // Longer input that PASSES: a safe r = m - 1 (m = 4), l = m + 1 (m = 1), l = m + 1 with
        // // m == l (m = 2), then the one-value window [1] is returned
        // int[] nums11 = {7, 8, 9, 1, 2, 3, 4, 5, 6};
        // System.out.println("Test 11: " + solution.findMin(nums11));    // 1  (correct)
        // System.out.println("-----------------");

        // // Longer input that FAILS: l = 5 at m = 4, then m = 7 lands on the minimum and r = m - 1
        // // drops it; window [9, 10] is sorted -> returns 9
        // int[] nums12 = {4, 5, 6, 7, 8, 9, 10, 1, 2, 3};
        // System.out.println("Test 12: " + solution.findMin(nums12));    // 9  (WRONG: correct is 1)
        // System.out.println("-----------------");
    }
}
