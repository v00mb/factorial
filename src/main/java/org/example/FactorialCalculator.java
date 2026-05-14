package org.example;

import java.math.BigInteger;

public class FactorialCalculator {
    public BigInteger calculate(int n) {
        if (n < 0) throw new IllegalArgumentException("Negative numbers not supported");
        BigInteger r = BigInteger.ONE;
        for (int i = 2; i <= n; i++) {
            r = r.multiply(BigInteger.valueOf(i));
        }
        return r;
    }

}