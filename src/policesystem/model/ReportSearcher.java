package policesystem.model;

import java.util.List;

import policesystem.dao.ReportDao;
import policesystem.exception.PoliceSystemException;

/**
 * Contract for users who are allowed to search the reports (UC-03).
 */
public interface ReportSearcher {

    /**
     * Searches the reports by report number, reporter name or subject.
     *
     * @param keyword text to look for; an empty text returns all reports
     * @param dao     the data access object used for the search
     * @return the matching reports, newest first
     * @throws PoliceSystemException if the search fails
     */
    List<Report> searchReports(String keyword, ReportDao dao) throws PoliceSystemException;
}
