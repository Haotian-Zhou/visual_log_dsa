// Run: java Lc3_LongestSubstringWithoutRepeatingCharacters_WrongAttempt1.java

import java.util.*;

public class Lc3_LongestSubstringWithoutRepeatingCharacters_WrongAttempt1 {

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

    // Print-only helper: says whether the window s[l..r] has a repeated character,
    // e.g. window s[1..3] = "bcc" -> has a repeat ('c'), so it is NOT a valid substring.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String windowCheck(String s, int l, int r) {
        String window = s.substring(l, r + 1);
        Set<Character> seen = new HashSet<>();
        for (int k = 0; k < window.length(); k++) {
            char c = window.charAt(k);
            if (seen.contains(c)) {
                return "window s[" + l + ".." + r + "] = \"" + window + "\" -> has a repeat ('" + c
                        + "'), so it is NOT a valid substring";
            }
            seen.add(c);
        }
        return "window s[" + l + ".." + r + "] = \"" + window + "\" -> no repeats, valid substring";
    }

    // Print-only helper: start index of the longest substring ending at r with no repeats,
    // found by walking left from r until a character repeats (e.g. "abccde", r = 5 -> 3 for "cde").
    // It is only a check for the log, so the value of winSet.size() can be compared with the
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

    // Print-only helper: characters that are in winSet but not in s[start..r], i.e. leftovers
    // that winSet.size() counts but that cannot be part of a valid substring ending at r,
    // e.g. [b] for "abccde" at r = 5.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String staleChars(Set<Character> winSet, String s, int start, int r) {
        String valid = s.substring(start, r + 1);
        List<Character> stale = new ArrayList<>();
        for (char c : winSet) {
            if (valid.indexOf(c) == -1) {
                stale.add(c);
            }
        }
        return stale.toString();
    }

    // LeetCode 3. Longest Substring Without Repeating Characters
    // Return the length of the longest substring of s whose characters are all different.
    //
    // ===================== MY WRONG ATTEMPT (fails on LeetCode) =====================
    // The code below is kept exactly as I wrote it. Only comments and prints were added,
    // so the trace shows where and why it goes wrong.
    //
    // Pattern I was going for: Sliding Window (variable size) + Hash Set.
    // Plan: the window s[l..r] holds characters with no repeats, and winSet holds exactly the
    // characters inside it. r grows the window by one each pass. If s[r] is already inside,
    // shrink from the left until the old copy of s[r] is gone, then add s[r] and record
    // winSet.size() as a candidate answer.
    //
    // THE BUG: `if` instead of `while`.
    //   When s[r] is already in winSet, the code removes only ONE character, s[l], and moves
    //   l one step. That is enough only when the old copy of s[r] is at index l or l + 1.
    //   When the old copy is further right, l stops too early:
    //
    //     s = "abccde", r = 3 (the second 'c'), l = 0, the old 'c' is at index 2.
    //     The code removes s[0] = 'a' and sets l = 1, but the correct left edge is 3
    //     (one past the old 'c'). Now:
    //       - window s[1..3] = "bcc" has a repeat, so it is not a valid substring,
    //       - winSet = [b, c] still holds 'b', a "stale" character: it comes before the old
    //         'c', so no valid substring ending at r can contain it.
    //     Then 'd' and 'e' are added: winSet = [b, c, d, e], size 4, so res = 4.
    //     But "bcde" is not a substring of "abccde". The real answer is 3 ("abc" or "cde").
    //
    //   In short: l falls behind the correct left edge, characters between l and the old copy
    //   stay in winSet, and res = winSet.size() counts them. The answer comes out too big.
    //
    // Why many tests still pass (including all three LeetCode examples):
    //   - When the old copy of s[r] is s[l] itself, removing s[l] is exactly right ("dvdf").
    //   - When it is at l + 1, the window keeps both copies (e.g. "ww" in "pwwkew"), but they
    //     share one winSet entry and nothing else is left behind, so winSet.size() is still right.
    //   - Even when stale characters do appear, res can still come out right if the best
    //     answer was already found earlier: in "abcabcbb" at r = 7, winSet = [b, c] holds a
    //     stale 'c' (size 2, real length 1), but res is already 3.
    //   The answer goes wrong only when the stale characters push winSet.size() above the
    //   real best, as in "abccde".
    //
    // A second, smaller problem: once winSet and the window disagree, s[l] may already be
    // missing from winSet when it is removed (e.g. "abbccc" at r = 5). Java's remove just
    // returns false there; Python's set.remove would raise a KeyError.
    //
    // THE FIX: change `if` to `while`, so l keeps moving until the old copy of s[r] is gone:
    //     while (winSet.contains(s.charAt(r))) {
    //         winSet.remove(s.charAt(l));
    //         l++;
    //     }
    // Then winSet always holds exactly s[l..r], and winSet.size() == r - l + 1.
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

                // s[r] is already in the window: shrink from the left.
                if (winSet.contains(s.charAt(r))) {
                    System.out.println("winSet.contains(s.charAt(r))");
                    // Print-only: where the old copy of s[r] is, to compare with l
                    int oldCopy = s.lastIndexOf(s.charAt(r), r - 1);
                    System.out.println("  '" + s.charAt(r) + "' is already in winSet (old copy at index "
                            + oldCopy + ") -> shrink from the left");
                    if (oldCopy == l) {
                        System.out.println("  the old copy is s[l] itself -> removing s[l] once is exactly right");
                    } else if (oldCopy == l + 1) {
                        System.out.println("  the old copy is at l + 1 -> after one step the window keeps both copies,"
                                + " but they share one winSet entry, so nothing stale is left");
                    } else {
                        System.out.println("  BUG AHEAD: the window must move past index " + oldCopy
                                + " (l should become " + (oldCopy + 1) + "), but this `if` moves l only once"
                                + " -> s[" + (l + 1) + ".." + (oldCopy - 1) + "] = \"" + s.substring(l + 1, oldCopy)
                                + "\" stays behind");
                    }

                    // BUG: this removes only ONE character. The usual form repeats it in a while
                    // loop until s[r] is no longer in winSet (see THE FIX above).
                    // Print-only: whether s[l] is still in winSet before it is removed
                    boolean wasInSet = winSet.contains(s.charAt(l));
                    winSet.remove(s.charAt(l));
                    System.out.println("winSet.remove(s.charAt(l))");
                    if (wasInSet) {
                        System.out.println("  removed '" + s.charAt(l) + "' (index " + l + ") from winSet");
                    } else {
                        // Java note: HashSet.remove returns false and does nothing when the value
                        // is missing; Python's set.remove would raise a KeyError here.
                        System.out.println("  '" + s.charAt(l) + "' (index " + l
                                + ") was already gone from winSet -> nothing removed");
                    }
                    System.out.println("  winSet: " + winSet);

                    l++;
                    System.out.println("l++");
                    System.out.println("  l: " + (l - 1) + " -> " + l + ", r = " + r);

                    // Print-only: whether the old copy of s[r] is still inside the window s[l..r]
                    if (oldCopy >= l) {
                        System.out.println("  the old '" + s.charAt(r) + "' (index " + oldCopy
                                + ") is STILL inside the window s[" + l + ".." + r + "] -> the window has a repeat");
                    } else {
                        System.out.println("  the old '" + s.charAt(r) + "' (index " + oldCopy
                                + ") is now outside the window s[" + l + ".." + r + "]");
                    }
                } else {
                    // Print-only: explain why nothing is removed
                    System.out.println("!winSet.contains(s.charAt(r))");
                    System.out.println("  '" + s.charAt(r) + "' is not in winSet -> nothing to remove");
                }

                winSet.add(s.charAt(r));
                System.out.println("winSet.add(s.charAt(r))");
                System.out.println("  added '" + s.charAt(r) + "' (index " + r + ") -> winSet: " + winSet);
                System.out.println("  " + windowCheck(s, l, r));

                // Print-only: res before this step, to show before -> after
                int prevRes = res;
                // Original-code quirk: res uses winSet.size() instead of r - l + 1. With the `while`
                // fix the two are equal; with this `if` they are not, because the window can hold a
                // repeat (two copies share one set entry). Usual interview form:
                //     res = Math.max(res, r - l + 1);
                res = Math.max(res, winSet.size());
                System.out.println("res = Math.max(res, winSet.size())");
                System.out.println("  max(" + prevRes + ", " + winSet.size() + ") = " + res);
                if (res > prevRes) {
                    System.out.println("  new longest -> res: " + prevRes + " -> " + res);
                } else {
                    System.out.println("  not longer than the best so far -> res stays " + res);
                }

                // Print-only: compare winSet.size() with the real longest valid substring ending at r
                int start = validStart(s, r);
                int realLen = r - start + 1;
                System.out.println("  check: real longest no-repeat substring ending at r = \""
                        + s.substring(start, r + 1) + "\" (s[" + start + ".." + r + "], length " + realLen + ")");
                if (winSet.size() > realLen) {
                    System.out.println("  WRONG: winSet.size() = " + winSet.size() + " > " + realLen
                            + " -> stale characters still in winSet: " + staleChars(winSet, s, start, r));
                } else {
                    System.out.println("  OK: winSet.size() = " + winSet.size() + " == " + realLen);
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
                    winSet.remove(s.charAt(l));
                    l++;
                }
                winSet.add(s.charAt(r));
                res = Math.max(res, winSet.size());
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
                    win_set.discard(s[l])
                    l += 1
                win_set.add(s[r])
                res = max(res, len(win_set))
                r += 1
            return res
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 1 (the bug), 2 (every shrink case), 3, 5 (bug fires, answer still right), 6, 7, 8, 9 (s[l] already gone), 10, 11, 12, 4, 13 <<<

        // Best test to start with: the shortest kind of input that fails (6 characters).
        // At r = 3 only 'a' is removed, so 'b' stays in winSet; at r = 5 winSet = [b, c, d, e].
        // Test 1 hits: s.length() != 0, !winSet.contains (r = 1, 2, 4, 5), winSet.contains with the
        // old copy too far right (r = 3, BUG AHEAD), old copy still inside the window (r = 3),
        // new longest (r = 1, 2, 5), res stays (r = 3, 4), check OK (r = 1, 2) and WRONG (r = 3, 4, 5),
        // and the loop ending on r >= s.length().
        // Not reached here: old copy at l or l + 1, old copy outside the window (see Test 2),
        // s[l] already gone (Test 9), and the empty-string return (Test 11).
        String s1 = "abccde";
        System.out.println("Test 1: " + solution.lengthOfLongestSubstring(s1));    // 4  (WRONG: correct is 3, "abc" or "cde")
        System.out.println("-----------------");

        // // All three shrink cases in one trace: old copy at l (r = 1, 'a' at index 0, l = 0),
        // // at l + 1 (r = 4, 'b' at index 2, l = 1), and too far right (r = 6, 'b' at index 4,
        // // l = 2 -> BUG AHEAD, stale 'c'). The old copy ends outside the window at r = 1, inside at r = 4 and 6.
        // String s2 = "aabcbabd";
        // System.out.println("Test 2: " + solution.lengthOfLongestSubstring(s2));    // 4  (WRONG: correct is 3, "abc", "cba" or "abd")
        // System.out.println("-----------------");

        // // Same bug with only 4 letters: the stale 'b' makes winSet = [a, b, c, d] at r = 5
        // String s3 = "abccad";
        // System.out.println("Test 3: " + solution.lengthOfLongestSubstring(s3));    // 4  (WRONG: correct is 3, "abc" or "cad")
        // System.out.println("-----------------");

        // // Longer input, too big by 2: after "ee", stale 'b', 'c', 'd' stay in winSet
        // String s4 = "abcdeefgh";
        // System.out.println("Test 4: " + solution.lengthOfLongestSubstring(s4));    // 7  (WRONG: correct is 5, "abcde")
        // System.out.println("-----------------");

        // // LeetCode example 1 PASSES even though the bug fires: at r = 7 winSet = [b, c] holds a
        // // stale 'c' (size 2, real length 1), but res is already 3
        // String s5 = "abcabcbb";
        // System.out.println("Test 5: " + solution.lengthOfLongestSubstring(s5));    // 3  (correct)
        // System.out.println("-----------------");

        // // LeetCode example 2 PASSES: the old 'b' is always s[l]
        // String s6 = "bbbbb";
        // System.out.println("Test 6: " + solution.lengthOfLongestSubstring(s6));    // 1  (correct)
        // System.out.println("-----------------");

        // // LeetCode example 3 PASSES: at r = 2 the window "ww" has a repeat, but the two 'w's
        // // share one winSet entry and nothing is stale, so winSet.size() is still right
        // String s7 = "pwwkew";
        // System.out.println("Test 7: " + solution.lengthOfLongestSubstring(s7));    // 3  (correct)
        // System.out.println("-----------------");

        // // PASSES: the old 'd' is exactly s[l], so one removal is enough
        // String s8 = "dvdf";
        // System.out.println("Test 8: " + solution.lengthOfLongestSubstring(s8));    // 3  (correct)
        // System.out.println("-----------------");

        // // s[l] is already gone from winSet when it is removed (at r = 5, s[2] = 'b'):
        // // Java's remove does nothing, Python's set.remove would crash. The answer happens to be right.
        // String s9 = "abbccc";
        // System.out.println("Test 9: " + solution.lengthOfLongestSubstring(s9));    // 2  (correct)
        // System.out.println("-----------------");

        // // A run of repeats: l falls one step further behind on each extra 'd'
        // String s10 = "abcdddefg";
        // System.out.println("Test 10: " + solution.lengthOfLongestSubstring(s10));    // 5  (WRONG: correct is 4, "abcd" or "defg")
        // System.out.println("-----------------");

        // // Empty string (LeetCode allows length 0): the early return
        // String s11 = "";
        // System.out.println("Test 11: " + solution.lengthOfLongestSubstring(s11));    // 0  (correct)
        // System.out.println("-----------------");

        // // Single character: the while loop never runs
        // String s12 = "a";
        // System.out.println("Test 12: " + solution.lengthOfLongestSubstring(s12));    // 1  (correct)
        // System.out.println("-----------------");

        // // Longer input: stale 'a', 'b', 'y', 'z' from before the "cc" are counted
        // String s13 = "xyzabccdefg";
        // System.out.println("Test 13: " + solution.lengthOfLongestSubstring(s13));    // 9  (WRONG: correct is 6, "xyzabc")
        // System.out.println("-----------------");
    }
}
