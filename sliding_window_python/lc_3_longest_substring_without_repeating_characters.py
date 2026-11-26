class Solution:
    def lengthOfLongestSubstring(self, s: str):
        print(f"Input string: '{s}'")
        # Store the characters currently inside the sliding window.
        # A set makes it easy to check whether a character is already present.
        charSet = set()

        # 'l' is the left side of the sliding window.
        l = 0

        # Store the length of the longest substring found so far.
        res = 0

        # 'r' moves from left to right through the string.
        for r in range(len(s)):
            print('------start for loop')

            # If s[r] is already in the current window,
            # remove characters from the left until s[r] is no longer
            # in the window.
            while s[r] in charSet:
                print('---start while loop')
                print(f"Duplicate '{s[r]}' found at r = {r}.")
                print(f"  Removing '{s[l]}' at l = {l} from charSet.")

                charSet.remove(s[l])
                l += 1

                print(f"  Left pointer moved to l = {l}")
                print(f"  Current charSet: {charSet}")
                print('---end while loop')

            # Add the current character to the window.
            print(f"Adding '{s[r]}' at r = {r} to charSet.")
            charSet.add(s[r])

            # The current window is from index l through index r.
            # Its length is r - l + 1.
            res = max(res, r - l + 1)

            # Visualization/debugging output.
            print(
                f"r = {r}, s[r] = '{s[r]}', "
                f"window = '{s[l:r + 1]}', "
                f"charSet = {charSet}, "
                f"current best = {res}"
            )
            print('------end for loop')

        # Return the length of the longest substring without repeating characters.
        return res


if __name__ == "__main__":
    solution = Solution()

    s1 = "abcabcbb"
    print(f"Test 1: {solution.lengthOfLongestSubstring(s1)}")    # 3
    print("-----------------")

    # s2 = "bbbbb"
    # print(f"Test 2: {solution.lengthOfLongestSubstring(s2)}")    # 1
    # print("-----------------")

    # s3 = "pwwkew"
    # print(f"Test 3: {solution.lengthOfLongestSubstring(s3)}")    # 3
    # print("-----------------")

    # s4 = ""
    # print(f"Test 4: {solution.lengthOfLongestSubstring(s4)}")    # 0
    # print("-----------------")

    # s5 = "a"
    # print(f"Test 5: {solution.lengthOfLongestSubstring(s5)}")    # 1
    # print("-----------------")

    # s6 = "dvdf"
    # print(f"Test 6: {solution.lengthOfLongestSubstring(s6)}")    # 3
    # print("-----------------")