package policesystem.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import policesystem.dao.CaseDao;
import policesystem.dao.ReportDao;
import policesystem.exception.PoliceSystemException;
import policesystem.model.CaseFile;
import policesystem.model.CaseManager;
import policesystem.model.Report;
import policesystem.model.ReportSearcher;

/**
 * Panel for searching reports (UC-03). If the logged-in user is also a
 * {@link CaseManager} (an officer), a button lets them turn the selected
 * report into a case file (UC-04).
 */
public class SearchPanel extends BasePanel {

    private static final long serialVersionUID = 1L;

    private final ReportSearcher searcher;
    private final ReportDao reportDao;
    private final CaseDao caseDao;
    private final CaseManager caseManager; // null if the user cannot create cases

    private final JTextField keywordField = new JTextField(25);
    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Report> currentReports = new ArrayList<Report>();

    /**
     * Builds the search panel.
     *
     * @param searcher    the logged-in user, who performs the search
     * @param caseManager the same user as a case manager, or null if not allowed to create cases
     * @param reportDao   the data access object for reports
     * @param caseDao     the data access object for cases
     * @param onCaseCreated code to run after a case was created (to refresh the cases tab); may be null
     */
    public SearchPanel(ReportSearcher searcher, CaseManager caseManager, ReportDao reportDao,
            CaseDao caseDao, final Runnable onCaseCreated) {
        this.searcher = searcher;
        this.caseManager = caseManager;
        this.reportDao = reportDao;
        this.caseDao = caseDao;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Report number, reporter name or subject:"));
        top.add(keywordField);
        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");
        top.add(searchButton);
        top.add(showAllButton);
        add(top, BorderLayout.NORTH);

        tableModel = createTableModel(new String[] { "Report No.", "Reporter", "Date", "Subject" });
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        if (caseManager != null) {
            JButton createCaseButton = new JButton("Create Case File from Selected Report");
            bottom.add(createCaseButton);
            createCaseButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    createCase();
                    if (onCaseCreated != null) {
                        onCaseCreated.run();
                    }
                }
            });
        }
        add(bottom, BorderLayout.SOUTH);

        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                search();
            }
        });
        showAllButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                keywordField.setText("");
                search();
            }
        });
        refresh();
    }

    /**
     * Runs the search with the text of the keyword field and fills the table.
     */
    private void search() {
        try {
            currentReports = searcher.searchReports(keywordField.getText(), reportDao);
            tableModel.setRowCount(0);
            for (int i = 0; i < currentReports.size(); i++) {
                Report r = currentReports.get(i);
                tableModel.addRow(new Object[] { r.getReportNumber(), r.getReporterName(),
                        r.getReportDate(), r.getSubject() });
            }
        } catch (PoliceSystemException e) {
            showError(e.getMessage());
        }
    }

    /**
     * Creates a case file for the report selected in the table.
     */
    private void createCase() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Please select a report from the table first.");
            return;
        }
        try {
            CaseFile caseFile = caseManager.createCase(currentReports.get(row), caseDao);
            showInfo("Case file created: " + caseFile.getCaseNumber());
        } catch (PoliceSystemException e) {
            showError(e.getMessage());
        }
    }

    /**
     * Repeats the last search so the table shows the current data.
     */
    @Override
    public void refresh() {
        search();
    }
}
