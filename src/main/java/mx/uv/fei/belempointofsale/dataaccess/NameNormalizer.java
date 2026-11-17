package mx.uv.fei.belempointofsale.dataaccess;

import java.util.Locale;
import java.util.regex.Pattern;


public final class NameNormalizer {

    private static final Pattern WHITESPACE_RUN = Pattern.compile("\\s+");
    private static final String SINGLE_SPACE = " ";

    private NameNormalizer() {
    }

    public static String clean(String name) {
        return WHITESPACE_RUN.matcher(name.trim()).replaceAll(SINGLE_SPACE);
    }

    public static String normalize(String name) {
        return clean(name).toLowerCase(Locale.ROOT);
    }
}
