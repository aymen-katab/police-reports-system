package policesystem.exception;

/**
 * Thrown when login fails: wrong username or password, or a suspended account.
 */
public class AuthenticationException extends PoliceSystemException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an authentication exception.
     *
     * @param message explanation shown to the user
     */
    public AuthenticationException(String message) {
        super(message);
    }
}
