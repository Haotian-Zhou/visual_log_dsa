// Run: java Lc3_LongestSubstringWithoutRepeatingCharacters.java

import java.util.*;

public class Lc3_LongestSubstringWithoutRepeatingCharacters {

    // Print-only helper: shows each character with its index, e.g. [0]=a  [1]=b  [2]=c,
    // so pointers such as l and r can be read off directly.
    // It does NOT take part in the solution logic; it only builds text to print.
    // (Same idea as the int[] indexedView, but for a String.)
    private static String indexedView(String s) {
        StringBuilder view = new StringBuilder();
        for (int k = 0; k < s.length(); k++) {
            if (k > 0) {
                view.append("  ");
            }
            view.append("[" + k + "]=" + s.charAt(k));
        }
        return view.toString();
    }

    // LeetCode 3. Longest Substring Without Repeating Characters
    // Return the length of the longest substring of s whose characters are all different.
    static class Solution {

        // Classic pattern: Sliding Window (variable size) + Hash Set.
        // Main idea: the window s[l..r] always holds characters with no repeats, and charSet
        // holds exactly the characters inside it. r grows the window one character at a time.
        // If s[r] is already in the window, l shrinks the window from the left (removing
        // characters from charSet) until the old copy of s[r] is gone. Then s[r] is added
        // and the window length r - l + 1 is compared with the best so far.
        // Why it works: for each r, l ends at the smallest index that keeps the window free of
        // repeats, so s[l..r] is the longest valid substring ending at r. Checking every r
        // checks every possible end of the answer.
        // Time: O(n): r visits each character once, and l only moves forward, so each
        // character is added to and removed from charSet at most once.
        // Space: O(min(n, k)), where k is the number of distinct characters: charSet only
        // holds the characters of the current window.
        public int lengthOfLongestSubstring(String s) {
            // Print-only: index-labelled view so l and r can be read off directly
            String sWithIndex = indexedView(s);
            System.out.println("Input string: \"" + s + "\"");
            System.out.println("s with index: " + sWithIndex);

            // Store the characters currently inside the sliding window.
            // A set makes it fast (O(1)) to check whether a character is already present.
            // Python: charSet = set()
            // Java note: collections hold objects, so the set holds Character, not char.
            // Java autoboxes s.charAt(r) (a char) into a Character when adding or checking.
            Set<Character> charSet = new HashSet<>();
            System.out.println("Set<Character> charSet = new HashSet<>()");
            System.out.println("  window is empty -> charSet: " + charSet);

            // 'l' is the left side of the sliding window.
            int l = 0;
            System.out.println("int l = 0");
            System.out.println("  window starts at index 0");

            // Store the length of the longest substring found so far.
            int res = 0;
            System.out.println("int res = 0");
            System.out.println("  no substring found yet");

            // 'r' moves from left to right through the string.
            // Python: for r in range(len(s)):
            for (int r = 0; r < s.length(); r++) {
                System.out.println("\n=== r = " + r + " (s[r] = '" + s.charAt(r) + "') ===");
                System.out.println("s with index: " + sWithIndex);
                // Python: s[l:r]  (the window before s[r] is added)
                System.out.println("  l = " + l + ", window before adding s[r] = \""
                        + s.substring(l, r) + "\", charSet: " + charSet + ", res = " + res);

                // If s[r] is already in the current window,
                // remove characters from the left until s[r] is no longer
                // in the window.
                // Python: while s[r] in charSet:
                while (charSet.contains(s.charAt(r))) {
                    System.out.println("--- l = " + l + " (s[l] = '" + s.charAt(l) + "'), r = " + r
                            + " (s[r] = '" + s.charAt(r) + "') ---");
                    System.out.println("charSet.contains(s.charAt(r))");
                    System.out.println("  '" + s.charAt(r) + "' is already in the window -> shrink from the left");

                    // Remove the leftmost character of the window.
                    // This may not be the duplicate itself: every character before the old
                    // copy of s[r] must leave too, because a window has no gaps.
                    charSet.remove(s.charAt(l));
                    System.out.println("charSet.remove(s.charAt(l))");
                    System.out.println("  removed '" + s.charAt(l) + "' (index " + l + ") from the window");
                    System.out.println("  charSet: " + charSet);

                    // Python: l += 1
                    l++;
                    System.out.println("l++");
                    System.out.println("  l: " + (l - 1) + " -> " + l + ", r = " + r);
                }

                // Print-only: explain why the while loop ended (or never started)
                System.out.println("!charSet.contains(s.charAt(r))");
                System.out.println("  '" + s.charAt(r) + "' is not in the window -> safe to add it");

                // Add the current character to the window.
                charSet.add(s.charAt(r));
                System.out.println("charSet.add(s.charAt(r))");
                System.out.println("  added '" + s.charAt(r) + "' (index " + r + ") to the window");
                System.out.println("  charSet: " + charSet);

                // The current window is from index l through index r.
                // Its length is r - l + 1.
                // Print-only: res before this step, to show before -> after
                int prevRes = res;
                // Python: res = max(res, r - l + 1)
                res = Math.max(res, r - l + 1);
                System.out.println("res = Math.max(res, r - l + 1)");
                System.out.println("  window = \"" + s.substring(l, r + 1) + "\", length = " + r + " - " + l
                        + " + 1 = " + (r - l + 1) + " -> max(" + prevRes + ", " + (r - l + 1) + ") = " + res);
                // Print-only: say whether the best length changed
                if (res > prevRes) {
                    System.out.println("  new longest window -> res: " + prevRes + " -> " + res);
                } else {
                    System.out.println("  not longer than the best so far -> res stays " + res);
                }

                // Python: s[l:r + 1]
                System.out.println("End of this pass: l = " + l + ", r = " + r + ", window = \""
                        + s.substring(l, r + 1) + "\", charSet: " + charSet + ", res = " + res);
            }

            // Print-only: explain why the for loop ended
            System.out.println("\nr >= s.length()");
            System.out.println("  every character has been the right end of the window once");

            // Return the length of the longest substring without repeating characters.
            System.out.println("\nFinal result: " + res + " (length of the longest substring with no repeated characters)");
            return res;
        }
    }

    /*
    # Python Solution
    class Solution:
        def lengthOfLongestSubstring(self, s: str):
            charSet = set()
            l = 0
            res = 0

            for r in range(len(s)):
                while s[r] in charSet:
                    charSet.remove(s[l])
                    l += 1
                charSet.add(s[r])
                res = max(res, r - l + 1)
            return res
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        // // Test 1 hits every branch: s[r] not in the window (r = 0..2), the while loop
        // // shrinking once (r = 3, 4, 5) and twice (r = 6, 7), a new longest window (r = 0..2),
        // // a window that is not longer (r = 3..7), and the for loop ending on r >= s.length().
        // String s1 = "abcabcbb";
        // System.out.println("Test 1: " + solution.lengthOfLongestSubstring(s1));    // 3
        // System.out.println("-----------------");

        // // All characters the same: the window never grows past 1
        // String s2 = "bbbbb";
        // System.out.println("Test 2: " + solution.lengthOfLongestSubstring(s2));    // 1
        // System.out.println("-----------------");

        // // The answer must be a substring, not a subsequence: "wke", not "pwke"
        // String s3 = "pwwkew";
        // System.out.println("Test 3: " + solution.lengthOfLongestSubstring(s3));    // 3
        // System.out.println("-----------------");

        // // Empty string: the for loop never runs
        // String s4 = "";
        // System.out.println("Test 4: " + solution.lengthOfLongestSubstring(s4));    // 0
        // System.out.println("-----------------");

        // // Single character
        // String s5 = "a";
        // System.out.println("Test 5: " + solution.lengthOfLongestSubstring(s5));    // 1
        // System.out.println("-----------------");

        // // l must move past the first 'd' only, not jump to r: answer is "vdf"
        // String s6 = "dvdf";
        // System.out.println("Test 6: " + solution.lengthOfLongestSubstring(s6));    // 3
        // System.out.println("-----------------");

        // String s7 = "abccde";
        // System.out.println("Test 7: " + solution.lengthOfLongestSubstring(s7));
        // System.out.println("-----------------");

        String s8 = "abac";
        System.out.println("Test 8: " + solution.lengthOfLongestSubstring(s8));
        System.out.println("-----------------");
    }
}
