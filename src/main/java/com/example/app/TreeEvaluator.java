package com.example.app;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.*;

public final class TreeEvaluator {

    public static BigDecimal evaluate(StringTree tree) {
        return evaluate(tree, Map.of(), MathContext.DECIMAL64);
    }

    public static BigDecimal evaluate(StringTree tree, Map<String, BigDecimal> vars, MathContext mc) {
        return eval(tree.root(), vars, mc);
    }

    private static BigDecimal eval(StringTree.Node n, Map<String, BigDecimal> vars, MathContext mc) {
        if (n == null)
            throw new IllegalArgumentException("Null node encountered");

        // leaf?
        if (n.left == null && n.right == null) {
            if (isNumber(n.value))
                return new BigDecimal(n.value, mc);
            BigDecimal v = vars.get(n.value);
            if (v == null)
                throw new IllegalArgumentException("Unknown variable: " + n.value);
            return v;
        }

        // operator/function node
        String op = n.value;

        if (!Operators.isOperator(op))
            throw new IllegalArgumentException("Unknown operator/function: " + op);

        int ar = Operators.meta(op).arity;
        List<BigDecimal> args = new ArrayList<>(ar);

        if (ar == 1) {
            args.add(eval(n.left, vars, mc));
        } else if (ar == 2) {
            BigDecimal left = eval(n.left, vars, mc);
            BigDecimal right = eval(n.right, vars, mc);
            args.add(left);
            args.add(right);
        } else {
            throw new IllegalStateException("Unsupported arity: " + ar);
        }

        return Operators.get(op).apply(args, mc);
    }

    private static boolean isNumber(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!Character.isDigit(c) && c != '.')
                return false;
        }
        return !s.isEmpty();
    }
}
