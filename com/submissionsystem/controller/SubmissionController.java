package com.submissionsystem.controller;

import com.submissionsystem.decision.Action;
import com.submissionsystem.decision.DecisionTableEvaluator;
import com.submissionsystem.model.SubmissionData;
import com.submissionsystem.persistence.Database;
import com.submissionsystem.service.EvaluationManager;
import com.submissionsystem.service.NotificationService;
import com.submissionsystem.service.Validator;
import com.submissionsystem.ui.UI;
import com.submissionsystem.benchmark.MethodCallTracker;

/**
 * Use-case controller for submission processing.
 *
 * CHANGES FROM BASELINE (Task 4 §3.2 — Task 2 Issues 2.1, 3.1, 3.2):
 *
 *   1. Delegates the entire post-validation workflow.
 *      submit() does only THREE things now:
 *        - validate
 *        - persist
 *        - delegate to EvaluationManager.processSubmission()
 *      It no longer drives reviewer loops, no longer micromanages assignments.
 *
 *   2. Uses DecisionTableEvaluator for the invalid branch (Rule R1):
 *      Instead of returning a raw error, the controller asks the decision
 *      table what to do when C1=N, and dispatches the resulting action.
 *
 * Trace:
 *   UI -> SubmissionController : submit(data)
 *   SubmissionController -> Validator : validateFormat(data)
 *
 *   alt [invalid]
 *     SubmissionController -> DecisionTableEvaluator : evaluate(C1=N)
 *     DecisionTableEvaluator -> SubmissionController : A1
 *     SubmissionController -> NotificationService : dispatch(A1)
 *     SubmissionController -> UI : returnError()
 *   else [valid]
 *     SubmissionController -> Database : saveSubmission(data)
 *     Database -> SubmissionController : confirmation
 *     SubmissionController -> EvaluationManager : processSubmission(data)
 *   end
 *
 *   UI -> Researcher : sendNotification()
 */
public class SubmissionController {

    private final Validator               validator;
    private final Database                database;
    private final EvaluationManager       evaluationManager;
    private final DecisionTableEvaluator  decisionTable;
    private final NotificationService     notificationService;

    public SubmissionController(Validator validator,
                                Database database,
                                EvaluationManager evaluationManager,
                                DecisionTableEvaluator decisionTable,
                                NotificationService notificationService) {
        this.validator           = validator;
        this.database            = database;
        this.evaluationManager   = evaluationManager;
        this.decisionTable       = decisionTable;
        this.notificationService = notificationService;
    }

    public void submit(SubmissionData data, UI ui) {
        MethodCallTracker.record("SubmissionController.submit");
        System.out.println("\n[SubmissionController] submit(" + data.getSubmissionId() + ");");

        boolean valid = validator.validateFormat(data);

        if (!valid) {
            Action action = decisionTable.evaluate(false);
            notificationService.dispatch(action, data.getSubmissionId());
            ui.returnError("Submission invalid: " + data.getSubmissionId());
            return;
        }

        database.saveSubmission(data);

        // EvaluationManager owns everything from here: reviewer query, assignment,
        // scoring, computation, decision lookup, notification dispatch.
        evaluationManager.processSubmission(data);

        ui.sendNotification(data.getSubmissionId());
    }
}