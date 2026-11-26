// Run: java Lc238_ProductOfArrayExceptSelf.java

import java.util.*;

public class Lc238_ProductOfArrayExceptSelf {

    static class Solution {

        // Classic pattern: Prefix Products + Suffix (Postfix) Products,
        // a two-pass version of the Prefix Sum idea that uses multiplication instead of addition.
        //
        // Main idea:
        //   answer[i] = (product of everything LEFT of i) * (product of everything RIGHT of i)
        //
        // Pass 1 (left -> right): res[i] stores the product of everything to the LEFT of i.
        // Pass 2 (right -> left): res[i] is multiplied by the product of everything to the RIGHT of i.
        //
        // Why it fits this problem:
        //   - We are not allowed to use division, and division would also break when nums has a 0.
        //   - Every answer is just "left part * right part", and running products build those
        //     parts in one sweep each.
        //   - Time O(n), extra space O(1) (the output array res does not count).
        public int[] productExceptSelf(int[] nums) {
            // res starts as all 1s (like Python's [1] * len(nums)).
            // Java note: new int[n] is filled with 0s by default, so we fill it with 1 explicitly.
            int[] res = new int[nums.length];
            Arrays.fill(res, 1);

            System.out.println("nums = " + Arrays.toString(nums));

            // ---------- Pass 1: prefix products (left -> right) ----------
            // prefix = product of all numbers strictly to the LEFT of index i.
            // It starts at 1 because nothing is to the left of index 0
            // (1 is the "neutral" value for multiplication).
            // Java note: int is safe here because LeetCode guarantees that every prefix
            // and suffix product fits in a 32-bit integer.
            int prefix = 1;
            System.out.println("Pass 1 (prefix, left -> right):");
            for (int i = 0; i < nums.length; i++) {
                // Save the product of everything before index i
                res[i] = prefix;
                System.out.print("  i=" + i + " (nums[i]=" + nums[i] + ")"
                        + " | res[" + i + "] = prefix = " + prefix);

                // Include nums[i] so the NEXT index sees it as part of its left side
                prefix *= nums[i];
                System.out.println(" | prefix becomes " + prefix
                        + " | res = " + Arrays.toString(res));
            }

            // ---------- Pass 2: postfix products (right -> left) ----------
            // postfix = product of all numbers strictly to the RIGHT of index i.
            // It starts at 1 because nothing is to the right of the last index.
            int postfix = 1;
            System.out.println("Pass 2 (postfix, right -> left):");
            for (int i = nums.length - 1; i >= 0; i--) {
                // res[i] already holds the LEFT product; multiply in the RIGHT product.
                // After this line, res[i] = left product * right product = final answer for i.
                System.out.print("  i=" + i + " (nums[i]=" + nums[i] + ")"
                        + " | res[" + i + "] = " + res[i] + " * postfix " + postfix);
                res[i] *= postfix;
                System.out.print(" = " + res[i]);

                // Include nums[i] so the NEXT index (to the left) sees it as part of its right side
                postfix *= nums[i];
                System.out.println(" | postfix becomes " + postfix
                        + " | res = " + Arrays.toString(res));
            }

            return res;
        }
    }

    /*
    # Python Solution
    class Solution:
        def productExceptSelf(self, nums: List[int]) -> List[int]:
            res = [1] * len(nums)
            prefix = 1
            for i in range(len(nums)):
                res[i] = prefix
                prefix *= nums[i]

            postfix = 1
            for i in range(len(nums) - 1, -1, -1):
                res[i] *= postfix
                postfix *= nums[i]
            return res
    */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] nums1 = {1, 2, 3, 4};
        System.out.println("Test 1: " + Arrays.toString(solution.productExceptSelf(nums1)));    // [24, 12, 8, 6]
        System.out.println("-----------------");

        // int[] nums2 = {-1, 1, 0, -3, 3};
        // System.out.println("Test 2: " + Arrays.toString(solution.productExceptSelf(nums2)));    // [0, 0, 9, 0, 0]
        // System.out.println("-----------------");

        // int[] nums3 = {2, 3};
        // System.out.println("Test 3: " + Arrays.toString(solution.productExceptSelf(nums3)));    // [3, 2]
        // System.out.println("-----------------");

        // int[] nums4 = {0, 0};
        // System.out.println("Test 4: " + Arrays.toString(solution.productExceptSelf(nums4)));    // [0, 0]
        // System.out.println("-----------------");

        // int[] nums5 = {5, -2, 4};
        // System.out.println("Test 5: " + Arrays.toString(solution.productExceptSelf(nums5)));    // [-8, 20, -10]
        // System.out.println("-----------------");
    }
}