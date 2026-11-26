from typing import Optional


class TreeNode:
    def __init__(
        self,
        val: int = 0,
        left: Optional["TreeNode"] = None,
        right: Optional["TreeNode"] = None,
    ):
        self.val = val
        self.left = left
        self.right = right


class Solution:
    def buildTree(self, preOrder: list[int], inOrder: list[int]) -> Optional[TreeNode]:
        # Classic pattern: Divide and Conquer + Hash Map lookup.
        #
        # Preorder tells us which node is the root:
        #   [root, left subtree..., right subtree...]
        #
        # Inorder tells us where that root divides the tree:
        #   [left subtree..., root, right subtree...]
        #
        # We store each inorder value's index in a hash map so we can
        # quickly find where the current root belongs in the inorder array.

        inOrderIndexMap = {}

        # Store the index of every value in the inorder traversal.
        # This lets us find the root's position in O(1) average time.
        for i in range(len(inOrder)):
            inOrderIndexMap[inOrder[i]] = i

        print("Preorder:", preOrder)
        print("Inorder: ", inOrder)
        print("Index map:", inOrderIndexMap)
        print()

        # Start with:
        # rootIndex = 0  -> first value in preorder is the root.
        # left = 0       -> beginning of the inorder range.
        # right = n - 1  -> end of the inorder range.
        return self.splitTree(
            preOrder,
            inOrderIndexMap,
            0,
            0,
            len(inOrder) - 1,
        )

    def splitTree(
        self,
        preOrder: list[int],
        inOrderIndexMap: dict[int, int],
        rootIndex: int,
        left: int,
        right: int,
    ) -> Optional[TreeNode]:

        # The current preorder value is the root of this subtree.
        root = TreeNode(preOrder[rootIndex])

        # Find this root's position in inorder.
        # Everything to its left belongs to the left subtree.
        # Everything to its right belongs to the right subtree.
        mid = inOrderIndexMap[preOrder[rootIndex]]

        print(
            f"Build node {root.val}: "
            f"preorder index={rootIndex}, "
            f"inorder range=[{left}, {right}], "
            f"root's inorder index={mid}"
        )

        # Create left and right subtree.
        #
        # If there are values before the root in the inorder range,
        # they form the left subtree.
        if mid > left:
            print(
                f"  -> Left subtree of {root.val}: "
                f"inorder range=[{left}, {mid - 1}], "
                f"preorder root index={rootIndex + 1}"
            )

            root.left = self.splitTree(
                preOrder,
                inOrderIndexMap,
                rootIndex + 1,
                left,
                mid - 1,
            )
        else:
            print(f"  -> No left subtree for {root.val}")

        # If there are values after the root in the inorder range,
        # they form the right subtree.
        #
        # rootIndex + mid - left + 1 skips over:
        #   1. the current root
        #   2. all nodes belonging to the left subtree
        if mid < right:
            rightRootIndex = rootIndex + mid - left + 1
            print(
                f"  -> Calculated right root index for {root.val}: {rightRootIndex}"
            )
            print(f"rootIndex={rootIndex}; mid={mid}; left={left}; right={right}")

            print(
                f"  -> Right subtree of {root.val}: "
                f"inorder range=[{mid + 1}, {right}], "
                f"preorder root index={rightRootIndex}"
            )

            root.right = self.splitTree(
                preOrder,
                inOrderIndexMap,
                rightRootIndex,
                mid + 1,
                right,
            )
        else:
            print(f"  -> No right subtree for {root.val}")

        return root

    def printTree(self, root: Optional[TreeNode], level: int = 0, side: str = "Root"):
        # This helper only visualizes the final tree.
        # It does NOT participate in building the tree.
        if root is None:
            return

        print("  " * level + f"{side}: {root.val}")

        self.printTree(root.left, level + 1, "L")
        self.printTree(root.right, level + 1, "R")


"""
// Java Solution
class Solution {
    public TreeNode buildTree(int[] preOrder, int[] inOrder) {
        Map<Integer, Integer> inOrderIndexMap = new HashMap<>();

        for (int i = 0; i < inOrder.length; i++)
            inOrderIndexMap.put(inOrder[i], i);

        return splitTree(preOrder, inOrderIndexMap,
                0, 0, inOrder.length - 1);
    }

    private TreeNode splitTree(int[] preOrder,
                               Map<Integer, Integer> inOrderIndexMap,
                               int rootIndex, int left, int right) {

        TreeNode root = new TreeNode(preOrder[rootIndex]);

        int mid = inOrderIndexMap.get(preOrder[rootIndex]);

        if (mid > left)
            root.left = splitTree(preOrder, inOrderIndexMap,
                    rootIndex + 1, left, mid - 1);

        if (mid < right)
            root.right = splitTree(preOrder, inOrderIndexMap,
                    rootIndex + mid - left + 1, mid + 1, right);

        return root;
    }
}
"""


if __name__ == "__main__":
    solution = Solution()

    # preOrder1 = [3, 9, 20, 15, 7]
    # inOrder1 = [9, 3, 15, 20, 7]

    # print("Test 1")
    # root1 = solution.buildTree(preOrder1, inOrder1)
    # print("\nFinal tree:")
    # solution.printTree(root1)
    # print("-----------------")

    # preOrder2 = [-1]
    # inOrder2 = [-1]

    # print("Test 2")
    # root2 = solution.buildTree(preOrder2, inOrder2)
    # print("\nFinal tree:")
    # solution.printTree(root2)
    # print("-----------------")

    # preOrder3 = [1, 2, 3, 4]
    # inOrder3 = [4, 3, 2, 1]

    # print("Test 3")
    # root3 = solution.buildTree(preOrder3, inOrder3)
    # print("\nFinal tree:")
    # solution.printTree(root3)
    # print("-----------------")

    preOrder4 = [1, 2, 4, 5, 3, 6, 7]
    inOrder4 = [4, 2, 5, 1, 6, 3, 7]

    print("Test 4")
    root4 = solution.buildTree(preOrder4, inOrder4)
    print("\nFinal tree:")
    solution.printTree(root4)
    print("-----------------")