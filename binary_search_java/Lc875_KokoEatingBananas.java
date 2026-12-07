// Run: java Lc875_KokoEatingBananas.java

import java.util.*;

public class Lc875_KokoEatingBananas {

    // Print-only helper: shows a double with exactly 3 decimal places, rounding half up
    // (1.0005 -> 1.001, 1.0004 -> 1.000, 7.0 / 3 -> 2.333).
    // It does NOT take part in the solution logic; the solution keeps full precision.
    // Java note: Locale.ROOT makes the decimal point always '.', whatever the computer's
    // language settings (some would print 2,333).
    private static String fmt(double x) {
        return String.format(Locale.ROOT, "%.3f", x);
    }

    // LeetCode 875. Koko Eating Bananas
    // Koko eats from one pile per hour, at most k bananas from it (a smaller pile takes the
    // whole hour). Return the smallest integer speed k that eats every pile within h hours.
    static class Solution {

        // Classic algorithm: Binary Search on the answer.
        // Main idea: instead of searching an array, search the range of possible speeds 1..max(piles).
        // For one speed m, the hours needed are easy to count: each pile p takes ceil(p / m) hours.
        // Why it works: a faster speed never needs more hours, so the speeds that finish in time
        // form one block on the right ("too slow ... too slow, ok, ok ... ok"). One check of the
        // middle speed m tells which half to drop:
        //  - hours <= h: m works -> remember it, then look for a smaller speed (left half).
        //  - hours > h: m is too slow -> every speed <= m is too slow too (right half).
        // Speed max(piles) always works (each pile takes 1 hour, and h >= piles.length), so it is
        // the starting answer.
        // Time: O(n log M), M = max(piles): about log2(M) passes, and each pass visits all n piles.
        // Space: O(1): only l, r, m, res and hours are stored.
        public int minEatingSpeed(int[] piles, int h) {
            System.out.println("Input: piles = " + Arrays.toString(piles) + ", h = " + h);

            // Python: l, r = 1, max(piles)
            int l = 1;
            System.out.println("int l = 1");
            System.out.println("  slowest speed to try: 1 banana per hour");

            // max(piles) over an int[] -> a plain for loop.
            // Starting at 0 is safe: every pile has at least 1 banana, so the first pile replaces it.
            int r = 0;
            System.out.println("\n=== r = max(piles): scan every pile for the largest one ===");
            System.out.println("int r = 0");
            for (int p : piles) {
                // Print-only: r before this pass, to show before -> after
                int prevR = r;
                r = Math.max(r, p);
                if (r != prevR) {
                    System.out.println("--- p = " + p + " --- r = Math.max(r, p) = Math.max(" + prevR + ", " + p
                            + ") -> bigger pile -> r: " + prevR + " -> " + r);
                } else {
                    System.out.println("--- p = " + p + " --- r = Math.max(r, p) = Math.max(" + prevR + ", " + p
                            + ") -> not bigger -> r stays " + r);
                }
            }
            // Print-only: explain why the for loop ended
            System.out.println("p reached the end of piles");
            System.out.println("  all " + piles.length + " piles checked -> max(piles) = " + r
                    + " -> fastest speed worth trying (any faster still takes 1 hour per pile)");

            int res = r;
            System.out.println("\nint res = r");
            System.out.println("  speed " + r + " always works (1 hour per pile) -> starting answer res = " + res);

            // l <= r means at least one speed in l..r is still untried.
            while (l <= r) {
                System.out.println("\n=== l = " + l + ", r = " + r + " (speeds still to try: " + l + ".." + r
                        + "), res = " + res + " ===");

                // Python: m = (l + r) // 2
                // Java note: l + r can go past Integer.MAX_VALUE (about 2.1 billion) in Java when both
                // are large, and the sum wraps around to a negative number. l + (r - l) / 2 never adds
                // two big numbers, so it cannot overflow. Here r <= max(piles) <= 10^9, so l + r <= 2 * 10^9
                // would still just fit, but the safe form is the habit.
                // Another common safe form: (l + r) >>> 1 (unsigned shift).
                // Java note: it gives the same m as Python's (l + r) // 2: r - l is never negative
                // inside the loop, so Java's / rounds down here just like Python's //.
                int m = l + (r - l) / 2;
                System.out.println("int m = l + (r - l) / 2");
                System.out.println("  " + l + " + (" + r + " - " + l + ") / 2 = " + l + " + " + (r - l) + " / 2 = "
                        + l + " + " + ((r - l) / 2) + " = " + m + " -> try speed " + m + " bananas per hour");

                // Java note: hours is a long, not an int. Python ints never overflow, but here
                // piles.length <= 10^4 and piles[i] <= 10^9, so at speed 1 the total can reach
                // 10^4 * 10^9 = 10^13, far past Integer.MAX_VALUE (about 2.1 * 10^9). An int would
                // wrap around to a wrong (even negative) total, and hours <= h would wrongly be true.
                long hours = 0;
                System.out.println("long hours = 0");
                for (int p : piles) {
                    // Print-only: hours before this pile, to show before -> after
                    long prevHours = hours;
                    // Python: hours += math.ceil(p/m)
                    // Java note: the (double) cast matters. p / m with two ints is integer division,
                    // which rounds down before Math.ceil sees it (7 / 4 = 1, so ceil gives 1, not 2).
                    // Python 3's / always divides as decimals, so it needs no cast.
                    // Java note: Math.ceil returns a double, so it is cast back to long before adding.
                    // Java note: the usual integer-only form is (p + m - 1) / m, which rounds up
                    // without floating point.
                    hours += (long) Math.ceil((double) p / m);
                    System.out.println("--- p = " + p + " --- hours += (long) Math.ceil((double) p / m): ceil("
                            + p + " / " + m + ") = ceil(" + fmt((double) p / m) + ") = " + (hours - prevHours)
                            + " hour(s) for this pile -> hours: " + prevHours + " -> " + hours);
                }
                // Print-only: explain why the for loop ended
                System.out.println("p reached the end of piles");
                System.out.println("  all " + piles.length + " piles eaten at speed " + m + " -> hours = " + hours
                        + " (allowed h = " + h + ")");

                if (hours <= h) {
                    System.out.println("hours <= h");
                    System.out.println("  " + hours + " <= " + h + " -> speed " + m
                            + " finishes in time -> remember it, then try slower speeds (left half)");
                    // Print-only: res before the update, to show before -> after
                    int prevRes = res;
                    // Original-code quirk: Math.min(res, m) always picks m. Every m tried after an
                    // r = m - 1 step is at most the new r, so it is smaller than every speed that
                    // already worked, and res only ever holds a speed that worked (or max(piles)).
                    // Usual interview form:
                    //     res = m;
                    res = Math.min(res, m);
                    System.out.println("res = Math.min(res, m)");
                    System.out.println("  Math.min(" + prevRes + ", " + m + ") = " + res + " -> res: " + prevRes
                            + " -> " + res + " (slowest speed that finished in time so far)");

                    // Print-only: r before the move, to show before -> after
                    int prevR = r;
                    r = m - 1;
                    System.out.println("r = m - 1");
                    System.out.println("  r: " + prevR + " -> " + r + ", l = " + l);
                // Original-code quirk: the second check hours > h is always true when it is reached
                // (hours <= h already failed), so no third case exists and no print-only else is needed.
                // Usual interview form:
                //     } else {
                } else if (hours > h) {
                    System.out.println("hours > h");
                    System.out.println("  " + hours + " > " + h + " -> speed " + m
                            + " is too slow -> every speed <= " + m + " is too slow too -> try faster speeds (right half)");
                    // Print-only: l before the move, to show before -> after
                    int prevL = l;
                    l = m + 1;
                    System.out.println("l = m + 1");
                    System.out.println("  l: " + prevL + " -> " + l + ", r = " + r);
                }

                System.out.println("End of this pass: l = " + l + ", r = " + r + ", res = " + res);
            }

            // Print-only: explain why the while loop ended
            System.out.println("\nl > r");
            System.out.println("  l = " + l + ", r = " + r + " -> the pointers crossed -> no speeds left to try");

            System.out.println("\nFinal result: " + res + " (smallest speed that eats all piles within h = "
                    + h + " hours)");
            return res;
        }
    }

    /*
    // Java Solution
    class Solution {
        public int minEatingSpeed(int[] piles, int h) {
            int l = 1;
            int r = 0;
            for (int p : piles) {
                r = Math.max(r, p);
            }
            int res = r;

            while (l <= r) {
                int m = l + (r - l) / 2;
                long hours = 0;
                for (int p : piles) {
                    hours += (long) Math.ceil((double) p / m);
                }
                if (hours <= h) {
                    res = Math.min(res, m);
                    r = m - 1;
                } else if (hours > h) {
                    l = m + 1;
                }
            }
            return res;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def minEatingSpeed(self, piles: List[int], h: int) -> int:
            l, r = 1, max(piles)
            res = r

            while(l <= r):
                m = (l + r) // 2
                hours = 0
                for p in piles:
                    hours += math.ceil(p/m)
                if hours <= h:
                    res = min(res, m)
                    r = m - 1
                elif hours > h:
                    l = m + 1
            return res
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 5 (smallest, both branches), 1, 2, 3, 4, 6, 7, 8, 9 (int overflow), 10 <<<

        // Test 1 hits every branch: max loop where r grows (p = 7) and where r stays (p = 3, 6),
        // ceil that rounds up (ceil(7 / 4) = 2) and ceil of an exact division (ceil(6 / 2) = 3),
        // hours <= h with hours == h (m = 4: 5 <= 5), hours > h (m = 2: 9 > 5, m = 3: 6 > 5),
        // and the loop ending on l > r (l = 4, r = 3).
        int[] piles1 = {7, 3, 6};
        int h1 = 5;
        System.out.println("Test 1: " + solution.minEatingSpeed(piles1, h1));    // 4
        System.out.println("-----------------");

        // // LeetCode example 1
        // int[] piles2 = {3, 6, 7, 11};
        // int h2 = 8;
        // System.out.println("Test 2: " + solution.minEatingSpeed(piles2, h2));    // 4
        // System.out.println("-----------------");

        // // LeetCode example 2: h == piles.length, so every pile must take 1 hour -> max(piles)
        // int[] piles3 = {30, 11, 23, 4, 20};
        // int h3 = 5;
        // System.out.println("Test 3: " + solution.minEatingSpeed(piles3, h3));    // 30
        // System.out.println("-----------------");

        // // LeetCode example 3
        // int[] piles4 = {30, 11, 23, 4, 20};
        // int h4 = 6;
        // System.out.println("Test 4: " + solution.minEatingSpeed(piles4, h4));    // 23
        // System.out.println("-----------------");

        // // Best test to start with: one pile, two passes. m = 2 works (ceil(3 / 2) = 2 <= 2, r moves
        // // left), m = 1 is too slow (3 > 2, l moves right), then l = 2 > r = 1 ends the loop.
        // int[] piles5 = {3};
        // int h5 = 2;
        // System.out.println("Test 5: " + solution.minEatingSpeed(piles5, h5));    // 2
        // System.out.println("-----------------");

        // // h == piles.length: only l moves until the last pass, res changes only once (to 11)
        // int[] piles6 = {3, 6, 7, 11};
        // int h6 = 4;
        // System.out.println("Test 6: " + solution.minEatingSpeed(piles6, h6));    // 11
        // System.out.println("-----------------");

        // // h is large: every speed works, so only r moves, down to speed 1
        // int[] piles7 = {3, 6, 7, 11};
        // int h7 = 100;
        // System.out.println("Test 7: " + solution.minEatingSpeed(piles7, h7));    // 1
        // System.out.println("-----------------");

        // // Smallest input: l = r = 1, one pass, then r = 0 ends the loop
        // int[] piles8 = {1};
        // int h8 = 1;
        // System.out.println("Test 8: " + solution.minEatingSpeed(piles8, h8));    // 1
        // System.out.println("-----------------");

        // // Checks why hours is a long: at m = 1, hours = 3 * 805306368 = 2415919104, which is past
        // // Integer.MAX_VALUE (2147483647). With int hours it wraps to -1879048192, hours <= h is
        // // wrongly true, and the answer would be 1 instead of 3.
        // int[] piles9 = {805306368, 805306368, 805306368};
        // int h9 = 1000000000;
        // System.out.println("Test 9: " + solution.minEatingSpeed(piles9, h9));    // 3
        // System.out.println("-----------------");

        // // Longer input: 8 piles, many passes
        // int[] piles10 = {332484035, 524908576, 855865114, 632922376, 222257295, 690155293, 112677673, 679580077};
        // int h10 = 9;
        // System.out.println("Test 10: " + solution.minEatingSpeed(piles10, h10));    // 690155293
        // System.out.println("-----------------");
    }
}
