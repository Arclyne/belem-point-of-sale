package mx.uv.fei.belempointofsale.dataaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;


class NameNormalizerTest {

    private static final String MESSY_NAME = "  Doña   Mari  ";

    @Test
    void clean_ExtraSpaces_KeepsCaseAndSingleSpaces() {
        String expectedName = "Doña Mari";

        String cleanName = NameNormalizer.clean(MESSY_NAME);

        assertEquals(expectedName, cleanName);
    }

    @Test
    void normalize_ExtraSpacesAndCapitals_ReturnsLowercaseKey() {
        String expectedKey = "doña mari";

        String normalizedName = NameNormalizer.normalize(MESSY_NAME);

        assertEquals(expectedKey, normalizedName);
    }
}
