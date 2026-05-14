package com.submissionsystem.model;

import com.submissionsystem.service.EvaluationManager;
import com.submissionsystem.benchmark.MethodCallTracker;

/**
 * Represents a Reviewer participant in the sequence diagram.
 * Each Reviewer submits a score during the evaluation loop.
 * Trace: loop [each reviewer] -> Reviewer : submitScore(score)
 */
public class Reviewer {

    private String reviewerId;
    private String name;
    private String expertise;
    private int    currentWorkload; // number of active assignments

    public Reviewer(String reviewerId, String name, String expertise, int currentWorkload) {
        this.reviewerId      = reviewerId;
        this.name            = name;
        this.expertise       = expertise;
        this.currentWorkload = currentWorkload;
    }

    /**
     * Trace: Reviewer -> EvaluationManager : submitScore(score)
     * Called during the inner evaluation loop (loop [each reviewer]).
     * The Reviewer first receives a score from the Database then
     * forwards it to the EvaluationManager.
     */
    public double submitScore(double score, EvaluationManager evaluationManager) {
        MethodCallTracker.record("Reviewer.submitScore");
        System.out.println("[Reviewer:" + name + "] Submitting score: " + score);
        evaluationManager.submitScore(score);
        return score;
    }

    public String getReviewerId()    { return reviewerId; }
    public String getName()          { return name; }
    public String getExpertise()     { return expertise; }
    public int    getCurrentWorkload(){ return currentWorkload; }
    public void   incrementWorkload(){ this.currentWorkload++; }

    @Override
    public String toString() {
        return "Reviewer{id='" + reviewerId + "', name='" + name
                + "', workload=" + currentWorkload + "}";
    }
}
