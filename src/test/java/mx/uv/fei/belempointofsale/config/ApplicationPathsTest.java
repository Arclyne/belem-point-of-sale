package mx.uv.fei.belempointofsale.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;


class ApplicationPathsTest {

    private static final Path PARENT_DIRECTORY = Path.of("parent");
    private static final String DATA_DIRECTORY_NAME = "data";
    private static final String DATABASE_FILE_NAME = "store.db";
    private static final String IMAGES_DIRECTORY_NAME = "images";
    private static final ApplicationConfiguration CONFIGURATION =
            new ApplicationConfiguration("Store", DATA_DIRECTORY_NAME, DATABASE_FILE_NAME, IMAGES_DIRECTORY_NAME);

    @Test
    void inside_ParentDirectory_PlacesDatabaseFileInDataDirectory() {
        Path expectedDatabaseFile = PARENT_DIRECTORY.resolve(DATA_DIRECTORY_NAME).resolve(DATABASE_FILE_NAME);

        ApplicationPaths paths = ApplicationPaths.inside(PARENT_DIRECTORY, CONFIGURATION);

        assertEquals(expectedDatabaseFile, paths.databaseFile());
    }

    @Test
    void inside_ParentDirectory_PlacesImagesDirectoryInDataDirectory() {
        Path expectedImagesDirectory = PARENT_DIRECTORY.resolve(DATA_DIRECTORY_NAME).resolve(IMAGES_DIRECTORY_NAME);

        ApplicationPaths paths = ApplicationPaths.inside(PARENT_DIRECTORY, CONFIGURATION);

        assertEquals(expectedImagesDirectory, paths.imagesDirectory());
    }
}
