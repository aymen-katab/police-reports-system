package policesystem.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import policesystem.dao.ReportDao;
import policesystem.exception.PoliceSystemException;
import policesystem.model.Report;
import policesystem.model.ReportRegistrar;

/**
 * Form for registering a new report (UC-02). It is shown only to users that
 * implement {@link ReportRegistrar}.
 */
public class ReportFormPanel extends BasePanel {

    private static final long serialVersionUID = 1L;

    private final ReportRegistrar registrar;
    private final ReportDao reportDao;

    private final JTextField reporterField = new JTextField(30);
    private final JTextField dateField = new JTextField(12);
    private final JTextArea subjectArea = new JTextArea(6, 30);

    /**
     * Builds the form.
     *
     * @param registrar the logged-in user, who registers the report
     * @param reportDao the data access object used to save reports
     */
    public ReportFormPanel(ReportRegistrar registrar, ReportDao reportDao) {
        this.registrar = registrar;
        this.reportDao = reportDao;

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Reporter name:"), gbc);
        gbc.gridx = 1;
        form.add(reporterField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("Report date (yyyy-MM-dd):"), gbc);
        gbc.gridx = 1;
        form.add(dateField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        form.add(new JLabel("Report subject:"), gbc);
        gbc.gridx = 1;
        subjectArea.setLineWrap(true);
        subjectArea.setWrapStyleWord(true);
        form.add(new JScrollPane(subjectArea), gbc);

        JButton saveButton = new JButton("Save Report");
        JButton clearButton = new JButton("Clear");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(saveButton);
        buttons.add(clearButton);

        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveReport();
            }
        });
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refresh();
            }
        });

        JLabel title = new JLabel("Register a New Report");
        title.setFont(title.getFont().deriveFont(18f));
        add(title, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        refresh();
    }

    /**
     * Saves the report typed by the user and shows its reference number.
     */
    private void saveReport() {
        try {
            Report report = registrar.registerReport(reporterField.getText(), dateField.getText(),
                    subjectArea.getText(), reportDao);
            showInfo("Report saved. Report number: " + report.getReportNumber());
            refresh();
        } catch (PoliceSystemException e) {
            showError(e.getMessage());
        }
    }

    /**
     * Clears the form and puts today's date in the date field.
     */
    @Override
    public void refresh() {
        reporterField.setText("");
        dateField.setText(LocalDate.now().toString());
        subjectArea.setText("");
    }
}
