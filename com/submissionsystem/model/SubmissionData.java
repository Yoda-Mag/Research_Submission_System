package com.submissionsystem.model;

/**
 * Plain data object representing a submitted research output.
 * Unchanged from baseline.
 */
public class SubmissionData {

    private final String submissionId;
    private final String title;
    private final String content;
    private final String format;
    private final Researcher researcher;

    public SubmissionData(String submissionId, String title, String content,
                          String format, Researcher researcher) {
        this.submissionId = submissionId;
        this.title        = title;
        this.content      = content;
        this.format       = format;
        this.researcher   = researcher;
    }

    public String getSubmissionId() { return submissionId; }
    public String getTitle()        { return title; }
    public String getContent()      { return content; }
    public String getFormat()       { return format; }
    public Researcher getResearcher() { return researcher; }

    @Override
    public String toString() {
        return "SubmissionData{id='" + submissionId + "', title='" + title
                + "', format='" + format + "'}";
    }
}