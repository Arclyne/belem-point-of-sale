package mx.uv.fei.belempointofsale.logic.text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;


class SearchTextTest {

    @Test
    void fold_AccentsCapitalsAndSpaces_ReturnsPlainLowercase() {
        String foldedText = SearchText.fold("  Limón   CHICO ");

        assertEquals("limon chico", foldedText);
    }

    @Test
    void hasLetters_OnlyDigits_ReturnsFalse() {
        assertFalse(SearchText.hasLetters("7501055300075"));
    }

    @Test
    void hasLetters_DigitsAndLetters_ReturnsTrue() {
        assertTrue(SearchText.hasLetters("600 ml"));
    }
}
