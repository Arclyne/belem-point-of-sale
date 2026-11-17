package mx.uv.fei.belempointofsale.logic.text;

import java.text.Normalizer;
import java.util.regex.Pattern;

import mx.uv.fei.belempointofsale.dataaccess.NameNormalizer;


public final class SearchText {

    private static final Pattern ACCENT_MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern LETTER = Pattern.compile("\\p{L}");
    private static final String NOTHING = "";

    private SearchText() {
    }

    public static String fold(String text) {
        String decomposed = Normalizer.normalize(NameNormalizer.normalize(text), Normalizer.Form.NFD);
        return ACCENT_MARKS.matcher(decomposed).replaceAll(NOTHING);
    }

    public static boolean hasLetters(String text) {
        return LETTER.matcher(text).find();
    }
}
