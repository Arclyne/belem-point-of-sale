package mx.uv.fei.belempointofsale.dataaccess.image;

import java.nio.file.Path;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;


public interface ProductImageStore {

    String importImage(Path sourceFile) throws DataAccessException;

    String importImage(byte[] imageContent) throws DataAccessException;

    Path resolve(String imageFile);
}
