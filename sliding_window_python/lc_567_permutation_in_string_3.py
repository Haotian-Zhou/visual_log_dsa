from typing import List


# Print-only helper: shows each character with its index, e.g. [0]=a  [1]=y  [2]=x,
# so the pointers l and r can be read off directly.
# It does NOT take part in the solution logic; it only builds text to print.
# (Same idea as the list indexed_view, but for a string.)
def indexed_view(s: str) -> str:
    parts = []
    for k, ch in enumerate(s):
        parts.append(f"[{k}]={ch}")
    return "  ".join(parts)


# Print-only helper: shows only the letters whose count is not 0, e.g. {a: 1, b: 1},
# because printing all 26 slots of a count list would be hard to read.
# It does NOT take part in the solution logic; it only builds text to print.
def nonzero_counts(count: List[int]) -> str:
    parts = []
    for j in range(26):
        if count[j] != 0:
            parts.append(f"{chr(ord('a') + j)}: {count[j]}")
    return "{" + ", ".join(parts) + "}"


# Print-only helper: lists the letters whose counts differ, e.g. 'a' (1 vs 0),
# so you can see which letters are keeping matches below 26.
# It does NOT take part in the solution logic; it only builds text to print.
def count_diff(s1Count: List[int], s2Count: List[int]) -> str:
    parts = []
    for j in range(26):
        if s1Count[j] != s2Count[j]:
            parts.append(f"'{chr(ord('a') + j)}' ({s1Count[j]} vs {s2Count[j]})")
    if not parts:
        return "none"
    return ", ".join(parts)


class Solution:
    # LeetCode 567. Permutation in String
    # Return True if some permutation (rearrangement) of s1 appears as a substring of s2.
    #
    # Classic pattern: Sliding Window (fixed size) + frequency counting with a match counter.
    # Main idea: a window of s2 is a permutation of s1 exactly when all 26 letters have the
    # same count in the window as in s1. Instead of comparing all 26 counts for every window,
    # keep matches = how many of the 26 letters currently have equal counts.
    # The window is a permutation of s1 exactly when matches == 26.
    # Why it works: sliding the window one step changes only two counts (the letter that
    # enters on the right and the letter that leaves on the left), so only those two
    # letters can change matches. For each one:
    #  - its counts just became equal          -> matches += 1
    #  - its counts were equal and just stopped -> matches -= 1
    #  - otherwise (unequal before and after)   -> matches stays the same
    # Time: O(26 + n2) = O(n2): 26 steps to set up matches, then O(1) work per window.
    # (The first version, lc_567_permutation_in_string.py, compares all 26 counts for
    # every window: O(26 * n2).)
    # Space: O(26) = O(1): two count lists of fixed size 26.
    def checkInclusion(self, s1: str, s2: str) -> bool:
        print(f"Input: s1 = '{s1}', s2 = '{s2}'")

        # A window of s2 must have the same length as s1.
        # If s1 is longer than s2, no window fits, so the answer is False.
        if len(s1) > len(s2):
            print("len(s1) > len(s2)")
            print(f"  {len(s1)} > {len(s2)} -> s1 is longer than s2 -> no window of s2 can fit s1")
            print("return False")
            return False
        else:
            # Print-only: explain why we do not return early
            print("len(s1) <= len(s2)")
            print(f"  {len(s1)} <= {len(s2)} -> windows of length {len(s1)} fit inside s2")

        # Print-only: index-labelled view so l and r can be read off directly
        s2_with_index = indexed_view(s2)
        print(f"s2 with index: {s2_with_index}")

        # s1Count[j] = how many times letter j appears in s1.
        # s2Count[j] = how many times letter j appears in the current window of s2.
        # Index j = ord(letter) - ord('a') maps 'a' -> 0, 'b' -> 1, ..., 'z' -> 25.
        s1Count = [0] * 26
        s2Count = [0] * 26

        # Count the letters of s1, and of the first window s2[0:n1] at the same time.
        for i in range(len(s1)):
            s1Count[ord(s1[i]) - ord('a')] += 1
            s2Count[ord(s2[i]) - ord('a')] += 1
        print(f"s1Count[ord(s1[i]) - ord('a')] += 1, s2Count[ord(s2[i]) - ord('a')] += 1  "
              f"(for i in 0..{len(s1) - 1})")
        print(f"  s1Count: {nonzero_counts(s1Count)}")
        print(f"  s2Count: {nonzero_counts(s2Count)}  (first window '{s2[0:len(s1)]}')")

        # Count how many of the 26 letters already have equal counts.
        # Letters that appear in neither s1 nor the window (0 == 0) count as matches too.
        matches = 0
        for i in range(26):
            if s1Count[i] == s2Count[i]:
                matches += 1
        print("matches += 1 for every letter i with s1Count[i] == s2Count[i]")
        print(f"  matches = {matches} of 26, unequal letters: {count_diff(s1Count, s2Count)}")

        # l is the left end of the window, r is the letter about to enter on the right.
        # Before each step, the window is s2[l:r].
        l = 0
        print("l = 0")
        print("  window starts at index 0")

        for r in range(len(s1), len(s2)):
            print(f"\n=== r = {r} (s2[r] = '{s2[r]}' enters), l = {l} (s2[l] = '{s2[l]}' leaves) ===")
            print(f"s2 with index: {s2_with_index}")
            print(f"  window = s2[l:r] = '{s2[l:r]}', matches = {matches}, "
                  f"unequal letters: {count_diff(s1Count, s2Count)}")

            # Original-code quirk: the current window s2[l:r] is checked at the START of
            # the pass, before sliding. So the first window is checked here when r = n1, and
            # the last window (after the final slide) is checked by the return after the loop.
            if matches == 26:
                print("matches == 26")
                print(f"  all 26 letters match -> '{s2[l:r]}' is a permutation of '{s1}'")
                print("return True")
                return True
            else:
                # Print-only: explain why this window is not a match
                print("matches != 26")
                print(f"  {26 - matches} letter(s) differ -> slide the window")

            # Add the letter on the right.
            index = ord(s2[r]) - ord('a')
            s2Count[index] += 1
            print(f"s2Count[index] += 1  (index = ord(s2[r]) - ord('a') = {index})")
            print(f"  '{s2[r]}' enters -> window count: {s2Count[index] - 1} -> {s2Count[index]}, "
                  f"s1 count: {s1Count[index]}")
            if s1Count[index] == s2Count[index]:
                # The counts were one apart and are now equal.
                matches += 1
                print("s1Count[index] == s2Count[index]")
                print(f"  counts just became equal ({s1Count[index]})")
                print("matches += 1")
                print(f"  matches: {matches - 1} -> {matches}")
            elif s1Count[index] + 1 == s2Count[index]:
                # The counts were equal before this add, and now the window has one too many.
                matches -= 1
                print("s1Count[index] + 1 == s2Count[index]")
                print(f"  counts were equal ({s1Count[index]}), now one too many ({s2Count[index]})")
                print("matches -= 1")
                print(f"  matches: {matches + 1} -> {matches}")
            else:
                # Print-only: the counts were unequal before and are still unequal
                print("s1Count[index] != s2Count[index] and s1Count[index] + 1 != s2Count[index]")
                print(f"  '{s2[r]}' was not matching and still is not "
                      f"({s1Count[index]} vs {s2Count[index]}) -> matches stays {matches}")

            # Remove the letter on the left.
            index = ord(s2[l]) - ord('a')
            s2Count[index] -= 1
            print(f"s2Count[index] -= 1  (index = ord(s2[l]) - ord('a') = {index})")
            print(f"  '{s2[l]}' leaves -> window count: {s2Count[index] + 1} -> {s2Count[index]}, "
                  f"s1 count: {s1Count[index]}")
            if s1Count[index] == s2Count[index]:
                # The counts were one apart and are now equal.
                matches += 1
                print("s1Count[index] == s2Count[index]")
                print(f"  counts just became equal ({s1Count[index]})")
                print("matches += 1")
                print(f"  matches: {matches - 1} -> {matches}")
            elif s1Count[index] - 1 == s2Count[index]:
                # The counts were equal before this remove, and now the window has one too few.
                matches -= 1
                print("s1Count[index] - 1 == s2Count[index]")
                print(f"  counts were equal ({s1Count[index]}), now one too few ({s2Count[index]})")
                print("matches -= 1")
                print(f"  matches: {matches + 1} -> {matches}")
            else:
                # Print-only: the counts were unequal before and are still unequal
                print("s1Count[index] != s2Count[index] and s1Count[index] - 1 != s2Count[index]")
                print(f"  '{s2[l]}' was not matching and still is not "
                      f"({s1Count[index]} vs {s2Count[index]}) -> matches stays {matches}")
            l += 1
            print("l += 1")
            print(f"  l: {l - 1} -> {l}, r = {r}")

            print(f"End of this pass: window = s2[l:r + 1] = '{s2[l:r + 1]}', matches = {matches}")

        # Print-only: explain why the for loop ended
        print("\nr reached len(s2)")
        print("  no letters left to slide in")

        # The last window s2[l:] has not been checked yet (the loop checks at the start
        # of each pass), so check it here.
        print("return matches == 26")
        print(f"  last window '{s2[l:]}': matches = {matches} -> {matches == 26}")
        return matches == 26


"""
// Java Solution
public class Solution {
    public boolean checkInclusion(String s1, String s2) {
        if (s1.length() > s2.length()) {
            return false;
        }

        int[] s1Count = new int[26];
        int[] s2Count = new int[26];
        for (int i = 0; i < s1.length(); i++) {
            s1Count[s1.charAt(i) - 'a']++;
            s2Count[s2.charAt(i) - 'a']++;
        }

        int matches = 0;
        for (int i = 0; i < 26; i++) {
            if (s1Count[i] == s2Count[i]) {
                matches++;
            }
        }

        int l = 0;
        for (int r = s1.length(); r < s2.length(); r++) {
            if (matches == 26) {
                return true;
            }

            int index = s2.charAt(r) - 'a';
            s2Count[index]++;
            if (s1Count[index] == s2Count[index]) {
                matches++;
            } else if (s1Count[index] + 1 == s2Count[index]) {
                matches--;
            }

            index = s2.charAt(l) - 'a';
            s2Count[index]--;
            if (s1Count[index] == s2Count[index]) {
                matches++;
            } else if (s1Count[index] - 1 == s2Count[index]) {
                matches--;
            }
            l++;
        }
        return matches == 26;
    }
}
"""

if __name__ == "__main__":
    solution = Solution()

    # Test 1 hits: matches != 26, and for both the entering and the leaving letter all three
    # cases (counts become equal, counts stop being equal, unequal before and after),
    # then matches == 26 at the start of a pass -> return True (r = 6, window "ab").
    # Not reached here: s1 longer than s2 (Test 5) and the final return after the loop
    # (Tests 3, 4, 6 and 7).
    s1_1 = "ab"
    s2_1 = "ayxxabz"
    print(f"Test 1: {solution.checkInclusion(s1_1, s2_1)}")    # True
    print("-----------------")

    # s1_2 = "ab"
    # s2_2 = "eidbaooo"
    # print(f"Test 2: {solution.checkInclusion(s1_2, s2_2)}")    # True
    # print("-----------------")

    # # No window matches: the final return gives False.
    # s1_3 = "ab"
    # s2_3 = "eidboaoo"
    # print(f"Test 3: {solution.checkInclusion(s1_3, s2_3)}")    # False
    # print("-----------------")

    # # The match is the last window: the loop never checks it, the final return does.
    # s1_4 = "ab"
    # s2_4 = "xab"
    # print(f"Test 4: {solution.checkInclusion(s1_4, s2_4)}")    # True
    # print("-----------------")

    # # s1 is longer than s2: returns False right away.
    # s1_5 = "abc"
    # s2_5 = "ab"
    # print(f"Test 5: {solution.checkInclusion(s1_5, s2_5)}")    # False
    # print("-----------------")

    # # Equal lengths: the loop never runs, the final return checks the only window.
    # s1_6 = "ab"
    # s2_6 = "ba"
    # print(f"Test 6: {solution.checkInclusion(s1_6, s2_6)}")    # True
    # print("-----------------")

    # s1_7 = "adc"
    # s2_7 = "dcda"
    # print(f"Test 7: {solution.checkInclusion(s1_7, s2_7)}")    # True
    # print("-----------------")

    # s1_8 = "hello"
    # s2_8 = "ooolleoooleh"
    # print(f"Test 8: {solution.checkInclusion(s1_8, s2_8)}")    # False
    # print("-----------------")
