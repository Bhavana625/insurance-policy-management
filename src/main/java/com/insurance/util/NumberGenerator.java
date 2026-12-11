package com.insurance.util;

import java.util.UUID;

/** Generates readable unique numbers such as POL-3F9A21BC or CLM-77D01E4A. */
public final class NumberGenerator {

    private NumberGenerator() { }

    public static String next(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
