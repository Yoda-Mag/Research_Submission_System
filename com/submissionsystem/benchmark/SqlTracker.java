package com.submissionsystem.benchmark;

/**
 * Counts SQL operations issued by the Database class.
 * Each call to Database.* increments the appropriate counter.
 */
public class SqlTracker {

    private static long inserts = 0;
    private static long selects = 0;
    private static long updates = 0;
    private static boolean enabled = false;

    public static void enable()  { enabled = true; }
    public static void disable() { enabled = false; }

    public static void recordInsert() { if (enabled) inserts++; }
    public static void recordSelect() { if (enabled) selects++; }
    public static void recordUpdate() { if (enabled) updates++; }

    public static void reset() {
        inserts = 0;
        selects = 0;
        updates = 0;
    }

    public static long getInserts() { return inserts; }
    public static long getSelects() { return selects; }
    public static long getUpdates() { return updates; }
    public static long getTotal()   { return inserts + selects + updates; }
}