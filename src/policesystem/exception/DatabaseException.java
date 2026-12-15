package policesystem.exception;

/**
 * Thrown when a database operation fails (connection, query or update).
 */
public class DatabaseException extends PoliceSystemException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates a database exception with a message.
     *
     * @param message description of the problem
     */
    public DatabaseException(String message) {
        super(message);
    }

    /**
     * Creates a database exception with a message and the original cause.
     *
     * @param message description of the problem
     * @param cause   the underlying exception (usually a SQLException)
     */
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
