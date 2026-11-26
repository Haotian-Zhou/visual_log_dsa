class Solution:
    def isPalindrome(self, s: str) -> bool:
        # Initialize two pointers: 
        # 'l' (left) starts at the beginning of the string (index 0)
        # 'r' (right) starts at the last character of the string (index len(s) - 1)
        l, r = 0, len(s) - 1

        print(f"Initial string: '{s}' (Length: {len(s)})")

        # Continue checking characters as long as left pointer is to the left of right pointer
        while l < r:
            print(f'l = {l} , r = {r} , s[l] = {s[l]} , s[r] = {s[r]}')
            # Move the left pointer to the right as long as it points to a non-alphanumeric character
            while l < r and not self.alphaNum(s[l]):
                print(f"Skipping non-alphanumeric character at left index {l}: '{s[l]}'")
                l += 1
                print(f'l = {l} , r = {r} , s[l] = {s[l]} , s[r] = {s[r]}')
            
            # Move the right pointer to the left as long as it points to a non-alphanumeric character
            while r > l and not self.alphaNum(s[r]):
                print(f"Skipping non-alphanumeric character at right index {r}: '{s[r]}'")
                r -= 1
                print(f'l = {l} , r = {r} , s[l] = {s[l]} , s[r] = {s[r]}')
            
            print(f"Comparing s[{l}]='{s[l]}' and s[{r}]='{s[r]}'")

            # Convert both characters to lowercase and check if they match
            if s[l].lower() != s[r].lower():
                print(f"Mismatch found: '{s[l].lower()}' != '{s[r].lower()}'")
                return False

            # Move both pointers inward to check the next pair of characters
            l, r = l + 1, r - 1
            if (l >= r):
                print(f"Pointers have met or crossed: l = {l}, r = {r}. Exiting loop.")

        # If pointers meet or cross without finding a mismatch, the string is a valid palindrome
        print("No mismatches found. It is a valid palindrome!")
        return True

    def alphaNum(self, c):
        # Custom helper function to check if a character 'c' is alphanumeric
        # Checks ASCII values for uppercase (A-Z), lowercase (a-z), and digits (0-9)
        return (ord('A') <= ord(c) <= ord('Z') or
                ord('a') <= ord(c) <= ord('z') or
                ord('0') <= ord(c) <= ord('9'))


if __name__ == "__main__":
    solution = Solution()

    # # Test Case 1: Standard case with punctuation and spaces
    # s1 = "A man, a plan, a canal: Panama"
    # print(f"Test 1: {solution.isPalindrome(s1)}")    # True
    # print("-----------------")

    # # Test Case 1.1: Standard case with punctuation and spaces
    # s1_1 = "aca"
    # print(f"Test 1.1: {solution.isPalindrome(s1_1)}")    # True
    # print("-----------------")
    # # Test Case 1.2: Standard case with punctuation and spaces
    # s1_2 = "ac.a"
    # print(f"Test 1.2: {solution.isPalindrome(s1_2)}")    # True
    # print("-----------------")
    # Test Case 1.3: Standard case with punctuation and spaces
    s1_3 = "a,,,,"
    print(f"Test 1.3: {solution.isPalindrome(s1_3)}")    # True
    print("-----------------")


    # # Test Case 2: Standard case that is not a palindrome
    # s2 = "race a car"
    # print(f"Test 2: {solution.isPalindrome(s2)}")    # False
    # print("-----------------")

    # # Test Case 3: Empty space / non-alphanumeric string
    # s3 = " "
    # print(f"Test 3: {solution.isPalindrome(s3)}")    # True
    # print("-----------------")

    # # Test Case 4: Single character string
    # s4 = "a"
    # print(f"Test 4: {solution.isPalindrome(s4)}")    # True
    # print("-----------------")

    # # Test Case 5: String with digits and special characters
    # s5 = "0P"
    # print(f"Test 5: {solution.isPalindrome(s5)}")    # False
    # print("-----------------")