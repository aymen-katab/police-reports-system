package policesystem.model;

/**
 * Constants for the three roles of the system (from the Sprint 1 analysis):
 * police member, officer and station chief.
 */
public interface UserRole {

    /** Police member: registers new reports. */
    String POLICE_MEMBER = "POLICE_MEMBER";

    /** Officer: searches reports, creates case files and follows cases. */
    String OFFICER = "OFFICER";

    /** Station chief: manages user accounts and oversees reports. */
    String STATION_CHIEF = "STATION_CHIEF";

    /** All role codes, in the order they are shown to the user. */
    String[] ALL = { POLICE_MEMBER, OFFICER, STATION_CHIEF };
}
