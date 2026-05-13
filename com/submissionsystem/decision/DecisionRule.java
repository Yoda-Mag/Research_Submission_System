package com.submissionsystem.decision;

/**
 * Represents a single rule from the decision table (Task 3).
 *
 * Each rule consists of:
 *   - Condition values: Y, N, or DC (don't care) for each of C1–C5
 *   - An action to perform when conditions match
 *
 * Used by DecisionTableEvaluator to evaluate input conditions
 * against the rule set and return the matching action.
 */
public class DecisionRule {

    public enum ConditionValue { YES, NO, DONT_CARE }

    private final String ruleId;
    private final ConditionValue c1;  // Submission valid?
    private final ConditionValue c2;  // Reviewers available?
    private final ConditionValue c3;  // Consensus reached?
    private final ConditionValue c4;  // Average >= 7.0?
    private final ConditionValue c5;  // Average < 4.0?
    private final Action action;

    public DecisionRule(String ruleId,
                        ConditionValue c1, ConditionValue c2,
                        ConditionValue c3, ConditionValue c4,
                        ConditionValue c5, Action action) {
        this.ruleId = ruleId;
        this.c1 = c1; this.c2 = c2; this.c3 = c3;
        this.c4 = c4; this.c5 = c5;
        this.action = action;
    }

    /**
     * Returns true if this rule matches the given input conditions.
     * DONT_CARE positions in the rule match anything in the input.
     */
    public boolean matches(boolean c1Val, boolean c2Val, boolean c3Val,
                           boolean c4Val, boolean c5Val) {
        return matches(c1, c1Val)
            && matches(c2, c2Val)
            && matches(c3, c3Val)
            && matches(c4, c4Val)
            && matches(c5, c5Val);
    }

    private boolean matches(ConditionValue ruleVal, boolean inputVal) {
        if (ruleVal == ConditionValue.DONT_CARE) return true;
        return (ruleVal == ConditionValue.YES) == inputVal;
    }

    public String getRuleId() { return ruleId; }
    public Action getAction() { return action; }

    @Override
    public String toString() {
        return ruleId + ": [" + c1 + "," + c2 + "," + c3 + "," + c4 + "," + c5
                + "] -> " + action;
    }
}