class ListNode:
    def __init__(self, val=0, next=None):
        self.val = val
        self.next = next


def print_list(head):
    """Print a linked list in an easy-to-read format."""
    values = []

    while head:
        values.append(str(head.val))
        head = head.next

    print(" -> ".join(values) if values else "None")


class Solution:
    def reverseList(self, head: ListNode) -> ListNode:
        # Recursive solution: T O(n), M O(n)
        #
        # The idea is to recursively reverse everything after the
        # current node, then attach the current node to the end.
        print(f"\nEntering reverseList({head.val if head else 'None'})")

        # If there is no node, there is nothing to reverse.
        if not head:
            print("  head is None -> return None")
            return None

        # Start by assuming the current node is the new head.
        newHead = head
        print(f"  newHead = {head.val}")

        # If there is another node after the current node,
        # recursively reverse the rest of the linked list.
        if head.next:
            print(f"  {head.val}.next exists -> recursively reverse from {head.next.val}")

            newHead = self.reverseList(head.next)

            print(
                f"---Returned from recursion: newHead = "
                f"{newHead.val if newHead else 'None'}"
            )

            # The next node currently points to the current node's
            # old position. Reverse that connection so the next node
            # points back to the current node.
            print(f"    current node: {head.val}, next node: {head.next.val}. before reversal")
            print(f"  Set node {head.next.val}.next = {head.val}")
            head.next.next = head

            # The current node is now at the end of the reversed list,
            # so its next pointer must become None.
            print(f"  Set node {head.val}.next = None")
            head.next = None

        # Return the head of the fully reversed linked list.
        print(f"  Returning newHead = {newHead.val if newHead else 'None'}")
        return newHead


"""
// Java Solution
class Solution {
    public ListNode reverseList(ListNode head) {
        if (head == null) {
            return null;
        }

        ListNode newHead = head;

        if (head.next != null) {
            newHead = reverseList(head.next);
            head.next.next = head;
            head.next = null;
        }

        return newHead;
    }
}
"""


if __name__ == "__main__":
    solution = Solution()

    # Test 1: 1 -> 2 -> 3 -> 4 -> 5
    head1 = ListNode(1)
    head1.next = ListNode(2)
    head1.next.next = ListNode(3)
    head1.next.next.next = ListNode(4)
    head1.next.next.next.next = ListNode(5)

    print("Test 1 input:  1 -> 2 -> 3 -> 4 -> 5")
    result1 = solution.reverseList(head1)
    print("Test 1 output: ", end="")
    print_list(result1)
    print("-----------------")

    # # Test 2: 1 -> 2
    # head2 = ListNode(1)
    # head2.next = ListNode(2)

    # print("Test 2 input:  1 -> 2")
    # result2 = solution.reverseList(head2)
    # print("Test 2 output: ", end="")
    # print_list(result2)
    # print("-----------------")

    # # Test 3: Single node
    # head3 = ListNode(1)

    # print("Test 3 input:  1")
    # result3 = solution.reverseList(head3)
    # print("Test 3 output: ", end="")
    # print_list(result3)
    # print("-----------------")

    # # Test 4: Empty linked list
    # head4 = None

    # print("Test 4 input:  None")
    # result4 = solution.reverseList(head4)
    # print("Test 4 output: ", end="")
    # print_list(result4)
    # print("-----------------")