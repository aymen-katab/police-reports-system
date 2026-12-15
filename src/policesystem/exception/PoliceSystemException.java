package policesystem.exception;

/**
 * Base class of all checked exceptions thrown by the Police Reports and
 * Cases Management System. Catching this class catches every
 * application-specific error.
 */
public class PoliceSystemException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an exception with a message.
     *
     * @param message description of the problem
     */
    public PoliceSystemException(String message) {
        super(message);
    }

    /**
     * Creates an exception with a message and the original cause.
     *
     * @param message description of the problem
     * @param cause   the lower-level exception that caused this one
     */
    public PoliceSystemException(String message, Throwable cause) {
        super(message, cause);
    }
}
