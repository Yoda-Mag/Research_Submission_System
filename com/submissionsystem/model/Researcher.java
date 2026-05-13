package com.submissionsystem.model;

import com.submissionsystem.ui.UI;

/**
 * Represents the Researcher actor in the sequence diagram.
 * The Researcher initiates the submission process by calling submitResearchOutput().
 */
public class Researcher {

    private String researcherId;
    private String name;
    private String email;

    public Researcher(String researcherId, String name, String email) {
        this.researcherId = researcherId;
        this.name = name;
        this.email = email;
    }

    /**
     * Entry point for the sequence diagram.
     * Researcher submits their research output to the UI.
     * Trace: Researcher -> UI : submitResearchOutput(data)
     */
    public void submitResearchOutput(Object data, UI ui) {
        System.out.println("[Researcher] Submitting research output: " + data);
        ui.submitResearchOutput(data, this);
    }

    public String getResearcherId() { return researcherId; }
    public String getName()         { return name; }
    public String getEmail()        { return email; }

    @Override
    public String toString() {
        return "Researcher{id='" + researcherId + "', name='" + name + "'}";
    }
}
