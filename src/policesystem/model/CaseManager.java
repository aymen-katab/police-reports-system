package policesystem.model;

import java.util.List;

import policesystem.dao.CaseDao;
import policesystem.exception.PoliceSystemException;

/**
 * Contract for users who can create case files and follow their status
 * (UC-04 and UC-05).
 */
public interface CaseManager {

    /**
     * Converts a report into a new case file.
     *
     * @param report the report the case is based on
     * @param dao    the data access object used to save the case
     * @return the new case file
     * @throws PoliceSystemException if a case already exists for the report or saving fails
     */
    CaseFile createCase(Report report, CaseDao dao) throws PoliceSystemException;

    /**
     * Adds an investigation note to a case and sets its new status.
     *
     * @param caseFile  the case to update
     * @param note      description of the investigation progress
     * @param newStatus one of the values of {@link CaseStatus}
     * @param dao       the data access object used to save the update
     * @throws PoliceSystemException if the input is invalid or saving fails
     */
    void addCaseUpdate(CaseFile caseFile, String note, String newStatus, CaseDao dao)
            throws PoliceSystemException;

    /**
     * Lists all case files.
     *
     * @param dao the data access object used to read the cases
     * @return all cases, newest first
     * @throws PoliceSystemException if reading fails
     */
    List<CaseFile> listCases(CaseDao dao) throws PoliceSystemException;

    /**
     * Lists the investigation history of one case.
     *
     * @param caseFile the case
     * @param dao      the data access object used to read the history
     * @return the updates of the case, oldest first
     * @throws PoliceSystemException if reading fails
     */
    List<CaseUpdate> getCaseUpdates(CaseFile caseFile, CaseDao dao) throws PoliceSystemException;
}
