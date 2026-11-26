"""
# Definition for a Node.
class Node:
    def __init__(self, x: int, next: 'Node' = None, random: 'Node' = None):
        self.val = int(x)
        self.next = next
        self.random = random
"""


# Definition for a Node.
class Node:
    def __init__(self, x: int, next: 'Node' = None, random: 'Node' = None):
        self.val = int(x)
        self.next = next
        self.random = random


# Print-only helper for visualizing the linked list.
# It does not perform any part of the solution algorithm.
def print_list(head, label):
    print(label)

    cur = head
    index = 0

    while cur:
        random_value = cur.random.val if cur.random else None

        print(
            f"  Node {index}: "
            f"val={cur.val}, "
            f"next={cur.next.val if cur.next else None}, "
            f"random={random_value}"
        )

        cur = cur.next
        index += 1

    print()


class Solution:
    def copyRandomList(self, head: 'Node') -> 'Node':
        # This dictionary maps every original node to its copied node.
        #
        # The None -> None entry is important because a node's
        # next or random pointer can be None.
        oldToCopy = {None: None}

        # ---------------------------------------------------------
        # First pass:
        # Create a copy of every node.
        #
        # At this point, we only copy the node values.
        # We also remember which copy belongs to each original node.
        # ---------------------------------------------------------

        cur = head

        while cur:
            # Create a new node with the same value.
            copy = Node(cur.val)

            # Remember the relationship:
            # original node -> copied node
            oldToCopy[cur] = copy

            print(
                f"First pass: copied original node "
                f"val={cur.val}"
            )

            # Move to the next original node.
            cur = cur.next

        print("Mapping after first pass:")

        cur = head
        while cur:
            print(
                f"  original val={cur.val} "
                f"-> copy val={oldToCopy[cur].val}"
            )
            cur = cur.next

        print()

        # ---------------------------------------------------------
        # Second pass:
        # Connect the next and random pointers of every copy.
        #
        # Because oldToCopy contains every original node's copy,
        # we can translate:
        #
        # original pointer -> copied pointer
        # ---------------------------------------------------------

        cur = head

        while cur:
            # Get the copy corresponding to the current original node.
            copy = oldToCopy[cur]

            # The original cur.next points to another original node.
            # Look that node up in the dictionary to get its copy.
            copy.next = oldToCopy[cur.next]

            # Do the same thing for the random pointer.
            copy.random = oldToCopy[cur.random]

            print(
                f"Second pass: original val={cur.val} "
                f"-> copy val={copy.val}, "
                f"next={copy.next.val if copy.next else None}, "
                f"random={copy.random.val if copy.random else None}"
            )

            # Move to the next original node.
            cur = cur.next

        # The copied head is stored in the dictionary using
        # the original head as the key.
        print("\nReturning the copied head.\n")
        return oldToCopy[head]


"""
// Java Solution
class Solution {
    public Node copyRandomList(Node head) {
        HashMap<Node, Node> oldToCopy = new HashMap<>();
        oldToCopy.put(null, null);

        Node cur = head;
        while (cur != null) {
            Node copy = new Node(cur.val);
            oldToCopy.put(cur, copy);
            cur = cur.next;
        }

        cur = head;
        while (cur != null) {
            Node copy = oldToCopy.get(cur);
            copy.next = oldToCopy.get(cur.next);
            copy.random = oldToCopy.get(cur.random);
            cur = cur.next;
        }

        return oldToCopy.get(head);
    }
}
"""


if __name__ == "__main__":
    solution = Solution()

    # ---------------------------------------------------------
    # Test 1
    #
    # Original:
    #   7 -> 13 -> 11
    #
    # Random pointers:
    #   7  -> 11
    #   13 -> 7
    #   11 -> 13
    # ---------------------------------------------------------

    node1 = Node(7)
    node2 = Node(13)
    node3 = Node(11)

    node1.next = node2
    node2.next = node3

    node1.random = node3
    node2.random = node1
    node3.random = node2

    print("========== Test 1 ==========")
    print_list(node1, "Original list:")

    copy1 = solution.copyRandomList(node1)

    print_list(copy1, "Copied list:")

    print(f"Test 1: copied head value = {copy1.val}")  # 7
    # print("-----------------")


    # # ---------------------------------------------------------
    # # Test 2
    # #
    # # A single node whose random pointer points to itself.
    # # ---------------------------------------------------------

    # node4 = Node(1)
    # node4.random = node4

    # print("========== Test 2 ==========")
    # print_list(node4, "Original list:")

    # copy2 = solution.copyRandomList(node4)

    # print_list(copy2, "Copied list:")

    # print(f"Test 2: copied head value = {copy2.val}")  # 1
    # print("-----------------")


    # # ---------------------------------------------------------
    # # Test 3
    # #
    # # Two nodes:
    # #   1 -> 2
    # #
    # # Random pointers:
    # #   1 -> None
    # #   2 -> 2
    # # ---------------------------------------------------------

    # node5 = Node(1)
    # node6 = Node(2)

    # node5.next = node6

    # node5.random = None
    # node6.random = node6

    # print("========== Test 3 ==========")
    # print_list(node5, "Original list:")

    # copy3 = solution.copyRandomList(node5)

    # print_list(copy3, "Copied list:")

    # print(f"Test 3: copied head value = {copy3.val}")  # 1
    # print("-----------------")


    # # ---------------------------------------------------------
    # # Test 4
    # #
    # # Empty list.
    # # The original algorithm returns None for this case.
    # # ---------------------------------------------------------

    # print("========== Test 4 ==========")

    # copy4 = solution.copyRandomList(None)

    # print(f"Test 4: {copy4}")  # None
    # print("-----------------")