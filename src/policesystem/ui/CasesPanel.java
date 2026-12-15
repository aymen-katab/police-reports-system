package policesystem.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

import policesystem.dao.CaseDao;
import policesystem.exception.PoliceSystemException;
import policesystem.model.CaseFile;
import policesystem.model.CaseManager;
import policesystem.model.CaseStatus;
import policesystem.model.CaseUpdate;

/**
 * Panel for following the cases (UC-05): the officer sees all cases, reads the
 * investigation history of the selected one and adds notes and status changes.
 */
public class CasesPanel extends BasePanel {

    private static final long serialVersionUID = 1L;

    private final CaseManager manager;
    private final CaseDao caseDao;

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextArea historyArea = new JTextArea(6, 40);
    private final JComboBox<String> statusCombo = new JComboBox<String>(CaseStatus.ALL);
    private final JTextField noteField = new JTextField(35);
    private List<CaseFile> currentCases = new ArrayList<CaseFile>();

    /**
     * Builds the cases panel.
     *
     * @param manager the logged-in user, as a case manager
     * @param caseDao the data access object for cases
     */
    public CasesPanel(CaseManager manager, CaseDao caseDao) {
        this.manager = manager;
        this.caseDao = caseDao;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        tableModel = createTableModel(new String[] { "Case No.", "Report No.", "Subject", "Status", "Opened" });
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    showHistory();
                }
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        historyArea.setEditable(false);
        historyArea.setLineWrap(true);
        historyArea.setWrapStyleWord(true);

        JPanel updateRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        updateRow.add(new JLabel("New status:"));
        updateRow.add(statusCombo);
        updateRow.add(new JLabel("Note:"));
        updateRow.add(noteField);
        JButton addButton = new JButton("Add Update");
        updateRow.add(addButton);
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addUpdate();
            }
        });

        JPanel bottom = new JPanel(new BorderLayout(4, 4));
        bottom.add(new JLabel("Investigation history of the selected case:"), BorderLayout.NORTH);
        bottom.add(new JScrollPane(historyArea), BorderLayout.CENTER);
        bottom.add(updateRow, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);
        refresh();
    }

    /**
     * Returns the case selected in the table, or null.
     *
     * @return the selected case file, or null if no row is selected
     */
    private CaseFile getSelectedCase() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentCases.size()) {
            return null;
        }
        return currentCases.get(row);
    }

    /**
     * Shows the investigation history of the selected case.
     */
    private void showHistory() {
        CaseFile selected = getSelectedCase();
        if (selected == null) {
            historyArea.setText("");
            return;
        }
        try {
            List<CaseUpdate> updates = manager.getCaseUpdates(selected, caseDao);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < updates.size(); i++) {
                sb.append(updates.get(i).toString()).append("\n");
            }
            historyArea.setText(sb.toString());
            statusCombo.setSelectedItem(selected.getStatus());
        } catch (PoliceSystemException e) {
            showError(e.getMessage());
        }
    }

    /**
     * Saves the note and status typed by the officer for the selected case.
     */
    private void addUpdate() {
        CaseFile selected = getSelectedCase();
        try {
            manager.addCaseUpdate(selected, noteField.getText(), (String) statusCombo.getSelectedItem(), caseDao);
            noteField.setText("");
            int selectedId = selected.getId();
            refresh();
            selectCaseById(selectedId);
        } catch (PoliceSystemException e) {
            showError(e.getMessage());
        }
    }

    /**
     * Selects the row of the case with the given id.
     *
     * @param caseId database id of the case
     */
    private void selectCaseById(int caseId) {
        for (int i = 0; i < currentCases.size(); i++) {
            if (currentCases.get(i).getId() == caseId) {
                table.setRowSelectionInterval(i, i);
            }
        }
    }

    /**
     * Reloads all cases from the database.
     */
    @Override
    public void refresh() {
        try {
            currentCases = manager.listCases(caseDao);
            tableModel.setRowCount(0);
            for (int i = 0; i < currentCases.size(); i++) {
                CaseFile c = currentCases.get(i);
                tableModel.addRow(new Object[] { c.getCaseNumber(), c.getReportNumber(), c.getSubject(),
                        c.getStatus(), c.getOpenedDate() });
            }
            historyArea.setText("");
        } catch (PoliceSystemException e) {
            showError(e.getMessage());
        }
    }
}
