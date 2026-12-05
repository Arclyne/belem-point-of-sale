package mx.uv.fei.belempointofsale.dataaccess.image;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class FileProductImageStoreTest {

    private static final int SOURCE_WIDTH = 2048;
    private static final int SOURCE_HEIGHT = 1024;
    private static final int EXPECTED_WIDTH = 512;
    private static final int EXPECTED_HEIGHT = 256;

    @TempDir
    Path temporaryDirectory;

    @Test
    void importImage_LargePhoto_StoresCopyShrunkToLimit() throws IOException, DataAccessException {
        Path sourceFile = temporaryDirectory.resolve("photo.png");
        ImageIO.write(new BufferedImage(SOURCE_WIDTH, SOURCE_HEIGHT, BufferedImage.TYPE_INT_ARGB), "png",
                sourceFile.toFile());
        ProductImageStore imageStore = new FileProductImageStore(temporaryDirectory.resolve("images"));

        String imageFile = imageStore.importImage(sourceFile);

        BufferedImage storedImage = ImageIO.read(imageStore.resolve(imageFile).toFile());
        assertEquals(EXPECTED_WIDTH, storedImage.getWidth());
        assertEquals(EXPECTED_HEIGHT, storedImage.getHeight());
    }

    @Test
    void importImage_PhotoContent_StoresCopyShrunkToLimit() throws IOException, DataAccessException {
        ByteArrayOutputStream photoContent = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(SOURCE_WIDTH, SOURCE_HEIGHT, BufferedImage.TYPE_INT_RGB), "jpg", photoContent);
        ProductImageStore imageStore = new FileProductImageStore(temporaryDirectory.resolve("images"));

        String imageFile = imageStore.importImage(photoContent.toByteArray());

        BufferedImage storedImage = ImageIO.read(imageStore.resolve(imageFile).toFile());
        assertEquals(EXPECTED_WIDTH, storedImage.getWidth());
        assertEquals(EXPECTED_HEIGHT, storedImage.getHeight());
    }

    @Test
    void importImage_ContentThatIsNotAnImage_ThrowsDataAccessException() {
        ProductImageStore imageStore = new FileProductImageStore(temporaryDirectory.resolve("images"));

        assertThrows(DataAccessException.class, () -> imageStore.importImage(new byte[] {1, 2, 3}));
    }

    @Test
    void importImage_FileThatIsNotAnImage_ThrowsDataAccessException() throws IOException {
        Path sourceFile = temporaryDirectory.resolve("notes.txt");
        Files.writeString(sourceFile, "not an image");
        ProductImageStore imageStore = new FileProductImageStore(temporaryDirectory.resolve("images"));

        assertThrows(DataAccessException.class, () -> imageStore.importImage(sourceFile));
    }
}
