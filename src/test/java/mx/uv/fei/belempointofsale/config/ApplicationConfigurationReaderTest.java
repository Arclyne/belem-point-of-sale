package mx.uv.fei.belempointofsale.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;


class ApplicationConfigurationReaderTest {

    private static final String INCOMPLETE_RESOURCE = "/incomplete-application.properties";
    private static final String MISSING_RESOURCE = "/does-not-exist.properties";
    private static final String EXPECTED_STORE_NAME = "Belem";
    private static final String EXPECTED_DATABASE_FILE_NAME = "punto-de-venta.db";

    @Test
    void read_DefaultResource_ReturnsStoreName() throws ConfigurationException {
        ApplicationConfigurationReader reader = new ApplicationConfigurationReader();

        ApplicationConfiguration configuration = reader.read();

        assertEquals(EXPECTED_STORE_NAME, configuration.storeName());
    }

    @Test
    void read_DefaultResource_ReturnsDatabaseFileName() throws ConfigurationException {
        ApplicationConfigurationReader reader = new ApplicationConfigurationReader();

        ApplicationConfiguration configuration = reader.read();

        assertEquals(EXPECTED_DATABASE_FILE_NAME, configuration.databaseFileName());
    }

    @Test
    void read_ResourceWithMissingKey_ThrowsConfigurationException() {
        ApplicationConfigurationReader reader = new ApplicationConfigurationReader(INCOMPLETE_RESOURCE);

        assertThrows(ConfigurationException.class, reader::read);
    }

    @Test
    void read_MissingResource_ThrowsConfigurationException() {
        ApplicationConfigurationReader reader = new ApplicationConfigurationReader(MISSING_RESOURCE);

        assertThrows(ConfigurationException.class, reader::read);
    }
}
