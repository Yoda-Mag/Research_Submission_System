package com.submissionsystem.service;

import com.submissionsystem.benchmark.MethodCallTracker;

/**
 * Represents the NotificationService lifeline in the sequence diagram.
 *
 * NotificationService owns the outcome — it produces the result message and
 * returns it back up the call chain to SubmissionController -> UI -> Researcher.
 * There is no separate EvaluationOutcome class; the outcome string originates here.
 *
 * Trace:
 *   alt [accepted]
 *     EvaluationManager -> NotificationService : notifyAcceptance()
 *     NotificationService --> EvaluationManager : outcome string
 *   [rejected]
 *     EvaluationManager -> NotificationService : notifyRejection()
 *     NotificationService --> EvaluationManager : outcome string
 *   [revision]
 *     EvaluationManager -> NotificationService : notifyRevision()
 *     NotificationService --> EvaluationManager : outcome string
 *
 * The outcome string bubbles up:
 *   NotificationService -> EvaluationManager -> SubmissionController -> UI -> Researcher
 */
public class NotificationService {

    /**
     * Notifies that the submission has been accepted.
     * Trace: EvaluationManager -> NotificationService : notifyAcceptance()
     *
     * @return outcome message returned to EvaluationManager, then SubmissionController, then UI
     */
    public String notifyAcceptance(String submissionId) {
        MethodCallTracker.record("NotificationService.notifyAcceptance");
        String outcome = "ACCEPTED: Submission " + submissionId
                + " has been accepted. Congratulations!";
        System.out.println("[NotificationService] notifyAcceptance() — " + outcome);
        return outcome;
    }

    /**
     * Notifies that the submission has been rejected.
     * Trace: EvaluationManager -> NotificationService : notifyRejection()
     *
     * @return outcome message returned to EvaluationManager, then SubmissionController, then UI
     */
    public String notifyRejection(String submissionId) {
        MethodCallTracker.record("NotificationService.notifyRejection");
        String outcome = "REJECTED: Submission " + submissionId
                + " did not meet the required standards.";
        System.out.println("[NotificationService] notifyRejection() — " + outcome);
        return outcome;
    }

    /**
     * Notifies that the submission requires revision.
     * Trace: EvaluationManager -> NotificationService : notifyRevision()
     *
     * @return outcome message returned to EvaluationManager, then SubmissionController, then UI
     */
    public String notifyRevision(String submissionId) {
        MethodCallTracker.record("NotificationService.notifyRevision");
        String outcome = "REVISION REQUIRED: Submission " + submissionId
                + " requires revisions before it can be accepted.";
        System.out.println("[NotificationService] notifyRevision() — " + outcome);
        return outcome;
    }
}
