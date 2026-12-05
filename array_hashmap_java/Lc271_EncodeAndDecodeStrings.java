// Run: java Lc271_EncodeAndDecodeStrings.java

import java.util.*;

public class Lc271_EncodeAndDecodeStrings {

    // Print-only helper: shows each character with its index, e.g. [0]=2  [1]=#  [2]=a,
    // so the pointers i and j can be read off directly.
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

    // Print-only helper: shows a list of strings with quotes, e.g. ["a#", "", "abc"],
    // because List.toString() prints an empty string as nothing: [a#, , abc].
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String quotedList(List<String> list) {
        List<String> items = new ArrayList<>();
        for (String x : list) {
            items.add("\"" + x + "\"");
        }
        return items.toString();
    }

    // LeetCode 271. Encode and Decode Strings (LintCode 659)
    // Turn a list of strings into one string (encode), and turn that string back into the
    // exact same list (decode). The strings may contain any character, including '#'.
    static class Solution {

        // Classic pattern: Length-prefix encoding ("<length>#<string>" for each string).
        // Main idea: a plain separator such as "," or "#" breaks as soon as a string contains
        // that character. So each string is written as its length, then '#', then the string
        // itself: ["a#", ""] -> "2#a#" + "0#" = "2#a#0#".
        // Why decoding is never fooled by a '#' inside a string: the decoder reads digits up to
        // the FIRST '#' after i (digits never contain '#', so that '#' is always the separator),
        // then jumps over exactly `length` characters. A '#' inside the string is inside that
        // jump, so it is never looked at as a separator.
        // Time: O(m) for each method, where m is the total number of characters: every
        // character is appended once (encode) and read once (decode).
        // Space: O(m) for the encoded string and the decoded list.

        public String encode(List<String> strs) {
            System.out.println("=== encode(" + quotedList(strs) + ") ===");

            // res accumulates the encoded result.
            // Python: res = ""
            // Java note: String is immutable, so res += ... in a loop copies the whole string each
            // time (O(m^2) in total). StringBuilder appends in place.
            StringBuilder res = new StringBuilder();
            System.out.println("StringBuilder res = new StringBuilder()");
            System.out.println("  res: \"\"");

            // Prefix each string with its length and a '#'. Format: <length>#<string>
            for (String s : strs) {
                System.out.println("--- s = \"" + s + "\" ---");
                // Python: res += str(len(s)) + "#" + s
                // Java note: append(int) writes the number as text, like Python's str(len(s)).
                res.append(s.length()).append("#").append(s);
                System.out.println("res.append(s.length()).append(\"#\").append(s)");
                System.out.println("  \"" + s + "\" has length " + s.length() + " -> appended \"" + s.length()
                        + "#" + s + "\" -> res: \"" + res + "\"");
            }

            // Print-only: explain why the for loop ended
            System.out.println("s reached the end of strs");
            System.out.println("  all " + strs.size() + " string(s) encoded");

            System.out.println("return res.toString()");
            System.out.println("  encoded: \"" + res + "\"");
            return res.toString();
        }

        public List<String> decode(String str) {
            System.out.println("\n=== decode(\"" + str + "\") ===");
            // Print-only: index-labelled view so i and j can be read off directly
            String strWithIndex = indexedView(str);
            System.out.println("str with index: " + strWithIndex);

            // res stores the decoded strings; i points at the start of the next "<length>#" block.
            // Python: res, i = [], 0
            List<String> res = new ArrayList<>();
            int i = 0;
            System.out.println("List<String> res = new ArrayList<>(), int i = 0");
            System.out.println("  res: " + quotedList(res) + ", i starts at the first length digit");

            // Continue decoding until i reaches the end of the encoded string.
            while (i < str.length()) {
                System.out.println("\n=== i = " + i + " (str[i] = '" + str.charAt(i) + "') ===");
                System.out.println("str with index: " + strWithIndex);
                System.out.println("  res so far: " + quotedList(res));

                // j looks for the '#' that ends the length digits.
                int j = i;
                System.out.println("int j = i");
                System.out.println("  j starts at " + j);

                // Every char before that '#' is a digit of the length (e.g. "10" in "10#...").
                while (str.charAt(j) != '#') {
                    System.out.println("str.charAt(j) != '#'");
                    System.out.println("  str[" + j + "] = '" + str.charAt(j) + "' is a length digit, not '#'");
                    j++;
                    System.out.println("j++");
                    System.out.println("  j: " + (j - 1) + " -> " + j + ", i = " + i);
                }

                // Print-only: explain why the inner while loop ended
                System.out.println("str.charAt(j) == '#'");
                System.out.println("  str[" + j + "] = '#' -> the length digits are str[" + i + ".." + (j - 1) + "]");

                // The digits between i and j are the length of the next string.
                // Python: length = int(str[i:j])
                int length = Integer.parseInt(str.substring(i, j));
                System.out.println("int length = Integer.parseInt(str.substring(i, j))");
                System.out.println("  str.substring(" + i + ", " + j + ") = \"" + str.substring(i, j)
                        + "\" -> length = " + length);

                // The string starts right after '#' (index j + 1) and is `length` characters long.
                // Python: res.append(str[j + 1 : j + 1 + length])
                res.add(str.substring(j + 1, j + 1 + length));
                System.out.println("res.add(str.substring(j + 1, j + 1 + length))");
                System.out.println("  str.substring(" + (j + 1) + ", " + (j + 1 + length) + ") = \""
                        + str.substring(j + 1, j + 1 + length) + "\" -> res: " + quotedList(res));

                // Jump i over the whole string to the start of the next "<length>#" block.
                // Any '#' inside the string is skipped here, never read as a separator.
                // Print-only: i before the jump (it cannot be rebuilt from j and length)
                int prevI = i;
                i = j + 1 + length;
                System.out.println("i = j + 1 + length");
                System.out.println("  i: " + prevI + " -> " + i + "  (" + j + " + 1 + " + length + " = " + i + ")");

                System.out.println("End of this pass: i = " + i + ", res: " + quotedList(res));
            }

            // Print-only: explain why the outer while loop ended
            System.out.println("\ni >= str.length()");
            System.out.println("  i = " + i + " = str.length() -> every string is decoded");

            System.out.println("return res");
            System.out.println("  decoded: " + quotedList(res));
            return res;
        }
    }

    /*
    # Python Solution
    class Solution:
        def encode(self, strs):
            res = ""
            for s in strs:
                res += str(len(s)) + "#" + s
            return res

        def decode(self, str):
            res, i = [], 0
            while i < len(str):
                j = i
                while str[j] != "#":
                    j += 1
                length = int(str[i:j])
                res.append(str[j + 1 : j + 1 + length])
                i = j + 1 + length
            return res
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        // >>> SUGGESTED ORDER: 2, 3 ('#' inside the strings), 1, 6, 4, 5 <<<

        // Test 1 hits: a string containing '#' ("a#"), an empty string (length 0), a two-digit
        // length ("10#", so the inner while loop runs twice), and both loops ending normally.
        // Not reached here: an empty list, where the decode loop never runs (Test 5).
        List<String> strs1 = Arrays.asList("a#", "", "abcdefghij");
        String encoded1 = solution.encode(strs1);
        List<String> decoded1 = solution.decode(encoded1);
        System.out.println("Test 1 Encoded: " + encoded1);    // 2#a#0#10#abcdefghij
        System.out.println("Test 1 Decoded: " + decoded1);    // [a#, , abcdefghij]  (the middle one is "")
        System.out.println("-----------------");

        // // Standard case with regular strings.
        // List<String> strs2 = Arrays.asList("hello", "world");
        // String encoded2 = solution.encode(strs2);
        // List<String> decoded2 = solution.decode(encoded2);
        // System.out.println("Test 2 Encoded: " + encoded2);    // 5#hello5#world
        // System.out.println("Test 2 Decoded: " + decoded2);    // [hello, world]
        // System.out.println("-----------------");

        // // Best test to start with for the key idea: every string contains '#', yet decode
        // // never mistakes it for a separator, because it jumps over each string by its length.
        // List<String> strs3 = Arrays.asList("#leetcode", "code#", "##", "#");
        // String encoded3 = solution.encode(strs3);
        // List<String> decoded3 = solution.decode(encoded3);
        // System.out.println("Test 3 Encoded: " + encoded3);    // 9##leetcode5#code#2###1##
        // System.out.println("Test 3 Decoded: " + decoded3);    // [#leetcode, code#, ##, #]
        // System.out.println("-----------------");

        // // A list holding one empty string: encodes to "0#".
        // List<String> strs4 = Arrays.asList("");
        // String encoded4 = solution.encode(strs4);
        // List<String> decoded4 = solution.decode(encoded4);
        // System.out.println("Test 4 Encoded: " + encoded4);    // 0#
        // System.out.println("Test 4 Decoded: " + decoded4);    // []  (one element, the empty string "")
        // System.out.println("-----------------");

        // // Empty list: encode returns "", so the decode while loop never runs.
        // List<String> strs5 = Arrays.asList();
        // String encoded5 = solution.encode(strs5);
        // List<String> decoded5 = solution.decode(encoded5);
        // System.out.println("Test 5 Encoded: " + encoded5);    // (empty line)
        // System.out.println("Test 5 Decoded: " + decoded5);    // []  (no elements)
        // System.out.println("-----------------");

        // // Spaces, digits, and "10#apples", which itself looks like a "<length>#" block: it is
        // // encoded as "9#10#apples", and decode reads only the 9, then jumps over "10#apples".
        // List<String> strs6 = Arrays.asList("123", "   ", "a b c", "10#apples");
        // String encoded6 = solution.encode(strs6);
        // List<String> decoded6 = solution.decode(encoded6);
        // System.out.println("Test 6 Encoded: " + encoded6);    // 3#1233#   5#a b c9#10#apples
        // System.out.println("Test 6 Decoded: " + decoded6);    // [123,    , a b c, 10#apples]
        // System.out.println("-----------------");
    }
}
