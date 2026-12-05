package mx.uv.fei.belempointofsale.logic.backup;


public record ExternalCopyStatus(boolean hasCopy, long daysWithoutCopy) {

    public static final long REMINDER_DAYS = 7;

    public boolean isOverdue() {
        return daysWithoutCopy >= REMINDER_DAYS;
    }
}
