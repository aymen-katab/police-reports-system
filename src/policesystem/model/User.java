package policesystem.model;

import policesystem.exception.ValidationException;

/**
 * Abstract base class of all system users. It holds the data shared by every
 * role; each subclass defines its role code and title by overriding the
 * abstract methods.
 */
public abstract class User implements Describable {

    private int id;
    private String username;
    private String fullName;
    private String passwordHash;
    private boolean active;

    /**
     * Creates a user.
     *
     * @param id           database id (0 for a user that is not saved yet)
     * @param username     login name
     * @param fullName     full name
     * @param passwordHash SHA-256 hash of the password
     * @param active       false if the account is suspended
     */
    public User(int id, String username, String fullName, String passwordHash, boolean active) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.passwordHash = passwordHash;
        this.active = active;
    }

    /**
     * Returns the role code of this user, one of the values of {@link UserRole}.
     *
     * @return the role code
     */
    public abstract String getRoleCode();

    /**
     * Returns the human-readable role title.
     *
     * @return the role title
     */
    public abstract String getRoleTitle();

    /**
     * Creates the right subclass for a role code (a factory method).
     *
     * @param roleCode     one of the values of {@link UserRole}
     * @param id           database id
     * @param username     login name
     * @param fullName     full name
     * @param passwordHash hash of the password
     * @param active       false if suspended
     * @return a {@link PoliceMember}, {@link Officer} or {@link StationChief}
     * @throws ValidationException if the role code is unknown
     */
    public static User create(String roleCode, int id, String username, String fullName,
            String passwordHash, boolean active) throws ValidationException {
        if (UserRole.POLICE_MEMBER.equals(roleCode)) {
            return new PoliceMember(id, username, fullName, passwordHash, active);
        } else if (UserRole.OFFICER.equals(roleCode)) {
            return new Officer(id, username, fullName, passwordHash, active);
        } else if (UserRole.STATION_CHIEF.equals(roleCode)) {
            return new StationChief(id, username, fullName, passwordHash, active);
        }
        throw new ValidationException("Unknown role: " + roleCode);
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
     * Returns the login name.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the login name.
     *
     * @param username the new username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Returns the full name.
     *
     * @return the full name
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * Sets the full name.
     *
     * @param fullName the new full name
     */
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    /**
     * Returns the password hash.
     *
     * @return the SHA-256 hash
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Sets the password hash.
     *
     * @param passwordHash the new hash
     */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /**
     * Tells whether the account is active.
     *
     * @return true if active, false if suspended
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Activates or suspends the account.
     *
     * @param active true to activate, false to suspend
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Returns a one-line description of the user.
     *
     * @return full name, username and role
     */
    @Override
    public String getSummary() {
        String text = fullName + " (" + username + ") - " + getRoleTitle();
        if (!active) {
            text = text + " [suspended]";
        }
        return text;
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
