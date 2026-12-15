package policesystem.model;

import java.util.List;

import policesystem.dao.UserDao;
import policesystem.exception.PoliceSystemException;

/**
 * Contract for users who can manage user accounts: add, edit and suspend
 * (UC-06).
 */
public interface AccountManager {

    /**
     * Adds a new user account.
     *
     * @param roleCode one of the values of {@link UserRole}
     * @param fullName full name of the new user
     * @param username login name (must be unique)
     * @param password plain-text password (it is hashed before saving)
     * @param dao      the data access object used to save the user
     * @return the new user
     * @throws PoliceSystemException if the input is invalid or saving fails
     */
    User addUser(String roleCode, String fullName, String username, String password, UserDao dao)
            throws PoliceSystemException;

    /**
     * Edits an existing account.
     *
     * @param userId      id of the account to edit
     * @param fullName    the new full name
     * @param roleCode    the new role
     * @param newPassword the new password, or an empty text to keep the old one
     * @param dao         the data access object used to save the changes
     * @throws PoliceSystemException if the input is invalid or saving fails
     */
    void editUser(int userId, String fullName, String roleCode, String newPassword, UserDao dao)
            throws PoliceSystemException;

    /**
     * Suspends or re-activates an account.
     *
     * @param userId id of the account
     * @param active true to activate, false to suspend
     * @param dao    the data access object used to save the change
     * @throws PoliceSystemException if the rule is violated or saving fails
     */
    void setUserActive(int userId, boolean active, UserDao dao) throws PoliceSystemException;

    /**
     * Lists all accounts.
     *
     * @param dao the data access object used to read the users
     * @return all users
     * @throws PoliceSystemException if reading fails
     */
    List<User> listUsers(UserDao dao) throws PoliceSystemException;
}
