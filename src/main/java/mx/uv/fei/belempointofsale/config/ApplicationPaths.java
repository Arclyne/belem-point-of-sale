package mx.uv.fei.belempointofsale.config;

import java.nio.file.Path;


public record ApplicationPaths(Path dataDirectory, Path databaseFile, Path imagesDirectory) {

    private static final String USER_HOME_PROPERTY = "user.home";
    private static final String BACKUPS_DIRECTORY_NAME = "respaldos";
    private static final String LOCK_FILE_NAME = "abierto.lock";

    public static ApplicationPaths inUserHome(ApplicationConfiguration configuration) {
        Path userHome = Path.of(System.getProperty(USER_HOME_PROPERTY));
        return inside(userHome, configuration);
    }

    public static ApplicationPaths inside(Path parentDirectory, ApplicationConfiguration configuration) {
        Path dataDirectory = parentDirectory.resolve(configuration.dataDirectoryName());
        return new ApplicationPaths(
                dataDirectory,
                dataDirectory.resolve(configuration.databaseFileName()),
                dataDirectory.resolve(configuration.imagesDirectoryName()));
    }

    public Path backupsDirectory() {
        return dataDirectory.resolve(BACKUPS_DIRECTORY_NAME);
    }

    public Path lockFile() {
        return dataDirectory.resolve(LOCK_FILE_NAME);
    }
}
