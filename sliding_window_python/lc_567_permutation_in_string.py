from typing import List


# Print-only helper: shows each character with its index, e.g. [0]=e  [1]=i  [2]=d,
# so the start and end of the window can be read off directly.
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
# to explain why count1 == count2 is False.
# It does NOT take part in the solution logic; it only builds text to print.
def count_diff(count1: List[int], count2: List[int]) -> str:
    parts = []
    for j in range(26):
        if count1[j] != count2[j]:
            parts.append(f"'{chr(ord('a') + j)}' ({count1[j]} vs {count2[j]})")
    return ", ".join(parts)


class Solution:
    # LeetCode 567. Permutation in String
    # Return True if some permutation (rearrangement) of s1 appears as a substring of s2.
    #
    # Classic pattern: Sliding Window (fixed size) + frequency counting.
    # Main idea: a substring of s2 is a permutation of s1 exactly when it has the same
    # length as s1 and the same count of every letter. So we look at every window of s2
    # with length n1 and compare its letter counts with the letter counts of s1.
    # Why a sliding window: moving the window one step right adds one letter on the
    # right and removes one letter on the left, so the counts are updated in O(1)
    # instead of being recounted from scratch for every window.
    # Time: O(26 * n2) = O(n2): each step updates two counts and compares two lists of 26.
    # Space: O(26) = O(1): two count lists of fixed size 26.
    def checkInclusion(self, s1: str, s2: str) -> bool:
        n1 = len(s1)
        n2 = len(s2)
        print(f"Input: s1 = '{s1}', s2 = '{s2}'")
        print(f"n1 = len(s1) = {n1}, n2 = len(s2) = {n2}")

        # A window of s2 must have the same length as s1.
        # If s1 is longer than s2, no window fits, so the answer is False.
        if n1 > n2:
            print("n1 > n2")
            print(f"  {n1} > {n2} -> s1 is longer than s2 -> no window of s2 can fit s1")
            print("return False")
            return False
        else:
            # Print-only: explain why we do not return early
            print("n1 <= n2")
            print(f"  {n1} <= {n2} -> windows of length {n1} fit inside s2")

        # Print-only: index-labelled view so the window's start and end can be read off
        s2_with_index = indexed_view(s2)
        print(f"s2 with index: {s2_with_index}")

        # count1[j] = how many times letter j appears in s1.
        # count2[j] = how many times letter j appears in the current window of s2.
        # Index j = ord(letter) - ord('a') maps 'a' -> 0, 'b' -> 1, ..., 'z' -> 25.
        count1 = [0] * 26
        count2 = [0] * 26
        print("count1 = [0] * 26, count2 = [0] * 26")
        print("  26 slots, one per lowercase letter, all 0")

        # Count the letters of s1, and of the first window s2[0:n1] at the same time.
        # Both loops run n1 times, so one loop fills both lists.
        print(f"\n=== build counts for s1 and the first window s2[0:{n1}] = '{s2[0:n1]}' ===")
        for i in range(n1):
            print(f"--- i = {i} (s1[i] = '{s1[i]}', s2[i] = '{s2[i]}') ---")

            count1[ord(s1[i]) - ord('a')] += 1
            print("count1[ord(s1[i]) - ord('a')] += 1")
            print(f"  '{s1[i]}' -> index {ord(s1[i]) - ord('a')} -> count1: {nonzero_counts(count1)}")

            count2[ord(s2[i]) - ord('a')] += 1
            print("count2[ord(s2[i]) - ord('a')] += 1")
            print(f"  '{s2[i]}' -> index {ord(s2[i]) - ord('a')} -> count2: {nonzero_counts(count2)}")

        # Check the first window before sliding.
        print(f"\ncount1 == count2 ?  (first window = '{s2[0:n1]}')")
        print(f"  count1: {nonzero_counts(count1)}, count2: {nonzero_counts(count2)}")
        if count1 == count2:
            print("count1 == count2")
            print(f"  same letter counts -> '{s2[0:n1]}' is a permutation of '{s1}'")
            print("return True")
            return True
        else:
            # Print-only: explain why the first window is not a match
            print("count1 != count2")
            print(f"  differ at {count_diff(count1, count2)} -> slide the window")

        # Slide the window one step at a time.
        # i is the new right end, so the window becomes s2[i - n1 + 1 : i + 1]:
        # s2[i] enters on the right and s2[i - n1] leaves on the left.
        for i in range(n1, n2):
            print(f"\n=== i = {i} (s2[i] = '{s2[i]}' enters, s2[i - n1] = '{s2[i - n1]}' leaves) ===")
            print(f"s2 with index: {s2_with_index}")
            print(f"  window before = '{s2[i - n1:i]}' (indexes {i - n1}..{i - 1}), "
                  f"count2: {nonzero_counts(count2)}")

            # Add the new letter on the right.
            count2[ord(s2[i]) - ord('a')] += 1
            print("count2[ord(s2[i]) - ord('a')] += 1")
            print(f"  '{s2[i]}' (index {i}) enters -> count2: {nonzero_counts(count2)}")

            # Remove the letter that just left on the left.
            count2[ord(s2[i - n1]) - ord('a')] -= 1
            print("count2[ord(s2[i - n1]) - ord('a')] -= 1")
            print(f"  '{s2[i - n1]}' (index {i - n1}) leaves -> count2: {nonzero_counts(count2)}")

            print(f"count1 == count2 ?  (window = '{s2[i - n1 + 1:i + 1]}', indexes {i - n1 + 1}..{i})")
            print(f"  count1: {nonzero_counts(count1)}, count2: {nonzero_counts(count2)}")
            if count1 == count2:
                print("count1 == count2")
                print(f"  same letter counts -> '{s2[i - n1 + 1:i + 1]}' is a permutation of '{s1}'")
                print("return True")
                return True
            else:
                # Print-only: explain why this window is not a match
                print("count1 != count2")
                print(f"  differ at {count_diff(count1, count2)} -> keep sliding")

        # Print-only: explain why the for loop ended
        print(f"\ni >= n2 ({n2})")
        print(f"  every window of length {n1} was checked and none matched")
        print("return False")
        return False


"""
// Java Solution
class Solution {
    public boolean checkInclusion(String s1, String s2) {
        int n1 = s1.length();
        int n2 = s2.length();

        if (n1 > n2) {
            return false;
        }

        int[] count1 = new int[26];
        int[] count2 = new int[26];
        for (int i = 0; i < n1; i++) {
            count1[s1.charAt(i) - 'a'] += 1;
            count2[s2.charAt(i) - 'a'] += 1;
        }
        if (Arrays.equals(count1, count2)) {
            return true;
        }

        for (int i = n1; i < n2; i++) {
            count2[s2.charAt(i) - 'a'] += 1;
            count2[s2.charAt(i - n1) - 'a'] -= 1;
            if (Arrays.equals(count1, count2)) {
                return true;
            }
        }
        return false;
    }
}
"""

if __name__ == "__main__":
    solution = Solution()

    # Test 1 hits: n1 <= n2, the first window not matching, sliding windows not matching
    # (i = 2, 3), and a sliding window matching (i = 4) -> return True.
    # Not reached here: n1 > n2 (Test 4), the first window matching (Test 3),
    # and the for loop ending with no match (Test 2).
    s1_1 = "ab"
    s2_1 = "eidbaooo"
    print(f"Test 1: {solution.checkInclusion(s1_1, s2_1)}")    # True
    print("-----------------")

    # # No window matches: the for loop ends and returns False.
    # s1_2 = "ab"
    # s2_2 = "eidboaoo"
    # print(f"Test 2: {solution.checkInclusion(s1_2, s2_2)}")    # False
    # print("-----------------")

    # # The first window already matches: returns True before sliding.
    # s1_3 = "ab"
    # s2_3 = "ba"
    # print(f"Test 3: {solution.checkInclusion(s1_3, s2_3)}")    # True
    # print("-----------------")

    # # s1 is longer than s2: returns False right away.
    # s1_4 = "abc"
    # s2_4 = "ab"
    # print(f"Test 4: {solution.checkInclusion(s1_4, s2_4)}")    # False
    # print("-----------------")

    # s1_5 = "adc"
    # s2_5 = "dcda"
    # print(f"Test 5: {solution.checkInclusion(s1_5, s2_5)}")    # True
    # print("-----------------")

    # # Same letters in every window, but the counts differ ('a' 1 vs 2).
    # s1_6 = "aab"
    # s2_6 = "abbab"
    # print(f"Test 6: {solution.checkInclusion(s1_6, s2_6)}")    # False
    # print("-----------------")

    # # Equal lengths: only one window, and the sliding loop never runs.
    # s1_7 = "a"
    # s2_7 = "b"
    # print(f"Test 7: {solution.checkInclusion(s1_7, s2_7)}")    # False
    # print("-----------------")

    # s1_8 = "hello"
    # s2_8 = "ooolleoooleh"
    # print(f"Test 8: {solution.checkInclusion(s1_8, s2_8)}")    # False
    # print("-----------------")
