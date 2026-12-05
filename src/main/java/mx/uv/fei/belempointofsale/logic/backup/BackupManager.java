package mx.uv.fei.belempointofsale.logic.backup;

import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.backup.BackupStore;
import mx.uv.fei.belempointofsale.dataaccess.setting.SettingDAO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;


public final class BackupManager {

    private static final String EXTERNAL_COPY_DAY_KEY = "backup.external.day";
    private static final String REMINDER_START_DAY_KEY = "backup.reminder.start";
    private static final String DAILY_COPY_FAILED_MESSAGE = "Could not save the daily copy of the database";
    private static final String EXPORT_FAILED_MESSAGE = "Could not export the backup to ";
    private static final String STATUS_FAILED_MESSAGE = "Could not read when the last external backup was made";
    private static final String RESTORE_FAILED_MESSAGE = "Could not restore the backup ";

    private final BackupStore backupStore;
    private final SettingDAO settingDAO;
    private final Clock clock;

    public BackupManager(BackupStore backupStore, SettingDAO settingDAO, Clock clock) {
        this.backupStore = backupStore;
        this.settingDAO = settingDAO;
        this.clock = clock;
    }

    public void saveDailyCopy() throws OperationFailedException {
        try {
            backupStore.saveDailyCopy(LocalDate.now(clock));
        } catch (DataAccessException e) {
            throw new OperationFailedException(DAILY_COPY_FAILED_MESSAGE, e);
        }
    }

    public void saveDailyCopyIfMissing() throws OperationFailedException {
        try {
            LocalDate today = LocalDate.now(clock);
            boolean hasCopyOfToday = backupStore.findLatestDailyCopyDay().filter(today::equals).isPresent();
            if (!hasCopyOfToday) {
                backupStore.saveDailyCopy(today);
            }
        } catch (DataAccessException e) {
            throw new OperationFailedException(DAILY_COPY_FAILED_MESSAGE, e);
        }
    }

    public Path exportTo(Path parentFolder) throws OperationFailedException {
        Path exportFolder;
        try {
            exportFolder = backupStore.exportTo(parentFolder, LocalDateTime.now(clock));
            settingDAO.saveValue(EXTERNAL_COPY_DAY_KEY, LocalDate.now(clock).toString());
        } catch (DataAccessException e) {
            throw new OperationFailedException(EXPORT_FAILED_MESSAGE + parentFolder, e);
        }
        return exportFolder;
    }

    public ExternalCopyStatus findExternalCopyStatus() throws OperationFailedException {
        ExternalCopyStatus status;
        try {
            LocalDate today = LocalDate.now(clock);
            Optional<LocalDate> lastCopyDay = findDay(EXTERNAL_COPY_DAY_KEY);
            LocalDate countedFrom = lastCopyDay.isPresent() ? lastCopyDay.get() : findReminderStart(today);
            status = new ExternalCopyStatus(lastCopyDay.isPresent(), ChronoUnit.DAYS.between(countedFrom, today));
        } catch (DataAccessException e) {
            throw new OperationFailedException(STATUS_FAILED_MESSAGE, e);
        }
        return status;
    }

    public void restoreFrom(Path databaseFile) throws InvalidBackupException, OperationFailedException {
        if (!backupStore.isRestorable(databaseFile)) {
            throw new InvalidBackupException(databaseFile);
        }
        try {
            backupStore.saveSafetyCopy(LocalDateTime.now(clock));
            backupStore.restoreFrom(databaseFile);
        } catch (DataAccessException e) {
            throw new OperationFailedException(RESTORE_FAILED_MESSAGE + databaseFile, e);
        }
    }

    public Path backupsDirectory() {
        return backupStore.directory();
    }

    private LocalDate findReminderStart(LocalDate today) throws DataAccessException {
        Optional<LocalDate> reminderStart = findDay(REMINDER_START_DAY_KEY);
        if (reminderStart.isEmpty()) {
            settingDAO.saveValue(REMINDER_START_DAY_KEY, today.toString());
        }
        return reminderStart.orElse(today);
    }

    private Optional<LocalDate> findDay(String key) throws DataAccessException {
        return settingDAO.findValue(key).flatMap(this::parseDay);
    }

    private Optional<LocalDate> parseDay(String storedDay) {
        Optional<LocalDate> day;
        try {
            day = Optional.of(LocalDate.parse(storedDay));
        } catch (DateTimeParseException _) {
            day = Optional.empty();
        }
        return day;
    }
}
