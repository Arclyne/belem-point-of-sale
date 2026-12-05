package mx.uv.fei.belempointofsale.dataaccess.backup;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;


public interface BackupStore {

    void saveDailyCopy(LocalDate day) throws DataAccessException;

    Optional<LocalDate> findLatestDailyCopyDay() throws DataAccessException;

    Path saveSafetyCopy(LocalDateTime takenAt) throws DataAccessException;

    Path exportTo(Path parentFolder, LocalDateTime takenAt) throws DataAccessException;

    boolean isRestorable(Path databaseFile);

    void restoreFrom(Path databaseFile) throws DataAccessException;

    Path directory();
}
