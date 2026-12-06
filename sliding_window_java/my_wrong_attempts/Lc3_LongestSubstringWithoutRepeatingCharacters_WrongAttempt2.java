// Run: java Lc3_LongestSubstringWithoutRepeatingCharacters_WrongAttempt2.java

import java.util.*;

public class Lc3_LongestSubstringWithoutRepeatingCharacters_WrongAttempt2 {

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

    // Print-only helper: start index of the longest substring ending at r with no repeats,
    // found by walking left from r until a character repeats (e.g. "abac", r = 3 -> 1 for "bac").
    // It is only a check for the log, so the window length r - l + 1 can be compared with the
    // real length. The solution never calls it.
    private static int validStart(String s, int r) {
        Set<Character> seen = new HashSet<>();
        int start = r;
        while (start >= 0 && !seen.contains(s.charAt(start))) {
            seen.add(s.charAt(start));
            start--;
        }
        return start + 1;
    }

    // LeetCode 3. Longest Substring Without Repeating Characters
    // Return the length of the longest substring of s whose characters are all different.
    //
    // ===================== MY WRONG ATTEMPT (fails on LeetCode) =====================
    // The code below is kept exactly as I wrote it. Only comments and prints were added,
    // so the trace shows where and why it goes wrong. (The pasted code was missing the
    // method's closing brace; that brace is the only code added.)
    //
    // Pattern I was going for: Sliding Window (variable size) + Hash Set.
    // Plan: the window s[l..r] holds characters with no repeats, and winSet holds exactly the
    // characters inside it. r grows the window by one each pass. If s[r] is already inside,
    // start a fresh window at r, then add s[r] and record the window length r - l + 1.
    //
    // THE BUG: on a repeat, the window restarts at r (`l = r`) and winSet is emptied.
    //   That throws away the whole window, but only the part up to and including the old copy
    //   of s[r] has to go. The characters between the old copy and r are still valid, and they
    //   are lost. Restarting at r is right only when the old copy is at r - 1 (nothing between).
    //
    //     s = "abac", r = 2 (the second 'a'), l = 0, the old 'a' is at index 0.
    //     The code sets l = 2 and empties winSet, so the window is just "a".
    //     But the correct left edge is 1 (one past the old 'a'): "ba" was still valid.
    //     At r = 3, 'c' is added to "a": window "ac", length 2, so res stays 2.
    //     The real longest substring is "bac" (s[1..3]), length 3. The code returns 2.
    //
    //   In short: l jumps too far right, valid characters are dropped, and every window after
    //   the jump is too short. The window itself never has a repeat (it restarts empty), so
    //   this bug can only make the answer too small, never too big.
    //
    // Why many tests still pass (including all three LeetCode examples):
    //   - When the old copy of s[r] is at r - 1, restarting at r is exactly right
    //     ("bbbbb" at every step, "pwwkew" at r = 2).
    //   - When characters are lost, res can still come out right if the best answer is found
    //     before the loss: in "abcabcbb" at r = 3, "bc" is dropped (the real window "bca" has
    //     length 3), but res is already 3 from "abc".
    //   The answer goes wrong only when a dropped character is part of the longest substring,
    //   as in "abac" or "dvdf".
    //
    // THE FIX: drop characters from the left one by one, only until the old copy of s[r] is gone,
    // instead of restarting the window:
    //     while (winSet.contains(s.charAt(r))) {
    //         winSet.remove(s.charAt(l));
    //         l++;
    //     }
    // Then l stops right after the old copy, so the characters after it stay in the window.
    // Time (fixed version): O(n): r visits each character once, and l only moves forward,
    // so each character is added to and removed from winSet at most once.
    // Space: O(min(n, k)), where k is the number of distinct characters.
    // =================================================================================
    static class Solution {

        public int lengthOfLongestSubstring(String s) {
            // Print-only: index-labelled view so l and r can be read off directly
            String sWithIndex = indexedView(s);
            System.out.println("Input string: \"" + s + "\"");
            System.out.println("s with index: " + sWithIndex);

            // Empty string: no substring at all.
            if (s.length() == 0) {
                System.out.println("s.length() == 0");
                System.out.println("  empty string -> longest substring has length 0");
                System.out.println("return 0");
                return 0;
            } else {
                // Print-only: explain why there is no early return
                System.out.println("s.length() != 0");
                System.out.println("  at least one character -> the answer is at least 1");
            }

            // Original-code quirk: the window starts already holding s[0] (res = 1, r = 1), so the
            // loop starts at the second character. This part is fine: a non-empty string always
            // has a 1-character answer. The usual interview form starts with an empty window:
            //     Set<Character> winSet = new HashSet<>();
            //     int l = 0, res = 0;
            //     for (int r = 0; r < s.length(); r++) { ... }
            int res = 1;
            System.out.println("int res = 1");
            System.out.println("  s[0] alone is a valid substring -> res = 1");

            // Python: win_set = set()
            // Java note: collections hold objects, so the set holds Character, not char.
            // Java autoboxes s.charAt(...) (a char) into a Character when adding or checking.
            Set<Character> winSet = new HashSet<>();
            System.out.println("Set<Character> winSet = new HashSet<>()");
            System.out.println("  winSet: " + winSet);

            // Python: l, r = 0, 1
            int l = 0, r = 1;
            System.out.println("int l = 0, r = 1");
            System.out.println("  window starts at index 0, r will add from index 1");

            winSet.add(s.charAt(l));
            System.out.println("winSet.add(s.charAt(l))");
            System.out.println("  added '" + s.charAt(l) + "' (index " + l + ") -> window s[0..0] = \""
                    + s.charAt(0) + "\"");
            System.out.println("  winSet: " + winSet);

            while (r < s.length()) {
                System.out.println("\n=== r = " + r + " (s[r] = '" + s.charAt(r) + "') ===");
                System.out.println("s with index: " + sWithIndex);
                // Python: s[l:r]  (the window before s[r] is added)
                System.out.println("  l = " + l + ", window s[l..r-1] = \"" + s.substring(l, r)
                        + "\", winSet: " + winSet + ", res = " + res);

                // s[r] is already in the window: restart the window at r.
                if (winSet.contains(s.charAt(r))) {
                    System.out.println("winSet.contains(s.charAt(r))");
                    // Print-only: where the old copy of s[r] is, to see what restarting throws away
                    int oldCopy = s.lastIndexOf(s.charAt(r), r - 1);
                    System.out.println("  '" + s.charAt(r) + "' is already in winSet (old copy at index "
                            + oldCopy + ") -> restart the window at r");
                    if (oldCopy == r - 1) {
                        System.out.println("  the old copy is at r - 1 -> nothing sits between it and r,"
                                + " so restarting at r is exactly right");
                    } else {
                        System.out.println("  BUG: only s[" + l + ".." + oldCopy + "] = \"" + s.substring(l, oldCopy + 1)
                                + "\" has to go (l should become " + (oldCopy + 1) + "), but restarting at r also drops s["
                                + (oldCopy + 1) + ".." + (r - 1) + "] = \"" + s.substring(oldCopy + 1, r) + "\"");
                    }

                    // BUG: this jumps l all the way to r. Only the characters up to the old copy of
                    // s[r] should leave the window (see THE FIX above).
                    // Print-only: l before the jump, to show before -> after
                    int prevL = l;
                    l = r;
                    System.out.println("l = r");
                    System.out.println("  l: " + prevL + " -> " + l + ", r = " + r);

                    // Java note: this points winSet at a new empty set; the old set is left for the
                    // garbage collector. winSet.clear() would empty the same set instead.
                    winSet = new HashSet<>();
                    System.out.println("winSet = new HashSet<>()");
                    System.out.println("  window restarts empty -> winSet: " + winSet);
                } else {
                    // Print-only: explain why the window is not restarted
                    System.out.println("!winSet.contains(s.charAt(r))");
                    System.out.println("  '" + s.charAt(r) + "' is not in winSet -> the window just grows");
                }

                winSet.add(s.charAt(r));
                System.out.println("winSet.add(s.charAt(r))");
                System.out.println("  added '" + s.charAt(r) + "' (index " + r + ") -> winSet: " + winSet);

                // Print-only: res before this step, to show before -> after
                int prevRes = res;
                res = Math.max(res, r - l + 1);
                System.out.println("res = Math.max(res, r - l + 1)");
                System.out.println("  window = \"" + s.substring(l, r + 1) + "\", length = " + r + " - " + l
                        + " + 1 = " + (r - l + 1) + " -> max(" + prevRes + ", " + (r - l + 1) + ") = " + res);
                if (res > prevRes) {
                    System.out.println("  new longest -> res: " + prevRes + " -> " + res);
                } else {
                    System.out.println("  not longer than the best so far -> res stays " + res);
                }

                // Print-only: compare the window with the real longest valid substring ending at r
                int start = validStart(s, r);
                int realLen = r - start + 1;
                System.out.println("  check: real longest no-repeat substring ending at r = \""
                        + s.substring(start, r + 1) + "\" (s[" + start + ".." + r + "], length " + realLen + ")");
                if (r - l + 1 < realLen) {
                    System.out.println("  WRONG: window length " + (r - l + 1) + " < " + realLen
                            + " -> dropped by the restart: s[" + start + ".." + (l - 1) + "] = \""
                            + s.substring(start, l) + "\"");
                } else {
                    System.out.println("  OK: window length " + (r - l + 1) + " == " + realLen);
                }

                r++;
                System.out.println("r++");
                System.out.println("  r: " + (r - 1) + " -> " + r + ", l = " + l);

                System.out.println("End of this pass: l = " + l + ", winSet: " + winSet + ", res = " + res);
            }

            // Print-only: explain why the while loop ended
            System.out.println("\nr >= s.length()");
            System.out.println("  every character has been added once");

            System.out.println("\nFinal result: " + res + " (what this wrong attempt returns)");
            return res;
        }
    }

    /*
    // Java Solution
    class Solution {
        public int lengthOfLongestSubstring(String s) {
            if (s.length() == 0) {
                return 0;
            }
            int res = 1;
            Set<Character> winSet = new HashSet<>();
            int l = 0, r = 1;
            winSet.add(s.charAt(l));
            while (r < s.length()) {
                if (winSet.contains(s.charAt(r))) {
                    l = r;
                    winSet = new HashSet<>();
                }
                winSet.add(s.charAt(r));
                res = Math.max(res, r - l + 1);
                r++;
            }
            return res;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def lengthOfLongestSubstring(self, s: str) -> int:
            if len(s) == 0:
                return 0
            res = 1
            win_set = set()
            l, r = 0, 1
            win_set.add(s[l])
            while r < len(s):
                if s[r] in win_set:
                    l = r
                    win_set = set()
                win_set.add(s[r])
                res = max(res, r - l + 1)
                r += 1
            return res
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 1 (the bug), 2 (every branch), 3, 4, 5 (bug fires, answer still right), 6, 7, 8, 9, 10, 11 <<<

        // Best test to start with: the smallest kind of input that fails (4 characters).
        // At r = 2 the window restarts at the second 'a' and drops 'b'; at r = 3 the window is "ac"
        // (length 2) instead of "bac" (length 3).
        // Test 1 hits: s.length() != 0, !winSet.contains (r = 1, 3), winSet.contains with characters
        // dropped (r = 2, BUG), new longest (r = 1), res stays (r = 2, 3), check OK (r = 1) and
        // WRONG (r = 2, 3), and the loop ending on r >= s.length().
        // Not reached here: old copy at r - 1 (see Test 2) and the empty-string return (Test 9).
        String s1 = "abac";
        System.out.println("Test 1: " + solution.lengthOfLongestSubstring(s1));    // 2  (WRONG: correct is 3, "bac")
        System.out.println("-----------------");

        // // Every branch in one trace: old copy at r - 1, so restarting is right (r = 1, 'a'),
        // // then old copy further left, so 'b' is dropped (r = 3, BUG)
        // String s2 = "aabac";
        // System.out.println("Test 2: " + solution.lengthOfLongestSubstring(s2));    // 2  (WRONG: correct is 3, "bac")
        // System.out.println("-----------------");

        // // The classic test that catches this bug: at r = 2 the restart drops 'v'
        // String s3 = "dvdf";
        // System.out.println("Test 3: " + solution.lengthOfLongestSubstring(s3));    // 2  (WRONG: correct is 3, "vdf")
        // System.out.println("-----------------");

        // // Too small by 2: at r = 4 the restart drops "cd", which belongs to "cdbefg"
        // String s4 = "abcdbefg";
        // System.out.println("Test 4: " + solution.lengthOfLongestSubstring(s4));    // 4  (WRONG: correct is 6, "cdbefg")
        // System.out.println("-----------------");

        // // LeetCode example 1 PASSES even though the bug fires: at r = 3 the restart drops "bc"
        // // (the real window "bca" has length 3), but res is already 3 from "abc"
        // String s5 = "abcabcbb";
        // System.out.println("Test 5: " + solution.lengthOfLongestSubstring(s5));    // 3  (correct)
        // System.out.println("-----------------");

        // // LeetCode example 2 PASSES: the old 'b' is always at r - 1, so restarting is exactly right
        // String s6 = "bbbbb";
        // System.out.println("Test 6: " + solution.lengthOfLongestSubstring(s6));    // 1  (correct)
        // System.out.println("-----------------");

        // // LeetCode example 3 PASSES: at r = 2 the old 'w' is at r - 1 (restart is right); at r = 5
        // // the restart drops "ke" (the real window "kew" has length 3), but res is already 3 from "wke"
        // String s7 = "pwwkew";
        // System.out.println("Test 7: " + solution.lengthOfLongestSubstring(s7));    // 3  (correct)
        // System.out.println("-----------------");

        // // PASSES: the repeated 't' is never found, because the restart at r = 2 already removed
        // // the first 't' from winSet
        // String s8 = "tmmzuxt";
        // System.out.println("Test 8: " + solution.lengthOfLongestSubstring(s8));    // 5  (correct)
        // System.out.println("-----------------");

        // // Empty string (LeetCode allows length 0): the early return
        // String s9 = "";
        // System.out.println("Test 9: " + solution.lengthOfLongestSubstring(s9));    // 0  (correct)
        // System.out.println("-----------------");

        // // Single character: the while loop never runs
        // String s10 = "a";
        // System.out.println("Test 10: " + solution.lengthOfLongestSubstring(s10));    // 1  (correct)
        // System.out.println("-----------------");

        // // Longer input, too small by 3: at r = 4 the restart drops "bcd", which belongs to "bcdaefgh"
        // String s11 = "abcdaefgh";
        // System.out.println("Test 11: " + solution.lengthOfLongestSubstring(s11));    // 5  (WRONG: correct is 8, "bcdaefgh")
        // System.out.println("-----------------");
    }
}
