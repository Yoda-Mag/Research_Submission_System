package com.submissionsystem.service;

import com.submissionsystem.model.Reviewer;
import com.submissionsystem.model.SubmissionData;
import com.submissionsystem.benchmark.MethodCallTracker;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the ReviewerManager lifeline in the sequence diagram.
 *
 * Trace:
 *   SubmissionController -> ReviewerManager : getAvailableReviewers()
 *   ReviewerManager -> Database             : fetchReviewers()
 *   ReviewerManager <- Database             : reviewerList
 *   ReviewerManager -> ReviewerManager      : filterConflicts(reviewerList)
 *   ReviewerManager -> ReviewerManager      : checkWorkload(reviewerList)
 *   SubmissionController <- ReviewerManager : filteredReviewers
 *
 *   loop [assign reviewers]
 *     SubmissionController -> ReviewerManager : assignReview()
 *     ReviewerManager -> Reviewer             : (assignment notification)
 */
public class ReviewerManager {

    private final Database database;

    public ReviewerManager(Database database) {
        this.database = database;
    }

    /**
     * Retrieves all available reviewers from the database, then
     * filters out conflicts and checks workload.
     *
     * Trace: SubmissionController -> ReviewerManager : getAvailableReviewers()
     *        ReviewerManager -> Database             : fetchReviewers()
     *        ReviewerManager <- Database             : reviewerList
     *        ReviewerManager -> ReviewerManager      : filterConflicts(reviewerList)
     *        ReviewerManager -> ReviewerManager      : checkWorkload(reviewerList)
     *        SubmissionController <- ReviewerManager : filteredReviewers
     */
    public List<Reviewer> getAvailableReviewers(SubmissionData submission) {
        MethodCallTracker.record("ReviewerManager.getAvailableReviewers");
        System.out.println("[ReviewerManager] getAvailableReviewers() called");

        // Trace: ReviewerManager -> Database : fetchReviewers()
        List<Reviewer> reviewerList = database.fetchReviewers();

        // Trace: ReviewerManager -> ReviewerManager : filterConflicts(reviewerList)
        reviewerList = filterConflicts(reviewerList, submission);

        // Trace: ReviewerManager -> ReviewerManager : checkWorkload(reviewerList)
        reviewerList = checkWorkload(reviewerList);

        System.out.println("[ReviewerManager] Returning " + reviewerList.size() + " filtered reviewers");
        return reviewerList;
    }

    /**
     * Filters reviewers who have a conflict of interest with the submission.
     * Trace: ReviewerManager -> ReviewerManager : filterConflicts(reviewerList)
     *        ReviewerManager <- ReviewerManager : (filtered list)
     *
     * NOTE (baseline — no optimisation): This iterates through ALL reviewers
     * every time, even if the list is already small. This is an intentional
     * inefficiency preserved from the original design.
     */
    private List<Reviewer> filterConflicts(List<Reviewer> reviewerList, SubmissionData submission) {
        MethodCallTracker.record("ReviewerManager.filterConflicts");
        System.out.println("[ReviewerManager] filterConflicts(reviewerList) — checking "
                + reviewerList.size() + " reviewers");

        List<Reviewer> filtered = new ArrayList<>();
        for (Reviewer reviewer : reviewerList) {
            // Simulate conflict check: reviewer from same institution as researcher
            // In baseline this is a simple name-based heuristic (intentionally naive)
            boolean hasConflict = reviewer.getName()
                    .equalsIgnoreCase(submission.getResearcher().getName());
            if (!hasConflict) {
                filtered.add(reviewer);
            } else {
                System.out.println("[ReviewerManager]   Conflict detected: " + reviewer.getName()
                        + " — excluded");
            }
        }
        System.out.println("[ReviewerManager]   After filterConflicts: " + filtered.size() + " reviewers");
        return filtered;
    }

    /**
     * Removes reviewers whose workload exceeds the threshold.
     * Trace: ReviewerManager -> ReviewerManager : checkWorkload(reviewerList)
     *        ReviewerManager <- ReviewerManager : (workload-filtered list)
     *
     * NOTE (baseline): threshold is hardcoded; workload check is performed
     * as a separate pass even though it could be merged with filterConflicts.
     */
    private List<Reviewer> checkWorkload(List<Reviewer> reviewerList) {
        MethodCallTracker.record("ReviewerManager.checkWorkload");
        System.out.println("[ReviewerManager] checkWorkload(reviewerList) — checking "
                + reviewerList.size() + " reviewers");

        final int MAX_WORKLOAD = 3;
        List<Reviewer> available = new ArrayList<>();
        for (Reviewer reviewer : reviewerList) {
            if (reviewer.getCurrentWorkload() < MAX_WORKLOAD) {
                available.add(reviewer);
            } else {
                System.out.println("[ReviewerManager]   Workload exceeded: " + reviewer.getName()
                        + " (workload=" + reviewer.getCurrentWorkload() + ") — excluded");
            }
        }
        System.out.println("[ReviewerManager]   After checkWorkload: " + available.size() + " reviewers");
        return available;
    }

    /**
     * Assigns a review to the given reviewer.
     * Trace: loop [assign reviewers]
     *          SubmissionController -> ReviewerManager : assignReview()
     *          ReviewerManager -> Reviewer             : (assignment)
     */
    public void assignReview(Reviewer reviewer, SubmissionData submission) {
        MethodCallTracker.record("ReviewerManager.assignReview");
        System.out.println("[ReviewerManager] assignReview() — assigning "
                + reviewer.getName() + " to submission " + submission.getSubmissionId());
        reviewer.incrementWorkload();
        System.out.println("[ReviewerManager]   Reviewer " + reviewer.getName()
                + " notified of assignment (workload now " + reviewer.getCurrentWorkload() + ")");
    }
}
