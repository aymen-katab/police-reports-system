package policesystem.model;

import java.time.LocalDate;
import java.util.List;

import policesystem.dao.CaseDao;
import policesystem.dao.ReportDao;
import policesystem.exception.PoliceSystemException;
import policesystem.exception.ValidationException;
import policesystem.util.Validator;

/**
 * An officer. This role searches reports (UC-03), creates case files (UC-04)
 * and follows the status of cases (UC-05).
 */
public class Officer extends User implements ReportSearcher, CaseManager {

    /**
     * Creates an officer.
     *
     * @param id           database id
     * @param username     login name
     * @param fullName     full name
     * @param passwordHash hash of the password
     * @param active       false if suspended
     */
    public Officer(int id, String username, String fullName, String passwordHash, boolean active) {
        super(id, username, fullName, passwordHash, active);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getRoleCode() {
        return UserRole.OFFICER;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getRoleTitle() {
        return "Officer";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Report> searchReports(String keyword, ReportDao dao) throws PoliceSystemException {
        return dao.search(keyword);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CaseFile createCase(Report report, CaseDao dao) throws PoliceSystemException {
        if (report == null) {
            throw new ValidationException("Please select a report first.");
        }
        if (dao.findByReportId(report.getId()) != null) {
            throw new ValidationException("A case file already exists for report " + report.getReportNumber() + ".");
        }
        String today = LocalDate.now().toString();
        CaseFile caseFile = new CaseFile(report.getId(), report.getReportNumber(), report.getSubject(),
                CaseStatus.OPEN, getId(), today);
        dao.insert(caseFile);

        // The first entry of the investigation history.
        CaseUpdate first = new CaseUpdate(caseFile.getId(),
                "Case file opened from report " + report.getReportNumber() + ".",
                CaseStatus.OPEN, today, getId());
        dao.addUpdate(first);
        return caseFile;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void addCaseUpdate(CaseFile caseFile, String note, String newStatus, CaseDao dao)
            throws PoliceSystemException {
        if (caseFile == null) {
            throw new ValidationException("Please select a case first.");
        }
        Validator.requireText(note, "Investigation note");
        boolean known = false;
        for (int i = 0; i < CaseStatus.ALL.length; i++) {
            if (CaseStatus.ALL[i].equals(newStatus)) {
                known = true;
            }
        }
        if (!known) {
            throw new ValidationException("Unknown case status: " + newStatus);
        }
        CaseUpdate update = new CaseUpdate(caseFile.getId(), note.trim(), newStatus,
                LocalDate.now().toString(), getId());
        dao.addUpdate(update);
        caseFile.setStatus(newStatus);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<CaseFile> listCases(CaseDao dao) throws PoliceSystemException {
        return dao.findAll();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<CaseUpdate> getCaseUpdates(CaseFile caseFile, CaseDao dao) throws PoliceSystemException {
        return dao.findUpdates(caseFile.getId());
    }
}
