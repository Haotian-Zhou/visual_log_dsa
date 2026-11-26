class Node:
    def __init__(self, key, val):
        self.key, self.val = key, val
        self.prev = self.next = None


class LRUCache:
    # Classic data-structure pattern: Hash Map + Doubly Linked List.
    #
    # The hash map lets us find a key's node in O(1) time.
    # The doubly linked list keeps the nodes ordered from:
    #   least recently used  ->  most recently used
    #
    # left  = dummy node before the LRU node
    # right = dummy node after the most recently used node
    #
    # Together, these allow get() and put() to run in O(1) time.

    def __init__(self, capacity: int):
        self.cap = capacity

        # Maps each key to its corresponding node.
        self.cache = {}

        # Dummy nodes make insertion/removal easier because
        # we do not need special cases for the ends of the list.
        self.left, self.right = Node(0, 0), Node(0, 0)

        # Initially, the two dummy nodes point to each other.
        self.left.next, self.right.prev = self.right, self.left

    def remove(self, node):
        # Remove a node from the doubly linked list.
        #
        # Example:
        # prev <-> node <-> nxt
        #
        # becomes:
        # prev <-> nxt
        prev, nxt = node.prev, node.next
        prev.next, nxt.prev = nxt, prev

    def insert(self, node):
        # Insert the node immediately before the right dummy node.
        #
        # This position represents the "most recently used" end.
        prev, nxt = self.right.prev, self.right

        prev.next = nxt.prev = node
        node.next, node.prev = nxt, prev

    def get(self, key: int) -> int:
        print(f"\nGET key={key}")

        if key in self.cache:
            # The key exists, so this node was found in O(1) time.
            node = self.cache[key]
            print(f"  Found key={key}, value={node.val}")

            # Since this key was just accessed, it becomes
            # the most recently used item.
            self.remove(node)
            self.insert(node)

            print("  Moved key to most-recently-used position.")
            self._print_cache_state()

            return node.val

        # The key does not exist in the cache.
        print("  Key not found -> return -1")
        self._print_cache_state()

        return -1

    def put(self, key: int, value: int) -> None:
        print(f"\nPUT key={key}, value={value}")

        if key in self.cache:
            # The key already exists.
            # Remove its old node before replacing it with a new node.
            print("  Key already exists -> remove old node.")
            self.remove(self.cache[key])

        # Create the node and store it in the hash map.
        self.cache[key] = Node(key, value)

        # A newly inserted/updated key is the most recently used.
        self.insert(self.cache[key])
        print("  Inserted key at most-recently-used position.")

        if len(self.cache) > self.cap:
            # The node immediately after the left dummy node
            # is the least recently used node.
            lru = self.left.next

            print(
                f"  Capacity exceeded -> evict LRU key={lru.key}, "
                f"value={lru.val}"
            )

            self.remove(lru)
            del self.cache[lru.key]

        self._print_cache_state()

    def _print_cache_state(self):
        # Print-only helper for visualizing the existing linked list.
        # It does NOT perform any cache logic.
        nodes = []
        current = self.left.next

        while current != self.right:
            nodes.append(f"{current.key}:{current.val}")
            current = current.next

        if nodes:
            print("  Cache order (LRU -> MRU): " + " -> ".join(nodes))
        else:
            print("  Cache order (LRU -> MRU): empty")

        print(f"  Keys in hash map: {list(self.cache.keys())}")


"""
// Java Solution
class Solution {
    class Node {
        int key;
        int val;
        Node prev;
        Node next;

        Node(int key, int val) {
            this.key = key;
            this.val = val;
        }
    }

    class LRUCache {
        int cap;
        HashMap<Integer, Node> cache;

        Node left;
        Node right;

        LRUCache(int capacity) {
            this.cap = capacity;
            this.cache = new HashMap<>();

            this.left = new Node(0, 0);
            this.right = new Node(0, 0);

            this.left.next = this.right;
            this.right.prev = this.left;
        }

        void remove(Node node) {
            Node prev = node.prev;
            Node nxt = node.next;

            prev.next = nxt;
            nxt.prev = prev;
        }

        void insert(Node node) {
            Node prev = this.right.prev;
            Node nxt = this.right;

            prev.next = node;
            nxt.prev = node;

            node.next = nxt;
            node.prev = prev;
        }

        int get(int key) {
            if (cache.containsKey(key)) {
                remove(cache.get(key));
                insert(cache.get(key));
                return cache.get(key).val;
            }

            return -1;
        }

        void put(int key, int value) {
            if (cache.containsKey(key)) {
                remove(cache.get(key));
            }

            cache.put(key, new Node(key, value));
            insert(cache.get(key));

            if (cache.size() > cap) {
                Node lru = left.next;
                remove(lru);
                cache.remove(lru.key);
            }
        }
    }
}
"""


if __name__ == "__main__":
    # Test 1: Standard LRU Cache example.
    cache = LRUCache(2)

    cache.put(1, 1)
    cache.put(2, 2)

    print(f"Test 1 - get(1): {cache.get(1)}")  # 1
    print("-----------------")

    cache.put(3, 3)  # Evicts key 2.
    print(f"Test 1 - get(2): {cache.get(2)}")  # -1
    print("-----------------")

    cache.put(4, 4)  # Evicts key 1.
    print(f"Test 1 - get(1): {cache.get(1)}")  # -1
    print("-----------------")

    print(f"Test 1 - get(3): {cache.get(3)}")  # 3
    print("-----------------")

    print(f"Test 1 - get(4): {cache.get(4)}")  # 4
    print("-----------------")

    # # Test 2: Updating an existing key.
    # cache = LRUCache(2)

    # cache.put(1, 10)
    # cache.put(2, 20)

    # print(f"Test 2 - get(1): {cache.get(1)}")  # 10
    # print("-----------------")

    # cache.put(1, 100)

    # print(f"Test 2 - get(1): {cache.get(1)}")  # 100
    # print("-----------------")

    # cache.put(3, 30)  # Evicts key 2.
    # print(f"Test 2 - get(2): {cache.get(2)}")  # -1
    # print("-----------------")

    # # Test 3: Capacity of 1.
    # cache = LRUCache(1)

    # cache.put(1, 1)
    # cache.put(2, 2)  # Evicts key 1.

    # print(f"Test 3 - get(1): {cache.get(1)}")  # -1
    # print("-----------------")

    # print(f"Test 3 - get(2): {cache.get(2)}")  # 2
    # print("-----------------")