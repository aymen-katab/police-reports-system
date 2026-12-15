package policesystem.model;

import policesystem.dao.ReportDao;
import policesystem.exception.PoliceSystemException;
import policesystem.util.Validator;

/**
 * A police member. According to the Sprint 1 analysis this role can only
 * register new reports (UC-02).
 */
public class PoliceMember extends User implements ReportRegistrar {

    /**
     * Creates a police member.
     *
     * @param id           database id
     * @param username     login name
     * @param fullName     full name
     * @param passwordHash hash of the password
     * @param active       false if suspended
     */
    public PoliceMember(int id, String username, String fullName, String passwordHash, boolean active) {
        super(id, username, fullName, passwordHash, active);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getRoleCode() {
        return UserRole.POLICE_MEMBER;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getRoleTitle() {
        return "Police Member";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Report registerReport(String reporterName, String reportDate, String subject, ReportDao dao)
            throws PoliceSystemException {
        Validator.requireText(reporterName, "Reporter name");
        Validator.requireDate(reportDate, "Report date");
        Validator.requireText(subject, "Report subject");

        Report report = new Report(reporterName.trim(), reportDate.trim(), subject.trim(), getId());
        dao.insert(report);
        return report;
    }
}
