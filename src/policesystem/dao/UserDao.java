package policesystem.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import policesystem.exception.AuthenticationException;
import policesystem.exception.DatabaseException;
import policesystem.exception.PoliceSystemException;
import policesystem.exception.ValidationException;
import policesystem.model.User;
import policesystem.util.PasswordUtil;

/**
 * Data access object for the <code>users</code> table.
 */
public class UserDao {

    private static final String SELECT_USERS =
            "SELECT id, username, full_name, password_hash, role, active FROM users";

    /**
     * Checks a username and password and returns the matching user.
     *
     * @param username the login name
     * @param password the plain-text password
     * @return the logged-in user
     * @throws PoliceSystemException if the login is wrong, the account is suspended
     *                               or the database fails
     */
    public User authenticate(String username, String password) throws PoliceSystemException {
        User user = findByUsername(username == null ? "" : username.trim());
        if (user == null || !user.getPasswordHash().equals(PasswordUtil.hash(password))) {
            throw new AuthenticationException("Invalid username or password.");
        }
        if (!user.isActive()) {
            throw new AuthenticationException("This account is suspended. Contact the station chief.");
        }
        return user;
    }

    /**
     * Counts the users in the table.
     *
     * @return the number of users
     * @throws DatabaseException if the query fails
     */
    public int countUsers() throws DatabaseException {
        try (Connection c = DatabaseConnection.getConnection();
                Statement st = c.createStatement();
                ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count users: " + e.getMessage(), e);
        }
    }

    /**
     * Saves a new user and stores the generated id in the object.
     *
     * @param user the user to save
     * @throws DatabaseException if saving fails
     */
    public void insert(User user) throws DatabaseException {
        String sql = "INSERT INTO users (username, full_name, password_hash, role, active) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getFullName());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getRoleCode());
            ps.setInt(5, user.isActive() ? 1 : 0);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save the user: " + e.getMessage(), e);
        }
    }

    /**
     * Updates the name and role of a user and, if a new hash is given, the password.
     *
     * @param userId  id of the user
     * @param fullName the new full name
     * @param roleCode the new role code
     * @param newHash  the new password hash, or null to keep the old password
     * @throws DatabaseException if the update fails
     */
    public void update(int userId, String fullName, String roleCode, String newHash) throws DatabaseException {
        String sql;
        if (newHash == null) {
            sql = "UPDATE users SET full_name = ?, role = ? WHERE id = ?";
        } else {
            sql = "UPDATE users SET full_name = ?, role = ?, password_hash = ? WHERE id = ?";
        }
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, roleCode);
            if (newHash == null) {
                ps.setInt(3, userId);
            } else {
                ps.setString(3, newHash);
                ps.setInt(4, userId);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update the user: " + e.getMessage(), e);
        }
    }

    /**
     * Suspends or activates a user.
     *
     * @param userId id of the user
     * @param active true to activate, false to suspend
     * @throws DatabaseException if the update fails
     */
    public void setActive(int userId, boolean active) throws DatabaseException {
        String sql = "UPDATE users SET active = ? WHERE id = ?";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, active ? 1 : 0);
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to change the account status: " + e.getMessage(), e);
        }
    }

    /**
     * Finds a user by login name.
     *
     * @param username the login name
     * @return the user, or null if there is none
     * @throws DatabaseException if the query fails
     */
    public User findByUsername(String username) throws DatabaseException {
        String sql = SELECT_USERS + " WHERE username = ?";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to read the user: " + e.getMessage(), e);
        }
    }

    /**
     * Reads all users.
     *
     * @return all users ordered by id
     * @throws DatabaseException if the query fails
     */
    public List<User> findAll() throws DatabaseException {
        List<User> users = new ArrayList<User>();
        try (Connection c = DatabaseConnection.getConnection();
                Statement st = c.createStatement();
                ResultSet rs = st.executeQuery(SELECT_USERS + " ORDER BY id")) {
            while (rs.next()) {
                users.add(map(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to read the users: " + e.getMessage(), e);
        }
        return users;
    }

    /**
     * Converts the current row of a result set into the right User subclass.
     *
     * @param rs the result set positioned on a row
     * @return the user object
     * @throws SQLException      if a column cannot be read
     * @throws DatabaseException if the stored role is unknown
     */
    private User map(ResultSet rs) throws SQLException, DatabaseException {
        try {
            return User.create(rs.getString("role"), rs.getInt("id"), rs.getString("username"),
                    rs.getString("full_name"), rs.getString("password_hash"), rs.getInt("active") == 1);
        } catch (ValidationException e) {
            throw new DatabaseException("The database contains an unknown role.", e);
        }
    }
}
