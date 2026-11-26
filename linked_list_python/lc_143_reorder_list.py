from typing import Optional


class ListNode:
    def __init__(self, val=0, next=None):
        self.val = val
        self.next = next


def print_list(head: Optional[ListNode]) -> None:
    """Print a linked list in a readable format for visualization."""
    values = []

    while head:
        values.append(str(head.val))
        head = head.next

    print(" -> ".join(values) if values else "Empty list")


class Solution:
    def reorderList(self, head: Optional[ListNode]) -> None:
        """
        Reorder the linked list in this pattern:

        L0 -> L1 -> L2 -> ... -> Ln
        becomes
        L0 -> Ln -> L1 -> Ln-1 -> L2 -> ...

        The algorithm has three main steps:
        1. Find the middle of the list using slow and fast pointers.
        2. Reverse the second half of the list.
        3. Merge the first half and reversed second half together.
        """

        # Use two pointers to find the middle of the linked list.
        # slow moves one step at a time.
        # fast moves two steps at a time.
        slow, fast = head, head.next

        print("\n--- Step 1: Find the middle ---")

        while fast and fast.next:
            slow = slow.next
            fast = fast.next.next

            print(f"slow = {slow.val}", end="")
            if fast:
                print(f", fast = {fast.val}")
            else:
                print(", fast = None")

        # The node after slow is the beginning of the second half.
        second = slow.next

        # Cut the list into two separate halves.
        # The first half ends at slow.
        prev = slow.next = None

        print("\nFirst half:")
        print_list(head)

        print("Second half before reversing:")
        print_list(second)

        # Reverse the second half of the linked list.
        # prev represents the already-reversed portion.
        print("\n--- Step 2: Reverse the second half ---")

        while second:
            # Save the next node before changing second.next.
            tmp = second.next

            # Reverse the current node's pointer.
            second.next = prev

            # Move prev forward.
            prev = second

            # Move second forward using the saved next node.
            second = tmp

            print("Reversed portion:")
            print_list(prev)

        # first points to the beginning of the first half.
        # second points to the beginning of the reversed second half.
        first, second = head, prev

        print('oh yeah...')

        print("\n--- Step 3: Merge the two halves ---")



        while second:
            tmp1, tmp2 = first.next, second.next      
            second.next = first.next
            first.next = second
            first, second = tmp1, tmp2


        # print('correct one:')
        # while second:
        #     # Save the next nodes from both lists before changing links.
        #     tmp1, tmp2 = first.next, second.next

        #     # Put one node from the second half after the current
        #     # node from the first half.
        #     first.next = second

        #     # Connect the inserted node to the next node
        #     # from the first half.
        #     second.next = tmp1

        #     print("Current merged list:")
        #     print_list(head)

        #     # Move both pointers forward.
        #     first, second = tmp1, tmp2

        print("Final reordered list:")
        print_list(head)


"""
// Java Solution
class Solution {
    public void reorderList(ListNode head) {
        ListNode slow = head, fast = head.next;

        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }

        ListNode second = slow.next;
        ListNode prev = slow.next = null;

        while (second != null) {
            ListNode tmp = second.next;
            second.next = prev;
            prev = second;
            second = tmp;
        }

        ListNode first = head, secondHalf = prev;

        while (secondHalf != null) {
            ListNode tmp1 = first.next, tmp2 = secondHalf.next;
            first.next = secondHalf;
            secondHalf.next = tmp1;
            first = tmp1;
            secondHalf = tmp2;
        }
    }
}
"""


if __name__ == "__main__":
    solution = Solution()

    # # Test 1: Even number of nodes.
    # # Expected: 1 -> 4 -> 2 -> 3
    # head1 = ListNode(1)
    # head1.next = ListNode(2)
    # head1.next.next = ListNode(3)
    # head1.next.next.next = ListNode(4)

    # print("Test 1:")
    # print("Original list:")
    # print_list(head1)
    # solution.reorderList(head1)
    # print("Expected: 1 -> 4 -> 2 -> 3")
    # print("-----------------")

    # Test 2: Odd number of nodes.
    # Expected: 1 -> 5 -> 2 -> 4 -> 3
    head2 = ListNode(1)
    head2.next = ListNode(2)
    head2.next.next = ListNode(3)
    head2.next.next.next = ListNode(4)
    head2.next.next.next.next = ListNode(5)

    print("Test 2:")
    print("Original list:")
    print_list(head2)
    solution.reorderList(head2)
    print("Expected: 1 -> 5 -> 2 -> 4 -> 3")
    print("-----------------")

    # # Test 3: Two nodes.
    # # Expected: 1 -> 2
    # head3 = ListNode(1)
    # head3.next = ListNode(2)

    # print("Test 3:")
    # print("Original list:")
    # print_list(head3)
    # solution.reorderList(head3)
    # print("Expected: 1 -> 2")
    # print("-----------------")

    # # Test 4: Single node.
    # # Expected: 1
    # head4 = ListNode(1)

    # print("Test 4:")
    # print("Original list:")
    # print_list(head4)
    # solution.reorderList(head4)
    # print("Expected: 1")
    # print("-----------------")