package com.example.app;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.*;

public final class Operators {
    public static final class Meta {
        public final int arity;
        public final int precedence; // higher = binds tighter
        public final boolean rightAssoc;

        public Meta(int arity, int precedence, boolean rightAssoc) {
            this.arity = arity;
            this.precedence = precedence;
            this.rightAssoc = rightAssoc;
        }
    }

    private static final Map<String, Operator> OPS = new HashMap<>();
    private static final Map<String, Meta> META = new HashMap<>();

    static {
        // binary
        register("+", 2, 10, false, (a, mc) -> a.get(0).add(a.get(1), mc));
        register("-", 2, 10, false, (a, mc) -> a.get(0).subtract(a.get(1), mc));
        register("*", 2, 20, false, (a, mc) -> a.get(0).multiply(a.get(1), mc));
        register("/", 2, 20, false, (a, mc) -> a.get(0).divide(a.get(1), mc));
        register("^", 2, 30, true, (a, mc) -> pow(a.get(0), a.get(1), mc));

        // unary minus (internal token "u-")
        register("u-", 1, 40, true, (a, mc) -> a.get(0).negate(mc));

        // examples of functions: max(x,y), sqrt(x)
        register("max", 2, 50, false, (a, mc) -> a.get(0).max(a.get(1)));
        register("sqrt", 1, 50, false, (a, mc) -> sqrt(a.get(0), mc));
    }

    private static void register(String sym, int arity, int prec, boolean rightAssoc, Operator impl) {
        OPS.put(sym, impl);
        META.put(sym, new Meta(arity, prec, rightAssoc));
    }

    public static boolean isOperator(String t) {
        return OPS.containsKey(t);
    }

    public static Operator get(String t) {
        return OPS.get(t);
    }

    public static Meta meta(String t) {
        return META.get(t);
    }

    // integer exponent; for non-integer exponents, add a real-power impl
    private static BigDecimal pow(BigDecimal base, BigDecimal exp, MathContext mc) {
        int n = exp.intValueExact();
        BigDecimal res = BigDecimal.ONE;
        for (int i = 0; i < n; i++)
            res = res.multiply(base, mc);
        return res;
    }

    // Newton sqrt
    private static BigDecimal sqrt(BigDecimal x, MathContext mc) {
        if (x.signum() < 0)
            throw new ArithmeticException("sqrt of negative");
        if (x.signum() == 0)
            return BigDecimal.ZERO;
        BigDecimal g = new BigDecimal(Math.sqrt(x.doubleValue()), mc);
        for (int i = 0; i < 10; i++) {
            g = g.add(x.divide(g, mc)).divide(BigDecimal.valueOf(2), mc);
        }
        return g;
    }
}
