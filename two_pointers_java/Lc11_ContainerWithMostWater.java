// Run: java Lc11_ContainerWithMostWater.java

import java.util.*;

public class Lc11_ContainerWithMostWater {

    // Print-only helper: shows each value with its index, e.g. [0]=1  [1]=8  [2]=6,
    // so pointers such as l and r can be read off directly.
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

    // LeetCode 11. Container With Most Water
    // Pick two lines in height so that, together with the x-axis, they hold the most water; return that area.
    static class Solution {

        // Classic pattern: Two Pointers (opposite ends) with a greedy move.
        // 1) Start with the widest container: l at the first line, r at the last line.
        // 2) The water level is set by the shorter of the two lines:
        //    area = width * shorter height = (r - l) * min(height[l], height[r]).
        // 3) Move the pointer at the shorter line one step inward.
        // Why it works: the shorter line is the limit. Every other container that keeps the
        // shorter line is narrower and still capped at that same height, so none of them can
        // beat the area we just measured. That line can never be part of a better answer,
        // so we drop it. Moving the taller line instead could never raise the cap.
        // Time: O(n): each pass moves l or r one step closer, so there are at most n - 1 passes.
        // Space: O(1): only l, r, area and res are stored.
        public int maxArea(int[] height) {
            // res holds the largest area found so far.
            int res = 0;

            System.out.println("Input height: " + Arrays.toString(height));

            // Print-only: show each height with its index, so l and r are easy to follow
            String heightWithIndex = indexedView(height);
            System.out.println("height by index: " + heightWithIndex);
            System.out.println("res (largest area so far) = " + res);

            // l starts at the first line, r at the last line: the widest possible container.
            // Python: l, r = 0, len(height) - 1
            // Java note: Java has no tuple assignment, so each pointer gets its own line.
            int l = 0;
            int r = height.length - 1;
            System.out.println("int l = 0");
            System.out.println("int r = height.length - 1");
            System.out.println("  start with the widest container: l at the first line, r at the last line");
            System.out.println("  l = " + l + ", r = " + r);

            while (l < r) {
                System.out.println("\n=== l = " + l + " (height[l] = " + height[l] + "), r = " + r
                        + " (height[r] = " + height[r] + ") ===");
                System.out.println("height by index: " + heightWithIndex);
                System.out.println("res (largest area so far) = " + res);

                // Width is the distance between the lines; the water can only rise
                // as high as the shorter line before it spills over.
                // Java note: Python's built-in min(a, b) / max(a, b) are Math.min / Math.max in Java.
                // Java note: width < 10^5 and height <= 10^4, so the area stays below 10^9 and fits in an int.
                int area = (r - l) * Math.min(height[l], height[r]);
                System.out.println("int area = (r - l) * Math.min(height[l], height[r])");
                System.out.println("  (" + r + " - " + l + ") * min(" + height[l] + ", " + height[r] + ") = "
                        + (r - l) + " * " + Math.min(height[l], height[r]) + " = " + area);

                // Print-only: res before this update, so the change can be shown
                int oldRes = res;

                // Keep the best area seen so far.
                res = Math.max(res, area);
                System.out.println("res = Math.max(res, area)");
                if (area > oldRes) {
                    // Print-only: explain why res changed
                    System.out.println("  area " + area + " beats the best so far (" + oldRes + ") -> new best");
                } else {
                    // Print-only: explain why res stayed the same
                    System.out.println("  area " + area + " is not bigger than the best so far (" + oldRes
                            + ") -> keep it");
                }
                System.out.println("  res: " + oldRes + " -> " + res);

                // Move the pointer at the shorter line: it cannot be part of a bigger container.
                if (height[l] < height[r]) {
                    System.out.println("height[l] < height[r]");
                    l++;
                    System.out.println("l++");
                    System.out.println("  left line (" + height[l - 1] + ") is shorter than right line ("
                            + height[r] + ") -> it limits the water -> drop it, move l right");
                    System.out.println("  l: " + (l - 1) + " -> " + l + ", r = " + r);
                } else {
                    // The original also moves r when the two lines are equal.
                    // That is still correct: with equal lines, any narrower container that keeps
                    // either one is capped at the same height, so neither line can do better
                    // with a different partner. Dropping either one is safe.
                    System.out.println("height[l] >= height[r]");
                    r--;
                    System.out.println("r--");
                    if (height[l] > height[r + 1]) {
                        // Print-only: the right line is strictly shorter
                        System.out.println("  right line (" + height[r + 1] + ") is shorter than left line ("
                                + height[l] + ") -> it limits the water -> drop it, move r left");
                    } else {
                        // Print-only: the two lines are the same height
                        System.out.println("  both lines are " + height[l]
                                + " -> tie, the code moves r (dropping either line is safe)");
                    }
                    System.out.println("  l = " + l + ", r: " + (r + 1) + " -> " + r);
                }

                System.out.println("res (largest area so far) = " + res);
            }

            // Print-only: the while (l < r) loop has ended
            System.out.println("\nl >= r");
            System.out.println("  pointers met (l = " + l + ", r = " + r
                    + ") -> no container left that could beat res");

            System.out.println("\nFinal result: " + res);
            System.out.println("  the largest amount of water any two lines can hold");
            return res;
        }
    }

    /*
    # Python Solution
    class Solution:
        def maxArea(self, height: List[int]) -> int:
            res = 0
            l, r = 0, len(height) - 1
            while l < r:
                area = (r - l) * min(height[l], height[r])
                res = max(res, area)
                if height[l] < height[r]:
                    l += 1
                else:
                    r -= 1
            return res
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        // Test 1 hits every branch: area beats res (new best), area does not beat res,
        // height[l] < height[r], height[l] > height[r], height[l] == height[r] (tie moves r),
        // and the while (l < r) loop ending when the pointers meet.
        int[] height1 = {1, 3, 2, 3};
        System.out.println("Test 1: " + solution.maxArea(height1));    // 6
        System.out.println("-----------------");

        // // LeetCode example 1
        // int[] height2 = {1, 8, 6, 2, 5, 4, 8, 3, 7};
        // System.out.println("Test 2: " + solution.maxArea(height2));    // 49
        // System.out.println("-----------------");

        // // LeetCode example 2: smallest allowed input, the loop runs once
        // int[] height3 = {1, 1};
        // System.out.println("Test 3: " + solution.maxArea(height3));    // 1
        // System.out.println("-----------------");

        // // The two tallest lines are at both ends: the first container is already the best
        // int[] height4 = {4, 3, 2, 1, 4};
        // System.out.println("Test 4: " + solution.maxArea(height4));    // 16
        // System.out.println("-----------------");

        // int[] height5 = {1, 2, 1};
        // System.out.println("Test 5: " + solution.maxArea(height5));    // 2
        // System.out.println("-----------------");

        // // Increasing heights: only l moves
        // int[] height6 = {1, 2, 3, 4, 5};
        // System.out.println("Test 6: " + solution.maxArea(height6));    // 6
        // System.out.println("-----------------");

        // // The best pair is two tall neighbours in the middle, found near the end
        // int[] height7 = {2, 3, 4, 5, 18, 17, 6};
        // System.out.println("Test 7: " + solution.maxArea(height7));    // 17
        // System.out.println("-----------------");

        // // All heights are 0: no water can be held
        // int[] height8 = {0, 0, 0};
        // System.out.println("Test 8: " + solution.maxArea(height8));    // 0
        // System.out.println("-----------------");

        // // Outside LeetCode's constraints (length >= 2), but the loop never runs and the code returns 0
        // int[] height9 = {5};
        // System.out.println("Test 9: " + solution.maxArea(height9));    // 0
        // System.out.println("-----------------");
    }
}
