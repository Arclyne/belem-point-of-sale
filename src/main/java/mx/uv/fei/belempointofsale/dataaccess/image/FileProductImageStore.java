package mx.uv.fei.belempointofsale.dataaccess.image;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import javax.imageio.ImageIO;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;


public final class FileProductImageStore implements ProductImageStore {

    private static final int MAX_SIDE_PIXELS = 512;
    private static final int MIN_SIDE_PIXELS = 1;
    private static final double FULL_SIZE_RATIO = 1.0;
    private static final String STORED_FORMAT = "jpg";
    private static final String STORED_EXTENSION = ".jpg";
    private static final int ORIGIN = 0;
    private static final String UNREADABLE_IMAGE_MESSAGE = "The file is not an image that can be read: ";
    private static final String IMPORT_FAILED_MESSAGE = "Could not import the product image ";

    private final Path imagesDirectory;

    public FileProductImageStore(Path imagesDirectory) {
        this.imagesDirectory = imagesDirectory;
    }

    @Override
    public String importImage(Path sourceFile) throws DataAccessException {
        String imageFile = UUID.randomUUID() + STORED_EXTENSION;
        try {
            BufferedImage sourceImage = ImageIO.read(sourceFile.toFile());
            if (sourceImage == null) {
                throw new IOException(UNREADABLE_IMAGE_MESSAGE + sourceFile);
            }
            Files.createDirectories(imagesDirectory);
            ImageIO.write(shrink(sourceImage), STORED_FORMAT, imagesDirectory.resolve(imageFile).toFile());
        } catch (IOException e) {
            throw new DataAccessException(IMPORT_FAILED_MESSAGE + sourceFile, e);
        }
        return imageFile;
    }

    @Override
    public Path resolve(String imageFile) {
        return imagesDirectory.resolve(imageFile);
    }

    private BufferedImage shrink(BufferedImage sourceImage) {
        int longestSide = Math.max(sourceImage.getWidth(), sourceImage.getHeight());
        double ratio = Math.min(FULL_SIZE_RATIO, (double) MAX_SIDE_PIXELS / longestSide);
        int width = Math.max(MIN_SIDE_PIXELS, (int) Math.round(sourceImage.getWidth() * ratio));
        int height = Math.max(MIN_SIDE_PIXELS, (int) Math.round(sourceImage.getHeight() * ratio));
        BufferedImage storedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = storedImage.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics.setColor(Color.WHITE);
        graphics.fillRect(ORIGIN, ORIGIN, width, height);
        graphics.drawImage(sourceImage, ORIGIN, ORIGIN, width, height, null);
        graphics.dispose();
        return storedImage;
    }
}
