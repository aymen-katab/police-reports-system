package policesystem.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import policesystem.exception.DatabaseException;
import policesystem.model.Officer;
import policesystem.model.PoliceMember;
import policesystem.model.StationChief;
import policesystem.util.PasswordUtil;

/**
 * Creates connections to the SQLite database through JDBC and prepares the
 * database (tables and first accounts) when the program starts.
 * <p>
 * The database is the file <code>police_system.db</code>, created in the
 * folder the program is started from. The SQLite JDBC driver jar must be on
 * the class path.
 */
public class DatabaseConnection {

    /** JDBC address of the database file. */
    private static final String DB_URL = "jdbc:sqlite:police_system.db";

    /** Class name of the SQLite JDBC driver. */
    private static final String DRIVER_CLASS = "org.sqlite.JDBC";

    /** Utility class: no objects needed. */
    private DatabaseConnection() {
    }

    /**
     * Opens a new connection to the database. The caller must close it.
     *
     * @return an open connection with foreign keys enabled
     * @throws DatabaseException if the driver is missing or the connection fails
     */
    public static Connection getConnection() throws DatabaseException {
        try {
            Class.forName(DRIVER_CLASS);
            Connection connection = DriverManager.getConnection(DB_URL);
            Statement statement = connection.createStatement();
            try {
                statement.execute("PRAGMA foreign_keys = ON");
            } finally {
                statement.close();
            }
            return connection;
        } catch (ClassNotFoundException e) {
            throw new DatabaseException("SQLite JDBC driver was not found. "
                    + "Add the sqlite-jdbc jar file to the project libraries.", e);
        } catch (SQLException e) {
            throw new DatabaseException("Cannot connect to the database: " + e.getMessage(), e);
        }
    }

    /**
     * Creates the tables if they do not exist and, when the users table is
     * empty, adds one default account for each role.
     *
     * @throws DatabaseException if the database cannot be prepared
     */
    public static void initialize() throws DatabaseException {
        Connection connection = getConnection();
        try {
            Statement st = connection.createStatement();
            try {
                st.execute("CREATE TABLE IF NOT EXISTS users ("
                        + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "username TEXT NOT NULL UNIQUE, "
                        + "full_name TEXT NOT NULL, "
                        + "password_hash TEXT NOT NULL, "
                        + "role TEXT NOT NULL, "
                        + "active INTEGER NOT NULL DEFAULT 1)");
                st.execute("CREATE TABLE IF NOT EXISTS reports ("
                        + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "report_seq INTEGER NOT NULL, "
                        + "report_year INTEGER NOT NULL, "
                        + "report_number TEXT NOT NULL UNIQUE, "
                        + "reporter_name TEXT NOT NULL, "
                        + "report_date TEXT NOT NULL, "
                        + "subject TEXT NOT NULL, "
                        + "registered_by INTEGER NOT NULL REFERENCES users(id))");
                st.execute("CREATE TABLE IF NOT EXISTS cases ("
                        + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "case_number TEXT NOT NULL UNIQUE, "
                        + "report_id INTEGER NOT NULL UNIQUE REFERENCES reports(id), "
                        + "status TEXT NOT NULL, "
                        + "opened_by INTEGER NOT NULL REFERENCES users(id), "
                        + "opened_date TEXT NOT NULL)");
                st.execute("CREATE TABLE IF NOT EXISTS case_updates ("
                        + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "case_id INTEGER NOT NULL REFERENCES cases(id), "
                        + "note TEXT NOT NULL, "
                        + "status TEXT NOT NULL, "
                        + "update_date TEXT NOT NULL, "
                        + "updated_by INTEGER NOT NULL REFERENCES users(id))");
            } finally {
                st.close();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Cannot create the database tables: " + e.getMessage(), e);
        } finally {
            try {
                connection.close();
            } catch (SQLException e) {
                // nothing more can be done if closing fails
            }
        }
        addDefaultUsers();
    }

    /**
     * Adds the three default accounts if there are no users yet.
     *
     * @throws DatabaseException if the accounts cannot be saved
     */
    private static void addDefaultUsers() throws DatabaseException {
        UserDao userDao = new UserDao();
        if (userDao.countUsers() == 0) {
            userDao.insert(new StationChief(0, "chief", "Station Chief", PasswordUtil.hash("chief123"), true));
            userDao.insert(new Officer(0, "officer", "Default Officer", PasswordUtil.hash("officer123"), true));
            userDao.insert(new PoliceMember(0, "police", "Default Police Member",
                    PasswordUtil.hash("police123"), true));
        }
    }
}
