package mx.uv.fei.belempointofsale.logic.productimport;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.image.ImageFolderReader;
import mx.uv.fei.belempointofsale.dataaccess.image.ProductImageStore;
import mx.uv.fei.belempointofsale.dataaccess.spreadsheet.SpreadsheetReader;
import mx.uv.fei.belempointofsale.dto.SpreadsheetPicture;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public final class ImportImageLoader {

    private static final Logger LOG = LoggerFactory.getLogger(ImportImageLoader.class);
    private static final String NOTHING = "";
    private static final int ONE_PICTURE = 1;
    private static final String FOLDER_FAILED_MESSAGE = "Could not list the folder of product images";
    private static final String PICTURE_FAILED_LOG_MESSAGE = "Could not import the picture pasted in row {}";
    private static final String FILE_FAILED_LOG_MESSAGE = "Could not import the image file {}";

    private final SpreadsheetReader spreadsheetReader;
    private final ProductImageStore imageStore;
    private final ImageFolderReader imageFolderReader;

    public ImportImageLoader(
            SpreadsheetReader spreadsheetReader, ProductImageStore imageStore, ImageFolderReader imageFolderReader) {
        this.spreadsheetReader = spreadsheetReader;
        this.imageStore = imageStore;
        this.imageFolderReader = imageFolderReader;
    }

    List<ImportedRow> loadImages(ProductImportFile importFile, List<ParsedRow> acceptedRows, Optional<Path> imagesFolder)
            throws OperationFailedException {
        ImageFileNames folderFiles = listFolder(imagesFolder);
        List<ImportedRow> importedRows = new ArrayList<>();
        for (ParsedRow acceptedRow : acceptedRows) {
            importedRows.add(loadImage(importFile, acceptedRow, folderFiles));
        }
        return importedRows;
    }

    private ImageFileNames listFolder(Optional<Path> imagesFolder) throws OperationFailedException {
        List<Path> files = List.of();
        if (imagesFolder.isPresent()) {
            try {
                files = imageFolderReader.listFiles(imagesFolder.get());
            } catch (DataAccessException e) {
                throw new OperationFailedException(FOLDER_FAILED_MESSAGE, e);
            }
        }
        return new ImageFileNames(files);
    }

    private ImportedRow loadImage(ProductImportFile importFile, ParsedRow acceptedRow, ImageFileNames folderFiles) {
        List<SpreadsheetPicture> pictures = importFile.picturesIn(acceptedRow.rowNumber());
        List<ImportIssue> issues = new ArrayList<>();
        String imageFile = NOTHING;
        if (pictures.size() > ONE_PICTURE) {
            issues.add(issue(ImportIssueKind.SEVERAL_IMAGES_IN_ROW, String.valueOf(pictures.size())));
        } else if (pictures.size() == ONE_PICTURE) {
            imageFile = storePastedPicture(importFile.spreadsheetFile(), pictures.getFirst(), issues);
        } else if (!acceptedRow.imageName().isEmpty()) {
            imageFile = storeNamedFile(acceptedRow.imageName(), folderFiles, issues);
        }
        return new ImportedRow(acceptedRow.rowNumber(), acceptedRow.draft().withImageFile(imageFile), issues);
    }

    private String storePastedPicture(Path spreadsheetFile, SpreadsheetPicture picture, List<ImportIssue> issues) {
        String imageFile = NOTHING;
        try {
            imageFile = imageStore.importImage(spreadsheetReader.readPicture(spreadsheetFile, picture));
            if (picture.coversOtherRows()) {
                issues.add(issue(ImportIssueKind.IMAGE_COVERS_OTHER_ROWS, NOTHING));
            }
        } catch (DataAccessException e) {
            LOG.warn(PICTURE_FAILED_LOG_MESSAGE, picture.rowNumber(), e);
            issues.add(issue(ImportIssueKind.IMAGE_UNREADABLE, NOTHING));
        }
        return imageFile;
    }

    private String storeNamedFile(String imageName, ImageFileNames folderFiles, List<ImportIssue> issues) {
        Optional<Path> sourceFile = folderFiles.find(imageName);
        String imageFile = NOTHING;
        if (sourceFile.isEmpty()) {
            issues.add(issue(ImportIssueKind.IMAGE_NOT_FOUND, imageName));
        } else {
            try {
                imageFile = imageStore.importImage(sourceFile.get());
            } catch (DataAccessException e) {
                LOG.warn(FILE_FAILED_LOG_MESSAGE, sourceFile.get(), e);
                issues.add(issue(ImportIssueKind.IMAGE_UNREADABLE, imageName));
            }
        }
        return imageFile;
    }

    private static ImportIssue issue(ImportIssueKind kind, String detail) {
        return new ImportIssue(ImportColumn.IMAGE, kind, detail);
    }
}
