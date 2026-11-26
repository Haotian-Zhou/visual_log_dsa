class TreeNode:
    def __init__(self, val=0, left=None, right=None):
        self.val = val
        self.left = left
        self.right = right


class Solution:
    def maxDepth(self, root: TreeNode) -> int:
        # Classic algorithm: Iterative Depth-First Search (DFS) using a stack.
        # We keep each node together with its depth in the tree.
        # The stack lets us visit nodes one branch at a time while keeping
        # track of how deep each node is.
        if not root:
            print("Tree is empty -> maximum depth is 0")
            return 0

        # Each item in the stack is [node, depth].
        # The root is at depth 1.
        stack = [[root, 1]]

        # Start with depth 1 because the root exists.
        res = 1

        print(f"Starting DFS with root={root.val}, depth=1")
        print(f"Initial stack: [({root.val}, 1)]")
        print(f"Initial result: {res}")
        print()

        # Process nodes until there are no more nodes in the stack.
        while stack:
            # .pop() removes the last item, so this behaves like a stack.
            # This is what gives us the iterative DFS behavior.
            node, depth = stack.pop()

            node_value = node.val if node else None
            print(f"POP -> node={node_value}, depth={depth}")

            if node:
                # The current node exists, so compare its depth with
                # the deepest depth we have seen so far.
                old_res = res
                res = max(res, depth)

                if res != old_res:
                    print(f"  New maximum depth: {res}")
                else:
                    print(f"  Maximum depth stays: {res}")

                # Add both children with depth + 1.
                # Even if a child is None, the original algorithm adds it
                # to the stack. The next iteration simply skips it because
                # of the `if node:` check.
                stack.append([node.left, depth + 1])
                stack.append([node.right, depth + 1])

                left_value = node.left.val if node.left else None
                right_value = node.right.val if node.right else None

                print(
                    f"  PUSH left=({left_value}, {depth + 1}) "
                    f"and right=({right_value}, {depth + 1})"
                )
            else:
                # None means there is no node at this position.
                print("  Node is None -> skip")

            # Show the useful part of the current stack after this step.
            stack_view = [
                (item[0].val if item[0] else None, item[1])
                for item in stack
            ]
            print(f"  Stack now: {stack_view}")
            print()

        # Once the stack is empty, res contains the greatest depth found.
        print(f"DFS complete -> maximum depth = {res}")
        return res


"""
// Java Solution
class Solution {
    public int maxDepth(TreeNode root) {
        if (root == null) {
            return 0;
        }

        Deque<Object[]> stack = new ArrayDeque<>();
        stack.push(new Object[]{root, 1});
        int res = 1;

        while (!stack.isEmpty()) {
            Object[] current = stack.pop();
            TreeNode node = (TreeNode) current[0];
            int depth = (int) current[1];

            if (node != null) {
                res = Math.max(res, depth);
                stack.push(new Object[]{node.left, depth + 1});
                stack.push(new Object[]{node.right, depth + 1});
            }
        }

        return res;
    }
}
"""


if __name__ == "__main__":
    solution = Solution()

    # Test 1:
    #        3
    #       / \
    #      9  20
    #         / \
    #        15  7
    # Expected depth = 3
    root1 = TreeNode(
        3,
        TreeNode(9),
        TreeNode(20, TreeNode(15), TreeNode(7))
    )
    print(f"Test 1: {solution.maxDepth(root1)}")  # 3
    print("-----------------")

    # # Test 2:
    # #    1
    # #     \
    # #      2
    # #       \
    # #        3
    # # Expected depth = 3
    # root2 = TreeNode(
    #     1,
    #     None,
    #     TreeNode(
    #         2,
    #         None,
    #         TreeNode(3)
    #     )
    # )
    # print(f"Test 2: {solution.maxDepth(root2)}")  # 3
    # print("-----------------")

    # # Test 3:
    # # A tree containing only the root.
    # # Expected depth = 1
    # root3 = TreeNode(1)
    # print(f"Test 3: {solution.maxDepth(root3)}")  # 1
    # print("-----------------")

    # # Test 4:
    # # Empty tree.
    # # Expected depth = 0
    # root4 = None
    # print(f"Test 4: {solution.maxDepth(root4)}")  # 0
    # print("-----------------")