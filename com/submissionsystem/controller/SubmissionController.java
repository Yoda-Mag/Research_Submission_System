package com.submissionsystem.controller;

import com.submissionsystem.model.Reviewer;
import com.submissionsystem.model.SubmissionData;
import com.submissionsystem.service.*;
import com.submissionsystem.benchmark.MethodCallTracker;
import com.submissionsystem.ui.UI;

import java.util.List;

/**
 * Represents the SubmissionController lifeline in the sequence diagram.
 *
 * Trace:
 *   UI -> SubmissionController : submit(data)
 *   SubmissionController -> Validator        : validateFormat(data)
 *   Validator -> SubmissionController        : valid/invalid
 *
 *   alt [invalid]
 *     SubmissionController -> UI             : return error
 *
 *   [valid]
 *   SubmissionController -> Database         : saveSubmission(data)
 *   Database -> SubmissionController         : confirmation
 *   SubmissionController -> ReviewerManager  : getAvailableReviewers()
 *   ReviewerManager -> SubmissionController  : filteredReviewers
 *
 *   loop [assign reviewers]
 *     SubmissionController -> ReviewerManager : assignReview()
 *     ReviewerManager -> Reviewer             : (assignment)
 *
 *   SubmissionController -> EvaluationManager : startEvaluation()
 *   -- EvaluationManager owns everything from here --
 *
 *   UI -> Researcher : sendNotification()
 */
public class SubmissionController {

    private final Validator           validator;
    private final Database            database;
    private final ReviewerManager     reviewerManager;
    private final EvaluationManager   evaluationManager;
    private final NotificationService notificationService;

    public SubmissionController(Validator validator,
                                Database database,
                                ReviewerManager reviewerManager,
                                EvaluationManager evaluationManager,
                                NotificationService notificationService) {
        this.validator            = validator;
        this.database             = database;
        this.reviewerManager      = reviewerManager;
        this.evaluationManager    = evaluationManager;
        this.notificationService  = notificationService;
    }

    /**
     * Trace: UI -> SubmissionController : submit(data)
     */
    public void submit(SubmissionData data, UI ui) {
        MethodCallTracker.record("SubmissionController.submit");
        System.out.println("\n[SubmissionController] submit() called for: " + data);

        // Trace: SubmissionController -> Validator : validateFormat(data)
        //        Validator -> SubmissionController : valid/invalid
        boolean isValid = validator.validateFormat(data);

        // Trace: alt [invalid] -> SubmissionController -> UI : return error
        if (!isValid) {
            System.out.println("[SubmissionController] Validation failed. Returning error to UI.");
            ui.returnError("Submission format is invalid for: " + data.getSubmissionId());
            return;
        }

        // Trace: SubmissionController -> Database : saveSubmission(data)
        //        Database -> SubmissionController : confirmation
        String confirmation = database.saveSubmission(data);
        System.out.println("[SubmissionController] Received confirmation: " + confirmation);

        // Trace: SubmissionController -> ReviewerManager : getAvailableReviewers()
        //        ReviewerManager -> SubmissionController : filteredReviewers
        List<Reviewer> filteredReviewers = reviewerManager.getAvailableReviewers(data);
        System.out.println("[SubmissionController] Received filteredReviewers: "
                + filteredReviewers.size() + " reviewer(s)");

        // Trace: loop [assign reviewers]
        //          SubmissionController -> ReviewerManager : assignReview()
        //          ReviewerManager -> Reviewer             : (assignment)
        System.out.println("[SubmissionController] loop [assign reviewers] — start");
        int maxReviewers = Math.min(3, filteredReviewers.size());
        for (int i = 0; i < maxReviewers; i++) {
            reviewerManager.assignReview(filteredReviewers.get(i), data);
        }
        System.out.println("[SubmissionController] loop [assign reviewers] — end");

        List<Reviewer> assignedReviewers = filteredReviewers.subList(0, maxReviewers);

        // Trace: SubmissionController -> EvaluationManager : startEvaluation()
        // EvaluationManager owns the reviewer loop, scoring, and notification from here.
        System.out.println("[SubmissionController] Calling startEvaluation() on EvaluationManager");
        evaluationManager.startEvaluation(assignedReviewers, data.getSubmissionId());

        // Trace: UI -> Researcher : sendNotification()
        ui.sendNotification(data.getSubmissionId());
    }
}