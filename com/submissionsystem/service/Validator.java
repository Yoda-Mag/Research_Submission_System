package com.submissionsystem.service;

import com.submissionsystem.model.SubmissionData;
import com.submissionsystem.benchmark.MethodCallTracker;

/**
 * Represents the Validator lifeline in the sequence diagram.
 *
 * Trace:
 *   SubmissionController -> Validator : validateFormat(data)
 *   SubmissionController <- Validator : valid/invalid
 */
public class Validator {

    // Accepted formats for submission
    private static final String[] ACCEPTED_FORMATS = {"PDF", "DOCX", "DOC", "TXT"};

    /**
     * Validates the format of the submitted data.
     * Trace: SubmissionController -> Validator : validateFormat(data)
     *        SubmissionController <- Validator : valid/invalid
     *
     * @param data the submission to validate
     * @return true if valid, false if invalid
     */
    public boolean validateFormat(SubmissionData data) {
        MethodCallTracker.record("Validator.validateFormat");
        System.out.println("[Validator] Validating format for submission: " + data.getSubmissionId());

        if (data == null) {
            System.out.println("[Validator] Validation result: INVALID (null data)");
            return false;
        }

        if (data.getTitle() == null || data.getTitle().trim().isEmpty()) {
            System.out.println("[Validator] Validation result: INVALID (missing title)");
            return false;
        }

        if (data.getContent() == null || data.getContent().trim().isEmpty()) {
            System.out.println("[Validator] Validation result: INVALID (missing content)");
            return false;
        }

        if (data.getFormat() == null) {
            System.out.println("[Validator] Validation result: INVALID (missing format)");
            return false;
        }

        boolean formatAccepted = false;
        for (String accepted : ACCEPTED_FORMATS) {
            if (accepted.equalsIgnoreCase(data.getFormat())) {
                formatAccepted = true;
                break;
            }
        }

        if (!formatAccepted) {
            System.out.println("[Validator] Validation result: INVALID (unsupported format: "
                    + data.getFormat() + ")");
            return false;
        }

        System.out.println("[Validator] Validation result: VALID");
        return true;
    }
}
