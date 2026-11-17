package mx.uv.fei.belempointofsale.config;


public record ApplicationConfiguration(
        String storeName,
        String dataDirectoryName,
        String databaseFileName,
        String imagesDirectoryName) {
}
