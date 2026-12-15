package policesystem.model;

import policesystem.dao.ReportDao;
import policesystem.exception.PoliceSystemException;

/**
 * Contract for users who are allowed to register new reports (UC-02).
 */
public interface ReportRegistrar {

    /**
     * Registers a new report and stores it in the database.
     *
     * @param reporterName name of the person who made the report
     * @param reportDate   date of the report, written as yyyy-MM-dd
     * @param subject      subject of the report
     * @param dao          the data access object used to save the report
     * @return the saved report, including its generated reference number
     * @throws PoliceSystemException if the input is invalid or saving fails
     */
    Report registerReport(String reporterName, String reportDate, String subject, ReportDao dao)
            throws PoliceSystemException;
}
