package policesystem.ui;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

/**
 * Abstract base class of all form panels. It collects the code shared by the
 * panels (message dialogs and read-only tables). Every subclass must say how
 * to reload its data by implementing {@link #refresh()}.
 */
public abstract class BasePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    /**
     * Reloads the data shown by the panel. It is called when the panel is
     * opened and when its tab is selected.
     */
    public abstract void refresh();

    /**
     * Shows an error message in a dialog.
     *
     * @param message the text to show
     */
    protected void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Shows an information message in a dialog.
     *
     * @param message the text to show
     */
    protected void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Creates a table model whose cells cannot be edited by the user.
     *
     * @param columns the column titles
     * @return an empty read-only table model
     */
    protected DefaultTableModel createTableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}
