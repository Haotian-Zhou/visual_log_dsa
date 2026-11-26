from typing import List


# LeetCode 210. Course Schedule II
#
# Classic algorithm: Topological Sort using DFS (Depth-First Search) + Cycle Detection.
#
# Main idea:
#   - Think of each course as a node in a directed graph.
#   - An edge "crs -> pre" means "to take crs, you must first take pre".
#   - A valid order to take all courses is called a "topological order":
#     every course appears AFTER all of its prerequisites.
#   - We run DFS from each course. A course is added to the output only AFTER
#     all of its prerequisites have been added. This is called "post-order" DFS.
#   - Because our edges point from a course to its prerequisites, post-order
#     naturally puts prerequisites first, so the output does NOT need reversing.
#
# Why this works for this problem:
#   - If the prerequisites form a cycle (e.g. 0 needs 1, and 1 needs 0),
#     no valid order exists, so we must return [].
#   - We detect a cycle with the classic "three states" trick:
#       1. Unvisited          -> not in `cycle` and not in `visit`
#       2. Visiting (on path) -> in `cycle` (we are still exploring it)
#       3. Visited (done)     -> in `visit` (already added to output)
#     If DFS reaches a course that is still "visiting", we have walked
#     in a circle, so a cycle exists.


class Solution:
    def findOrder(self, numCourses: int, prerequisites: List[List[int]]) -> List[int]:
        # Build an adjacency list: course -> list of its prerequisites.
        # Every course starts with an empty list, so courses with no
        # prerequisites still appear as keys.
        prereq = {c: [] for c in range(numCourses)}
        for crs, pre in prerequisites:
            prereq[crs].append(pre)

        # Visualization: show the graph we just built
        print(f"numCourses = {numCourses}, prerequisites = {prerequisites}")
        print("Prerequisite map (course -> courses it needs first):")
        for c in prereq:
            print(f"  {c} -> {prereq[c]}")
        print()

        # output: the final course order (prerequisites come first)
        output = []
        # visit: courses that are fully processed and already in output
        # cycle: courses on the CURRENT DFS path (still being explored)
        visit, cycle = set(), set()

        def dfs(crs):
            # The number of courses on the current path equals the recursion depth.
            # We use it ONLY to indent the printed output so the recursion is easy to follow.
            indent = "    " * len(cycle)
            print(f"{indent}dfs({crs}) | path(cycle) = {sorted(cycle)}, visit = {sorted(visit)}")

            # Case 1: crs is already on the current path.
            # We came back to it through its own prerequisites -> cycle -> impossible.
            if crs in cycle:
                print(f"{indent}  course {crs} is already on the current path -> CYCLE! return False")
                return False

            # Case 2: crs was already fully processed earlier.
            # It is already in output, so there is nothing more to do.
            if crs in visit:
                print(f"{indent}  course {crs} already visited (already in output) -> return True")
                return True

            # Mark crs as "visiting" (it is now on the current DFS path).
            cycle.add(crs)
            print(f"{indent}  add {crs} to cycle (now on path). Its prerequisites: {prereq[crs]}")

            # Before we can take crs, every one of its prerequisites must be processed.
            for pre in prereq[crs]:
                print(f"{indent}  course {crs} needs {pre} -> explore {pre}")
                if dfs(pre) == False:
                    # A cycle was found deeper in the search; pass the failure upward.
                    print(f"{indent}  cycle found below course {crs} -> return False")
                    return False

            # All prerequisites of crs are done, so:
            #   - remove crs from the current path,
            #   - mark it as fully visited,
            #   - add it to the output (post-order: after its prerequisites).
            cycle.remove(crs)
            visit.add(crs)
            # Note: the screenshot shows output.add(crs), but output is a list.
            # Lists use append() (add() is for sets), so this obvious typo is fixed.
            output.append(crs)
            print(f"{indent}  all prerequisites of {crs} done -> take course {crs}. output = {output}")
            return True

        # Run DFS from every course, because the graph may have
        # several disconnected parts.
        for c in range(numCourses):
            print(f"=== Start DFS from course {c} ===")
            if dfs(c) == False:
                print("Cycle detected -> impossible to finish all courses -> return []")
                return []
            print()

        print(f"Final order: {output}")
        return output


"""
// Java Solution
class Solution {
    private Map<Integer, List<Integer>> prereq;
    private List<Integer> output;
    private Set<Integer> visit;
    private Set<Integer> cycle;

    public int[] findOrder(int numCourses, int[][] prerequisites) {
        prereq = new HashMap<>();
        for (int c = 0; c < numCourses; c++) {
            prereq.put(c, new ArrayList<>());
        }
        for (int[] p : prerequisites) {
            int crs = p[0];
            int pre = p[1];
            prereq.get(crs).add(pre);
        }

        output = new ArrayList<>();
        visit = new HashSet<>();
        cycle = new HashSet<>();

        for (int c = 0; c < numCourses; c++) {
            if (dfs(c) == false) {
                return new int[0];
            }
        }

        int[] result = new int[output.size()];
        for (int i = 0; i < output.size(); i++) {
            result[i] = output.get(i);
        }
        return result;
    }

    private boolean dfs(int crs) {
        if (cycle.contains(crs)) {
            return false;
        }
        if (visit.contains(crs)) {
            return true;
        }

        cycle.add(crs);
        for (int pre : prereq.get(crs)) {
            if (dfs(pre) == false) {
                return false;
            }
        }
        cycle.remove(crs);
        visit.add(crs);
        output.add(crs);
        return true;
    }
}
"""

if __name__ == "__main__":
    solution = Solution()

    # numCourses1 = 2
    # prerequisites1 = [[1, 0]]
    # print(f"Test 1: {solution.findOrder(numCourses1, prerequisites1)}")    # [0, 1]
    # print("-----------------")

    numCourses2 = 4
    prerequisites2 = [[1, 0], [2, 0], [3, 1], [3, 2]]
    print(f"Test 2: {solution.findOrder(numCourses2, prerequisites2)}")    # [0, 1, 2, 3]
    print("-----------------")

    # numCourses3 = 1
    # prerequisites3 = []
    # print(f"Test 3: {solution.findOrder(numCourses3, prerequisites3)}")    # [0]
    # print("-----------------")

    # numCourses4 = 3
    # prerequisites4 = [[0, 1], [1, 2]]
    # print(f"Test 4: {solution.findOrder(numCourses4, prerequisites4)}")    # [2, 1, 0]
    # print("-----------------")

    # numCourses5 = 2
    # prerequisites5 = [[1, 0], [0, 1]]
    # print(f"Test 5: {solution.findOrder(numCourses5, prerequisites5)}")    # [] (cycle)
    # print("-----------------")

    # numCourses6 = 3
    # prerequisites6 = [[0, 1], [1, 2], [2, 0]]
    # print(f"Test 6: {solution.findOrder(numCourses6, prerequisites6)}")    # [] (cycle)
    # print("-----------------")