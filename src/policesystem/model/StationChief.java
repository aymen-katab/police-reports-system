package policesystem.model;

import java.util.List;

import policesystem.dao.ReportDao;
import policesystem.dao.UserDao;
import policesystem.exception.PoliceSystemException;
import policesystem.exception.ValidationException;
import policesystem.util.PasswordUtil;
import policesystem.util.Validator;

/**
 * The station chief. This role manages user accounts (UC-06) and oversees
 * the reports by searching them (UC-03).
 */
public class StationChief extends User implements ReportSearcher, AccountManager {

    /**
     * Creates a station chief.
     *
     * @param id           database id
     * @param username     login name
     * @param fullName     full name
     * @param passwordHash hash of the password
     * @param active       false if suspended
     */
    public StationChief(int id, String username, String fullName, String passwordHash, boolean active) {
        super(id, username, fullName, passwordHash, active);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getRoleCode() {
        return UserRole.STATION_CHIEF;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getRoleTitle() {
        return "Station Chief";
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
    public User addUser(String roleCode, String fullName, String username, String password, UserDao dao)
            throws PoliceSystemException {
        Validator.requireText(fullName, "Full name");
        Validator.requireText(username, "Username");
        Validator.requirePassword(password);
        if (dao.findByUsername(username.trim()) != null) {
            throw new ValidationException("The username '" + username.trim() + "' is already taken.");
        }
        User user = User.create(roleCode, 0, username.trim(), fullName.trim(),
                PasswordUtil.hash(password), true);
        dao.insert(user);
        return user;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void editUser(int userId, String fullName, String roleCode, String newPassword, UserDao dao)
            throws PoliceSystemException {
        Validator.requireText(fullName, "Full name");
        String newHash = null;
        if (newPassword != null && newPassword.length() > 0) {
            Validator.requirePassword(newPassword);
            newHash = PasswordUtil.hash(newPassword);
        }
        if (userId == getId() && !UserRole.STATION_CHIEF.equals(roleCode)) {
            throw new ValidationException("You cannot change your own role.");
        }
        User.create(roleCode, userId, "x", fullName, "x", true); // throws if the role is unknown
        dao.update(userId, fullName.trim(), roleCode, newHash);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setUserActive(int userId, boolean active, UserDao dao) throws PoliceSystemException {
        if (userId == getId() && !active) {
            throw new ValidationException("You cannot suspend your own account.");
        }
        dao.setActive(userId, active);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<User> listUsers(UserDao dao) throws PoliceSystemException {
        return dao.findAll();
    }
}
