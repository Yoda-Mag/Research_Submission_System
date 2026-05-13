package com.submissionsystem.ui;

import com.submissionsystem.controller.SubmissionController;
import com.submissionsystem.model.Researcher;
import com.submissionsystem.model.SubmissionData;

/**
 * UI lifeline.
 * Unchanged from baseline — its responsibilities are already cohesive.
 *
 * Trace:
 *   Researcher -> UI : submitResearchOutput(data)
 *   UI -> SubmissionController : submit(data)
 *   UI -> Researcher : sendNotification()
 */
public class UI {

    private final SubmissionController submissionController;

    public UI(SubmissionController submissionController) {
        this.submissionController = submissionController;
    }

    public void submitResearchOutput(SubmissionData data, Researcher researcher) {
        System.out.println("[UI] Received submitResearchOutput from " + researcher.getName());
        submissionController.submit(data, this);
    }

    public void returnError(String message) {
        System.out.println("[UI] ERROR returned to Researcher: " + message);
    }

    public void sendNotification(String submissionId) {
        System.out.println("[UI] sendNotification() to Researcher for: " + submissionId);
    }
}