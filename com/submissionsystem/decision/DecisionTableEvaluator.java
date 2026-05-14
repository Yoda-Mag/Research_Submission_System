package com.submissionsystem.decision;

import com.submissionsystem.decision.DecisionRule.ConditionValue;
import com.submissionsystem.benchmark.MethodCallTracker;

import java.util.ArrayList;
import java.util.List;

/**
 * Centralised decision engine implementing the decision table from Task 3.
 *
 * NEW LIFELINE in the optimised design (Task 4 §3.1).
 *
 * Addresses Task 2 issues:
 *   - 2.3: Computation mixed with policy (now separated)
 *   - 5.1: Hardcoded thresholds (now in data)
 *   - 5.2: No decision table (now is the table)
 *   - 5.3: Scattered decisions across 5 objects (now centralised here)
 *   - 5.4: 3-way alt block (now a single evaluate() call returning an Action)
 *
 * The 6 rules from Task 3:
 *   R1: C1=N                            → A1 (invalid submission)
 *   R2: C1=Y, C2=N                      → A2 (no reviewers)
 *   R3: C1=Y, C2=Y, C3=N                → A5 (revision — no consensus)
 *   R4: C1=Y, C2=Y, C3=Y, C4=Y          → A3 (accept)
 *   R5: C1=Y, C2=Y, C3=Y, C4=N, C5=Y    → A4 (reject)
 *   R6: C1=Y, C2=Y, C3=Y, C4=N, C5=N    → A5 (revision — middle range)
 */
public class DecisionTableEvaluator {

    private final List<DecisionRule> rules = new ArrayList<>();

    public DecisionTableEvaluator() {
        loadRules();
    }

    /**
     * Loads the decision rules from Task 3 into memory.
     * In a production system this would load from a configuration file,
     * enabling dynamic rule updates (Kung 2014, p.15-7).
     */
    private void loadRules() {
        ConditionValue Y = ConditionValue.YES;
        ConditionValue N = ConditionValue.NO;
        ConditionValue DC = ConditionValue.DONT_CARE;

        // R1: invalid submission
        rules.add(new DecisionRule("R1", N, DC, DC, DC, DC, Action.A1_INVALID));
        // R2: no reviewers available
        rules.add(new DecisionRule("R2", Y, N,  DC, DC, DC, Action.A2_NO_REVIEWERS));
        // R3: no consensus
        rules.add(new DecisionRule("R3", Y, Y,  N,  DC, DC, Action.A5_REVISION));
        // R4: high avg + consensus -> accept
        rules.add(new DecisionRule("R4", Y, Y,  Y,  Y,  DC, Action.A3_ACCEPT));
        // R5: low avg + consensus -> reject
        rules.add(new DecisionRule("R5", Y, Y,  Y,  N,  Y,  Action.A4_REJECT));
        // R6: middle avg + consensus -> revision
        rules.add(new DecisionRule("R6", Y, Y,  Y,  N,  N,  Action.A5_REVISION));
    }

    /**
     * Evaluates the input conditions against the rule set and returns
     * the action of the first matching rule.
     *
     * @param submissionValid     C1
     * @param reviewersAvailable  C2
     * @param consensusReached    C3
     * @param averageAboveAccept  C4 (avg >= 7.0)
     * @param averageBelowReject  C5 (avg < 4.0)
     */
    public Action evaluate(boolean submissionValid,
                           boolean reviewersAvailable,
                           boolean consensusReached,
                           boolean averageAboveAccept,
                           boolean averageBelowReject) {
        MethodCallTracker.record("DecisionTableEvaluator.evaluate");

        System.out.println("[DecisionTableEvaluator] evaluate("
                + "C1=" + b(submissionValid)
                + ", C2=" + b(reviewersAvailable)
                + ", C3=" + b(consensusReached)
                + ", C4=" + b(averageAboveAccept)
                + ", C5=" + b(averageBelowReject) + ")");

        for (DecisionRule rule : rules) {
            if (rule.matches(submissionValid, reviewersAvailable,
                             consensusReached, averageAboveAccept, averageBelowReject)) {
                System.out.println("[DecisionTableEvaluator]   Matched " + rule);
                return rule.getAction();
            }
        }

        throw new IllegalStateException(
                "No rule matched — decision table is incomplete (should not happen)");
    }

    /**
     * Overload for partial evaluation when only C1 (validity) is known.
     * Used by SubmissionController for early-exit on invalid submissions.
     */
    public Action evaluate(boolean submissionValid) {
        return evaluate(submissionValid, false, false, false, false);
    }

    /**
     * Overload for evaluation when C1 and C2 are known.
     */
    public Action evaluate(boolean submissionValid, boolean reviewersAvailable) {
        return evaluate(submissionValid, reviewersAvailable, false, false, false);
    }

    private String b(boolean v) { return v ? "Y" : "N"; }
}
