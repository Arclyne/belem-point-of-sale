package mx.uv.fei.belempointofsale.dataaccess.image;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;


public final class FileImageFolderReader implements ImageFolderReader {

    private static final String LIST_FAILED_MESSAGE = "Could not list the files of the folder ";

    @Override
    public List<Path> listFiles(Path folder) throws DataAccessException {
        List<Path> files;
        try (Stream<Path> entries = Files.list(folder)) {
            files = entries.filter(Files::isRegularFile).sorted().toList();
        } catch (IOException | UncheckedIOException e) {
            throw new DataAccessException(LIST_FAILED_MESSAGE + folder, e);
        }
        return files;
    }
}
