package com.submissionsystem.service;

import com.submissionsystem.benchmark.MethodCallTracker;
import com.submissionsystem.model.Reviewer;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the EvaluationManager lifeline in the sequence diagram.
 *
 * SubmissionController calls startEvaluation() and EvaluationManager
 * owns everything from that point forward:
 *
 *   SubmissionController -> EvaluationManager : startEvaluation()
 *
 *   loop [each reviewer]
 *     Reviewer -> EvaluationManager  : submitScore(score)
 *     EvaluationManager -> Database  : saveScore(score)
 *
 *   EvaluationManager -> EvaluationManager : calculateAverage()
 *   EvaluationManager -> EvaluationManager : checkConsensus()
 *   EvaluationManager -> EvaluationManager : applyRules()
 *
 *   alt [accepted]
 *     EvaluationManager -> NotificationService : notifyAcceptance()
 *   [rejected]
 *     EvaluationManager -> NotificationService : notifyRejection()
 *   [revision]
 *     EvaluationManager -> NotificationService : notifyRevision()
 */
public class EvaluationManager {

    private final Database            database;
    private final NotificationService notificationService;

    private final List<Double> scores = new ArrayList<>();

    // Decision thresholds — hardcoded in baseline (intentional design flaw)
    private static final double ACCEPTANCE_THRESHOLD = 7.0;
    private static final double REJECTION_THRESHOLD  = 4.0;
    private static final double CONSENSUS_THRESHOLD  = 2.0;

    public EvaluationManager(Database database, NotificationService notificationService) {
        this.database             = database;
        this.notificationService  = notificationService;
    }

    /**
     * Entry point called by SubmissionController.
     * Drives the reviewer loop then runs the full evaluation pipeline.
     *
     * Trace: SubmissionController -> EvaluationManager : startEvaluation()
     */
    public void startEvaluation(List<Reviewer> assignedReviewers, String submissionId) {
        MethodCallTracker.record("EvaluationManager.startEvaluation");
        System.out.println("[EvaluationManager] startEvaluation() called");
        scores.clear();

        // Trace: loop [each reviewer]
        //          Reviewer -> EvaluationManager : submitScore(score)
        //          EvaluationManager -> Database : saveScore(score)
        System.out.println("[EvaluationManager] loop [each reviewer] — start");
        for (Reviewer reviewer : assignedReviewers) {

            double score = simulateReviewerScore(reviewer);

            // Trace: Reviewer -> EvaluationManager : submitScore(score)
            reviewer.submitScore(score, this);

            // Trace: EvaluationManager -> Database : saveScore(score)
            database.saveScore(score);
        }
        System.out.println("[EvaluationManager] loop [each reviewer] — end");

        // Trace: EvaluationManager -> EvaluationManager : calculateAverage()
        double average = calculateAverage();

        // Trace: EvaluationManager -> EvaluationManager : checkConsensus()
        boolean consensus = checkConsensus();

        // Trace: EvaluationManager -> EvaluationManager : applyRules()
        applyRules(average, consensus, submissionId);
    }

    /**
     * Called by each Reviewer inside the loop.
     * Trace: Reviewer -> EvaluationManager : submitScore(score)
     */
    public void submitScore(double score) {
        MethodCallTracker.record("EvaluationManager.submitScore");
        System.out.println("[EvaluationManager] submitScore(" + score + ") received");
        scores.add(score);
    }

    /**
     * Trace: EvaluationManager -> EvaluationManager : calculateAverage()
     */
    private double calculateAverage() {
        MethodCallTracker.record("EvaluationManager.calculateAverage");
        System.out.println("[EvaluationManager] calculateAverage() — " + scores.size() + " scores");
        if (scores.isEmpty()) return 0.0;
        double sum = 0.0;
        for (double s : scores) sum += s;
        double avg = sum / scores.size();
        System.out.println("[EvaluationManager]   Average: " + avg);
        return avg;
    }

    /**
     * Trace: EvaluationManager -> EvaluationManager : checkConsensus()
     *
     * NOTE (baseline): recalculates the average internally even though
     * calculateAverage() was already called — intentional redundancy.
     */
    private boolean checkConsensus() {
        MethodCallTracker.record("EvaluationManager.checkConsensus");
        System.out.println("[EvaluationManager] checkConsensus()");
        if (scores.size() < 2) {
            System.out.println("[EvaluationManager]   Too few scores — consensus assumed");
            return true;
        }
        // Redundant average recalculation — baseline inefficiency
        double sum = 0.0;
        for (double s : scores) sum += s;
        double avg = sum / scores.size();

        double varianceSum = 0.0;
        for (double s : scores) varianceSum += Math.pow(s - avg, 2);
        double stdDev = Math.sqrt(varianceSum / scores.size());

        boolean consensus = stdDev <= CONSENSUS_THRESHOLD;
        System.out.println("[EvaluationManager]   StdDev=" + stdDev + ", consensus=" + consensus);
        return consensus;
    }

    /**
     * Trace: EvaluationManager -> EvaluationManager : applyRules()
     *
     * Decides which NotificationService method to call.
     * NOTE (baseline): thresholds hardcoded here — intentional design flaw.
     *
     *   alt [accepted]  -> EvaluationManager -> NotificationService : notifyAcceptance()
     *   alt [rejected]  -> EvaluationManager -> NotificationService : notifyRejection()
     *   alt [revision]  -> EvaluationManager -> NotificationService : notifyRevision()
     */
    private void applyRules(double average, boolean consensus, String submissionId) {
        MethodCallTracker.record("EvaluationManager.applyRules");
        System.out.println("[EvaluationManager] applyRules(average=" + average
                + ", consensus=" + consensus + ")");

        if (!consensus) {
            // Trace: alt [revision]
            notificationService.notifyRevision(submissionId);
        } else if (average >= ACCEPTANCE_THRESHOLD) {
            // Trace: alt [accepted]
            notificationService.notifyAcceptance(submissionId);
        } else if (average < REJECTION_THRESHOLD) {
            // Trace: alt [rejected]
            notificationService.notifyRejection(submissionId);
        } else {
            // Score between thresholds — revision required
            // Trace: alt [revision]
            notificationService.notifyRevision(submissionId);
        }
    }

    /**
     * Simulates a reviewer producing a score.
     * In a real system this would be actual reviewer input via the UI.
     */
    private double simulateReviewerScore(Reviewer reviewer) {
        double base = 5.0 + (Math.abs(reviewer.getName().hashCode()) % 50) / 10.0;
        double score = Math.min(10.0, base);
        System.out.println("[EvaluationManager]   Simulated score from "
                + reviewer.getName() + ": " + score);
        return score;
    }
}