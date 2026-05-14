package com.submissionsystem.service;

import com.submissionsystem.decision.Action;
import com.submissionsystem.decision.DecisionTableEvaluator;
import com.submissionsystem.model.Reviewer;
import com.submissionsystem.model.SubmissionData;
import com.submissionsystem.persistence.Database;
import com.submissionsystem.benchmark.MethodCallTracker;

import java.util.ArrayList;
import java.util.List;

/**
 * Coordinates the evaluation workflow.
 *
 * CHANGES FROM BASELINE:
 *
 *   1. Single merged loop (Task 4 §3.3 — Task 2 Issue 4.1):
 *      Baseline had TWO loops: SubmissionController drove an "assign reviewers"
 *      loop, then EvaluationManager drove an "each reviewer" loop. Both
 *      iterated over the same list. Now ONE loop in processSubmission()
 *      does both: each iteration assigns the reviewer and collects their score.
 *
 *   2. Average passed to checkConsensus() (Task 4 §3.6 — Task 2 Issue 1.2):
 *      Baseline recomputed the average inside checkConsensus(). Now it
 *      accepts the precomputed value as a parameter (Expert pattern —
 *      use information already held).
 *
 *   3. Delegates decisions to DecisionTableEvaluator (Task 4 §3.1, §3.7):
 *      Baseline had hardcoded thresholds inside applyRules() with a 3-way
 *      alt block dispatching to NotificationService. Now: compute the
 *      condition booleans, ask the decision table for the action,
 *      pass that action to NotificationService.dispatch().
 *
 *   4. Direct ReviewerManager call (Task 4 §3.3 — Task 2 Issue 4.2):
 *      EvaluationManager queries ReviewerManager directly instead of
 *      receiving a pre-filtered list from SubmissionController.
 *
 * Trace:
 *   SubmissionController -> EvaluationManager : processSubmission(data)
 *   EvaluationManager -> ReviewerManager      : getAvailableReviewers(data)
 *   loop [each reviewer]
 *     EvaluationManager -> Reviewer           : acceptAssignment(submissionId)
 *     Reviewer -> EvaluationManager           : submitScore(score)
 *     EvaluationManager -> Database           : saveScore(score)
 *   EvaluationManager -> EvaluationManager    : avg = calculateAverage()
 *   EvaluationManager -> EvaluationManager    : consensus = checkConsensus(avg)
 *   EvaluationManager -> DecisionTableEvaluator : evaluate(...)
 *   EvaluationManager -> NotificationService  : dispatch(action)
 */
public class EvaluationManager {

    private static final double ACCEPTANCE_THRESHOLD = 7.0;
    private static final double REJECTION_THRESHOLD  = 4.0;
    private static final double CONSENSUS_THRESHOLD  = 2.0;

    private final Database                database;
    private final ReviewerManager         reviewerManager;
    private final DecisionTableEvaluator  decisionTable;
    private final NotificationService     notificationService;

    private final List<Double> scores = new ArrayList<>();

    public EvaluationManager(Database database,
                             ReviewerManager reviewerManager,
                             DecisionTableEvaluator decisionTable,
                             NotificationService notificationService) {
        this.database            = database;
        this.reviewerManager     = reviewerManager;
        this.decisionTable       = decisionTable;
        this.notificationService = notificationService;
    }

    /**
     * Entry point for the full evaluation workflow.
     * Owns: reviewer query, single merged loop, score collection,
     * computation, decision table lookup, notification dispatch.
     */
    public void processSubmission(SubmissionData data) {
        MethodCallTracker.record("EvaluationManager.processSubmission");
        System.out.println("[EvaluationManager] processSubmission(" + data.getSubmissionId() + ")");
        scores.clear();

        List<Reviewer> reviewers = reviewerManager.getAvailableReviewers(data);

        // Handle the "no reviewers" case via the decision table (Rule R2)
        if (reviewers.isEmpty()) {
            Action action = decisionTable.evaluate(true, false);
            notificationService.dispatch(action, data.getSubmissionId());
            return;
        }

        int assigned = Math.min(3, reviewers.size());

        // MERGED LOOP — assign and score in one pass
        System.out.println("[EvaluationManager] loop [each reviewer] — start");
        for (int i = 0; i < assigned; i++) {
            Reviewer reviewer = reviewers.get(i);

            reviewer.acceptAssignment(data.getSubmissionId());
            database.updateReviewerWorkload(reviewer.getReviewerId(),
                    reviewer.getCurrentWorkload());

            double score = simulateScore(reviewer);
            reviewer.submitScore(score, this);
            database.saveScore(score);
        }
        System.out.println("[EvaluationManager] loop [each reviewer] — end");

        double avg = calculateAverage();
        boolean consensus = checkConsensus(avg);

        Action action = decisionTable.evaluate(
                true,                            // C1: submission valid (we got here)
                true,                            // C2: reviewers available (non-empty)
                consensus,                       // C3
                avg >= ACCEPTANCE_THRESHOLD,     // C4
                avg <  REJECTION_THRESHOLD       // C5
        );

        notificationService.dispatch(action, data.getSubmissionId());
    }

    /**
     * Trace: Reviewer -> EvaluationManager : submitScore(score)
     */
    public void submitScore(double score) {
        MethodCallTracker.record("EvaluationManager.submitScore");
        System.out.println("[EvaluationManager] submitScore(" + score + ") received;");
        scores.add(score);
    }

    private double calculateAverage() {
        if (scores.isEmpty()) return 0.0;
        double sum = 0.0;
        for (double s : scores) sum += s;
        double avg = sum / scores.size();
        System.out.println("[EvaluationManager] calculateAverage() = " + avg);
        return avg;
    }

    /**
     * OPTIMISED: receives average as parameter instead of recomputing it.
     */
    private boolean checkConsensus(double avg) {
        if (scores.size() < 2) return true;

        double varianceSum = 0.0;
        for (double s : scores) varianceSum += Math.pow(s - avg, 2);
        double stdDev = Math.sqrt(varianceSum / scores.size());

        boolean consensus = stdDev <= CONSENSUS_THRESHOLD;
        System.out.println("[EvaluationManager] checkConsensus(avg=" + avg
                + ") stdDev=" + String.format("%.3f", stdDev) + " -> " + consensus);
        return consensus;
    }

    private double simulateScore(Reviewer reviewer) {
        double base = 5.0 + (Math.abs(reviewer.getName().hashCode()) % 50) / 10.0;
        return Math.min(10.0, base);
    }
}