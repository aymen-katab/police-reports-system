package policesystem.model;

/**
 * Constants for the possible states of a case file.
 */
public interface CaseStatus {

    /** The case file was just created. */
    String OPEN = "Open";

    /** Investigation is in progress. */
    String UNDER_INVESTIGATION = "Under Investigation";

    /** The case is finished. */
    String CLOSED = "Closed";

    /** All allowed statuses, in the order they are shown to the user. */
    String[] ALL = { OPEN, UNDER_INVESTIGATION, CLOSED };
}
