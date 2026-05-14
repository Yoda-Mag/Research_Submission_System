package com.submissionsystem.service;

import com.submissionsystem.decision.Action;
import com.submissionsystem.benchmark.MethodCallTracker;

/**
 * Notification service.
 *
 * CHANGE FROM BASELINE (Task 4 §3.7):
 *   Three branches (notifyAcceptance/Rejection/Revision) collapsed into a
 *   single dispatch(action) method. The caller no longer has to encode
 *   a 3-way alt block — it just passes the action returned by
 *   DecisionTableEvaluator and NotificationService routes internally.
 *
 *   Adding a new outcome (e.g., conditional acceptance) requires only:
 *     - Adding a new Action enum value
 *     - Adding one new case to dispatch()
 *     - Adding a new rule to the decision table
 *   No existing code needs to change.
 *
 * Trace:
 *   EvaluationManager -> NotificationService : dispatch(action)
 */
public class NotificationService {

    public void dispatch(Action action, String submissionId) {
        MethodCallTracker.record("NotificationService.dispatch");
        System.out.println("[NotificationService] dispatch(" + action + ") for " + submissionId);

        switch (action) {
            case A1_INVALID:       notifyValidationError(submissionId); break;
            case A2_NO_REVIEWERS:  notifyNoReviewers(submissionId);     break;
            case A3_ACCEPT:        notifyAcceptance(submissionId);      break;
            case A4_REJECT:        notifyRejection(submissionId);       break;
            case A5_REVISION:      notifyRevision(submissionId);        break;
        }
    }

    private void notifyValidationError(String submissionId) {
        System.out.println("[NotificationService]   Submission " + submissionId
                + " — VALIDATION FAILED");
    }

    private void notifyNoReviewers(String submissionId) {
        System.out.println("[NotificationService]   Submission " + submissionId
                + " — NO REVIEWERS AVAILABLE");
    }

    private void notifyAcceptance(String submissionId) {
        System.out.println("[NotificationService]   Submission " + submissionId
                + " — ACCEPTED");
    }

    private void notifyRejection(String submissionId) {
        System.out.println("[NotificationService]   Submission " + submissionId
                + " — REJECTED");
    }

    private void notifyRevision(String submissionId) {
        System.out.println("[NotificationService]   Submission " + submissionId
                + " — REVISION REQUIRED");
    }
}