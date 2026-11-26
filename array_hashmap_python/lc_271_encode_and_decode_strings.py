class Solution:
    """
    @param: strs: a list of strings
    @return: encodes a list of strings to a single string.
    """
    def encode(self, strs):
        print(f'---encode({strs})')
        # Initialize an empty string to accumulate the encoded result
        res = ""
        
        # Iterate over each word/string in the list
        for s in strs:
            # Prefix each string with its length followed by a delimiter '#'
            # Format: <length>#<string>
            res += str(len(s)) + "#" + s
        print(f'return {res}')
        return res

    """
    @param: str: A string
    @return: decodes a single string to a list of strings
    """
    def decode(self, str):
        print(f'---decode({str})')
        # res will store our decoded list of strings
        # i serves as the pointer moving through the encoded string
        res, i = [], 0
        print('init res, i')
        print(res)
        print(i)
        # Continue decoding until we reach the end of the encoded string
        while i < len(str):
            print('--- while begin')
            print(f'i : {i}')
            # Pointer j will look for the next delimiter '#'
            j = i
            print(f'init j : {j}')
            while str[j] != "#":
                print('in while str[j] != "#"')
                print(f'str[j] == "{str[j]}" != "#"')
                j += 1
                print(f'j = j + 1 = {j-1} + 1 =  {j}')
            print('exit while')
            print(f'str[j] == "{str[j]}"')
            
            # Extract the string length (digits between index i and j)
            length = int(str[i:j])
            print(f'str[i:j] = {str[i:j]}')
            print(f'length = int(str[{i}:{j}]) = {length}')
            
            # The actual content starts immediately after '#', which is at index j + 1
            # Slice from (j + 1) to (j + 1 + length) to get the original string

            
            res.append(str[j + 1 : j + 1 + length])
            print('res.append(str[j + 1 : j + 1 + length])')
            print(f'=append(str[{j} + 1 : {j} + 1 + {length}]) = append({str[j + 1 : j + 1 + length]})')
            print(res)
            
            # Advance pointer i past the current decoded string to start the next iteration
            i = j + 1 + length
            print(f'updated i = j + 1 + length = {j} + 1 + {length} = {i}')
            print('---while end')

        print(f'res : {res}')
        return res


if __name__ == "__main__":
    solution = Solution()

    # Test 1: Standard case with regular strings
    strs1 = ["hello", "world"]
    encoded1 = solution.encode(strs1)
    decoded1 = solution.decode(encoded1)
    print(f"Test 1 Encoded: {encoded1}")
    print(f"Test 1 Decoded: {decoded1}")             # ['hello', 'world']
    print("-----------------")

    # # Test 2: Strings containing special delimiter characters like '#'
    # strs2 = ["#leetcode", "code#", "##", "#"]
    # encoded2 = solution.encode(strs2)
    # decoded2 = solution.decode(encoded2)
    # print(f"Test 2 Encoded: {encoded2}")
    # print(f"Test 2 Decoded: {decoded2}")             # ['#leetcode', 'code#', '##', '#']
    # print("-----------------")

    # # Test 3: List containing an empty string
    # strs3 = [""]
    # encoded3 = solution.encode(strs3)
    # decoded3 = solution.decode(encoded3)
    # print(f"Test 3 Encoded: {encoded3}")
    # print(f"Test 3 Decoded: {decoded3}")             # ['']
    # print("-----------------")

    # # Test 4: Empty input list
    # strs4 = []
    # encoded4 = solution.encode(strs4)
    # decoded4 = solution.decode(encoded4)
    # print(f"Test 4 Encoded: {encoded4}")
    # print(f"Test 4 Decoded: {decoded4}")             # []
    # print("-----------------")

    # Test 5: Strings with spaces, numbers, and symbols
    # strs5 = ["123", "   ", "a b c", "10#apples"]
    # encoded5 = solution.encode(strs5)
    # decoded5 = solution.decode(encoded5)
    # print(f"Test 5 Encoded: {encoded5}")
    # print(f"Test 5 Decoded: {decoded5}")             # ['123', '   ', 'a b c', '10#apples']
    # print("-----------------")