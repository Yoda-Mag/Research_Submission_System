package com.submissionsystem.service;

import com.submissionsystem.model.SubmissionData;
import com.submissionsystem.benchmark.MethodCallTracker;
/**
 * Validates the format and content of a submission.
 * Unchanged from baseline — its responsibility is already cohesive.
 *
 * Trace:
 *   SubmissionController -> Validator : validateFormat(data)
 *   Validator -> SubmissionController : valid/invalid
 */
public class Validator {

    private static final String[] ACCEPTED_FORMATS = {"PDF", "DOCX", "DOC", "TXT"};

    public boolean validateFormat(SubmissionData data) {
        MethodCallTracker.record("Validator.validateFormat");
        System.out.println("[Validator] Validating submission: " + data.getSubmissionId());

        if (data.getTitle() == null || data.getTitle().trim().isEmpty()) {
            System.out.println("[Validator] INVALID (missing title)");
            return false;
        }
        if (data.getContent() == null || data.getContent().trim().isEmpty()) {
            System.out.println("[Validator] INVALID (missing content)");
            return false;
        }
        for (String f : ACCEPTED_FORMATS) {
            if (f.equalsIgnoreCase(data.getFormat())) {
                System.out.println("[Validator] VALID");
                return true;
            }
        }
        System.out.println("[Validator] INVALID (unsupported format: " + data.getFormat() + ")");
        return false;
    }
}