// Run: java Lc125_ValidPalindrome.java

import java.util.*;

public class Lc125_ValidPalindrome {

    static class Solution {

        // Classic pattern: Two Pointers (opposite ends, moving toward each other).
        // One pointer starts at the left end and one at the right end of the string.
        // Each round compares the two characters, then both pointers move one step inward.
        // A palindrome reads the same forwards and backwards, so the 1st character must
        // equal the last one, the 2nd must equal the second-to-last one, and so on.
        // Two pointers check exactly these mirror pairs in a single pass:
        // O(n) time and O(1) extra space, with no cleaned-up copy of the string.
        public boolean isPalindrome(String s) {
            // Initialize two pointers:
            // 'l' (left) starts at the beginning of the string (index 0)
            // 'r' (right) starts at the last character of the string (index s.length() - 1)
            // Java note: s.length() is Java's len(s). For an empty string r starts at -1,
            // so the while loop below is skipped and the method returns true.
            int l = 0;
            int r = s.length() - 1;

            System.out.println("Input: s = \"" + s + "\" (length " + s.length() + ")");
            System.out.println("Start: l = " + l + ", r = " + r);

            // Continue checking characters as long as the left pointer is to the left of the right pointer
            while (l < r) {
                System.out.println("\n=== l = " + l + ", r = " + r + " ===");
                // Show where both pointers are inside the string.
                // l < r here, so both are valid indexes and r - l - 1 is never negative.
                System.out.println("  s = \"" + s + "\"");
                System.out.println("       " + " ".repeat(l) + "l" + " ".repeat(r - l - 1) + "r");
                System.out.println("  s[l] = '" + s.charAt(l) + "', s[r] = '" + s.charAt(r) + "'");

                // Step 1: move the left pointer to the right as long as it points to a
                // non-alphanumeric character (spaces, commas, colons, ... are ignored by this problem).
                // The extra "l < r" check stops the left pointer from running past the right pointer.
                // Java note: s.charAt(l) is Java's version of Python's s[l].
                while (l < r && !alphaNum(s.charAt(l))) {
                    System.out.println("l < r && !alphaNum(s.charAt(l))");
                    l++;
                    System.out.println("l++");
                    System.out.println("  s[" + (l - 1) + "] = '" + s.charAt(l - 1)
                            + "' is not a letter or digit -> skip it -> l moves "
                            + (l - 1) + " -> " + l);
                    System.out.println("  l = " + l + " ('" + s.charAt(l) + "'), r = " + r
                            + " ('" + s.charAt(r) + "')");
                }
                // Print-only: explain why the left pointer stopped moving
                if (l >= r) {
                    System.out.println("l >= r");
                    System.out.println("  left pointer reached the right pointer (l = " + l
                            + ", r = " + r + ") -> stop skipping on the left");
                } else {
                    System.out.println("alphaNum(s.charAt(l))");
                    System.out.println("  s[" + l + "] = '" + s.charAt(l)
                            + "' is a letter or digit -> left pointer stops here");
                }

                // Step 2: move the right pointer to the left as long as it points to a
                // non-alphanumeric character.
                // The extra "r > l" check stops the right pointer from running past the left pointer.
                while (r > l && !alphaNum(s.charAt(r))) {
                    System.out.println("r > l && !alphaNum(s.charAt(r))");
                    r--;
                    System.out.println("r--");
                    System.out.println("  s[" + (r + 1) + "] = '" + s.charAt(r + 1)
                            + "' is not a letter or digit -> skip it -> r moves "
                            + (r + 1) + " -> " + r);
                    System.out.println("  l = " + l + " ('" + s.charAt(l) + "'), r = " + r
                            + " ('" + s.charAt(r) + "')");
                }
                // Print-only: explain why the right pointer stopped moving
                if (r <= l) {
                    System.out.println("r <= l");
                    System.out.println("  right pointer reached the left pointer (l = " + l
                            + ", r = " + r + ") -> stop skipping on the right");
                } else {
                    System.out.println("alphaNum(s.charAt(r))");
                    System.out.println("  s[" + r + "] = '" + s.charAt(r)
                            + "' is a letter or digit -> right pointer stops here");
                }

                // Step 3: convert both characters to lowercase and check if they match.
                // One mismatch is enough to prove the string is not a palindrome.
                // Java note: Character.toLowerCase(c) is Java's version of Python's c.lower().
                // char is a primitive type, so comparing two chars with != is safe (no .equals() needed).
                if (Character.toLowerCase(s.charAt(l)) != Character.toLowerCase(s.charAt(r))) {
                    System.out.println("Character.toLowerCase(s.charAt(l)) != Character.toLowerCase(s.charAt(r))");
                    System.out.println("  s[" + l + "] = '" + s.charAt(l) + "' -> '"
                            + Character.toLowerCase(s.charAt(l)) + "', s[" + r + "] = '"
                            + s.charAt(r) + "' -> '" + Character.toLowerCase(s.charAt(r))
                            + "' -> mismatch -> s cannot be a palindrome");
                    System.out.println("\nAnswer: false -> s[" + l + "] and s[" + r
                            + "] do not match, so s does not read the same both ways");
                    return false;
                } else {
                    // Print-only: explain why there is no mismatch
                    System.out.println("Character.toLowerCase(s.charAt(l)) == Character.toLowerCase(s.charAt(r))");
                    if (l == r) {
                        System.out.println("  l == r -> s[" + l + "] = '" + s.charAt(l)
                                + "' is compared with itself -> always equal");
                    } else {
                        System.out.println("  s[" + l + "] = '" + s.charAt(l) + "' -> '"
                                + Character.toLowerCase(s.charAt(l)) + "', s[" + r + "] = '"
                                + s.charAt(r) + "' -> '" + Character.toLowerCase(s.charAt(r))
                                + "' -> equal (case ignored) -> pair matches");
                    }
                }

                // Step 4: move both pointers inward to check the next pair of characters.
                // Java note: Python updates both at once with l, r = l + 1, r - 1.
                // Java has no tuple assignment, but the two updates do not depend on each other,
                // so two separate statements give exactly the same result.
                l++;
                System.out.println("l++");
                System.out.println("  pair checked -> left pointer moves inward: l "
                        + (l - 1) + " -> " + l);
                System.out.println("  l = " + l + ", r = " + r);
                r--;
                System.out.println("r--");
                System.out.println("  pair checked -> right pointer moves inward: r "
                        + (r + 1) + " -> " + r);
                System.out.println("  l = " + l + ", r = " + r);

                System.out.println("  end of iteration: l = " + l + ", r = " + r);
                // Print-only: explain whether the while loop will run again
                if (l >= r) {
                    System.out.println("l >= r");
                    System.out.println("  pointers have met or crossed -> no pairs left to check -> loop ends");
                } else {
                    System.out.println("l < r");
                    System.out.println("  pointers have not met yet -> check the next pair");
                }
            }

            // If the pointers meet or cross without finding a mismatch, the string is a valid palindrome
            System.out.println("\nAnswer: true -> l >= r (" + l + " >= " + r
                    + ") and every compared pair matched, so s is a valid palindrome");
            return true;
        }

        // Custom helper: checks if character c is alphanumeric.
        // It checks the character codes for uppercase (A-Z), lowercase (a-z), and digits (0-9).
        // Java note: a char is a number in Java, so 'A' <= c works directly; Python needs ord().
        // Java note: Character.isLetterOrDigit(c) is the built-in shortcut, but it also accepts
        // non-English letters and digits (e.g. 'é'), so this explicit check matches the original exactly.
        private boolean alphaNum(char c) {
            return (c >= 'A' && c <= 'Z')
                    || (c >= 'a' && c <= 'z')
                    || (c >= '0' && c <= '9');
        }
    }

    /*
    # Python Solution
    class Solution:
        def isPalindrome(self, s: str) -> bool:
            l, r = 0, len(s) - 1

            while l < r:
                while l < r and not self.alphaNum(s[l]):
                    l += 1
                while r > l and not self.alphaNum(s[r]):
                    r -= 1
                if s[l].lower() != s[r].lower():
                    return False
                l, r = l + 1, r - 1
            return True

        def alphaNum(self, c):
            return (ord('A') <= ord(c) <= ord('Z') or
                    ord('a') <= ord(c) <= ord('z') or
                    ord('0') <= ord(c) <= ord('9'))
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        // Small input that walks through almost every branch: skipping on both sides,
        // an uppercase/lowercase match, pointers meeting while skipping, and a character
        // compared with itself (l == r). The mismatch branch is shown in Test 3 and Test 6.
        String s1 = "!A..a!";
        System.out.println("Test 1: " + solution.isPalindrome(s1));    // true
        System.out.println("-----------------");

        // String s2 = "A man, a plan, a canal: Panama";
        // System.out.println("Test 2: " + solution.isPalindrome(s2));    // true
        // System.out.println("-----------------");

        // String s3 = "race a car";
        // System.out.println("Test 3: " + solution.isPalindrome(s3));    // false
        // System.out.println("-----------------");

        // String s4 = " ";
        // System.out.println("Test 4: " + solution.isPalindrome(s4));    // true
        // System.out.println("-----------------");

        // String s5 = "a";
        // System.out.println("Test 5: " + solution.isPalindrome(s5));    // true
        // System.out.println("-----------------");

        // String s6 = "0P";
        // System.out.println("Test 6: " + solution.isPalindrome(s6));    // false
        // System.out.println("-----------------");

        // String s7 = "aca";
        // System.out.println("Test 7: " + solution.isPalindrome(s7));    // true
        // System.out.println("-----------------");

        // String s8 = "ac.a";
        // System.out.println("Test 8: " + solution.isPalindrome(s8));    // true
        // System.out.println("-----------------");

        // String s9 = "a,,,,";
        // System.out.println("Test 9: " + solution.isPalindrome(s9));    // true
        // System.out.println("-----------------");
    }
}