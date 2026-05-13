package com.submissionsystem.ui;

import com.submissionsystem.controller.SubmissionController;
import com.submissionsystem.model.Researcher;
import com.submissionsystem.model.SubmissionData;

/**
 * Represents the UI lifeline in the sequence diagram.
 *
 * Trace:
 *   Researcher -> UI : submitResearchOutput(data)
 *   UI -> SubmissionController : submit(data)
 *   UI <- SubmissionController : return error   [alt invalid]
 */
public class UI {

    private final SubmissionController submissionController;

    public UI(SubmissionController submissionController) {
        this.submissionController = submissionController;
    }

    /**
     * Receives the research output from the Researcher and forwards it
     * to the SubmissionController.
     * Trace: UI -> SubmissionController : submit(data)
     */
    public void submitResearchOutput(Object data, Researcher researcher) {
        System.out.println("[UI] Received submitResearchOutput from " + researcher.getName());

        if (!(data instanceof SubmissionData)) {
            System.out.println("[UI] Invalid data type received. Returning error to Researcher.");
            returnError("Invalid data payload");
            return;
        }

        SubmissionData submissionData = (SubmissionData) data;

        // Delegate to SubmissionController
        // Trace: UI -> SubmissionController : submit(data)
        submissionController.submit(submissionData, this);
    }

    /**
     * Displays an error message back to the Researcher.
     * Trace: UI <- SubmissionController : return error   [alt invalid]
     */
    public void returnError(String errorMessage) {
        System.out.println("[UI] ERROR returned to Researcher: " + errorMessage);
    }

    /**
     * Displays a success notification to the Researcher.
     * Trace: Researcher <- UI : sendNotification()
     */
    public void sendNotification(String message) {
        System.out.println("[UI] Notification sent to Researcher: " + message);
    }
}
