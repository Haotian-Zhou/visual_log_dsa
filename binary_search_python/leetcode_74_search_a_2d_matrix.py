from typing import List


class Solution:
    def searchMatrix(self, matrix: List[List[int]], target: int) -> bool:
        # Get the number of rows and columns
        rows, cols = len(matrix), len(matrix[0])

        # Binary search to find the possible row
        top, bottom = 0, rows - 1

        while top <= bottom:
            row = (top + bottom) // 2


            print(f"row:{row}, top:{top}, bottom:{bottom}, target:{target}, row range: [{matrix[row][0]}, {matrix[row][-1]}]")

            # Target is larger than the last value in this row
            if target > matrix[row][-1]:
                top = row + 1
                print(f"Target {target} is larger than the last value in row {row}. Moving top to {top}.")

            # Target is smaller than the first value in this row
            elif target < matrix[row][0]:
                bottom = row - 1
                print(f"Target {target} is smaller than the first value in row {row}. Moving bottom to {bottom}.")

            # Target must be inside this row's range
            else:
                print(f"Target {target} is within the range of row {row}. Proceeding to search within this row.")
                break

        # If no valid row was found
        if not (top <= bottom):
            print(f"top: {top}, bottom: {bottom}, rows: {rows}")
            print(f"Target {target} is not in any row range.")
            return False

        # Search inside the selected row
        row = (top + bottom) // 2
        left, right = 0, cols - 1

        while left <= right:
            mid = (left + right) // 2

            if target > matrix[row][mid]:
                left = mid + 1
            elif target < matrix[row][mid]:
                right = mid - 1
            else:
                return True

        return False


# Test cases
if __name__ == "__main__":
    solution = Solution()

    matrix1 = [
        [1, 3, 5, 7],
        [10, 11, 16, 20],
        [23, 30, 34, 60],
    ]

    matrix2 = [[1]]


    # print(f"Test 1: {solution.searchMatrix(matrix1, 3)}")     # True
    # print("-----------------")
    # print(f"Test 2: {solution.searchMatrix(matrix1, 13)}")    # False
    # print("-----------------")
    # print(f"Test 3: {solution.searchMatrix(matrix1, 1)}")     # True
    # print("-----------------")
    # print(f"Test 4: {solution.searchMatrix(matrix1, 60)}")    # True
    # print("-----------------")
    print(f"Test 5: {solution.searchMatrix(matrix1, 0)}")     # False
    print("-----------------")
    print(f"Test 6: {solution.searchMatrix(matrix1, 100)}")   # False
    print("-----------------")
    # print(f"Test 7: {solution.searchMatrix(matrix2, 1)}")     # True
    # print("-----------------")
    print(f"Test 8: {solution.searchMatrix(matrix1, 12)}")   # False
    print("-----------------")
    print(f"Test 9: {solution.searchMatrix(matrix2, 2)}")     # False
    print("-----------------")