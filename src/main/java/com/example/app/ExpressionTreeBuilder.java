package com.example.app;

import java.util.*;
import java.util.regex.Pattern;

public final class ExpressionTreeBuilder {

    // Public API: parse infix and return your StringTree
    public static StringTree fromInfix(String expr) {
        List<String> tokens = tokenize(expr);
        List<String> postfix = toPostfix(tokens);
        return fromPostfix(postfix);
    }

    // Tokenizer with unary minus detection
    private static List<String> tokenize(String s) {
        List<String> out = new ArrayList<>();
        StringBuilder buf = new StringBuilder();
        String prev = null;

        // Simple scan: numbers, identifiers, operators, parentheses, commas
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);

            if (Character.isWhitespace(c))
                continue;

            if (Character.isDigit(c) || c == '.') {
                buf.setLength(0);
                buf.append(c);
                while (i + 1 < s.length()) {
                    char d = s.charAt(i + 1);
                    if (Character.isDigit(d) || d == '.') {
                        buf.append(d);
                        i++;
                    } else
                        break;
                }
                out.add(buf.toString());
                prev = buf.toString();
            } else if (Character.isLetter(c)) {
                buf.setLength(0);
                buf.append(c);
                while (i + 1 < s.length()) {
                    char d = s.charAt(i + 1);
                    if (Character.isLetterOrDigit(d) || d == '_') {
                        buf.append(d);
                        i++;
                    } else
                        break;
                }
                out.add(buf.toString()); // function name or variable
                prev = buf.toString();
            } else if (c == '(' || c == ')' || c == ',') {
                out.add(String.valueOf(c));
                prev = String.valueOf(c);
            } else {
                String op = String.valueOf(c);
                // Detect unary minus -> "u-"
                if (op.equals("-")) {
                    if (prev == null ||
                            prev.equals("(") ||
                            prev.equals(",") ||
                            Operators.isOperator(prev)) {
                        op = "u-";
                    }
                }
                out.add(op);
                prev = op;
            }
        }
        return out;
    }

    // Shunting-yard to postfix (supports functions f(…))
    private static List<String> toPostfix(List<String> t) {
        List<String> out = new ArrayList<>();
        Deque<String> ops = new ArrayDeque<>();

        for (int i = 0; i < t.size(); i++) {
            String x = t.get(i);

            if (isNumber(x) || isVariable(x)) {
                out.add(x);
            } else if (x.equals(",")) {
                while (!ops.isEmpty() && !ops.peek().equals("("))
                    out.add(ops.pop());
            } else if (x.equals("(")) {
                ops.push(x);
            } else if (x.equals(")")) {
                while (!ops.isEmpty() && !ops.peek().equals("("))
                    out.add(ops.pop());
                if (ops.isEmpty())
                    throw new IllegalArgumentException("Mismatched parens");
                ops.pop(); // pop "("
                // if top is function, move it to output
                if (!ops.isEmpty() && isFunction(ops.peek()))
                    out.add(ops.pop());
            } else if (isFunction(x)) {
                ops.push(x);
            } else if (Operators.isOperator(x)) {
                while (!ops.isEmpty() && Operators.isOperator(ops.peek())) {
                    var top = ops.peek();
                    var mt = Operators.meta(top);
                    var mx = Operators.meta(x);
                    boolean pop = (!mx.rightAssoc && mx.precedence <= mt.precedence) ||
                            (mx.rightAssoc && mx.precedence < mt.precedence);
                    if (pop)
                        out.add(ops.pop());
                    else
                        break;
                }
                ops.push(x);
            } else {
                throw new IllegalArgumentException("Unknown token: " + x);
            }
        }

        while (!ops.isEmpty()) {
            String op = ops.pop();
            if (op.equals("(") || op.equals(")"))
                throw new IllegalArgumentException("Mismatched parens");
            out.add(op);
        }
        return out;
    }

    private static boolean isNumber(String x) {
        return Pattern.matches("[0-9]+(\\.[0-9]+)?", x);
    }

    // Variables are bare identifiers not known operators and not followed
    // immediately by '(' (handled in tokenize/toPostfix)
    private static boolean isVariable(String x) {
        if (Operators.isOperator(x))
            return false;
        return Character.isLetter(x.charAt(0));
    }

    // A function is an identifier that is registered in Operators *and* not a basic
    // operator
    private static boolean isFunction(String x) {
        // we’ll treat any identifier in Operators that isn’t a symbolic operator as a
        // function
        if (Operators.isOperator(x) && Operators.meta(x).arity >= 1) {
            // If the name is alphabetic (e.g., sqrt, max), call it a function for
            // shunting-yard
            return Character.isLetter(x.charAt(0));
        }
        return false;
    }

    // Build a tree from postfix (n-ary via arity metadata)
    private static StringTree fromPostfix(List<String> postfix) {
        Deque<StringTree.Node> st = new ArrayDeque<>();
        for (String tok : postfix) {
            if (Operators.isOperator(tok) && !Character.isLetter(tok.charAt(0))) {
                // symbolic operator (like +,*,/,^,u-)
                int ar = Operators.meta(tok).arity;
                StringTree.Node n = new StringTree.Node(tok);
                if (ar == 2) {
                    var right = st.pop();
                    var left = st.pop();
                    n.left = left;
                    n.right = right;
                } else if (ar == 1) {
                    var child = st.pop();
                    n.left = child; // store unary in left
                } else {
                    throw new IllegalStateException("Unsupported arity: " + ar);
                }
                st.push(n);
            } else if (Operators.isOperator(tok) && Character.isLetter(tok.charAt(0))) {
                // function token like sqrt, max (use left/right for arity<=2)
                int ar = Operators.meta(tok).arity;
                StringTree.Node n = new StringTree.Node(tok);
                if (ar == 2) {
                    var right = st.pop();
                    var left = st.pop();
                    n.left = left;
                    n.right = right;
                } else if (ar == 1) {
                    var child = st.pop();
                    n.left = child;
                } else {
                    throw new IllegalStateException("Only unary/binary functions shown here");
                }
                st.push(n);
            } else {
                st.push(new StringTree.Node(tok)); // number or variable
            }
        }
        if (st.size() != 1)
            throw new IllegalStateException("Bad expression");
        return new StringTree(st.pop());
    }
}
