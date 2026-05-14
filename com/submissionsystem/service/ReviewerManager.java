package com.submissionsystem.service;

import com.submissionsystem.model.Reviewer;
import com.submissionsystem.model.SubmissionData;
import com.submissionsystem.persistence.Database;
import com.submissionsystem.benchmark.MethodCallTracker;
import java.util.ArrayList;
import java.util.List;

/**
 * Reviewer eligibility service.
 *
 * CHANGES FROM BASELINE (Task 4 §3.5):
 *
 *   1. Single-pass filtering (Task 2 Issue 1.1 — Redundant message calls):
 *      In the baseline, filterConflicts() and checkWorkload() were two
 *      separate self-calls each iterating over the full list. Both now
 *      execute in ONE pass inside getAvailableReviewers(). The two self-call
 *      arrows from the baseline are eliminated.
 *
 *   2. Removed assignReview() (Task 2 Issue 2.2 — Mixed query/command):
 *      Assignment is now handled by Reviewer.acceptAssignment() (Expert
 *      pattern). ReviewerManager is purely a QUERY service — it only
 *      determines eligibility.
 *
 * Trace:
 *   EvaluationManager -> ReviewerManager : getAvailableReviewers(submission)
 *   ReviewerManager -> Database : fetchReviewers()
 *   Database -> ReviewerManager : reviewerList
 *   ReviewerManager -> EvaluationManager : filteredReviewers
 */
public class ReviewerManager {

    private static final int MAX_WORKLOAD = 3;

    private final Database database;

    public ReviewerManager(Database database) {
        this.database = database;
    }

    public List<Reviewer> getAvailableReviewers(SubmissionData submission) {
        MethodCallTracker.record("ReviewerManager.getAvailableReviewers");
        System.out.println("[ReviewerManager] getAvailableReviewers() called");

        List<Reviewer> reviewerList = database.fetchReviewers();

        // SINGLE-PASS FILTER — merged conflict and workload checks
        List<Reviewer> eligible = new ArrayList<>();
        String researcherName = submission.getResearcher().getName();
        for (Reviewer reviewer : reviewerList) {
            boolean hasConflict = reviewer.getName().equalsIgnoreCase(researcherName);
            boolean overloaded  = reviewer.getCurrentWorkload() >= MAX_WORKLOAD;
            if (!hasConflict && !overloaded) {
                eligible.add(reviewer);
            }
        }

        System.out.println("[ReviewerManager] " + eligible.size()
                + " reviewers eligible (filtered from " + reviewerList.size() + ")");
        return eligible;
    }
}