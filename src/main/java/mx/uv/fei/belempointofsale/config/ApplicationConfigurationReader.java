package mx.uv.fei.belempointofsale.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;


public final class ApplicationConfigurationReader {

    private static final String DEFAULT_RESOURCE_NAME = "/application.properties";
    private static final String STORE_NAME_KEY = "store.name";
    private static final String DATA_DIRECTORY_NAME_KEY = "data.directory.name";
    private static final String DATABASE_FILE_NAME_KEY = "database.file.name";
    private static final String IMAGES_DIRECTORY_NAME_KEY = "images.directory.name";
    private static final String MISSING_RESOURCE_MESSAGE = "Configuration resource not found: ";
    private static final String UNREADABLE_RESOURCE_MESSAGE = "Configuration resource could not be read: ";
    private static final String MISSING_KEY_MESSAGE = "Configuration key is missing or blank: ";

    private final String resourceName;

    public ApplicationConfigurationReader() {
        this(DEFAULT_RESOURCE_NAME);
    }

    public ApplicationConfigurationReader(String resourceName) {
        this.resourceName = resourceName;
    }

    public ApplicationConfiguration read() throws ConfigurationException {
        Properties properties = loadProperties();
        return new ApplicationConfiguration(
                requireValue(properties, STORE_NAME_KEY),
                requireValue(properties, DATA_DIRECTORY_NAME_KEY),
                requireValue(properties, DATABASE_FILE_NAME_KEY),
                requireValue(properties, IMAGES_DIRECTORY_NAME_KEY));
    }

    private Properties loadProperties() throws ConfigurationException {
        Properties properties = new Properties();
        try (InputStream resourceStream = ApplicationConfigurationReader.class.getResourceAsStream(resourceName)) {
            if (resourceStream == null) {
                throw new ConfigurationException(MISSING_RESOURCE_MESSAGE + resourceName);
            }
            properties.load(resourceStream);
        } catch (IOException e) {
            throw new ConfigurationException(UNREADABLE_RESOURCE_MESSAGE + resourceName, e);
        }
        return properties;
    }

    private String requireValue(Properties properties, String key) throws ConfigurationException {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new ConfigurationException(MISSING_KEY_MESSAGE + key);
        }
        return value.trim();
    }
}
