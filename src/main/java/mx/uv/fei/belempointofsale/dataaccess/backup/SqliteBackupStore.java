package mx.uv.fei.belempointofsale.dataaccess.backup;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import mx.uv.fei.belempointofsale.dataaccess.ConnectionProvider;
import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.SqlStatement;


public final class SqliteBackupStore implements BackupStore {

    public static final int KEPT_DAILY_COPIES = 14;
    private static final String SQL_COPY_INTO = "VACUUM INTO ?";
    private static final String SQL_CHECK_INTEGRITY = "PRAGMA integrity_check";
    private static final String SQL_COUNT_SCHEMA_VERSION_TABLE =
            "SELECT COUNT(*) FROM sqlite_master WHERE type = 'table' AND name = 'schema_version'";
    private static final String JDBC_URL_PREFIX = "jdbc:sqlite:";
    private static final String SOUND = "ok";
    private static final int FIRST_COLUMN = 1;
    private static final String DAILY_COPY_PREFIX = "respaldo-";
    private static final String SAFETY_COPY_PREFIX = "antes-de-restaurar-";
    private static final String EXPORT_FOLDER_PREFIX = "Respaldo punto de venta ";
    private static final String DATABASE_EXTENSION = ".db";
    private static final String UNFINISHED_EXTENSION = ".incompleto";
    private static final DateTimeFormatter MOMENT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH-mm-ss");
    private static final String COPY_FAILED_MESSAGE = "Could not copy the database to ";
    private static final String UNSOUND_COPY_MESSAGE = "The copy of the database did not pass the integrity check: ";
    private static final String LIST_FAILED_MESSAGE = "Could not list the backups in ";
    private static final String RESTORE_FAILED_MESSAGE = "Could not restore the database from ";
    private static final String NOT_RESTORABLE_MESSAGE = "The file is not a sound point of sale database: ";

    private final ConnectionProvider connectionProvider;
    private final BackupLocations locations;

    public SqliteBackupStore(ConnectionProvider connectionProvider, BackupLocations locations) {
        this.connectionProvider = connectionProvider;
        this.locations = locations;
    }

    @Override
    public void saveDailyCopy(LocalDate day) throws DataAccessException {
        writeCopy(locations.backupsDirectory().resolve(DAILY_COPY_PREFIX + day + DATABASE_EXTENSION));
        deleteOldDailyCopies();
    }

    @Override
    public Optional<LocalDate> findLatestDailyCopyDay() throws DataAccessException {
        return listDailyCopyDays().stream().max(Comparator.naturalOrder());
    }

    @Override
    public Path saveSafetyCopy(LocalDateTime takenAt) throws DataAccessException {
        Path safetyCopy = locations.backupsDirectory()
                .resolve(SAFETY_COPY_PREFIX + MOMENT_FORMAT.format(takenAt) + DATABASE_EXTENSION);
        writeCopy(safetyCopy);
        return safetyCopy;
    }

    @Override
    public Path exportTo(Path parentFolder, LocalDateTime takenAt) throws DataAccessException {
        Path exportFolder = parentFolder.resolve(EXPORT_FOLDER_PREFIX + MOMENT_FORMAT.format(takenAt));
        writeCopy(exportFolder.resolve(locations.databaseFile().getFileName()));
        try {
            copyImages(locations.imagesDirectory(), exportFolder.resolve(locations.imagesDirectory().getFileName()));
        } catch (IOException e) {
            throw new DataAccessException(COPY_FAILED_MESSAGE + exportFolder, e);
        }
        return exportFolder;
    }

    @Override
    public boolean isRestorable(Path databaseFile) {
        boolean isRestorable = false;
        if (Files.isRegularFile(databaseFile)) {
            try (Connection connection = DriverManager.getConnection(JDBC_URL_PREFIX + databaseFile)) {
                isRestorable = isSound(connection) && hasSchemaVersionTable(connection);
            } catch (SQLException _) {
                isRestorable = false;
            }
        }
        return isRestorable;
    }

    @Override
    public void restoreFrom(Path databaseFile) throws DataAccessException {
        if (!isRestorable(databaseFile)) {
            throw new DataAccessException(NOT_RESTORABLE_MESSAGE + databaseFile, new IOException(databaseFile.toString()));
        }
        Path unfinishedFile = unfinished(locations.databaseFile());
        try {
            Files.copy(databaseFile, unfinishedFile, StandardCopyOption.REPLACE_EXISTING);
            replace(unfinishedFile, locations.databaseFile());
            copyImages(databaseFile.resolveSibling(locations.imagesDirectory().getFileName()), locations.imagesDirectory());
        } catch (IOException e) {
            throw new DataAccessException(RESTORE_FAILED_MESSAGE + databaseFile, e);
        }
    }

    @Override
    public Path directory() {
        return locations.backupsDirectory();
    }

    private void writeCopy(Path target) throws DataAccessException {
        Path unfinishedFile = unfinished(target);
        try (Connection connection = connectionProvider.openConnection()) {
            Files.createDirectories(target.getParent());
            Files.deleteIfExists(unfinishedFile);
            SqlStatement.of(connection, SQL_COPY_INTO).with(unfinishedFile.toString()).update();
            rejectUnsoundCopy(unfinishedFile);
            replace(unfinishedFile, target);
        } catch (SQLException | IOException e) {
            throw new DataAccessException(COPY_FAILED_MESSAGE + target, e);
        }
    }

    private void rejectUnsoundCopy(Path copy) throws SQLException {
        try (Connection connection = DriverManager.getConnection(JDBC_URL_PREFIX + copy)) {
            if (!isSound(connection)) {
                throw new SQLException(UNSOUND_COPY_MESSAGE + copy);
            }
        }
    }

    private boolean isSound(Connection connection) throws SQLException {
        List<String> findings =
                SqlStatement.of(connection, SQL_CHECK_INTEGRITY).list(resultSet -> resultSet.getString(FIRST_COLUMN));
        return findings.equals(List.of(SOUND));
    }

    private boolean hasSchemaVersionTable(Connection connection) throws SQLException {
        return SqlStatement.of(connection, SQL_COUNT_SCHEMA_VERSION_TABLE)
                .first(resultSet -> resultSet.getInt(FIRST_COLUMN))
                .orElse(0) > 0;
    }

    private void replace(Path source, Path target) throws IOException {
        try {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException _) {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private Path unfinished(Path file) {
        return file.resolveSibling(file.getFileName() + UNFINISHED_EXTENSION);
    }

    private void copyImages(Path sourceDirectory, Path targetDirectory) throws IOException {
        if (Files.isDirectory(sourceDirectory)) {
            Files.createDirectories(targetDirectory);
            for (Path image : listRegularFiles(sourceDirectory)) {
                Files.copy(image, targetDirectory.resolve(image.getFileName()), StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    private List<Path> listRegularFiles(Path directory) throws IOException {
        List<Path> files;
        try (Stream<Path> entries = Files.list(directory)) {
            files = entries.filter(Files::isRegularFile).toList();
        }
        return files;
    }

    private List<LocalDate> listDailyCopyDays() throws DataAccessException {
        List<LocalDate> days = List.of();
        try {
            if (Files.isDirectory(locations.backupsDirectory())) {
                days = listRegularFiles(locations.backupsDirectory()).stream()
                        .map(file -> dailyCopyDay(file.getFileName().toString()))
                        .flatMap(Optional::stream)
                        .toList();
            }
        } catch (IOException e) {
            throw new DataAccessException(LIST_FAILED_MESSAGE + locations.backupsDirectory(), e);
        }
        return days;
    }

    private Optional<LocalDate> dailyCopyDay(String fileName) {
        Optional<LocalDate> day = Optional.empty();
        if (fileName.startsWith(DAILY_COPY_PREFIX) && fileName.endsWith(DATABASE_EXTENSION)) {
            String dayText =
                    fileName.substring(DAILY_COPY_PREFIX.length(), fileName.length() - DATABASE_EXTENSION.length());
            try {
                day = Optional.of(LocalDate.parse(dayText));
            } catch (DateTimeParseException _) {
                day = Optional.empty();
            }
        }
        return day;
    }

    private void deleteOldDailyCopies() throws DataAccessException {
        List<LocalDate> oldDays = listDailyCopyDays().stream()
                .sorted(Comparator.reverseOrder())
                .skip(KEPT_DAILY_COPIES)
                .toList();
        try {
            for (LocalDate oldDay : oldDays) {
                Files.deleteIfExists(locations.backupsDirectory().resolve(DAILY_COPY_PREFIX + oldDay + DATABASE_EXTENSION));
            }
        } catch (IOException e) {
            throw new DataAccessException(LIST_FAILED_MESSAGE + locations.backupsDirectory(), e);
        }
    }
}
