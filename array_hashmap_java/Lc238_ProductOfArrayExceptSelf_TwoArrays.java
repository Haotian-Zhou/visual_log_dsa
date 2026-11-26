// Run: java Lc238_ProductOfArrayExceptSelf_TwoArrays.java

import java.util.*;

public class Lc238_ProductOfArrayExceptSelf_TwoArrays {

    static class Solution {

        // Classic pattern: Prefix Products + Suffix (Postfix) Products,
        // a version of the Prefix Sum idea that uses multiplication instead of addition.
        //
        // Main idea:
        //   answer[i] = (product of everything LEFT of i) * (product of everything RIGHT of i)
        //
        // This is the more intuitive version. It stores both parts in their own arrays:
        //   prefix[i]  = product of nums[0 .. i-1]      (everything LEFT of i)
        //   postfix[i] = product of nums[i+1 .. n-1]    (everything RIGHT of i)
        //   res[i]     = prefix[i] * postfix[i]
        //
        // Why it fits this problem:
        //   - Division is not allowed, and division would also break when nums contains a 0.
        //   - Each prefix value is built from the previous one, and each postfix value from
        //     the next one. Each array therefore takes one pass to fill.
        //
        // Complexity: Time O(n), extra space O(n) for the prefix and postfix arrays.
        // (The optimized version drops both extra arrays. It builds the prefix values
        //  directly inside res and keeps the postfix as a single running number.
        //  That brings extra space down to O(1).)
        public int[] productExceptSelf(int[] nums) {
            int n = nums.length;

            // Both helper arrays start as all 1s (like Python's [1] * n).
            // 1 is the "neutral" value for multiplication: an empty product equals 1.
            // Java note: new int[n] is filled with 0s by default, so we fill with 1 explicitly.
            int[] prefix = new int[n];
            int[] postfix = new int[n];
            Arrays.fill(prefix, 1);
            Arrays.fill(postfix, 1);

            // Every res[i] is overwritten in step 3, so its starting value does not matter.
            int[] res = new int[n];

            System.out.println("nums = " + Arrays.toString(nums));

            // ---------- Step 1: build prefix (left -> right) ----------
            // prefix[0] stays 1 because nothing is to the left of index 0.
            // Each new prefix value = previous prefix value * the number just before i.
            // Java note: int is safe here because LeetCode guarantees that every prefix
            // and suffix product fits in a 32-bit integer.
            System.out.println("Step 1: build prefix (left -> right), prefix[0] = 1");
            for (int i = 1; i < n; i++) {
                prefix[i] = prefix[i - 1] * nums[i - 1];
                System.out.println("  i=" + i
                        + " | prefix[" + i + "] = prefix[" + (i - 1) + "] * nums[" + (i - 1) + "]"
                        + " = " + prefix[i - 1] + " * " + nums[i - 1] + " = " + prefix[i]
                        + " | prefix = " + Arrays.toString(prefix));
            }

            // ---------- Step 2: build postfix (right -> left) ----------
            // postfix[n-1] stays 1 because nothing is to the right of the last index.
            // Each new postfix value = next postfix value * the number just after i.
            System.out.println("Step 2: build postfix (right -> left), postfix[" + (n - 1) + "] = 1");
            for (int i = n - 2; i >= 0; i--) {
                postfix[i] = postfix[i + 1] * nums[i + 1];
                System.out.println("  i=" + i
                        + " | postfix[" + i + "] = postfix[" + (i + 1) + "] * nums[" + (i + 1) + "]"
                        + " = " + postfix[i + 1] + " * " + nums[i + 1] + " = " + postfix[i]
                        + " | postfix = " + Arrays.toString(postfix));
            }

            System.out.println("  prefix  = " + Arrays.toString(prefix) + "   (product of everything LEFT of i)");
            System.out.println("  postfix = " + Arrays.toString(postfix) + "   (product of everything RIGHT of i)");

            // ---------- Step 3: combine ----------
            // The product of everything except nums[i] = left side * right side.
            System.out.println("Step 3: res[i] = prefix[i] * postfix[i]");
            for (int i = 0; i < n; i++) {
                res[i] = prefix[i] * postfix[i];
                System.out.println("  i=" + i
                        + " | res[" + i + "] = " + prefix[i] + " * " + postfix[i] + " = " + res[i]
                        + " | res = " + Arrays.toString(res));
            }

            return res;
        }
    }

    /*
    # Python Solution
    class Solution:
        def productExceptSelf(self, nums: List[int]) -> List[int]:
            n = len(nums)
            prefix = [1] * n
            postfix = [1] * n
            res = [0] * n

            for i in range(1, n):
                prefix[i] = prefix[i - 1] * nums[i - 1]

            for i in range(n - 2, -1, -1):
                postfix[i] = postfix[i + 1] * nums[i + 1]

            for i in range(n):
                res[i] = prefix[i] * postfix[i]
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