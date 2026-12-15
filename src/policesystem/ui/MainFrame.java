package policesystem.ui;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import policesystem.dao.CaseDao;
import policesystem.dao.ReportDao;
import policesystem.dao.UserDao;
import policesystem.model.AccountManager;
import policesystem.model.CaseManager;
import policesystem.model.ReportRegistrar;
import policesystem.model.ReportSearcher;
import policesystem.model.User;

/**
 * The main window. It shows only the tabs allowed for the logged-in user:
 * the window checks which interfaces the user object implements, so each
 * role automatically gets its own screens.
 */
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final User user;
    private final List<BasePanel> panels = new ArrayList<BasePanel>();

    /**
     * Builds the main window for a user.
     *
     * @param user the logged-in user
     */
    public MainFrame(User user) {
        super("Police Reports and Cases Management System");
        this.user = user;

        ReportDao reportDao = new ReportDao();
        CaseDao caseDao = new CaseDao();
        UserDao userDao = new UserDao();

        JTabbedPane tabs = new JTabbedPane();

        if (user instanceof ReportRegistrar) {
            ReportFormPanel reportForm = new ReportFormPanel((ReportRegistrar) user, reportDao);
            panels.add(reportForm);
            tabs.addTab("Register Report", reportForm);
        }

        CasesPanel casesPanel = null;
        if (user instanceof CaseManager) {
            casesPanel = new CasesPanel((CaseManager) user, caseDao);
        }

        if (user instanceof ReportSearcher) {
            CaseManager caseManager = null;
            Runnable onCaseCreated = null;
            if (user instanceof CaseManager) {
                caseManager = (CaseManager) user;
                final CasesPanel cases = casesPanel;
                onCaseCreated = new Runnable() {
                    @Override
                    public void run() {
                        cases.refresh();
                    }
                };
            }
            SearchPanel searchPanel = new SearchPanel((ReportSearcher) user, caseManager, reportDao, caseDao,
                    onCaseCreated);
            panels.add(searchPanel);
            tabs.addTab("Search Reports", searchPanel);
        }

        if (casesPanel != null) {
            panels.add(casesPanel);
            tabs.addTab("Cases", casesPanel);
        }

        if (user instanceof AccountManager) {
            UsersPanel usersPanel = new UsersPanel((AccountManager) user, userDao);
            panels.add(usersPanel);
            tabs.addTab("User Accounts", usersPanel);
        }

        // Reload the data of a tab every time it is selected.
        final JTabbedPane tabbedPane = tabs;
        tabs.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                int index = tabbedPane.getSelectedIndex();
                if (index >= 0 && index < panels.size()) {
                    panels.get(index).refresh();
                }
            }
        });

        JLabel welcome = new JLabel("Logged in: " + user.getFullName() + "  |  Role: " + user.getRoleTitle());
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                logout();
            }
        });
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        header.add(welcome, BorderLayout.WEST);
        header.add(logoutButton, BorderLayout.EAST);

        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);
    }

    /**
     * Returns the logged-in user.
     *
     * @return the user of this window
     */
    public User getUser() {
        return user;
    }

    /**
     * Closes this window and shows the login window again.
     */
    private void logout() {
        dispose();
        new LoginFrame().setVisible(true);
    }
}
