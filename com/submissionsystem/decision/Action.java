package com.submissionsystem.decision;

/**
 * Actions that the decision table can produce, corresponding to
 * the actions A1–A5 from Task 3.
 *
 *   A1: Reject — invalid submission
 *   A2: Reject — no eligible reviewers
 *   A3: notifyAcceptance() — submission accepted
 *   A4: notifyRejection() — submission rejected
 *   A5: notifyRevision() — revision required
 */
public enum Action {
    A1_INVALID,
    A2_NO_REVIEWERS,
    A3_ACCEPT,
    A4_REJECT,
    A5_REVISION
}