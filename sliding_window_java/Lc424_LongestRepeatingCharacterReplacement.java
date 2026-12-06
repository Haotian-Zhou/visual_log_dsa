// Run: java Lc424_LongestRepeatingCharacterReplacement.java

import java.util.*;

public class Lc424_LongestRepeatingCharacterReplacement {

    // Print-only helper: shows each character with its index, e.g. [0]=A  [1]=B  [2]=A,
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

    // LeetCode 424. Longest Repeating Character Replacement
    // Return the length of the longest substring that can be made of one repeated
    // character by replacing at most k characters of s.
    static class Solution {

        // Classic pattern: Sliding Window (variable size) + Hash Map counting.
        //
        // ############################################################################
        // ###                                                                      ###
        // ###   >>>  THE WINDOW IS ALWAYS VALID  <<<                               ###
        // ###                                                                      ###
        // ###   Habit for every sliding-window problem:                            ###
        // ###     grow r -> WHILE (window invalid) shrink l -> record the answer   ###
        // ###   Use `while`, never `if`, so s[l..r] is a real answer when you      ###
        // ###   record it.                                                         ###
        // ###                                                                      ###
        // ############################################################################
        //
        // Main idea: the window s[l..r] is valid when
        //     window length - (count of its most frequent character) <= k,
        // because every character that is not the most frequent one must be replaced.
        // r grows the window one character at a time. While the window needs more than k
        // replacements, l shrinks it from the left until it is valid again. Then the window
        // length r - l + 1 is compared with the best so far.
        // Why it works: removing a character from the left never makes a window need more
        // replacements, so for each r, l ends at the smallest index that keeps s[l..r] valid.
        // That makes s[l..r] the longest valid window ending at r, and checking every r
        // checks every possible end of the answer.
        // Time: O(26 * n) = O(n): r and l each move across s at most once, and every check
        // of the while condition scans the map's values (at most 26 uppercase letters).
        // Space: O(26) = O(1): the map holds at most 26 keys.
        public int characterReplacement(String s, int k) {
            // Print-only: index-labelled view so l and r can be read off directly
            String sWithIndex = indexedView(s);
            System.out.println("Input string: \"" + s + "\", k = " + k);
            System.out.println("s with index: " + sWithIndex);

            // Store the frequency of each character in the current window.
            // Python: count = {}
            // Java note: collections hold objects, so the map uses Character and Integer, not
            // char and int. A HashMap prints its keys in hash order, not insertion order like
            // a Python dict; for letters that is usually alphabetical.
            Map<Character, Integer> count = new HashMap<>();
            System.out.println("Map<Character, Integer> count = new HashMap<>()");
            System.out.println("  window is empty -> count: " + count);

            // Keep track of the longest valid window found so far.
            int res = 0;
            System.out.println("int res = 0");
            System.out.println("  no window found yet");

            // Left side of our sliding window.
            int l = 0;
            System.out.println("int l = 0");
            System.out.println("  window starts at index 0");

            // Move the right side of the window from left to right.
            // Python: for r in range(len(s)):
            for (int r = 0; r < s.length(); r++) {
                System.out.println("\n=== r = " + r + " (s[r] = '" + s.charAt(r) + "') ===");
                System.out.println("s with index: " + sWithIndex);
                // Python: s[l:r]  (the window before s[r] is added)
                System.out.println("  l = " + l + ", window before adding s[r] = \""
                        + s.substring(l, r) + "\", count: " + count + ", res = " + res);

                // Add the current character to the frequency map.
                // Python: count[s[r]] = 1 + count.get(s[r], 0)
                // Java note: getOrDefault plays the role of Python's dict.get(key, default).
                // Same as count.merge(s.charAt(r), 1, Integer::sum).
                count.put(s.charAt(r), 1 + count.getOrDefault(s.charAt(r), 0));
                System.out.println("count.put(s.charAt(r), 1 + count.getOrDefault(s.charAt(r), 0))");
                System.out.println("  added '" + s.charAt(r) + "' (index " + r + ") to the window -> its count: "
                        + (count.get(s.charAt(r)) - 1) + " -> " + count.get(s.charAt(r)));
                System.out.println("  count: " + count);

                // The current window is s[l..r].
                //
                // Collections.max(count.values()) is the number of times the most
                // frequent character appears in the current window.
                //
                // Everything else would need to be replaced to make
                // the whole window consist of the same character.
                //
                // While that number of replacements is greater than k,
                // move the left pointer forward to shrink the window.
                //
                // ########################################################################
                // ###   >>>  THE WINDOW IS ALWAYS VALID  <<<                           ###
                // ###   `while` (not `if`) keeps shrinking until the window is valid   ###
                // ###   again, so after this loop s[l..r] is ALWAYS a valid window.    ###
                // ########################################################################
                //
                // Python: while (r - l + 1) - max(count.values()) > k:
                // Java note: Collections.max scans every value, like Python's max(). It throws
                // NoSuchElementException on an empty collection, but count always holds s[r] here.
                // It returns an Integer, which Java unboxes before the subtraction.
                while ((r - l + 1) - Collections.max(count.values()) > k) {
                    // Print-only: the largest count, so the condition can be shown with numbers
                    int maxCount = Collections.max(count.values());
                    System.out.println("--- l = " + l + " (s[l] = '" + s.charAt(l) + "'), r = " + r
                            + " (s[r] = '" + s.charAt(r) + "') ---");
                    System.out.println("(r - l + 1) - Collections.max(count.values()) > k");
                    System.out.println("  (" + r + " - " + l + " + 1) - " + maxCount + " = "
                            + ((r - l + 1) - maxCount) + " > " + k
                            + " -> too many replacements -> shrink from the left: drop s[l] = '"
                            + s.charAt(l) + "'");

                    // Python: count[s[l]] -= 1
                    // The key stays in the map with a smaller count (it may reach 0), as in the
                    // Python version; a count of 0 never wins Collections.max, so that is fine.
                    count.put(s.charAt(l), count.get(s.charAt(l)) - 1);
                    System.out.println("count.put(s.charAt(l), count.get(s.charAt(l)) - 1)");
                    System.out.println("  removed '" + s.charAt(l) + "' (index " + l + ") from the window -> its count: "
                            + (count.get(s.charAt(l)) + 1) + " -> " + count.get(s.charAt(l)));
                    System.out.println("  count: " + count);

                    // Python: l += 1
                    l++;
                    System.out.println("l++");
                    System.out.println("  l: " + (l - 1) + " -> " + l + ", r = " + r);
                }

                // Print-only: explain why the while loop ended (or never started)
                int maxCountAfter = Collections.max(count.values());
                System.out.println("(r - l + 1) - Collections.max(count.values()) <= k");
                System.out.println("  (" + r + " - " + l + " + 1) - " + maxCountAfter + " = "
                        + ((r - l + 1) - maxCountAfter) + " <= " + k
                        + " -> window \"" + s.substring(l, r + 1) + "\" is valid");

                // The current window length is r - l + 1.
                // Keep the largest valid window we have seen.
                // Print-only: res before this step, to show before -> after
                int prevRes = res;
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
                        + s.substring(l, r + 1) + "\", count: " + count + ", res = " + res);
            }

            // Print-only: explain why the for loop ended
            System.out.println("\nr >= s.length()");
            System.out.println("  every character has been the right end of the window once");

            System.out.println("\nFinal result: " + res
                    + " (length of the longest substring that becomes one repeated character with at most "
                    + k + " replacement(s))");
            return res;
        }
    }

    /*
    # Python Solution
    class Solution:
        def characterReplacement(self, s: str, k: int) -> int:
            count = {}
            res = 0
            l = 0

            for r in range(len(s)):
                count[s[r]] = 1 + count.get(s[r], 0)

                while (r - l + 1) - max(count.values()) > k:
                    count[s[l]] -= 1
                    l += 1

                res = max(res, r - l + 1)
            return res
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        // Test 1 hits: while loop not entered (r = 0..4), while loop running once (r = 5),
        // a new longest window (r = 0..4), a window that is not longer (r = 5), and the for
        // loop ending on r >= s.length(). It never runs the while loop twice in one step;
        // Test 3 ("AABABBA", k = 1) does, at r = 4 and r = 6.
        String s1 = "ABABBA";
        int k1 = 2;
        System.out.println("Test 1: " + solution.characterReplacement(s1, k1));    // 5
        System.out.println("-----------------");

        // // Normal case: replace two characters to get "AAAA".
        // String s2 = "ABAB";
        // int k2 = 2;
        // System.out.println("Test 2: " + solution.characterReplacement(s2, k2));    // 4
        // System.out.println("-----------------");

        // // Normal case with a longer string.
        // String s3 = "AABABBA";
        // int k3 = 1;
        // System.out.println("Test 3: " + solution.characterReplacement(s3, k3));    // 4
        // System.out.println("-----------------");

        // // Edge case: k = 0 means no replacements are allowed.
        // String s4 = "ABAB";
        // int k4 = 0;
        // System.out.println("Test 4: " + solution.characterReplacement(s4, k4));    // 1
        // System.out.println("-----------------");

        // // Edge case: a single character.
        // String s5 = "A";
        // int k5 = 0;
        // System.out.println("Test 5: " + solution.characterReplacement(s5, k5));    // 1
        // System.out.println("-----------------");

        // // Outside LeetCode's constraints (empty string): the for loop never runs.
        // String s6 = "";
        // int k6 = 2;
        // System.out.println("Test 6: " + solution.characterReplacement(s6, k6));    // 0
        // System.out.println("-----------------");

        // // All characters are already the same.
        // String s7 = "AAAA";
        // int k7 = 0;
        // System.out.println("Test 7: " + solution.characterReplacement(s7, k7));    // 4
        // System.out.println("-----------------");

        // // k is large enough to replace all non-'A' characters.
        // String s8 = "ABCDE";
        // int k8 = 4;
        // System.out.println("Test 8: " + solution.characterReplacement(s8, k8));    // 5
        // System.out.println("-----------------");
    }
}
