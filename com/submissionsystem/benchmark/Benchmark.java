package com.submissionsystem.benchmark;

import com.submissionsystem.controller.SubmissionController;
import com.submissionsystem.decision.DecisionTableEvaluator;
import com.submissionsystem.model.Researcher;
import com.submissionsystem.model.SubmissionData;
import com.submissionsystem.persistence.Database;
import com.submissionsystem.service.EvaluationManager;
import com.submissionsystem.service.NotificationService;
import com.submissionsystem.service.ReviewerManager;
import com.submissionsystem.service.Validator;
import com.submissionsystem.ui.UI;

import java.io.OutputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Benchmark harness for Task 6.
 *
 * Runs the 4 scenarios N times with reviewer workloads reset BEFORE each
 * iteration so every iteration exercises the same end-to-end workflow
 * (not an early-exit path due to exhausted reviewer pool).
 *
 * Output:
 *   - benchmark_optimised.csv      (summary statistics)
 *   - benchmark_optimised_raw.csv  (per-iteration timings)
 *
 * Usage:
 *   java -cp "out;lib\*" com.submissionsystem.benchmark.ResetDb
 *   java -cp "out;lib\*" com.submissionsystem.benchmark.Benchmark
 */
public class Benchmark {

    private static final int ITERATIONS   = 1000;
    private static final int WARMUP       = 50;
    private static final String CSV_FILE  = "benchmark_optimised.csv";
    private static final String RAW_FILE  = "benchmark_optimised_raw.csv";
    private static final String BRANCH_LABEL = "OPTIMISED";

    public static void main(String[] args) throws Exception {
        System.out.println("=============================================================");
        System.out.println(" Task 6 Benchmark — " + BRANCH_LABEL);
        System.out.println(" Iterations: " + ITERATIONS + " (after " + WARMUP + " warm-up runs)");
        System.out.println("=============================================================");

        // Construct the system once. Database connection is reused across iterations.
        Database               database            = new Database();
        Validator              validator           = new Validator();
        ReviewerManager        reviewerManager     = new ReviewerManager(database);
        DecisionTableEvaluator decisionTable       = new DecisionTableEvaluator();
        NotificationService    notificationService = new NotificationService();

        EvaluationManager evaluationManager = new EvaluationManager(
                database, reviewerManager, decisionTable, notificationService);

        SubmissionController controller = new SubmissionController(
                validator, database, evaluationManager, decisionTable, notificationService);

        UI ui = new UI(controller);

        List<SubmissionData> scenarios = buildScenarios();

        // Silence stdout during benchmarking
        PrintStream originalOut = System.out;
        PrintStream nullOut = new PrintStream(new OutputStream() {
            @Override public void write(int b) { /* discard */ }
        });

        // === WARM-UP ===
        originalOut.println("[Benchmark] Warming up (" + WARMUP + " iterations)...");
        System.setOut(nullOut);
        for (int i = 0; i < WARMUP; i++) {
            database.resetReviewerWorkloadsForBenchmark();
            runScenarios(scenarios, ui);
        }
        System.setOut(originalOut);

        // === MEASURED RUNS ===
        originalOut.println("[Benchmark] Running " + ITERATIONS + " measured iterations...");
        long[] iterationTimes = new long[ITERATIONS];

        MethodCallTracker.reset();
        SqlTracker.reset();
        MethodCallTracker.enable();
        SqlTracker.enable();

        System.setOut(nullOut);
        long globalStart = System.nanoTime();
        for (int i = 0; i < ITERATIONS; i++) {
            // Reset workloads BEFORE timing — this is benchmark setup, not measured
            database.resetReviewerWorkloadsForBenchmark();
            long iterStart = System.nanoTime();
            runScenarios(scenarios, ui);
            iterationTimes[i] = System.nanoTime() - iterStart;
        }
        long globalElapsed = System.nanoTime() - globalStart;
        System.setOut(originalOut);

        MethodCallTracker.disable();
        SqlTracker.disable();

        // === STATISTICS ===
        long sum   = 0;
        long min   = Long.MAX_VALUE;
        long max   = Long.MIN_VALUE;
        for (long t : iterationTimes) {
            sum += t;
            if (t < min) min = t;
            if (t > max) max = t;
        }
        double meanNs = (double) sum / ITERATIONS;

        double sqDevSum = 0.0;
        for (long t : iterationTimes) {
            double dev = t - meanNs;
            sqDevSum += dev * dev;
        }
        double stdDevNs = Math.sqrt(sqDevSum / ITERATIONS);

        // === CONSOLE SUMMARY ===
        Locale L = Locale.ROOT;
        originalOut.println();
        originalOut.println("=============================================================");
        originalOut.println(" Results Summary");
        originalOut.println("=============================================================");
        originalOut.printf(L, " Total elapsed:           %.3f s%n", globalElapsed / 1e9);
        originalOut.printf(L, " Mean per iteration:      %.3f ms%n", meanNs / 1e6);
        originalOut.printf(L, " Std dev per iteration:   %.3f ms%n", stdDevNs / 1e6);
        originalOut.printf(L, " Min iteration:           %.3f ms%n", min / 1e6);
        originalOut.printf(L, " Max iteration:           %.3f ms%n", max / 1e6);
        originalOut.println();
        originalOut.println(" Method call counts (across all " + ITERATIONS + " iterations):");
        Map<String, Long> callCounts = MethodCallTracker.snapshot();
        for (Map.Entry<String, Long> entry : callCounts.entrySet()) {
            originalOut.printf(L, "   %-50s %,d%n", entry.getKey(), entry.getValue());
        }
        originalOut.printf(L, "   %-50s %,d%n", "TOTAL", MethodCallTracker.total());
        originalOut.println();
        originalOut.println(" SQL operation counts (across all " + ITERATIONS + " iterations):");
        originalOut.printf(L, "   %-50s %,d%n", "INSERTs", SqlTracker.getInserts());
        originalOut.printf(L, "   %-50s %,d%n", "SELECTs", SqlTracker.getSelects());
        originalOut.printf(L, "   %-50s %,d%n", "UPDATEs", SqlTracker.getUpdates());
        originalOut.printf(L, "   %-50s %,d%n", "TOTAL SQL", SqlTracker.getTotal());

        // === CSV OUTPUT (Locale.ROOT to force '.' as decimal separator) ===
        try (PrintWriter csv = new PrintWriter(CSV_FILE)) {
            csv.println("metric,value");
            csv.println("branch," + BRANCH_LABEL);
            csv.println("iterations," + ITERATIONS);
            csv.println("warmup," + WARMUP);
            csv.printf(L, "total_elapsed_s,%.6f%n", globalElapsed / 1e9);
            csv.printf(L, "mean_ms,%.6f%n", meanNs / 1e6);
            csv.printf(L, "stddev_ms,%.6f%n", stdDevNs / 1e6);
            csv.printf(L, "min_ms,%.6f%n", min / 1e6);
            csv.printf(L, "max_ms,%.6f%n", max / 1e6);
            csv.println("sql_inserts," + SqlTracker.getInserts());
            csv.println("sql_selects," + SqlTracker.getSelects());
            csv.println("sql_updates," + SqlTracker.getUpdates());
            csv.println("sql_total,"   + SqlTracker.getTotal());
            csv.println("method_call_total," + MethodCallTracker.total());
            for (Map.Entry<String, Long> entry : callCounts.entrySet()) {
                csv.println("call_" + entry.getKey() + "," + entry.getValue());
            }
        }

        try (PrintWriter raw = new PrintWriter(RAW_FILE)) {
            raw.println("iteration,time_ns,time_ms");
            for (int i = 0; i < ITERATIONS; i++) {
                raw.printf(L, "%d,%d,%.6f%n", i, iterationTimes[i], iterationTimes[i] / 1e6);
            }
        }

        originalOut.println();
        originalOut.println("[Benchmark] Wrote summary to: " + CSV_FILE);
        originalOut.println("[Benchmark] Wrote raw timings to: " + RAW_FILE);

        database.close();
    }

    /**
     * Builds the 4 scenarios as submission data objects.
     */
    private static List<SubmissionData> buildScenarios() {
        List<SubmissionData> list = new ArrayList<>();

        Researcher r1 = new Researcher("U001", "Dr. Thabo Mokoena", "thabo@up.ac.za");
        list.add(new SubmissionData("SUB-2026-001",
            "Deep Learning Approaches for Code Smell Detection",
            "This paper presents a novel approach using transformer models...",
            "PDF", r1));

        Researcher r2 = new Researcher("U002", "Ms. Lerato Sithole", "lerato@up.ac.za");
        list.add(new SubmissionData("SUB-2026-002",
            "Quantum Computing in Database Optimisation",
            "", "PDF", r2));

        Researcher r3 = new Researcher("U003", "Mr. Sipho Zulu", "sipho@up.ac.za");
        list.add(new SubmissionData("SUB-2026-003",
            "Blockchain in Healthcare Data Management",
            "This paper examines distributed ledger technology...",
            "PAGES", r3));

        Researcher r4 = new Researcher("U004", "Prof. Nandi Dube", "nandi@up.ac.za");
        list.add(new SubmissionData("SUB-2026-004",
            "Formal Verification of Microservices Architectures",
            "We propose a Z-notation based verification framework...",
            "DOCX", r4));

        return list;
    }

    private static void runScenarios(List<SubmissionData> scenarios, UI ui) {
        for (SubmissionData data : scenarios) {
            data.getResearcher().submitResearchOutput(data, ui);
        }
    }
}