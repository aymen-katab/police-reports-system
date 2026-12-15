package policesystem.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

import policesystem.dao.UserDao;
import policesystem.exception.PoliceSystemException;
import policesystem.model.AccountManager;
import policesystem.model.User;
import policesystem.model.UserRole;

/**
 * Panel for managing user accounts (UC-06): add, edit and suspend users.
 */
public class UsersPanel extends BasePanel {

    private static final long serialVersionUID = 1L;

    private final AccountManager manager;
    private final UserDao userDao;

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField fullNameField = new JTextField(20);
    private final JTextField usernameField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);
    private final JComboBox<String> roleCombo = new JComboBox<String>(UserRole.ALL);
    private List<User> currentUsers = new ArrayList<User>();

    /**
     * Builds the user management panel.
     *
     * @param manager the logged-in user, as an account manager
     * @param userDao the data access object for users
     */
    public UsersPanel(AccountManager manager, UserDao userDao) {
        this.manager = manager;
        this.userDao = userDao;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        tableModel = createTableModel(new String[] { "ID", "Username", "Full Name", "Role", "Status" });
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    fillFormFromSelection();
                }
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Full name:"), gbc);
        gbc.gridx = 1;
        form.add(fullNameField, gbc);
        gbc.gridx = 2;
        form.add(new JLabel("Username:"), gbc);
        gbc.gridx = 3;
        form.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        form.add(passwordField, gbc);
        gbc.gridx = 2;
        form.add(new JLabel("Role:"), gbc);
        gbc.gridx = 3;
        form.add(roleCombo, gbc);

        JButton addButton = new JButton("Add User");
        JButton saveButton = new JButton("Save Changes");
        JButton toggleButton = new JButton("Suspend / Activate");
        JButton clearButton = new JButton("Clear Form");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addButton);
        buttons.add(saveButton);
        buttons.add(toggleButton);
        buttons.add(clearButton);

        JLabel hint = new JLabel("To edit: select a user, change the fields and press Save Changes "
                + "(leave the password empty to keep it).");

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(hint, BorderLayout.NORTH);
        bottom.add(form, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addUser();
            }
        });
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveChanges();
            }
        });
        toggleButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                toggleActive();
            }
        });
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                table.clearSelection();
                clearForm();
            }
        });
        refresh();
    }

    /**
     * Returns the user selected in the table, or null.
     *
     * @return the selected user, or null if no row is selected
     */
    private User getSelectedUser() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentUsers.size()) {
            return null;
        }
        return currentUsers.get(row);
    }

    /**
     * Copies the selected user into the form fields.
     */
    private void fillFormFromSelection() {
        User user = getSelectedUser();
        if (user != null) {
            fullNameField.setText(user.getFullName());
            usernameField.setText(user.getUsername());
            passwordField.setText("");
            roleCombo.setSelectedItem(user.getRoleCode());
        }
    }

    /**
     * Empties the form fields.
     */
    private void clearForm() {
        fullNameField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        roleCombo.setSelectedIndex(0);
    }

    /**
     * Adds a new user from the form fields.
     */
    private void addUser() {
        try {
            manager.addUser((String) roleCombo.getSelectedItem(), fullNameField.getText(),
                    usernameField.getText(), new String(passwordField.getPassword()), userDao);
            showInfo("User added.");
            clearForm();
            refresh();
        } catch (PoliceSystemException e) {
            showError(e.getMessage());
        }
    }

    /**
     * Saves the form fields into the selected user.
     */
    private void saveChanges() {
        User selected = getSelectedUser();
        if (selected == null) {
            showError("Please select a user from the table first.");
            return;
        }
        try {
            manager.editUser(selected.getId(), fullNameField.getText(), (String) roleCombo.getSelectedItem(),
                    new String(passwordField.getPassword()), userDao);
            showInfo("User updated.");
            refresh();
        } catch (PoliceSystemException e) {
            showError(e.getMessage());
        }
    }

    /**
     * Suspends the selected user if active, or activates it if suspended.
     */
    private void toggleActive() {
        User selected = getSelectedUser();
        if (selected == null) {
            showError("Please select a user from the table first.");
            return;
        }
        try {
            manager.setUserActive(selected.getId(), !selected.isActive(), userDao);
            refresh();
        } catch (PoliceSystemException e) {
            showError(e.getMessage());
        }
    }

    /**
     * Reloads all users from the database.
     */
    @Override
    public void refresh() {
        try {
            currentUsers = manager.listUsers(userDao);
            tableModel.setRowCount(0);
            for (int i = 0; i < currentUsers.size(); i++) {
                User u = currentUsers.get(i);
                tableModel.addRow(new Object[] { u.getId(), u.getUsername(), u.getFullName(),
                        u.getRoleTitle(), u.isActive() ? "Active" : "Suspended" });
            }
        } catch (PoliceSystemException e) {
            showError(e.getMessage());
        }
    }
}
