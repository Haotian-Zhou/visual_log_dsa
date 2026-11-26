class Solution:
    def characterReplacement(self, s: str, k: int) -> int:
        print(f"Input string: '{s}', k = {k}")

        # Store the frequency of each character in the current window.
        count = {}

        # Keep track of the longest valid window found so far.
        res = 0

        # Left side of our sliding window.
        l = 0

        # Move the right side of the window from left to right.
        for r in range(len(s)):

            # Add the current character to the frequency dictionary.
            count[s[r]] = 1 + count.get(s[r], 0)

            # The current window is s[l:r + 1].
            #
            # max(count.values()) is the number of times the most
            # frequent character appears in the current window.
            #
            # Everything else would need to be replaced to make
            # the whole window consist of the same character.
            #
            # If that number of replacements is greater than k,
            # move the left pointer forward to shrink the window.
            #
            # We use "if" here instead of "while", as allowed in
            # the requested version. Each new character can make
            # the window exceed the allowed replacement count by
            # at most one.
            if (r - l + 1) - max(count.values()) > k:
                count[s[l]] -= 1
                l += 1

            # The current window length is r - l + 1.
            # Keep the largest valid window we have seen.
            res = max(res, r - l + 1)

            # ---- Visualization / debugging output ----
            print(f"r = {r}, character = '{s[r]}'")
            print(f"  window = '{s[l:r + 1]}'")
            print(f"  l = {l}, r = {r}")
            print(f"  count = {count}")
            print(f"  most frequent count = {max(count.values())}")

            replacements_needed = (r - l + 1) - max(count.values())
            print(f"  replacements needed = {replacements_needed}")
            print(f"  k = {k}")
            print(f"  current best result = {res}")
            print("-----------------")

        return res


if __name__ == "__main__":
    solution = Solution()

    s1_1 = "ABABBA"
    k1_1 = 2
    print(f"Test 1: {solution.characterReplacement(s1_1, k1_1)}")  # 5
    print("-----------------")

    # # Normal case: replace one character to get "AAAA".
    # s1 = "ABAB"
    # k1 = 2
    # print(f"Test 1: {solution.characterReplacement(s1, k1)}")  # 4
    # print("-----------------")

    # # Normal case with a longer string.
    # s2 = "AABABBA"
    # k2 = 1
    # print(f"Test 2: {solution.characterReplacement(s2, k2)}")  # 4
    # print("-----------------")

    # # Edge case: k = 0 means no replacements are allowed.
    # s3 = "ABAB"
    # k3 = 0
    # print(f"Test 3: {solution.characterReplacement(s3, k3)}")  # 1
    # print("-----------------")

    # # Edge case: a single character.
    # s4 = "A"
    # k4 = 0
    # print(f"Test 4: {solution.characterReplacement(s4, k4)}")  # 1
    # print("-----------------")

    # # Boundary case: empty string.
    # s5 = ""
    # k5 = 2
    # print(f"Test 5: {solution.characterReplacement(s5, k5)}")  # 0
    # print("-----------------")

    # # All characters are already the same.
    # s6 = "AAAA"
    # k6 = 0
    # print(f"Test 6: {solution.characterReplacement(s6, k6)}")  # 4
    # print("-----------------")

    # # k is large enough to replace all non-'A' characters.
    # s7 = "ABCDE"
    # k7 = 4
    # print(f"Test 7: {solution.characterReplacement(s7, k7)}")  # 5
    # print("-----------------")