// Run: java Lc704_BinarySearch.java

import java.util.*;

public class Lc704_BinarySearch {

    // Print-only helper: shows each value with its index, e.g. [0]=-1  [1]=0  [2]=3,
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

    // LeetCode 704. Binary Search
    // Return the index of target in the sorted array nums, or -1 if target is not there.
    static class Solution {

        // Classic algorithm: Binary Search.
        // Main idea: nums[l..r] is the part of the array where target can still be. Look at the
        // middle value nums[m]:
        //  - nums[m] > target: target can only be left of m, so drop m and everything right of it.
        //  - nums[m] < target: target can only be right of m, so drop m and everything left of it.
        //  - nums[m] == target: found it.
        // Why it works: nums is sorted, so one comparison with the middle value tells which half
        // cannot hold target. Each step halves the search range. When l passes r, the range is
        // empty and target is not in nums.
        // Time: O(log n): the range halves every pass, so there are at most about log2(n) + 1 passes.
        // Space: O(1): only l, r and m are stored.
        public int search(int[] nums, int target) {
            // Print-only: index-labelled view so l, r and m can be read off directly
            String numsWithIndex = indexedView(nums);
            System.out.println("Input: nums = " + Arrays.toString(nums) + ", target = " + target);
            System.out.println("nums with index: " + numsWithIndex);

            // The search range starts as the whole array.
            // Python: l, r = 0, len(nums) - 1
            int l = 0;
            int r = nums.length - 1;
            System.out.println("int l = 0, int r = nums.length - 1");
            System.out.println("  search range is the whole array: l = " + l + ", r = " + r);

            // l <= r means the range nums[l..r] still has at least one value to check.
            while (l <= r) {
                System.out.println("\n=== l = " + l + " (nums[l] = " + nums[l] + "), r = " + r
                        + " (nums[r] = " + nums[r] + ") ===");
                System.out.println("nums with index: " + numsWithIndex);
                // Python: nums[l:r + 1]
                // Java note: Arrays.copyOfRange(nums, l, r + 1) copies indexes l..r, like Python's slice.
                System.out.println("  search range nums[" + l + ".." + r + "] = "
                        + Arrays.toString(Arrays.copyOfRange(nums, l, r + 1)));

                // (l + r) / 2 can lead to overflow
                // Python: m = l + (r - l) // 2
                // Java note: the overflow is real in Java, not in Python: Python ints never overflow,
                // but in Java l + r can go past Integer.MAX_VALUE (about 2.1 billion) when both are
                // large. l + (r - l) / 2 never adds two big numbers, so it is safe. Here nums has at
                // most 10^4 values, so l + r would fit, but this form is the safe habit.
                // Another common safe form: (l + r) >>> 1 (unsigned shift).
                // Java note: Python's // rounds down and Java's / rounds toward zero. r - l is never
                // negative here, so both give the same m.
                // No extra parentheses needed: / runs before + (like in math), so l + (r - l) / 2
                // already means l + ((r - l) / 2): first r - l, then / 2 (rounding down), then + l.
                // Python's // also runs before +, so the Python line needs none either.
                int m = l + (r - l) / 2;
                System.out.println("int m = l + (r - l) / 2");
                System.out.println("  " + l + " + (" + r + " - " + l + ") / 2 = " + l + " + " + (r - l) + " / 2 = "
                        + l + " + " + ((r - l) / 2) + " = " + m + " -> nums[m] = " + nums[m]);

                if (nums[m] > target) {
                    System.out.println("nums[m] > target");
                    System.out.println("  nums[" + m + "] = " + nums[m] + " > " + target
                            + " -> target can only be left of m -> drop m and everything right of it");
                    // Print-only: r before the move, to show before -> after
                    int prevR = r;
                    r = m - 1;
                    System.out.println("r = m - 1");
                    System.out.println("  r: " + prevR + " -> " + r + ", l = " + l);
                } else if (nums[m] < target) {
                    System.out.println("nums[m] < target");
                    System.out.println("  nums[" + m + "] = " + nums[m] + " < " + target
                            + " -> target can only be right of m -> drop m and everything left of it");
                    // Print-only: l before the move, to show before -> after
                    int prevL = l;
                    l = m + 1;
                    System.out.println("l = m + 1");
                    System.out.println("  l: " + prevL + " -> " + l + ", r = " + r);
                } else {
                    System.out.println("nums[m] == target");
                    System.out.println("  nums[" + m + "] = " + nums[m] + " == " + target + " -> found target at index " + m);
                    System.out.println("return m");
                    System.out.println("\nFinal result: " + m + " (index of target " + target + " in nums)");
                    return m;
                }

                // Python: nums[l:r + 1]
                System.out.println("End of this pass: l = " + l + ", r = " + r + ", search range = "
                        + Arrays.toString(Arrays.copyOfRange(nums, l, r + 1)));
            }

            // Print-only: explain why the while loop ended
            System.out.println("\nl > r");
            System.out.println("  l = " + l + ", r = " + r + " -> the pointers crossed -> the search range is empty"
                    + " -> target " + target + " is not in nums");

            System.out.println("\nFinal result: -1 (target " + target + " is not in nums)");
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
                int m = l + (r - l) / 2;

                if (nums[m] > target) {
                    r = m - 1;
                } else if (nums[m] < target) {
                    l = m + 1;
                } else {
                    return m;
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
                m = l + (r - l) // 2

                if nums[m] > target:
                    r = m - 1
                elif nums[m] < target:
                    l = m + 1
                else:
                    return m
            return -1
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 4 (pointers cross), 1, 2, 3, 9, 10, 7, 8, 5, 6, 11 <<<

        // Test 1 hits: nums[m] < target (l = 0, r = 5, m = 2), nums[m] > target (l = 3, r = 5, m = 4),
        // and nums[m] == target (l = 3, r = 3, m = 3) -> return m.
        // Not reached here: the loop ending on l > r (return -1), which cannot happen in the same
        // run as finding target (see Test 4).
        int[] nums1 = {-1, 0, 3, 5, 9, 12};
        int target1 = 5;
        System.out.println("Test 1: " + solution.search(nums1, target1));    // 3
        System.out.println("-----------------");

        // // LeetCode example 1
        // int[] nums2 = {-1, 0, 3, 5, 9, 12};
        // int target2 = 9;
        // System.out.println("Test 2: " + solution.search(nums2, target2));    // 4
        // System.out.println("-----------------");

        // // LeetCode example 2: target is between two values, so it is never found
        // int[] nums3 = {-1, 0, 3, 5, 9, 12};
        // int target3 = 2;
        // System.out.println("Test 3: " + solution.search(nums3, target3));    // -1
        // System.out.println("-----------------");

        // // Best test to start with: the smallest input where the pointers cross. l moves right
        // // (m = 0, 1 < 2), then r moves left (m = 1, 3 > 2), and the loop ends on l > r (l = 1, r = 0).
        // int[] nums4 = {1, 3};
        // int target4 = 2;
        // System.out.println("Test 4: " + solution.search(nums4, target4));    // -1
        // System.out.println("-----------------");

        // // Single value, found on the first pass
        // int[] nums5 = {5};
        // int target5 = 5;
        // System.out.println("Test 5: " + solution.search(nums5, target5));    // 0
        // System.out.println("-----------------");

        // // Single value, not found: r = m - 1 makes r = -1, so l > r right away
        // int[] nums6 = {5};
        // int target6 = -5;
        // System.out.println("Test 6: " + solution.search(nums6, target6));    // -1
        // System.out.println("-----------------");

        // // Target smaller than every value: only r moves, until r = -1
        // int[] nums7 = {-1, 0, 3, 5, 9, 12};
        // int target7 = -10;
        // System.out.println("Test 7: " + solution.search(nums7, target7));    // -1
        // System.out.println("-----------------");

        // // Target larger than every value: only l moves, until l = nums.length
        // int[] nums8 = {-1, 0, 3, 5, 9, 12};
        // int target8 = 13;
        // System.out.println("Test 8: " + solution.search(nums8, target8));    // -1
        // System.out.println("-----------------");

        // // Target is the first value: found after r moves left once (m = 2, then m = 0)
        // int[] nums9 = {-1, 0, 3, 5, 9, 12};
        // int target9 = -1;
        // System.out.println("Test 9: " + solution.search(nums9, target9));    // 0
        // System.out.println("-----------------");

        // // Target is the last value: found after l moves right twice
        // int[] nums10 = {-1, 0, 3, 5, 9, 12};
        // int target10 = 12;
        // System.out.println("Test 10: " + solution.search(nums10, target10));    // 5
        // System.out.println("-----------------");

        // // Longer input: 15 values, target at the end, found on the 4th pass (log2(15) is about 3.9)
        // int[] nums11 = {1, 4, 7, 10, 13, 16, 19, 22, 25, 28, 31, 34, 37, 40, 43};
        // int target11 = 43;
        // System.out.println("Test 11: " + solution.search(nums11, target11));    // 14
        // System.out.println("-----------------");
    }
}
