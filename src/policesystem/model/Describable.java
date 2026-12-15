package policesystem.model;

/**
 * Contract for any object that can describe itself with one line of text.
 * It is implemented by unrelated classes ({@link User}, {@link Report},
 * {@link CaseFile}), so the user interface can treat them uniformly.
 */
public interface Describable {

    /**
     * Returns a short one-line description of the object.
     *
     * @return the summary text
     */
    String getSummary();
}
