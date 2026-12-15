package policesystem.model;

/**
 * One entry in the investigation history of a case: a note, the status set
 * at that moment, the date and the officer who wrote it.
 */
public class CaseUpdate {

    private int id;
    private int caseId;
    private String note;
    private String status;
    private String updateDate;
    private int updatedBy;
    private String updatedByName;

    /**
     * Creates a new update that is not saved yet.
     *
     * @param caseId     database id of the case
     * @param note       investigation note
     * @param status     status of the case after this update
     * @param updateDate date of the update (yyyy-MM-dd)
     * @param updatedBy  id of the officer who wrote the update
     */
    public CaseUpdate(int caseId, String note, String status, String updateDate, int updatedBy) {
        this(0, caseId, note, status, updateDate, updatedBy, null);
    }

    /**
     * Creates an update with all its data (used when reading from the database).
     *
     * @param id            database id
     * @param caseId        database id of the case
     * @param note          investigation note
     * @param status        status of the case after this update
     * @param updateDate    date of the update (yyyy-MM-dd)
     * @param updatedBy     id of the officer who wrote the update
     * @param updatedByName full name of that officer
     */
    public CaseUpdate(int id, int caseId, String note, String status, String updateDate, int updatedBy,
            String updatedByName) {
        this.id = id;
        this.caseId = caseId;
        this.note = note;
        this.status = status;
        this.updateDate = updateDate;
        this.updatedBy = updatedBy;
        this.updatedByName = updatedByName;
    }

    /**
     * Returns the database id.
     *
     * @return the id
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the id of the case.
     *
     * @return the case id
     */
    public int getCaseId() {
        return caseId;
    }

    /**
     * Returns the note.
     *
     * @return the investigation note
     */
    public String getNote() {
        return note;
    }

    /**
     * Returns the status set by this update.
     *
     * @return the status
     */
    public String getStatus() {
        return status;
    }

    /**
     * Returns the update date.
     *
     * @return the date as yyyy-MM-dd
     */
    public String getUpdateDate() {
        return updateDate;
    }

    /**
     * Returns the id of the officer who wrote the update.
     *
     * @return the user id
     */
    public int getUpdatedBy() {
        return updatedBy;
    }

    /**
     * Returns the name of the officer who wrote the update.
     *
     * @return the full name, or null if it was not loaded
     */
    public String getUpdatedByName() {
        return updatedByName;
    }

    /**
     * Returns the update as one line of text for the history view.
     *
     * @return date, status, author and note
     */
    @Override
    public String toString() {
        return updateDate + " | " + status + " | " + updatedByName + " | " + note;
    }
}
