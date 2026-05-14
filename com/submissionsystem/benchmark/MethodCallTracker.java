package com.submissionsystem.benchmark;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tracks method invocation counts across the system.
 *
 * Each tracked method calls record("ClassName.methodName") at its top.
 * The benchmark harness reads the counter map and resets between iterations.
 *
 * This is the simplest way to count "messages exchanged" between lifelines
 * in the sequence diagram empirically.
 */
public class MethodCallTracker {

    private static final Map<String, Long> counts = new LinkedHashMap<>();
    private static boolean enabled = false;

    public static void enable()  { enabled = true; }
    public static void disable() { enabled = false; }

    public static void record(String label) {
        if (!enabled) return;
        counts.merge(label, 1L, Long::sum);
    }

    public static void reset() {
        counts.clear();
    }

    public static Map<String, Long> snapshot() {
        return new LinkedHashMap<>(counts);
    }

    public static long total() {
        long sum = 0;
        for (long v : counts.values()) sum += v;
        return sum;
    }
}