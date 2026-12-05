package mx.uv.fei.belempointofsale.dataaccess.image;

import java.nio.file.Path;
import java.util.List;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;


public interface ImageFolderReader {

    List<Path> listFiles(Path folder) throws DataAccessException;
}
