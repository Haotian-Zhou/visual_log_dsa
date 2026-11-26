from typing import List


class Solution:
    def canFinish(self, numCourses: int, prerequisites: List[List[int]]) -> bool:

        # Classic algorithm: DFS (Depth-First Search) Cycle Detection.
        #
        # Main idea:
        # - Explore each course and all its prerequisites recursively.
        # - visitSet tracks courses currently being explored in the DFS path.
        # - If we encounter a course already in visitSet, we found a cycle.
        # - If a course has no remaining prerequisites, it can be completed.
        #
        # Why it works:
        # A cycle in the prerequisite graph means some courses depend on
        # each other, making it impossible to finish all courses.

        # --------------------------------------------------
        # STEP 1: Build the prerequisite adjacency list
        # --------------------------------------------------

        # Each course maps to a list of its prerequisites.
        #
        # Example:
        # prerequisites = [[1, 0], [2, 1]]
        #
        # preMap = {
        #     0: [],
        #     1: [0],
        #     2: [1]
        # }
        print(f"numCourses = {numCourses}")
        print(prerequisites)

        preMap = {i: [] for i in range(numCourses)}

        for crs, pre in prerequisites:
            preMap[crs].append(pre)

        print("\n========== INITIAL GRAPH ==========")
        print("Prerequisite map:", preMap)

        # --------------------------------------------------
        # STEP 2: Track courses in the current DFS path
        # --------------------------------------------------

        # visitSet contains all courses currently being explored.
        #
        # IMPORTANT:
        # This represents the CURRENT recursion path, not every
        # course that has ever been visited.
        #
        # If DFS encounters a course already in this set,
        # we have found a cycle.

        visitSet = set()

        # --------------------------------------------------
        # STEP 3: DFS function
        # --------------------------------------------------

        def dfs(crs):

            print(f"\nDFS visiting course: {crs}")
            print("Current DFS path:", visitSet)

            # If this course is already in the current DFS path,
            # we have encountered a cycle.
            if crs in visitSet:
                print(f"CYCLE DETECTED! Course {crs} is already in visitSet.")
                return False

            # If this course has no prerequisites remaining,
            # it can be completed successfully.
            #
            # An empty list also means this course was already
            # fully processed during an earlier DFS traversal.
            if preMap[crs] == []:
                print(f"Course {crs} has no prerequisites. Returning True.")
                return True

            # Add the current course to the DFS recursion path.
            visitSet.add(crs)

            print(f"Added course {crs} to visitSet.")
            print("Updated DFS path:", visitSet)

            # Explore every prerequisite of the current course.
            for pre in preMap[crs]:

                print(f"Course {crs} requires course {pre}.")
                print(f"Checking prerequisite {pre}...")

                # If any prerequisite cannot be completed,
                # the current course cannot be completed either.
                if not dfs(pre):
                    print(
                        f"Course {crs} cannot be completed "
                        f"because prerequisite {pre} failed."
                    )
                    return False

            # All prerequisites have been successfully explored.
            #
            # Remove this course from the current DFS path.
            # This allows the course to be encountered safely
            # from another DFS path later.
            visitSet.remove(crs)

            print(f"Removed course {crs} from visitSet.")
            print("Updated DFS path:", visitSet)

            # Mark this course as completely processed.
            #
            # Clearing its prerequisite list means we already
            # verified that this course can be completed.
            # Future DFS calls can immediately return True.
            preMap[crs] = []

            print(f"Course {crs} successfully completed!")
            print("Updated prerequisite map:", preMap)

            return True

        # --------------------------------------------------
        # STEP 4: Run DFS for every course
        # --------------------------------------------------

        # We must check every course because the graph may
        # contain disconnected components.
        #
        # A cycle could exist in a component that is not
        # reachable from another course.

        print("\n========== STARTING DFS ==========")

        for crs in range(numCourses):

            print(f"\nChecking whether course {crs} can be completed...")

            if not dfs(crs):
                print("\nRESULT: Cannot finish all courses.")
                return False

        # If every course passes DFS, there is no cycle.
        print("\nRESULT: All courses can be completed!")
        return True


"""
// Java Solution
class Solution {
    Map<Integer, List<Integer>> preMap = new HashMap<>();
    Set<Integer> visitSet = new HashSet<>();

    public boolean canFinish(int numCourses, int[][] prerequisites) {
        for (int i = 0; i < numCourses; i++) {
            preMap.put(i, new ArrayList<>());
        }

        for (int[] prerequisite : prerequisites) {
            int crs = prerequisite[0];
            int pre = prerequisite[1];
            preMap.get(crs).add(pre);
        }

        for (int crs = 0; crs < numCourses; crs++) {
            if (!dfs(crs)) {
                return false;
            }
        }

        return true;
    }

    private boolean dfs(int crs) {
        if (visitSet.contains(crs)) {
            return false;
        }

        if (preMap.get(crs).isEmpty()) {
            return true;
        }

        visitSet.add(crs);

        for (int pre : preMap.get(crs)) {
            if (!dfs(pre)) {
                return false;
            }
        }

        visitSet.remove(crs);
        preMap.put(crs, new ArrayList<>());

        return true;
    }
}
"""


# --------------------------------------------------
# STEP 5: Run test cases
# --------------------------------------------------

if __name__ == "__main__":

    solution = Solution()

    # Test 1: Simple prerequisite chain
    # 0 -> 1
    # Course 1 requires course 0.
    # Expected: True

    # print("\n========== TEST 1 ==========")

    # numCourses1 = 2
    # prerequisites1 = [[1, 0]]

    # print(
    #     f"Test 1: {solution.canFinish(numCourses1, prerequisites1)}"
    # )  # True

    # print("----------------------------")

    # Test 2: Circular dependency
    # Course 1 requires course 0.
    # Course 0 requires course 1.
    # Expected: False

    print("\n========== TEST 2 ==========")

    numCourses2 = 2
    prerequisites2 = [[1, 0], [0, 1]]

    print(
        f"Test 2: {solution.canFinish(numCourses2, prerequisites2)}"
    )  # False

    print("----------------------------")

    # # Test 3: Multiple courses with no circular dependency
    # # 1 requires 0.
    # # 2 requires 1.
    # # 3 requires 2.
    # # Expected: True

    # print("\n========== TEST 3 ==========")

    # numCourses3 = 4
    # prerequisites3 = [[1, 0], [2, 1], [3, 2]]

    # print(
    #     f"Test 3: {solution.canFinish(numCourses3, prerequisites3)}"
    # )  # True

    # print("----------------------------")

    # # Test 4: No prerequisites
    # # Every course can be completed independently.
    # # Expected: True

    # print("\n========== TEST 4 ==========")

    # numCourses4 = 3
    # prerequisites4 = []

    # print(
    #     f"Test 4: {solution.canFinish(numCourses4, prerequisites4)}"
    # )  # True

    # print("----------------------------")

    # # Test 5: Self-dependency
    # # Course 0 requires itself.
    # # Expected: False

    # print("\n========== TEST 5 ==========")

    # numCourses5 = 1
    # prerequisites5 = [[0, 0]]

    # print(
    #     f"Test 5: {solution.canFinish(numCourses5, prerequisites5)}"
    # )  # False

    # print("----------------------------")

    # # Test 6: Disconnected courses
    # # Courses 0 and 1 form a valid chain.
    # # Course 2 is independent.
    # # Expected: True

    # print("\n========== TEST 6 ==========")

    # numCourses6 = 3
    # prerequisites6 = [[1, 0]]

    # print(
    #     f"Test 6: {solution.canFinish(numCourses6, prerequisites6)}"
    # )  # True

    # print("----------------------------")