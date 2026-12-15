package policesystem.model;

/**
 * A case file created by an officer from a report. A report can have at most
 * one case file.
 */
public class CaseFile implements Describable {

    private int id;
    private String caseNumber;
    private int reportId;
    private String reportNumber;
    private String subject;
    private String status;
    private int openedBy;
    private String openedDate;

    /**
     * Creates a new case file that is not saved yet. The case number is
     * derived from the report number, for example C-125/2026.
     *
     * @param reportId     database id of the report
     * @param reportNumber number of the report
     * @param subject      subject copied from the report
     * @param status       initial status, one of the values of {@link CaseStatus}
     * @param openedBy     id of the officer who opened the case
     * @param openedDate   opening date (yyyy-MM-dd)
     */
    public CaseFile(int reportId, String reportNumber, String subject, String status, int openedBy,
            String openedDate) {
        this(0, "C-" + reportNumber, reportId, reportNumber, subject, status, openedBy, openedDate);
    }

    /**
     * Creates a case file with all its data (used when reading from the database).
     *
     * @param id           database id
     * @param caseNumber   case number
     * @param reportId     database id of the report
     * @param reportNumber number of the report
     * @param subject      subject copied from the report
     * @param status       current status
     * @param openedBy     id of the officer who opened the case
     * @param openedDate   opening date (yyyy-MM-dd)
     */
    public CaseFile(int id, String caseNumber, int reportId, String reportNumber, String subject,
            String status, int openedBy, String openedDate) {
        this.id = id;
        this.caseNumber = caseNumber;
        this.reportId = reportId;
        this.reportNumber = reportNumber;
        this.subject = subject;
        this.status = status;
        this.openedBy = openedBy;
        this.openedDate = openedDate;
    }

    /**
     * Returns the database id.
     *
     * @return the id
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the database id.
     *
     * @param id the new id
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Returns the case number.
     *
     * @return the case number
     */
    public String getCaseNumber() {
        return caseNumber;
    }

    /**
     * Returns the id of the report the case is based on.
     *
     * @return the report id
     */
    public int getReportId() {
        return reportId;
    }

    /**
     * Returns the number of the report the case is based on.
     *
     * @return the report number
     */
    public String getReportNumber() {
        return reportNumber;
    }

    /**
     * Returns the subject.
     *
     * @return the subject
     */
    public String getSubject() {
        return subject;
    }

    /**
     * Returns the current status.
     *
     * @return one of the values of {@link CaseStatus}
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the current status.
     *
     * @param status one of the values of {@link CaseStatus}
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Returns the id of the officer who opened the case.
     *
     * @return the user id
     */
    public int getOpenedBy() {
        return openedBy;
    }

    /**
     * Returns the opening date.
     *
     * @return the date as yyyy-MM-dd
     */
    public String getOpenedDate() {
        return openedDate;
    }

    /**
     * Returns a one-line description of the case.
     *
     * @return case number, status and subject
     */
    @Override
    public String getSummary() {
        return "Case " + caseNumber + " [" + status + "] - " + subject;
    }

    /**
     * Returns the same text as {@link #getSummary()}.
     *
     * @return the summary text
     */
    @Override
    public String toString() {
        return getSummary();
    }
}
