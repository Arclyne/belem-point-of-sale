package mx.uv.fei.belempointofsale.logic.productimport;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;


class ImageFileNamesTest {

    private static final Path COLA_FILE = Path.of("fotos", "Coca 600.JPG");
    private static final Path SOAP_FILE = Path.of("fotos", "jabon.zote.png");
    private static final ImageFileNames FOLDER_FILES = new ImageFileNames(List.of(COLA_FILE, SOAP_FILE));

    @Test
    void find_SameNameInAnotherCase_ReturnsTheFile() {
        Optional<Path> file = FOLDER_FILES.find("coca 600.jpg");

        assertEquals(Optional.of(COLA_FILE), file);
    }

    @Test
    void find_NameWithoutExtensionOrAccents_ReturnsTheFile() {
        Optional<Path> file = FOLDER_FILES.find("Jabón.Zote");

        assertEquals(Optional.of(SOAP_FILE), file);
    }

    @Test
    void find_NameWrittenWithItsFolder_ReturnsTheFile() {
        Optional<Path> file = FOLDER_FILES.find("C:\\Users\\tienda\\fotos\\coca 600.jpg");

        assertEquals(Optional.of(COLA_FILE), file);
    }

    @Test
    void find_NameThatIsNotInTheFolder_ReturnsEmpty() {
        Optional<Path> file = FOLDER_FILES.find("pepsi.jpg");

        assertEquals(Optional.empty(), file);
    }
}
