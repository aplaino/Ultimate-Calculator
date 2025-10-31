package com.example.app;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.List;

@FunctionalInterface
public interface Operator {
    BigDecimal apply(List<BigDecimal> args, MathContext mc);

    // convenience: arity & precedence metadata kept in a registry (see Operators)
}
