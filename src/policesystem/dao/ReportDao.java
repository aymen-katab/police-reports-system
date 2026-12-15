package policesystem.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import policesystem.exception.DatabaseException;
import policesystem.model.Report;

/**
 * Data access object for the <code>reports</code> table.
 */
public class ReportDao {

    private static final String SELECT_REPORTS =
            "SELECT id, report_number, reporter_name, report_date, subject, registered_by FROM reports";

    /**
     * Saves a new report. The report number (for example 125/2026) is the next
     * free number of the current year; it and the generated id are stored in
     * the object. Reading the next number and inserting happen in one transaction.
     *
     * @param report the report to save
     * @throws DatabaseException if saving fails
     */
    public void insert(Report report) throws DatabaseException {
        int year = LocalDate.now().getYear();
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int seq;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT COALESCE(MAX(report_seq), 0) + 1 FROM reports WHERE report_year = ?")) {
                    ps.setInt(1, year);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        seq = rs.getInt(1);
                    }
                }
                String number = seq + "/" + year;
                String sql = "INSERT INTO reports (report_seq, report_year, report_number, reporter_name, "
                        + "report_date, subject, registered_by) VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, seq);
                    ps.setInt(2, year);
                    ps.setString(3, number);
                    ps.setString(4, report.getReporterName());
                    ps.setString(5, report.getReportDate());
                    ps.setString(6, report.getSubject());
                    ps.setInt(7, report.getRegisteredBy());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            report.setId(keys.getInt(1));
                        }
                    }
                }
                report.setReportNumber(number);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save the report: " + e.getMessage(), e);
        }
    }

    /**
     * Searches reports whose number, reporter name or subject contains the keyword.
     *
     * @param keyword the text to look for; empty text returns all reports
     * @return the matching reports, newest first
     * @throws DatabaseException if the query fails
     */
    public List<Report> search(String keyword) throws DatabaseException {
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String sql = SELECT_REPORTS
                + " WHERE report_number LIKE ? OR reporter_name LIKE ? OR subject LIKE ? ORDER BY id DESC";
        List<Report> reports = new ArrayList<Report>();
        try (Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reports.add(new Report(rs.getInt("id"), rs.getString("report_number"),
                            rs.getString("reporter_name"), rs.getString("report_date"),
                            rs.getString("subject"), rs.getInt("registered_by")));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to search the reports: " + e.getMessage(), e);
        }
        return reports;
    }
}
