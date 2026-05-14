package com.submissionsystem.model;

import com.submissionsystem.benchmark.MethodCallTracker;
import com.submissionsystem.service.EvaluationManager;

/**
 * Reviewer participant.
 *
 * CHANGE FROM BASELINE (Task 4 §3.4):
 *   - Added acceptAssignment(submissionId) — Reviewer now owns its own
 *     assignment state mutation (Expert pattern, Kung 2014 p.10-60).
 *   - In the baseline, ReviewerManager reached into Reviewer to increment
 *     workload — a violation of encapsulation.
 *
 * Trace:
 *   EvaluationManager -> Reviewer : acceptAssignment(submissionId)
 *   Reviewer -> EvaluationManager : submitScore(score)
 */
public class Reviewer {

    private final String reviewerId;
    private final String name;
    private final String expertise;
    private int currentWorkload;
    private String currentAssignment;

    public Reviewer(String reviewerId, String name, String expertise, int currentWorkload) {
        this.reviewerId      = reviewerId;
        this.name            = name;
        this.expertise       = expertise;
        this.currentWorkload = currentWorkload;
    }

    /**
     * Reviewer accepts an assignment for the given submission.
     * Reviewer is the EXPERT on its own state.
     * Trace: EvaluationManager -> Reviewer : acceptAssignment(submissionId)
     */
    public void acceptAssignment(String submissionId) {
        MethodCallTracker.record("Reviewer.acceptAssignment");
        this.currentAssignment = submissionId;
        this.currentWorkload++;
        System.out.println("[Reviewer:" + name + "] Accepted assignment for "
                + submissionId + " (workload now " + currentWorkload + ")");
    }

    /**
     * Trace: Reviewer -> EvaluationManager : submitScore(score)
     */
    public double submitScore(double score, EvaluationManager evaluationManager) {
        MethodCallTracker.record("Reviewer.submitScore");
        System.out.println("[Reviewer:" + name + "] Submitting score: " + score);
        evaluationManager.submitScore(score);
        return score;
    }

    public String getReviewerId()     { return reviewerId; }
    public String getName()           { return name; }
    public String getExpertise()      { return expertise; }
    public int    getCurrentWorkload(){ return currentWorkload; }
    public String getCurrentAssignment() { return currentAssignment; }
}