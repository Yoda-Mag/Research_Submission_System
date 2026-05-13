package com.submissionsystem.model;

import com.submissionsystem.ui.UI;

/**
 * Researcher actor.
 * Trace: Researcher -> UI : submitResearchOutput(data)
 *
 * Unchanged from baseline — the actor's behaviour is the same.
 */
public class Researcher {

    private final String researcherId;
    private final String name;
    private final String email;

    public Researcher(String researcherId, String name, String email) {
        this.researcherId = researcherId;
        this.name = name;
        this.email = email;
    }

    public void submitResearchOutput(SubmissionData data, UI ui) {
        System.out.println("[Researcher] Submitting research output: " + data);
        ui.submitResearchOutput(data, this);
    }

    public String getResearcherId() { return researcherId; }
    public String getName()         { return name; }
    public String getEmail()        { return email; }
}