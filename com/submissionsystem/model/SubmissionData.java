package com.submissionsystem.model;

/**
 * Represents the data payload submitted by the Researcher.
 */
public class SubmissionData {

    private String submissionId;
    private String title;
    private String content;
    private String format;   // e.g. "PDF", "DOCX"
    private Researcher researcher;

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
