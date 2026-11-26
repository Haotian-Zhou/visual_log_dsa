class TreeNode:
    def __init__(self, val=0, left=None, right=None):
        self.val = val
        self.left = left
        self.right = right


class Solution:
    def kthSmallest(self, root: TreeNode, k: int) -> int:
        # Classic pattern: Iterative Inorder Traversal using a Stack.
        #
        # Inorder traversal of a Binary Search Tree (BST) visits nodes
        # in ascending order:
        #
        #       left -> current -> right
        #
        # Therefore, the k-th node visited during inorder traversal
        # is the k-th smallest value in the BST.
        #
        # The stack is used to simulate the recursive inorder traversal
        # without using recursion.

        n = 0
        stack = []
        cur = root

        # NOTE:
        # The screenshot appears to show:
        #     while cur and stack:
        #
        # That would stop immediately because stack starts empty.
        # For the intended iterative inorder algorithm shown here,
        # the condition needs to be "or":
        #     while cur or stack:
        #
        # This does not change the algorithm; it corrects the apparent
        # transcription/typo in the screenshot.

        while cur or stack:

            # Keep moving to the leftmost node.
            # Every node we pass is stored on the stack so we can
            # come back to it later.
            while cur:
                stack.append(cur)

                print(
                    f"Go left: visit candidate node {cur.val}; "
                    f"stack = {[node.val for node in stack]}"
                )

                cur = cur.left

            # We reached the leftmost node of the current subtree.
            # Pop it because inorder traversal visits it now.
            cur = stack.pop()
            n += 1

            print(
                f"Pop {cur.val}: this is the {n}-th node in inorder traversal; "
                f"stack = {[node.val for node in stack]}"
            )

            # Because inorder traversal of a BST is sorted,
            # the n-th visited node is the n-th smallest node.
            if n == k:
                print(f"Found the {k}-th smallest value: {cur.val}")
                return cur.val

            # After processing the current node, move to its right subtree.
            # The next loop will then explore that subtree's left side first.
            cur = cur.right

            if cur:
                print(f"Move right from the processed node -> {cur.val}")
            else:
                print("No right child, continue with the stack.")

        # This line should normally never be reached for valid LeetCode input.
        return -1


"""
// Java Solution
class Solution {
    public int kthSmallest(TreeNode root, int k) {
        int n = 0;
        Stack<TreeNode> stack = new Stack<>();
        TreeNode cur = root;

        while (cur != null || !stack.isEmpty()) {
            while (cur != null) {
                stack.push(cur);
                cur = cur.left;
            }

            cur = stack.pop();
            n++;

            if (n == k) {
                return cur.val;
            }

            cur = cur.right;
        }

        return -1;
    }
}
"""


if __name__ == "__main__":
    solution = Solution()

    # # ---------------------------------------------------------
    # # Test 1
    # #
    # #       3
    # #      / \
    # #     1   4
    # #      \
    # #       2
    # #
    # # Inorder: 1, 2, 3, 4
    # # k = 1 -> 1
    # # ---------------------------------------------------------
    # root1 = TreeNode(3)
    # root1.left = TreeNode(1)
    # root1.right = TreeNode(4)
    # root1.left.right = TreeNode(2)

    # print("Test 1")
    # print(f"Result: {solution.kthSmallest(root1, 1)}")    # 1
    # print("-----------------")


    # ---------------------------------------------------------
    # Test 2
    #
    #       3
    #      / \
    #     1   4
    #      \
    #       2
    #
    # Inorder: 1, 2, 3, 4
    # k = 3 -> 3
    # ---------------------------------------------------------
    root2 = TreeNode(3)
    root2.left = TreeNode(1)
    root2.right = TreeNode(4)
    root2.left.right = TreeNode(2)

    print("Test 2")
    print(f"Result: {solution.kthSmallest(root2, 3)}")    # 3
    print("-----------------")


    # # ---------------------------------------------------------
    # # Test 3
    # #
    # #         5
    # #        / \
    # #       3   6
    # #      / \
    # #     2   4
    # #    /
    # #   1
    # #
    # # Inorder: 1, 2, 3, 4, 5, 6
    # # k = 3 -> 3
    # # ---------------------------------------------------------
    # root3 = TreeNode(5)
    # root3.left = TreeNode(3)
    # root3.right = TreeNode(6)
    # root3.left.left = TreeNode(2)
    # root3.left.right = TreeNode(4)
    # root3.left.left.left = TreeNode(1)

    # print("Test 3")
    # print(f"Result: {solution.kthSmallest(root3, 3)}")    # 3
    # print("-----------------")


    # # ---------------------------------------------------------
    # # Test 4
    # #
    # # Single-node BST
    # #
    # #       1
    # #
    # # Inorder: 1
    # # k = 1 -> 1
    # # ---------------------------------------------------------
    # root4 = TreeNode(1)

    # print("Test 4")
    # print(f"Result: {solution.kthSmallest(root4, 1)}")    # 1
    # print("-----------------")


    # # ---------------------------------------------------------
    # # Test 5
    # #
    # #       7
    # #      /
    # #     3
    # #    /
    # #   1
    # #
    # # Inorder: 1, 3, 7
    # # k = 2 -> 3
    # # ---------------------------------------------------------
    # root5 = TreeNode(7)
    # root5.left = TreeNode(3)
    # root5.left.left = TreeNode(1)

    # print("Test 5")
    # print(f"Result: {solution.kthSmallest(root5, 2)}")    # 3
    # print("-----------------")