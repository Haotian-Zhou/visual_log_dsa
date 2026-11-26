from typing import List


class Solution:
    def groupAnagrams(self, strs: List[str]) -> List[List[str]]:
        # Dictionary that maps a character frequency tuple
        # to the list of words having that frequency.
        res = {}

        # Process each string one by one.
        for s in strs:
            print('------')
            print(f'current s: "{s}"')
            # Create a frequency array for all lowercase letters.
            # Index 0 -> 'a', Index 1 -> 'b', ..., Index 25 -> 'z'
            count = [0] * 26  # a ... z
            print('count init')
            print(*count)
            print(*list(range(len(count))))

            # Count the occurrences of each character in the current string.
            for c in s:
                count[ord(c) - ord("a")] += 1

            print('after count characters')
            print(*count)
            print(*list(range(len(count))))
            # Lists cannot be used as dictionary keys because they are mutable.
            # Convert the frequency list into a tuple so it becomes hashable.
            key = tuple(count)
            print('key:')
            print(key)

            # Add the current string to its corresponding anagram group.
            # If the key does not exist yet, start with an empty list.
            res[key] = res.get(key, []) + [s]
            print('res:')
            print(res)

        # Return only the grouped anagram lists.
        print(type(res.values()))
        return list(res.values())


if __name__ == "__main__":
    solution = Solution()

    # Test 1: Standard example
    strs1 = ["eat", "tea", "tan", "ate", "nat", "bat"]
    print(f"Test 1: {solution.groupAnagrams(strs1)}")
    # Expected: [['eat','tea','ate'], ['tan','nat'], ['bat']]
    print("-----------------")

    # # Test 2: Single empty string
    # strs2 = [""]
    # print(f"Test 2: {solution.groupAnagrams(strs2)}")
    # # Expected: [['']]
    # print("-----------------")

    # # Test 3: Single character
    # strs3 = ["a"]
    # print(f"Test 3: {solution.groupAnagrams(strs3)}")
    # # Expected: [['a']]
    # print("-----------------")

    # # Test 4: Multiple groups
    # strs4 = ["abc", "bca", "cab", "xyz", "zyx", "foo"]
    # print(f"Test 4: {solution.groupAnagrams(strs4)}")
    # # Expected: [['abc','bca','cab'], ['xyz','zyx'], ['foo']]
    # print("-----------------")

    # # Test 5: No anagrams
    # strs5 = ["ab", "cd", "ef", "gh"]
    # print(f"Test 5: {solution.groupAnagrams(strs5)}")
    # # Expected: [['ab'], ['cd'], ['ef'], ['gh']]
    # print("-----------------")

    # # Test 6: Duplicate strings
    # strs6 = ["aa", "aa", "aa"]
    # print(f"Test 6: {solution.groupAnagrams(strs6)}")
    # # Expected: [['aa', 'aa', 'aa']]
    # print("-----------------")

    # # Test 7: Empty input
    # strs7 = []
    # print(f"Test 7: {solution.groupAnagrams(strs7)}")
    # # Expected: []
    # print("-----------------")

    # # Test 8: Mixed anagram groups
    # strs8 = ["listen", "silent", "enlist", "google", "gooegl", "abc"]
    # print(f"Test 8: {solution.groupAnagrams(strs8)}")
    # # Expected: [['listen','silent','enlist'], ['google','gooegl'], ['abc']]
    # print("-----------------")

    # # Test 9: Words with repeated letters
    # strs9 = ["aabb", "bbaa", "abab", "baba", "abba"]
    # print(f"Test 9: {solution.groupAnagrams(strs9)}")
    # # Expected: [['aabb','bbaa','abab','baba','abba']]
    # print("-----------------")

    # # Test 10: Different word lengths
    # strs10 = ["a", "ab", "ba", "abc", "cab", "bac"]
    # print(f"Test 10: {solution.groupAnagrams(strs10)}")
    # # Expected: [['a'], ['ab','ba'], ['abc','cab','bac']]