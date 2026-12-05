package mx.uv.fei.belempointofsale.logic.backup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import mx.uv.fei.belempointofsale.dataaccess.ConnectionProvider;
import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.SqliteConnectionProvider;
import mx.uv.fei.belempointofsale.dataaccess.backup.BackupLocations;
import mx.uv.fei.belempointofsale.dataaccess.backup.SqliteBackupStore;
import mx.uv.fei.belempointofsale.dataaccess.schema.SchemaInitializer;
import mx.uv.fei.belempointofsale.dataaccess.setting.SettingDAO;
import mx.uv.fei.belempointofsale.dataaccess.setting.SqliteSettingDAO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.testing.MutableClock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class BackupManagerTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 12, 5, 9, 0);
    private static final String DATABASE_FILE_NAME = "belem.db";
    private static final String IMAGES_DIRECTORY_NAME = "imagenes";
    private static final String BACKUPS_DIRECTORY_NAME = "respaldos";
    private static final String EXTERNAL_DIRECTORY_NAME = "usb";
    private static final String IMAGE_FILE_NAME = "foto.jpg";
    private static final String NOTE_KEY = "note";
    private static final String NOTE_BEFORE = "before";
    private static final String NOTE_AFTER = "after";
    private static final String NOT_A_DATABASE = "this is not a database";
    private static final String TEXT_FILE_NAME = "notas.txt";
    private static final String DAILY_COPY_OF_START = "respaldo-2026-12-05.db";
    private static final long MINUTES_PER_DAY = 1440;
    private static final int KEPT_COPIES = 14;
    private static final int DAYS_OF_USE = 20;

    @TempDir
    Path temporaryDirectory;
    private final MutableClock clock = new MutableClock(START);
    private Path databaseFile;
    private Path imagesDirectory;
    private Path backupsDirectory;
    private SettingDAO settingDAO;
    private BackupManager backupManager;

    @BeforeEach
    void createBackupManager() throws DataAccessException, IOException {
        databaseFile = temporaryDirectory.resolve(DATABASE_FILE_NAME);
        imagesDirectory = temporaryDirectory.resolve(IMAGES_DIRECTORY_NAME);
        backupsDirectory = temporaryDirectory.resolve(BACKUPS_DIRECTORY_NAME);
        Files.createDirectories(imagesDirectory);
        ConnectionProvider connectionProvider = new SqliteConnectionProvider(databaseFile);
        new SchemaInitializer(connectionProvider).initialize();
        settingDAO = new SqliteSettingDAO(connectionProvider);
        BackupLocations locations = new BackupLocations(databaseFile, imagesDirectory, backupsDirectory);
        backupManager = new BackupManager(new SqliteBackupStore(connectionProvider, locations), settingDAO, clock);
    }

    @Test
    void saveDailyCopy_FirstCopyOfTheDay_WritesARestorableFileNamedAfterTheDay()
            throws OperationFailedException, DataAccessException {
        settingDAO.saveValue(NOTE_KEY, NOTE_BEFORE);

        backupManager.saveDailyCopy();

        Path dailyCopy = backupsDirectory.resolve(DAILY_COPY_OF_START);
        SettingDAO copiedSettings = new SqliteSettingDAO(new SqliteConnectionProvider(dailyCopy));
        assertEquals(Optional.of(NOTE_BEFORE), copiedSettings.findValue(NOTE_KEY));
    }

    @Test
    void saveDailyCopy_SecondCopyOfTheDay_ReplacesTheFirst()
            throws OperationFailedException, DataAccessException, IOException {
        backupManager.saveDailyCopy();
        settingDAO.saveValue(NOTE_KEY, NOTE_AFTER);

        backupManager.saveDailyCopy();

        Path dailyCopy = backupsDirectory.resolve(DAILY_COPY_OF_START);
        SettingDAO copiedSettings = new SqliteSettingDAO(new SqliteConnectionProvider(dailyCopy));
        assertEquals(Optional.of(NOTE_AFTER), copiedSettings.findValue(NOTE_KEY));
        assertEquals(1, listFiles(backupsDirectory).size());
    }

    @Test
    void saveDailyCopy_MoreDaysThanKept_KeepsOnlyTheNewestFourteen() throws OperationFailedException, IOException {
        for (int day = 0; day < DAYS_OF_USE; day++) {
            backupManager.saveDailyCopy();
            clock.advanceMinutes(MINUTES_PER_DAY);
        }

        List<Path> copies = listFiles(backupsDirectory);

        assertEquals(KEPT_COPIES, copies.size());
        assertFalse(copies.contains(backupsDirectory.resolve(DAILY_COPY_OF_START)));
    }

    @Test
    void saveDailyCopyIfMissing_CopyOfTodayExists_LeavesItUntouched()
            throws OperationFailedException, DataAccessException {
        backupManager.saveDailyCopy();
        settingDAO.saveValue(NOTE_KEY, NOTE_AFTER);

        backupManager.saveDailyCopyIfMissing();

        Path dailyCopy = backupsDirectory.resolve(DAILY_COPY_OF_START);
        SettingDAO copiedSettings = new SqliteSettingDAO(new SqliteConnectionProvider(dailyCopy));
        assertTrue(copiedSettings.findValue(NOTE_KEY).isEmpty());
    }

    @Test
    void saveDailyCopyIfMissing_NewDayStarted_WritesTheCopyOfTheNewDay() throws OperationFailedException, IOException {
        backupManager.saveDailyCopy();
        clock.advanceMinutes(MINUTES_PER_DAY);

        backupManager.saveDailyCopyIfMissing();

        assertEquals(2, listFiles(backupsDirectory).size());
    }

    @Test
    void exportTo_ExternalFolder_CopiesDatabaseAndImages() throws OperationFailedException, IOException {
        Files.writeString(imagesDirectory.resolve(IMAGE_FILE_NAME), NOTE_BEFORE);
        Path externalDirectory = Files.createDirectories(temporaryDirectory.resolve(EXTERNAL_DIRECTORY_NAME));

        Path exportFolder = backupManager.exportTo(externalDirectory);

        assertTrue(Files.isRegularFile(exportFolder.resolve(DATABASE_FILE_NAME)));
        assertTrue(Files.isRegularFile(exportFolder.resolve(IMAGES_DIRECTORY_NAME).resolve(IMAGE_FILE_NAME)));
    }

    @Test
    void findExternalCopyStatus_NeverExportedAndEightDaysOfUse_IsOverdueWithoutCopy()
            throws OperationFailedException {
        backupManager.findExternalCopyStatus();
        clock.advanceMinutes(MINUTES_PER_DAY * 8);

        ExternalCopyStatus status = backupManager.findExternalCopyStatus();

        assertEquals(new ExternalCopyStatus(false, 8), status);
        assertTrue(status.isOverdue());
    }

    @Test
    void findExternalCopyStatus_ExportedTwoDaysAgo_IsNotOverdue() throws OperationFailedException, IOException {
        backupManager.exportTo(Files.createDirectories(temporaryDirectory.resolve(EXTERNAL_DIRECTORY_NAME)));
        clock.advanceMinutes(MINUTES_PER_DAY * 2);

        ExternalCopyStatus status = backupManager.findExternalCopyStatus();

        assertEquals(new ExternalCopyStatus(true, 2), status);
        assertFalse(status.isOverdue());
    }

    @Test
    void restoreFrom_ExportedBackup_BringsBackItsDataAndKeepsASafetyCopy()
            throws OperationFailedException, InvalidBackupException, DataAccessException, IOException {
        settingDAO.saveValue(NOTE_KEY, NOTE_BEFORE);
        Files.writeString(imagesDirectory.resolve(IMAGE_FILE_NAME), NOTE_BEFORE);
        Path exportFolder =
                backupManager.exportTo(Files.createDirectories(temporaryDirectory.resolve(EXTERNAL_DIRECTORY_NAME)));
        settingDAO.saveValue(NOTE_KEY, NOTE_AFTER);
        Files.delete(imagesDirectory.resolve(IMAGE_FILE_NAME));

        backupManager.restoreFrom(exportFolder.resolve(DATABASE_FILE_NAME));

        assertEquals(Optional.of(NOTE_BEFORE), settingDAO.findValue(NOTE_KEY));
        assertTrue(Files.isRegularFile(imagesDirectory.resolve(IMAGE_FILE_NAME)));
        Path safetyCopy = listFiles(backupsDirectory).getFirst();
        SettingDAO safetySettings = new SqliteSettingDAO(new SqliteConnectionProvider(safetyCopy));
        assertEquals(Optional.of(NOTE_AFTER), safetySettings.findValue(NOTE_KEY));
    }

    @Test
    void restoreFrom_FileThatIsNotADatabase_ThrowsInvalidBackupAndChangesNothing()
            throws DataAccessException, IOException {
        settingDAO.saveValue(NOTE_KEY, NOTE_BEFORE);
        Path textFile = Files.writeString(temporaryDirectory.resolve(TEXT_FILE_NAME), NOT_A_DATABASE);

        assertThrows(InvalidBackupException.class, () -> backupManager.restoreFrom(textFile));

        assertEquals(Optional.of(NOTE_BEFORE), settingDAO.findValue(NOTE_KEY));
        assertFalse(Files.exists(backupsDirectory));
    }

    @Test
    void restoreFrom_DatabaseOfAnotherProgram_ThrowsInvalidBackup()
            throws DataAccessException, IOException, SQLException {
        Path foreignDatabase = temporaryDirectory.resolve(EXTERNAL_DIRECTORY_NAME).resolve(DATABASE_FILE_NAME);
        Files.createDirectories(foreignDatabase.getParent());
        new SqliteConnectionProvider(foreignDatabase).openConnection().close();

        assertThrows(InvalidBackupException.class, () -> backupManager.restoreFrom(foreignDatabase));
    }

    private List<Path> listFiles(Path directory) throws IOException {
        List<Path> files;
        try (Stream<Path> entries = Files.list(directory)) {
            files = entries.toList();
        }
        return files;
    }
}
