package policesystem;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import policesystem.dao.DatabaseConnection;
import policesystem.exception.DatabaseException;
import policesystem.ui.LoginFrame;

/**
 * Entry point of the Police Reports and Cases Management System.
 * It prepares the database and then shows the login window.
 */
public class Main {

    /**
     * Starts the program.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        try {
            DatabaseConnection.initialize();
        } catch (DatabaseException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginFrame().setVisible(true);
            }
        });
    }
}
