package policesystem.exception;

/**
 * Thrown when user input or a business rule is invalid, for example an empty
 * reporter name or a second case file for the same report.
 */
public class ValidationException extends PoliceSystemException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates a validation exception.
     *
     * @param message explanation shown to the user
     */
    public ValidationException(String message) {
        super(message);
    }
}
