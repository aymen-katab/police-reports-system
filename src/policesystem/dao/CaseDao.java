package policesystem.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import policesystem.exception.DatabaseException;
import policesystem.model.CaseFile;
import policesystem.model.CaseUpdate;

/**
 * Data access object for the <code>cases</code> and <code>case_updates</code> tables.
 */
public class CaseDao {

    private static final String SELECT_CASES =
            "SELECT c.id, c.case_number, c.report_id, r.report_number, r.subject, c.status, "
            + "c.opened_by, c.opened_date FROM cases c JOIN reports r ON r.id = c.report_id";

    /**
     * Saves a new case file and stores the generated id in the object.
     *
     * @param caseFile the case to save
     * @throws DatabaseException if saving fails
     */
    public void insert(CaseFile caseFile) throws DatabaseException {
        String sql = "INSERT INTO cases (case_number, report_id, status, opened_by, opened_date) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, caseFile.getCaseNumber());
            ps.setInt(2, caseFile.getReportId());
            ps.setString(3, caseFile.getStatus());
            ps.setInt(4, caseFile.getOpenedBy());
            ps.setString(5, caseFile.getOpenedDate());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    caseFile.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save the case file: " + e.getMessage(), e);
        }
    }

    /**
     * Finds the case file of a report.
     *
     * @param reportId database id of the report
     * @return the case, or null if the report has no case file yet
     * @throws DatabaseException if the query fails
     */
    public CaseFile findByReportId(int reportId) throws DatabaseException {
        String sql = SELECT_CASES + " WHERE c.report_id = ?";
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, reportId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to read the case file: " + e.getMessage(), e);
        }
    }

    /**
     * Reads all case files.
     *
     * @return all cases, newest first
     * @throws DatabaseException if the query fails
     */
    public List<CaseFile> findAll() throws DatabaseException {
        List<CaseFile> cases = new ArrayList<CaseFile>();
        try (Connection c = DatabaseConnection.getConnection();
                Statement st = c.createStatement();
                ResultSet rs = st.executeQuery(SELECT_CASES + " ORDER BY c.id DESC")) {
            while (rs.next()) {
                cases.add(map(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to read the case files: " + e.getMessage(), e);
        }
        return cases;
    }

    /**
     * Saves an investigation update and sets the new status on the case.
     * Both changes happen in one transaction.
     *
     * @param update the update to save
     * @throws DatabaseException if saving fails
     */
    public void addUpdate(CaseUpdate update) throws DatabaseException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                String insertSql = "INSERT INTO case_updates (case_id, note, status, update_date, updated_by) "
                        + "VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = c.prepareStatement(insertSql)) {
                    ps.setInt(1, update.getCaseId());
                    ps.setString(2, update.getNote());
                    ps.setString(3, update.getStatus());
                    ps.setString(4, update.getUpdateDate());
                    ps.setInt(5, update.getUpdatedBy());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("UPDATE cases SET status = ? WHERE id = ?")) {
                    ps.setString(1, update.getStatus());
                    ps.setInt(2, update.getCaseId());
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save the case update: " + e.getMessage(), e);
        }
    }

    /**
     * Reads the investigation history of a case.
     *
     * @param caseId database id of the case
     * @return the updates, oldest first
     * @throws DatabaseException if the query fails
     */
    public List<CaseUpdate> findUpdates(int caseId) throws DatabaseException {
        String sql = "SELECT u.id, u.case_id, u.note, u.status, u.update_date, u.updated_by, "
                + "us.full_name FROM case_updates u JOIN users us ON us.id = u.updated_by "
                + "WHERE u.case_id = ? ORDER BY u.id";
        List<CaseUpdate> updates = new ArrayList<CaseUpdate>();
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, caseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    updates.add(new CaseUpdate(rs.getInt("id"), rs.getInt("case_id"), rs.getString("note"),
                            rs.getString("status"), rs.getString("update_date"), rs.getInt("updated_by"),
                            rs.getString("full_name")));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to read the case history: " + e.getMessage(), e);
        }
        return updates;
    }

    /**
     * Converts the current row of a result set into a case file.
     *
     * @param rs the result set positioned on a row
     * @return the case file
     * @throws SQLException if a column cannot be read
     */
    private CaseFile map(ResultSet rs) throws SQLException {
        return new CaseFile(rs.getInt("id"), rs.getString("case_number"), rs.getInt("report_id"),
                rs.getString("report_number"), rs.getString("subject"), rs.getString("status"),
                rs.getInt("opened_by"), rs.getString("opened_date"));
    }
}
