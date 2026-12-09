// Run: java Lc153_FindMinimumInRotatedSortedArray.java

import java.util.*;

public class Lc153_FindMinimumInRotatedSortedArray {

    // Print-only helper: shows each value with its index, e.g. [0]=4  [1]=5  [2]=1,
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

    // Print-only helper: names one entry of nums with its value, e.g. nums[2] = 1.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String numsAt(int index, int value) {
        return "nums[" + index + "] = " + value;
    }

    // LeetCode 153. Find Minimum in Rotated Sorted Array
    // nums is a sorted array of unique values that was rotated (e.g. [1,2,3,4,5] -> [3,4,5,1,2]).
    // Return its smallest value in O(log n) time.
    static class Solution {

        // ============================== What "drop" means ==============================
        // The drop is the one place in a rotated array where a value is followed by a SMALLER
        // value. It is the gap between two neighbours, not a single element:
        //     index:  [0] [1] [2] [3]   [4] [5] [6]
        //     value:   4   5   6   7  ↘  0   1   2
        //                          drop: 7 -> 0, between [3] and [4]
        //  - Every value before the drop (4..7) is bigger than every value after it (0..2).
        //  - The value right after the drop ([4] = 0) is the array's minimum.
        //  - The drop never moves. A window nums[l..r] either contains it or is plain sorted.
        //  - If the drop were between l and m, nums[l] (before it) > nums[m] (after it).
        //    So nums[m] >= nums[l] means no drop in nums[l..m]: that half is sorted.
        //  - An array that is not rotated has no drop.
        // ================================================================================

        // Classic algorithm: Binary Search on a rotated sorted array.
        // Main idea: a rotated array is two sorted parts, e.g. [3, 4, 5 | 1, 2]. Every value of the
        // left part is bigger than every value of the right part, and the minimum is the first value
        // of the right part (the value right after the drop).
        // Each pass looks at the window nums[l..r]:
        //  - nums[l] < nums[r]: the window has no drop, so it is plain sorted and nums[l] is its
        //    smallest value -> record it and stop.
        //  - otherwise check the middle value nums[m] (recording it in res first):
        //    - nums[m] >= nums[l]: m is in the left part, so the drop (and the minimum right after it) is to the right of m.
        //    - nums[m] < nums[l]: m is in the right part, so the minimum is m itself or to its left.
        //      m is already recorded in res, so it can be dropped too (r = m - 1).
        // res keeps the smallest value seen, so dropping a checked value never loses the answer.
        // Why it works: one comparison with nums[l] tells which sorted part m is in, so half of the
        // window can be thrown away each pass, like a normal binary search.
        // Another common form compares with nums[r] and needs no res:
        //     while (l < r) { int m = l + (r - l) / 2; if (nums[m] > nums[r]) { l = m + 1; } else { r = m; } }
        //     return nums[l];
        // Time: O(log n): each pass halves the window nums[l..r].
        // Space: O(1): only l, r, m and res are stored.
        public int findMin(int[] nums) {
            // Print-only: index-labelled view of nums, so l, r and m can be read off directly
            String numsWithIndex = indexedView(nums);
            System.out.println("Input: nums = " + Arrays.toString(nums));
            System.out.println("       " + numsWithIndex);

            // Store the smallest value found so far, starting with the first value.
            // nums has at least 1 value (LeetCode constraint), so nums[0] always exists.
            int res = nums[0];
            System.out.println("int res = nums[0]");
            System.out.println("  smallest value seen so far: res = " + res);

            // Binary search pointers: the window nums[l..r] still to search.
            // Python: l, r = 0, len(nums) - 1
            int l = 0;
            int r = nums.length - 1;
            System.out.println("int l = 0, r = nums.length - 1");
            System.out.println("  l = " + l + ", r = " + r + " -> the window is the whole array");

            // Print-only: remembers whether the loop ended with break, for the loop-exit print
            boolean brokeOut = false;

            // l <= r means the window nums[l..r] still holds at least one unchecked value.
            while (l <= r) {
                System.out.println("\n=== l = " + l + ", r = " + r + ", res = " + res + " ===");
                System.out.println("  " + numsWithIndex);
                System.out.println("  window nums[l..r] = " + Arrays.toString(Arrays.copyOfRange(nums, l, r + 1)));

                // If the window has no drop, it is already sorted,
                // so its leftmost value nums[l] is the smallest value in the window.
                if (nums[l] < nums[r]) {
                    System.out.println("nums[l] < nums[r]");
                    System.out.println("  " + numsAt(l, nums[l]) + " < " + numsAt(r, nums[r])
                            + " -> window nums[" + l + ".." + r + "] is sorted -> nums[l] = " + nums[l]
                            + " is its smallest value");

                    // Print-only: res before the update, to show before -> after
                    int prevRes = res;
                    // Math.min is needed, not just res = nums[l]: an earlier r = m - 1 may have
                    // dropped the true minimum (already saved in res) and left only bigger values here.
                    res = Math.min(res, nums[l]);
                    System.out.println("res = Math.min(res, nums[l])");
                    if (res != prevRes) {
                        System.out.println("  Math.min(" + prevRes + ", " + nums[l] + ") = " + res
                                + " -> res: " + prevRes + " -> " + res);
                    } else if (prevRes == nums[l]) {
                        System.out.println("  Math.min(" + prevRes + ", " + nums[l] + ") = " + res
                                + " -> res already holds this same value (res = nums[0] and l = 0) -> res stays "
                                + res);
                    } else {
                        System.out.println("  Math.min(" + prevRes + ", " + nums[l] + ") = " + res
                                + " -> res stays " + res + " (smaller than every value in this window;"
                                + " it was found earlier, at an m that r = m - 1 dropped)");
                    }

                    System.out.println("break");
                    System.out.println("  every value outside this window was already checked or ruled out"
                            + " -> nothing left to search");
                    System.out.println("End of this pass: l = " + l + ", r = " + r + ", res = " + res);
                    brokeOut = true;
                    break;
                } else {
                    // Print-only: explain why the window is not known to be sorted
                    System.out.println("nums[l] >= nums[r]");
                    if (l == r) {
                        System.out.println("  l == r -> one-value window: " + numsAt(l, nums[l])
                                + " is not < itself -> it is checked through m below");
                    } else {
                        System.out.println("  " + numsAt(l, nums[l]) + " > " + numsAt(r, nums[r])
                                + " -> the drop (and the minimum right after it) is inside this window -> check the middle");
                    }
                }

                // Python: m = (l + r) // 2
                // Java note: l + r can go past Integer.MAX_VALUE (about 2.1 billion) in Java when both
                // are large, and the sum wraps around to a negative number. l + (r - l) / 2 never adds
                // two big numbers, so it cannot overflow. Here nums.length <= 5000, so l + r would fit,
                // but the safe form is the habit. Another common safe form: (l + r) >>> 1.
                // Java note: it gives the same m as Python's (l + r) // 2: r - l is never negative
                // inside the loop, so Java's / rounds down here just like Python's //.
                int m = l + (r - l) / 2;
                System.out.println("int m = l + (r - l) / 2");
                System.out.println("  " + l + " + (" + r + " - " + l + ") / 2 = " + l + " + " + (r - l)
                        + " / 2 = " + l + " + " + ((r - l) / 2) + " = " + m + " -> " + numsAt(m, nums[m]));

                // Record the middle value: it could be the minimum.
                // Print-only: res before the update, to show before -> after
                int prevRes = res;
                res = Math.min(res, nums[m]);
                System.out.println("res = Math.min(res, nums[m])");
                if (res != prevRes) {
                    System.out.println("  Math.min(" + prevRes + ", " + nums[m] + ") = " + res
                            + " -> new smallest value -> res: " + prevRes + " -> " + res);
                } else {
                    System.out.println("  Math.min(" + prevRes + ", " + nums[m] + ") = " + res
                            + " -> not smaller -> res stays " + res);
                }

                // If the middle value belongs to the left sorted part,
                // the minimum must be in the right half.
                // >= (not >) matters when m == l (a two-value window like [2, 1]): nums[m] == nums[l],
                // and the minimum nums[r] is to the right of m, so l must move right.
                // Why right and not left when nums[m] == nums[l]:
                //  - nums[m] == nums[l] always means m == l: all values in nums are unique (LeetCode
                //    constraint), so two different indexes can never hold the same value.
                //  - m == l only happens when r - l is 0 or 1. With r == l + 1, the window is two values
                //    [nums[l], nums[r]], and nums[l] < nums[r] was false above, so nums[r] is the smaller one.
                //  - Left of m: nothing, because m is already the left edge of the window.
                //  - m itself: already in res (res = Math.min(res, nums[m]) just ran).
                //  - Right of m: nums[r], the only value not checked yet -> l = m + 1 keeps it in the window.
                // Going left instead (r = m - 1) would leave an empty window, so nums[r] is never checked.
                // e.g. [2, 1]: l = 0, r = 1, m = 0 -> res = 2. Going left: r = -1, the loop ends and returns 2 (wrong).
                // Going right: l = 1, the next pass checks nums[1] = 1 -> returns 1 (correct).
                if (nums[m] >= nums[l]) {
                    System.out.println("nums[m] >= nums[l]");
                    if (m == l) {
                        System.out.println("  m == l -> " + numsAt(m, nums[m]) + " == " + numsAt(l, nums[l])
                                + " -> nums[m] is already in res -> search right of m");
                    } else {
                        System.out.println("  " + numsAt(m, nums[m]) + " > " + numsAt(l, nums[l])
                                + " -> m is in the left sorted part (before the drop) -> the minimum is right of m");
                    }
                    // Print-only: l before the move, to show before -> after
                    int prevL = l;
                    l = m + 1;
                    System.out.println("l = m + 1");
                    System.out.println("  l: " + prevL + " -> " + l + ", r = " + r);
                } else {
                    // Otherwise, m is in the right sorted part, so the minimum is m or to its left.
                    // nums[m] is already in res, so m can be dropped as well.
                    System.out.println("nums[m] < nums[l]");
                    System.out.println("  " + numsAt(m, nums[m]) + " < " + numsAt(l, nums[l])
                            + " -> m is in the right sorted part (after the drop) -> the minimum is m or left of m;"
                            + " nums[m] is already in res -> search left of m");
                    // Print-only: r before the move, to show before -> after
                    int prevR = r;
                    r = m - 1;
                    System.out.println("r = m - 1");
                    System.out.println("  r: " + prevR + " -> " + r + ", l = " + l);
                }

                System.out.println("End of this pass: l = " + l + ", r = " + r + ", res = " + res);
            }

            // Print-only: explain why the while loop ended
            if (!brokeOut) {
                System.out.println("\nl > r");
                System.out.println("  l = " + l + ", r = " + r
                        + " -> the pointers crossed -> every value that could be the minimum was checked");
            } else {
                System.out.println("\nloop ended with break (a sorted window was found)");
            }

            // Return the smallest value found.
            System.out.println("\nFinal result: " + res + " (smallest value in nums)");
            return res;
        }
    }

    /*
    // Java Solution
    class Solution {
        public int findMin(int[] nums) {
            int res = nums[0];

            int l = 0;
            int r = nums.length - 1;

            while (l <= r) {
                if (nums[l] < nums[r]) {
                    res = Math.min(res, nums[l]);
                    break;
                }

                int m = l + (r - l) / 2;
                res = Math.min(res, nums[m]);

                if (nums[m] >= nums[l]) {
                    l = m + 1;
                } else {
                    r = m - 1;
                }
            }
            return res;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def findMin(self, nums: List[int]) -> int:
            res = nums[0]
            l, r = 0, len(nums) - 1

            while l <= r:
                if nums[l] < nums[r]:
                    res = min(res, nums[l])
                    break

                m = (l + r) // 2
                res = min(res, nums[m])

                if nums[m] >= nums[l]:
                    l = m + 1
                else:
                    r = m - 1

            return res
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 5, 6 and 7 (the rare branches), 1, 2, 3, 4, 8, 9, 10, 11, 12 <<<

        // // Test 1 hits every branch but break: nums[l] >= nums[r] with l < r and with l == r,
        // // res improved by nums[m] (1) and not improved (5, 6), nums[m] >= nums[l] with m > l (m = 2)
        // // and with m == l (m = 3), nums[m] < nums[l] (m = 4), and the loop ending on l > r.
        // // The loop ends only one way per run, so the break branch needs another test (2, 4, 6 or 11).
        // int[] nums1 = {3, 4, 5, 6, 1, 2};
        // System.out.println("Test 1: " + solution.findMin(nums1));    // 1
        // System.out.println("-----------------");

        // // LeetCode example 1: l moves right once, then window [1, 2] is sorted -> break
        // int[] nums2 = {3, 4, 5, 1, 2};
        // System.out.println("Test 2: " + solution.findMin(nums2));    // 1
        // System.out.println("-----------------");

        // // LeetCode example 2
        // int[] nums3 = {4, 5, 6, 7, 0, 1, 2};
        // System.out.println("Test 3: " + solution.findMin(nums3));    // 0
        // System.out.println("-----------------");

        // // LeetCode example 3: not rotated -> the first check nums[l] < nums[r] already breaks
        // int[] nums4 = {11, 13, 15, 17};
        // System.out.println("Test 4: " + solution.findMin(nums4));    // 11
        // System.out.println("-----------------");

        // // Smallest test with both pointer moves: r = m - 1 at m = 1, then l = m + 1 at m == l = 0,
        // // then the loop ends on l > r
        // int[] nums5 = {3, 1, 2};
        // System.out.println("Test 5: " + solution.findMin(nums5));    // 1
        // System.out.println("-----------------");

        // Rare branches:
        // - break with res kept (Test 6): nums[l] < nums[r] breaks, but Math.min(res, nums[l]) keeps
        //   the old res. This needs an earlier r = m - 1 that dropped the minimum itself (already saved
        //   in res) and left only the left sorted part, whose values are all bigger. Usually the break
        //   finds a window that still holds the minimum, so res becomes nums[l].
        // - nums[m] >= nums[l] with m == l (Test 7): only in a two-value window, where m = l. Then
        //   nums[m] == nums[l], and the >= sends l right. With > instead of >=, [2, 1] would do
        //   r = m - 1, end the loop, and wrongly return 2.

        // // Best test to start with: shows the hardest part in 2 passes. At m = 2, nums[m] = 1 < nums[l] = 4
        // // -> res = 1 and r = m - 1 drops the minimum; then window [4, 5] is sorted -> break, but
        // // Math.min(1, 4) keeps res = 1: the break does NOT return nums[l] here.
        // int[] nums6 = {4, 5, 1, 2, 3};
        // System.out.println("Test 6: " + solution.findMin(nums6));    // 1
        // System.out.println("-----------------");

        // // At l = 0, r = 1: m = 0 == l, nums[m] = 2 >= nums[l] = 2 -> l = 1; then l == r = 1 finds 1
        // int[] nums7 = {2, 1};
        // System.out.println("Test 7: " + solution.findMin(nums7));    // 1
        // System.out.println("-----------------");

        // Minimum at the last index: only l moves (nums[m] >= nums[l] every pass)
        int[] nums8 = {2, 3, 4, 5, 1};
        System.out.println("Test 8: " + solution.findMin(nums8));    // 1
        System.out.println("-----------------");

        // // Minimum at index 1: r moves first, then l moves twice
        // int[] nums9 = {5, 1, 2, 3, 4};
        // System.out.println("Test 9: " + solution.findMin(nums9));    // 1
        // System.out.println("-----------------");

        // // One value: l == r, one pass through m, then l > r
        // int[] nums10 = {1};
        // System.out.println("Test 10: " + solution.findMin(nums10));    // 1
        // System.out.println("-----------------");

        // // Two sorted values: breaks on the first check
        // int[] nums11 = {1, 2};
        // System.out.println("Test 11: " + solution.findMin(nums11));    // 1
        // System.out.println("-----------------");

        // // Longer input: 10 values, several passes
        // int[] nums12 = {6, 7, 8, 9, 10, 1, 2, 3, 4, 5};
        // System.out.println("Test 12: " + solution.findMin(nums12));    // 1
        // System.out.println("-----------------");
    }
}
