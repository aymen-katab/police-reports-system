package policesystem.model;

/**
 * A report made by a citizen and registered by a police member. The report
 * number has the form 125/2026 and is generated when the report is saved.
 */
public class Report implements Describable {

    private int id;
    private String reportNumber;
    private String reporterName;
    private String reportDate;
    private String subject;
    private int registeredBy;

    /**
     * Creates a new report that is not saved yet. The id and the report number
     * are filled in by the database layer.
     *
     * @param reporterName name of the person who made the report
     * @param reportDate   date of the report (yyyy-MM-dd)
     * @param subject      subject of the report
     * @param registeredBy id of the police member who registered it
     */
    public Report(String reporterName, String reportDate, String subject, int registeredBy) {
        this(0, null, reporterName, reportDate, subject, registeredBy);
    }

    /**
     * Creates a report with all its data (used when reading from the database).
     *
     * @param id           database id
     * @param reportNumber reference number such as 125/2026
     * @param reporterName name of the person who made the report
     * @param reportDate   date of the report (yyyy-MM-dd)
     * @param subject      subject of the report
     * @param registeredBy id of the police member who registered it
     */
    public Report(int id, String reportNumber, String reporterName, String reportDate, String subject,
            int registeredBy) {
        this.id = id;
        this.reportNumber = reportNumber;
        this.reporterName = reporterName;
        this.reportDate = reportDate;
        this.subject = subject;
        this.registeredBy = registeredBy;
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
     * Returns the report number.
     *
     * @return the number, for example 125/2026
     */
    public String getReportNumber() {
        return reportNumber;
    }

    /**
     * Sets the report number.
     *
     * @param reportNumber the new number
     */
    public void setReportNumber(String reportNumber) {
        this.reportNumber = reportNumber;
    }

    /**
     * Returns the reporter name.
     *
     * @return the name of the person who made the report
     */
    public String getReporterName() {
        return reporterName;
    }

    /**
     * Sets the reporter name.
     *
     * @param reporterName the new name
     */
    public void setReporterName(String reporterName) {
        this.reporterName = reporterName;
    }

    /**
     * Returns the report date.
     *
     * @return the date as yyyy-MM-dd
     */
    public String getReportDate() {
        return reportDate;
    }

    /**
     * Sets the report date.
     *
     * @param reportDate the new date (yyyy-MM-dd)
     */
    public void setReportDate(String reportDate) {
        this.reportDate = reportDate;
    }

    /**
     * Returns the subject.
     *
     * @return the subject of the report
     */
    public String getSubject() {
        return subject;
    }

    /**
     * Sets the subject.
     *
     * @param subject the new subject
     */
    public void setSubject(String subject) {
        this.subject = subject;
    }

    /**
     * Returns the id of the user who registered the report.
     *
     * @return the user id
     */
    public int getRegisteredBy() {
        return registeredBy;
    }

    /**
     * Sets the id of the user who registered the report.
     *
     * @param registeredBy the user id
     */
    public void setRegisteredBy(int registeredBy) {
        this.registeredBy = registeredBy;
    }

    /**
     * Returns a one-line description of the report.
     *
     * @return report number, reporter and subject
     */
    @Override
    public String getSummary() {
        return "Report " + reportNumber + " - " + reporterName + " - " + subject;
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
