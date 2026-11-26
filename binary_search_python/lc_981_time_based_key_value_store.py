import json
class TimeMap:

    def __init__(self):
        # Dictionary that maps:
        # key -> list of [value, timestamp]
        #
        # Example:
        # {
        #     "foo": [["bar", 1], ["bar2", 4]]
        # }
        #
        # The timestamps are guaranteed to be inserted in increasing order,
        # so each list remains sorted by timestamp.
        self.store = {}

    def set(self, key: str, value: str, timestamp: int) -> None:
        print('------')
        print(f'set(), key = {key}, value = {value}, timestamp = {timestamp}')
        print('self.store before set()')
        # print(json.dumps(self.store, indent=4))
        print(self.store)
        # If this key has never been seen before,
        # create an empty list for it.
        if key not in self.store:
            print(f'key "{key}" not in self.store')
            self.store[key] = []

        # Store the value together with its timestamp.
        self.store[key].append([value, timestamp])
        print('self.store after set()')
        print(self.store)
        print('end set()')
        print('------')

    def get(self, key: str, timestamp: int) -> str:
        print('------')
        print(f'get(), key = {key}, timestamp = {timestamp}')

        # Default result if no valid timestamp is found.
        res = ""

        # Get all stored values for this key.
        # If the key doesn't exist, return an empty list.
        values = self.store.get(key, [])
        print('Get all stored values for this key.')
        print('values:')
        print(*values)
        print(*list(range(len(values))))

        # -----------------------------
        # Binary Search
        #
        # We want the value whose timestamp is the
        # largest timestamp <= requested timestamp.
        # -----------------------------
        l, r = 0, len(values) - 1

        while l <= r:
            print('--')
            print('enter while loop')
            print(f'l = {l} ; r = {r}')
            m = (l + r) // 2

            print(f'm = {m} ; values[m] = {values[m]}')

            # If this timestamp is valid,
            # save its value and continue searching right
            # to find a later valid timestamp.
            if values[m][1] <= timestamp:
                print('values[m][1] <= timestamp is True')
                res = values[m][0]
                print(f'res update to {res}')
                print('search right')
                l = m + 1
            else:
                print('values[m][1] <= timestamp is False')
                # Current timestamp is too large,
                # search the left half.
                print('search left, current timestamp too large')
                r = m - 1
            print(f'l = {l} ; r = {r}')
            print('while loop end')
        print(f'final res = {res}')
        print('end get()')
        return res


if __name__ == "__main__":
    solution = TimeMap()

    # # Test 1: Basic example from the problem
    # solution.set("foo", "bar", 1)
    # print(f"Test 1: {solution.get('foo', 1)}")      # Expected: bar
    # print("-----------------")

    # # Test 2: Timestamp between stored values
    # print(f"Test 2: {solution.get('foo', 3)}")      # Expected: bar
    # print("-----------------")

    # # Test 3: Add another value for same key
    # solution.set("foo", "bar2", 4)
    # print(f"Test 3: {solution.get('foo', 4)}")      # Expected: bar2
    # print("-----------------")

    # # Test 4: Timestamp after latest value
    # print(f"Test 4: {solution.get('foo', 5)}")      # Expected: bar2
    # print("-----------------")

    # # Test 5: Timestamp before first insertion
    # print(f"Test 5: {solution.get('foo', 0)}")      # Expected:
    # print("-----------------")

    # # Test 6: Key does not exist
    # print(f"Test 6: {solution.get('missing', 10)}")  # Expected:
    # print("-----------------")

    # # Test 7: Different key
    # solution.set("love", "high", 10)
    # print(f"Test 7: {solution.get('love', 10)}")    # Expected: high
    # print("-----------------")

    # # Test 8: Query before first timestamp for another key
    # print(f"Test 8: {solution.get('love', 5)}")     # Expected:
    # print("-----------------")

    # # Test 9: Add another value to same key
    # solution.set("love", "low", 20)
    # print(f"Test 9: {solution.get('love', 15)}")    # Expected: high
    # print("-----------------")

    # # Test 10: Exact match for latest timestamp
    # print(f"Test 10: {solution.get('love', 20)}")   # Expected: low
    # print("-----------------")

    # # Test 11: Timestamp beyond latest
    # print(f"Test 11: {solution.get('love', 100)}")  # Expected: low
    # print("-----------------")

    # # Test 12: Multiple queries on existing key
    # print(f"Test 12: {solution.get('foo', 2)}")     # Expected: bar

# Test 13: Populate 10 elements into a single key 'multi_key'
    multi_data = [
        ("v10", 10), ("v20", 20), ("v30", 30), ("v40", 40), ("v50", 50),
        ("v60", 60), ("v70", 70), ("v80", 80), ("v90", 90), ("v100", 100)
    ]
    for val, ts in multi_data:
        solution.set("multi_key", val, ts)
    
    # Test 14: Exact match on first element
    print(f"Test 14: {solution.get('multi_key', 10)}")   # Expected: v10
    print("-----------------")

    # Test 15: Exact match on middle element
    print(f"Test 15: {solution.get('multi_key', 50)}")   # Expected: v50
    print("-----------------")

    print(f"Test 15.1: {solution.get('multi_key', 85)}")   # Expected: v80
    print("-----------------")

    # # Test 16: Exact match on last element
    # print(f"Test 16: {solution.get('multi_key', 100)}")  # Expected: v100
    # print("-----------------")

    # # Test 17: Query between middle elements (should floor to lower timestamp)
    # print(f"Test 17: {solution.get('multi_key', 55)}")   # Expected: v50
    # print("-----------------")

    # # Test 18: Query near lower boundary (between 10 and 20)
    # print(f"Test 18: {solution.get('multi_key', 12)}")   # Expected: v10
    # print("-----------------")

    # # Test 19: Query near upper boundary (between 90 and 100)
    # print(f"Test 19: {solution.get('multi_key', 99)}")   # Expected: v90
    # print("-----------------")

    # # Test 20: Query timestamp strictly less than the smallest timestamp
    # print(f"Test 20: {solution.get('multi_key', 5)}")    # Expected: 
    # print("-----------------")

    # # Test 21: Query timestamp strictly greater than the largest timestamp
    # print(f"Test 21: {solution.get('multi_key', 200)}")  # Expected: v100
    # print("-----------------")