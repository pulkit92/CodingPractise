package interview;

/**
 * Longest Valid Parentheses
 *
 * Given a string of '(' and ')', return the length of the
 * longest valid (well-formed) parentheses substring.
 *
 * Approach: Two-pass counter — O(n) time, O(1) space
 *
 * Examples:
 *   ")()())" → 4
 *   "(()"    → 2
 *   ""       → 0
 */
public class LongestValidParentheses {

    // ── Optimal: Two-pass, O(n) time, O(1) space ──────────────────────────
    public int longestValidParentheses(String s) {
        int max = 0, open = 0, close = 0;

        // Left → Right: catches extra ')'
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '(') open++;
            else close++;

            if (open == close)        max = Math.max(max, 2 * close);
            else if (close > open) { open = 0; close = 0; } // broken, reset
        }

        open = 0; close = 0;

        // Right → Left: catches extra '('
        for (int i = s.length() - 1; i >= 0; i--) {
            if (s.charAt(i) == '(') open++;
            else close++;

            if (open == close)       max = Math.max(max, 2 * open);
            else if (open > close) { open = 0; close = 0; } // broken, reset
        }

        return max;
    }

    // ── Alternative: Stack, O(n) time, O(n) space ─────────────────────────
    public int longestValidParenthesesStack(String s) {
        int max = 0;
        java.util.Deque<Integer> stack = new java.util.ArrayDeque<>();
        stack.push(-1); // base index

        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '(') {
                stack.push(i);
            } else {
                stack.pop();
                if (stack.isEmpty()) stack.push(i); // new base
                else max = Math.max(max, i - stack.peek());
            }
        }
        return max;
    }

    // ── Quick test ─────────────────────────────────────────────────────────
    public static void main(String[] args) {
        LongestValidParentheses sol = new LongestValidParentheses();

        System.out.println(sol.longestValidParentheses(")()())"));  // 4
        System.out.println(sol.longestValidParentheses("(()"));     // 2
        System.out.println(sol.longestValidParentheses(""));        // 0
        System.out.println(sol.longestValidParentheses("()"));      // 2
        System.out.println(sol.longestValidParentheses("()(()"));   // 2
    }
}
