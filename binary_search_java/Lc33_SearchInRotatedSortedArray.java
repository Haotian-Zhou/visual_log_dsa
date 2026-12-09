// Run: java Lc33_SearchInRotatedSortedArray.java

import java.util.*;

public class Lc33_SearchInRotatedSortedArray {

    // Print-only helper: shows each value with its index, e.g. [0]=4  [1]=5  [2]=6,
    // so pointers such as l, r and mid can be read off directly.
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

    // Print-only helper: names one entry of nums with its value, e.g. nums[2] = 6.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String numsAt(int index, int value) {
        return "nums[" + index + "] = " + value;
    }

    // LeetCode 33. Search in Rotated Sorted Array
    // nums is a sorted array of unique values that was rotated (e.g. [0,1,2,4,5,6,7] -> [4,5,6,7,0,1,2]).
    // Return the index of target in nums, or -1 if it is not there, in O(log n) time.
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
        //  - If the drop were between l and mid, nums[l] (before it) > nums[mid] (after it).
        //    So nums[l] <= nums[mid] means no drop in nums[l..mid]: that half is sorted.
        //  - An array that is not rotated has no drop.
        // ================================================================================

        // Classic algorithm: Binary Search on a rotated sorted array.
        // Main idea: a rotated array is two sorted parts, e.g. [4, 5, 6, 7 | 0, 1, 2], with one "drop"
        // between them. Cutting the window nums[l..r] at mid gives two halves, nums[l..mid] and
        // nums[mid..r]. The drop can be in only one of them, so the other half is plain sorted.
        // Each pass:
        //  - target == nums[mid]: found -> return mid.
        //  - Find the sorted half: nums[l] <= nums[mid] means nums[l..mid] has no drop (sorted);
        //    otherwise the drop is between l and mid, so nums[mid..r] is the sorted half.
        //  - On a sorted half, one range check tells whether target can be in it:
        //    target is in nums[l..mid] only if nums[l] <= target < nums[mid],
        //    target is in nums[mid..r] only if nums[mid] < target <= nums[r].
        //    If it can be there, search that half; if not, search the other half.
        // Why it works: each pass throws away half of the window, like a normal binary search.
        // The only extra work is finding which half is sorted, so the range check can be trusted.
        // Time: O(log n): each pass halves the window nums[l..r].
        // Space: O(1): only l, r and mid are stored.
        public int search(int[] nums, int target) {
            // Print-only: index-labelled view of nums, so l, r and mid can be read off directly
            String numsWithIndex = indexedView(nums);
            System.out.println("Input: nums = " + Arrays.toString(nums) + ", target = " + target);
            System.out.println("       " + numsWithIndex);

            // Initialize the left and right pointers for binary search.
            // Python: l, r = 0, len(nums) - 1
            int l = 0;
            int r = nums.length - 1;
            System.out.println("int l = 0, r = nums.length - 1");
            System.out.println("  l = " + l + ", r = " + r + " -> the window is the whole array");

            // Continue searching while there is a valid search range.
            while (l <= r) {
                System.out.println("\n=== l = " + l + ", r = " + r + " ===");
                System.out.println("  " + numsWithIndex);
                System.out.println("  window nums[l..r] = " + Arrays.toString(Arrays.copyOfRange(nums, l, r + 1))
                        + ", target = " + target);

                // Find the middle index.
                // Python: mid = (l + r) // 2
                // Java note: l + r can go past Integer.MAX_VALUE (about 2.1 billion) in Java when both
                // are large, and the sum wraps around to a negative number. l + (r - l) / 2 never adds
                // two big numbers, so it cannot overflow. Here nums.length <= 5000, so l + r would fit,
                // but the safe form is the habit. Another common safe form: (l + r) >>> 1.
                // Java note: it gives the same mid as Python's (l + r) // 2: r - l is never negative
                // inside the loop, so Java's / rounds down here just like Python's //.
                int mid = l + (r - l) / 2;
                System.out.println("int mid = l + (r - l) / 2");
                System.out.println("  " + l + " + (" + r + " - " + l + ") / 2 = " + l + " + " + (r - l)
                        + " / 2 = " + l + " + " + ((r - l) / 2) + " = " + mid + " -> " + numsAt(mid, nums[mid]));

                // If the target is found, return its index immediately.
                if (target == nums[mid]) {
                    System.out.println("target == nums[mid]");
                    System.out.println("  target = " + target + " == " + numsAt(mid, nums[mid]) + " -> found");
                    System.out.println("return mid");
                    System.out.println("\nFinal result: " + mid + " (index of target = " + target + ")");
                    return mid;
                } else {
                    // Print-only: explain why the search goes on
                    System.out.println("target != nums[mid]");
                    System.out.println("  target = " + target + " != " + numsAt(mid, nums[mid])
                            + " -> keep searching");
                }

                // -------------------------
                // Left sorted portion
                // -------------------------
                // If the left half is sorted...
                // <= (not <) matters when l == mid (a window of one or two values, like [3, 1]):
                //  - nums[l] == nums[mid] always means l == mid: all values in nums are unique (LeetCode
                //    constraint), so two different indexes can never hold the same value.
                //  - The left half nums[l..mid] is then just nums[mid], which was already checked
                //    (target != nums[mid]), so target > nums[mid] || target < nums[l] below is always
                //    true and l = mid + 1 moves on to nums[r], the only value not checked yet.
                //  - With < instead, [3, 1] with target 1 would go to the else below, treat
                //    nums[mid..r] = [3, 1] as sorted, see target < nums[mid] (1 < 3), do r = mid - 1 = -1
                //    and return -1 (wrong: 1 is at index 1).
                if (nums[l] <= nums[mid]) {
                    System.out.println("nums[l] <= nums[mid]");
                    if (l == mid) {
                        System.out.println("  l == mid -> " + numsAt(l, nums[l]) + " == " + numsAt(mid, nums[mid])
                                + " -> left half nums[l..mid] = [" + nums[l] + "] is one value, sorted by itself");
                    } else {
                        System.out.println("  " + numsAt(l, nums[l]) + " < " + numsAt(mid, nums[mid])
                                + " -> no drop between l and mid -> left half nums[l..mid] = "
                                + Arrays.toString(Arrays.copyOfRange(nums, l, mid + 1)) + " is sorted");
                    }

                    // If the target is NOT inside the sorted left half,
                    // search the right half.
                    // target > nums[mid] uses > (not >=) because target == nums[mid] already returned above.
                    // Original-code quirk: the check is written as "target is NOT in the left half". This is
                    // the same test as the usual one, flipped: !(nums[l] <= target && target < nums[mid]).
                    // Usual interview form (check that target IS in the sorted half):
                    //     if (nums[l] <= target && target < nums[mid]) {
                    //         r = mid - 1;
                    //     } else {
                    //         l = mid + 1;
                    //     }
                    if (target > nums[mid] || target < nums[l]) {
                        System.out.println("target > nums[mid] || target < nums[l]");
                        if (target > nums[mid]) {
                            System.out.println("  target = " + target + " > " + numsAt(mid, nums[mid])
                                    + " -> bigger than every value in the sorted left half -> search the right half");
                        } else {
                            System.out.println("  target = " + target + " < " + numsAt(l, nums[l])
                                    + " -> smaller than every value in the sorted left half"
                                    + " -> if it is in the window, it is after the drop -> search the right half");
                        }
                        // Print-only: l before the move, to show before -> after
                        int prevL = l;
                        l = mid + 1;
                        System.out.println("l = mid + 1");
                        System.out.println("  l: " + prevL + " -> " + l + ", r = " + r);
                    } else {
                        // Otherwise, continue searching in the left half.
                        System.out.println("!(target > nums[mid] || target < nums[l])");
                        System.out.println("  " + numsAt(l, nums[l]) + " <= target = " + target + " < "
                                + numsAt(mid, nums[mid]) + " -> target is inside the sorted left half"
                                + " -> search the left half");
                        // Print-only: r before the move, to show before -> after
                        int prevR = r;
                        r = mid - 1;
                        System.out.println("r = mid - 1");
                        System.out.println("  r: " + prevR + " -> " + r + ", l = " + l);
                    }

                // -------------------------
                // Right sorted portion
                // -------------------------
                // Otherwise nums[l] > nums[mid]: the drop is between l and mid,
                // so the right half nums[mid..r] is the sorted one.
                } else {
                    System.out.println("nums[l] > nums[mid]");
                    System.out.println("  " + numsAt(l, nums[l]) + " > " + numsAt(mid, nums[mid])
                            + " -> the drop is between l and mid -> right half nums[mid..r] = "
                            + Arrays.toString(Arrays.copyOfRange(nums, mid, r + 1)) + " is sorted");

                    // If the target is NOT inside the sorted right half,
                    // search the left half.
                    // target < nums[mid] uses < (not <=) because target == nums[mid] already returned above.
                    // Original-code quirk: the check is written as "target is NOT in the right half". This is
                    // the same test as the usual one, flipped: !(nums[mid] < target && target <= nums[r]).
                    // Usual interview form (check that target IS in the sorted half):
                    //     if (nums[mid] < target && target <= nums[r]) {
                    //         l = mid + 1;
                    //     } else {
                    //         r = mid - 1;
                    //     }
                    if (target < nums[mid] || target > nums[r]) {
                        System.out.println("target < nums[mid] || target > nums[r]");
                        if (target < nums[mid]) {
                            System.out.println("  target = " + target + " < " + numsAt(mid, nums[mid])
                                    + " -> smaller than every value in the sorted right half -> search the left half");
                        } else {
                            System.out.println("  target = " + target + " > " + numsAt(r, nums[r])
                                    + " -> bigger than every value in the sorted right half"
                                    + " -> if it is in the window, it is before the drop -> search the left half");
                        }
                        // Print-only: r before the move, to show before -> after
                        int prevR = r;
                        r = mid - 1;
                        System.out.println("r = mid - 1");
                        System.out.println("  r: " + prevR + " -> " + r + ", l = " + l);
                    } else {
                        // Otherwise, continue searching in the right half.
                        System.out.println("!(target < nums[mid] || target > nums[r])");
                        System.out.println("  " + numsAt(mid, nums[mid]) + " < target = " + target + " <= "
                                + numsAt(r, nums[r]) + " -> target is inside the sorted right half"
                                + " -> search the right half");
                        // Print-only: l before the move, to show before -> after
                        int prevL = l;
                        l = mid + 1;
                        System.out.println("l = mid + 1");
                        System.out.println("  l: " + prevL + " -> " + l + ", r = " + r);
                    }
                }

                System.out.println("End of this pass: l = " + l + ", r = " + r);
            }

            // Print-only: explain why the while loop ended
            System.out.println("\nl > r");
            System.out.println("  l = " + l + ", r = " + r + " -> the pointers crossed -> the window is empty"
                    + " -> target = " + target + " is not in nums");

            // Target was not found.
            System.out.println("return -1");
            System.out.println("\nFinal result: -1 (target = " + target + " not found)");
            return -1;
        }
    }

    /*
    // Java Solution
    class Solution {
        public int search(int[] nums, int target) {
            int l = 0;
            int r = nums.length - 1;

            while (l <= r) {
                int mid = l + (r - l) / 2;

                if (target == nums[mid]) {
                    return mid;
                }

                if (nums[l] <= nums[mid]) {
                    if (target > nums[mid] || target < nums[l]) {
                        l = mid + 1;
                    } else {
                        r = mid - 1;
                    }
                } else {
                    if (target < nums[mid] || target > nums[r]) {
                        r = mid - 1;
                    } else {
                        l = mid + 1;
                    }
                }
            }
            return -1;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def search(self, nums: List[int], target: int) -> int:
            l, r = 0, len(nums) - 1

            while l <= r:
                mid = (l + r) // 2

                if target == nums[mid]:
                    return mid

                if nums[l] <= nums[mid]:
                    if target > nums[mid] or target < nums[l]:
                        l = mid + 1
                    else:
                        r = mid - 1

                else:
                    if target < nums[mid] or target > nums[r]:
                        r = mid - 1
                    else:
                        l = mid + 1

            return -1
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 10, 5 (the rare "target outside the sorted half" moves), 6, 7, 8, 1, 2, 3, 4, 9, 13, 14, 15, 11, 12, 16, 17 <<<

        // Test 1 hits every branch one search can reach (a search ends only one way, and only has
        // about log2(n) passes): nums[l] <= nums[mid] with l < mid (mid = 2) and with l == mid (mid = 3),
        // target > nums[mid] (10 > 9), target < nums[l] (10 < 11), nums[l] > nums[mid] (11 > 1),
        // target > nums[r] (10 > 3), and the loop ending on l > r.
        // Not reached here: target == nums[mid] (Tests 2, 6-15), the left-half search r = mid - 1
        // (Tests 2, 15), target < nums[mid] in the right half (Test 9) and the right-half search
        // l = mid + 1 (Tests 10, 15).
        int[] nums1 = {5, 7, 9, 11, 1, 3};
        System.out.println("Test 1: " + solution.search(nums1, 10));    // -1
        System.out.println("-----------------");

        // // LeetCode example 1: target found in the right part (after the drop)
        // int[] nums2 = {4, 5, 6, 7, 0, 1, 2};
        // System.out.println("Test 2: " + solution.search(nums2, 0));    // 4
        // System.out.println("-----------------");

        // // LeetCode example 2: target not present
        // int[] nums3 = {4, 5, 6, 7, 0, 1, 2};
        // System.out.println("Test 3: " + solution.search(nums3, 3));    // -1
        // System.out.println("-----------------");

        // // LeetCode example 3: one value, target not found
        // int[] nums4 = {1};
        // System.out.println("Test 4: " + solution.search(nums4, 0));    // -1
        // System.out.println("-----------------");

        // Rare branches:
        // - target < nums[l] in the sorted left half -> l = mid + 1 (Tests 5, 6, 8): target is SMALLER
        //   than nums[l], yet the search goes RIGHT. This only makes sense in a rotated array: every
        //   value of the sorted left half is >= nums[l], so a smaller target can only be after the drop.
        //   In a plain sorted array this never happens (nothing in the window is smaller than nums[l]).
        // - target > nums[r] in the sorted right half -> r = mid - 1 (Tests 5, 7): target is BIGGER
        //   than nums[r], yet the search goes LEFT, for the same reason the other way round.
        // - nums[l] <= nums[mid] with l == mid (Tests 5, 6): only in a window of one or two values,
        //   where nums[l] == nums[mid]. The <= sends it to the left-half branch, which always moves
        //   right. With <, [3, 1] with target 1 would return -1.

        // // Best test to start with: 3 values, all three rare moves in one search. mid = 1: nums[0] = 5 >
        // // nums[1] = 1 -> right half [1, 3] is sorted, target = 4 > nums[2] = 3 -> go LEFT (r = 0);
        // // then l == mid = 0: target = 4 < nums[0] = 5 -> go RIGHT (l = 1) -> l > r -> -1.
        // int[] nums5 = {5, 1, 3};
        // System.out.println("Test 5: " + solution.search(nums5, 4));    // -1
        // System.out.println("-----------------");

        // // At l = mid = 0 (window [3, 1]): nums[l] <= nums[mid] holds only because 3 == 3;
        // // target = 1 < nums[0] = 3 -> l = 1, then nums[1] = 1 is found
        // int[] nums6 = {3, 1};
        // System.out.println("Test 6: " + solution.search(nums6, 1));    // 1
        // System.out.println("-----------------");

        // // At mid = 1: right half [1, 3] is sorted, target = 5 > nums[2] = 3 -> r = 0, then nums[0] = 5 is found
        // int[] nums7 = {5, 1, 3};
        // System.out.println("Test 7: " + solution.search(nums7, 5));    // 0
        // System.out.println("-----------------");

        // // At mid = 1: left half [3, 5] is sorted, target = 1 < nums[0] = 3 -> l = 2, then nums[2] = 1 is found
        // int[] nums8 = {3, 5, 1};
        // System.out.println("Test 8: " + solution.search(nums8, 1));    // 2
        // System.out.println("-----------------");

        // // Right half sorted and target smaller than nums[mid] -> search left (target < nums[mid])
        // int[] nums9 = {9, 1, 3, 5, 7};
        // System.out.println("Test 9: " + solution.search(nums9, 1));    // 1
        // System.out.println("-----------------");

        // // Smallest test with a normal move: right half [1, 3] is sorted and holds target -> l = mid + 1
        // int[] nums10 = {5, 1, 3};
        // System.out.println("Test 10: " + solution.search(nums10, 3));    // 2
        // System.out.println("-----------------");

        // // One value, target found on the first mid
        // int[] nums11 = {1};
        // System.out.println("Test 11: " + solution.search(nums11, 1));    // 0
        // System.out.println("-----------------");

        // // Two values, target found on the first mid
        // int[] nums12 = {3, 1};
        // System.out.println("Test 12: " + solution.search(nums12, 3));    // 0
        // System.out.println("-----------------");

        // // Not rotated: l == mid = 0, target = 3 > nums[0] = 1 -> l = 1, then found
        // int[] nums13 = {1, 3};
        // System.out.println("Test 13: " + solution.search(nums13, 3));    // 1
        // System.out.println("-----------------");

        // // Target before the drop: right half sorted, target = 8 > nums[r] -> left, then target > nums[mid] -> right, then found
        // int[] nums14 = {6, 7, 8, 1, 2, 3, 4, 5};
        // System.out.println("Test 14: " + solution.search(nums14, 8));    // 2
        // System.out.println("-----------------");

        // // Target after the drop: right half sorted and holds target -> right, then left, then found
        // int[] nums15 = {6, 7, 8, 1, 2, 3, 4, 5};
        // System.out.println("Test 15: " + solution.search(nums15, 2));    // 4
        // System.out.println("-----------------");

        // // Outside LeetCode's constraints (nums.length >= 1): empty array, r = -1, the loop never runs
        // int[] nums16 = {};
        // System.out.println("Test 16: " + solution.search(nums16, 1));    // -1
        // System.out.println("-----------------");

        // // Longer input: 14 values, 4 passes (left half sorted -> right, right half sorted -> right, left half sorted -> left, found)
        // int[] nums17 = {6, 7, 8, 9, 10, 11, 12, 13, 0, 1, 2, 3, 4, 5};
        // System.out.println("Test 17: " + solution.search(nums17, 3));    // 11
        // System.out.println("-----------------");
    }
}
