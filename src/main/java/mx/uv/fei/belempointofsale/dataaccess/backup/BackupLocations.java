package mx.uv.fei.belempointofsale.dataaccess.backup;

import java.nio.file.Path;


public record BackupLocations(Path databaseFile, Path imagesDirectory, Path backupsDirectory) {
}
