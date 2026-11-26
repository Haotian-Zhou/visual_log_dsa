from typing import List

class Solution:
    def carFleet(self, target: int, position: List[int], speed: List[int]) -> int:
        # Combine position and speed arrays into pairs of [position, speed] for each car
        pair = [[p, s] for p, s in zip(position, speed)]
        
        # Use a stack to store the time taken by each car (or lead car of a fleet) to reach the target
        stack = []
        
        print(f"Target: {target}")
        
        # Sort cars by starting position in reverse order (closest to target first)
        # Processing from closest to furthest allows us to see if a trailing car catches up to the lead car ahead
        for p, s in sorted(pair)[::-1]:
            # Calculate time needed for the current car to reach the target: (target - position) / speed
            time_to_target = (target - p) / s
            
            # Push the arrival time of the current car onto the stack
            stack.append(time_to_target)
            print(f"Processing Car -> Position: {p}, Speed: {s} | Time to target: {time_to_target:.2f}")
            
            # If there are at least two fleets in the stack, compare the latest car (stack[-1])
            # with the car directly ahead of it (stack[-2]).
            # If stack[-1] <= stack[-2], the trailing car arrives at or before the car ahead,
            # meaning it catches up and merges into the fleet ahead (it cannot pass).
            if len(stack) >= 2 and stack[-1] <= stack[-2]:
                popped_time = stack.pop()  # Remove trailing car's time as it joins the fleet ahead
                print(f"  --> Car at pos {p} caught up to fleet ahead! (Time {popped_time:.2f} <= {stack[-1]:.2f}). Merged into fleet.")
            
            print(f"  Current stack (fleets by arrival time): {[round(t, 2) for t in stack]}")
            print("-" * 40)
        
        # The length of the stack represents the total number of distinct car fleets reaching the target
        return len(stack)


"""
// Java Solution
class Solution {
    public int carFleet(int target, int[] position, int[] speed) {
        int n = position.length;
        double[][] pair = new double[n][2];
        for (int i = 0; i < n; i++) {
            pair[i][0] = position[i];
            pair[i][1] = speed[i];
        }
        
        java.util.Arrays.sort(pair, (a, b) -> Double.compare(b[0], a[0]));
        
        java.util.Stack<Double> stack = new java.util.Stack<>();
        for (double[] p : pair) {
            stack.push((target - p[0]) / p[1]);
            if (stack.size() >= 2 && stack.peek() <= stack.get(stack.size() - 2)) {
                stack.pop();
            }
        }
        
        return stack.size();
    }
}
"""

if __name__ == "__main__":
    solution = Solution()

    target1 = 12
    position1 = [10, 8, 0, 5, 3]
    speed1 = [2, 4, 1, 1, 3]
    print(f"Test 1 Result: {solution.carFleet(target1, position1, speed1)}")    # Expected: 3
    print("=" * 50)

    # target2 = 10
    # position2 = [3]
    # speed2 = [3]
    # print(f"Test 2 Result: {solution.carFleet(target2, position2, speed2)}")    # Expected: 1
    # print("=" * 50)

    # target3 = 100
    # position3 = [0, 2, 4]
    # speed3 = [4, 2, 1]
    # print(f"Test 3 Result: {solution.carFleet(target3, position3, speed3)}")    # Expected: 1
    # print("=" * 50)