package mx.uv.fei.belempointofsale.presentation;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import javafx.scene.text.Font;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public final class FontRegistry {

    private static final Logger LOG = LoggerFactory.getLogger(FontRegistry.class);
    private static final String FONTS_DIRECTORY = "fonts/";
    private static final List<String> FONT_FILE_NAMES = List.of(
            "AtkinsonHyperlegibleNext-Regular.ttf",
            "AtkinsonHyperlegibleNext-Medium.ttf",
            "AtkinsonHyperlegibleNext-SemiBold.ttf",
            "AtkinsonHyperlegibleNext-Bold.ttf",
            "AtkinsonHyperlegibleNext-ExtraBold.ttf",
            "AtkinsonHyperlegibleMono-Regular.ttf",
            "AtkinsonHyperlegibleMono-SemiBold.ttf",
            "AtkinsonHyperlegibleMono-Bold.ttf");
    private static final double REGISTRATION_SIZE = 16;
    private static final String FONT_NOT_LOADED_MESSAGE = "Font {} could not be loaded; a system font will be used";

    private FontRegistry() {
    }

    public static void registerFonts() {
        for (String fontFileName : FONT_FILE_NAMES) {
            registerFont(fontFileName);
        }
    }

    private static void registerFont(String fontFileName) {
        try (InputStream fontStream = FontRegistry.class.getResourceAsStream(FONTS_DIRECTORY + fontFileName)) {
            if (fontStream == null || Font.loadFont(fontStream, REGISTRATION_SIZE) == null) {
                LOG.warn(FONT_NOT_LOADED_MESSAGE, fontFileName);
            }
        } catch (IOException e) {
            LOG.warn(FONT_NOT_LOADED_MESSAGE, fontFileName, e);
        }
    }
}
