package mx.uv.fei.belempointofsale.logic.shortcut;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;


public record ShortcutKey(String keyName, boolean isWithControl) {

    private static final String CONTROL_PREFIX = "CTRL+";
    private static final Pattern FUNCTION_KEY_PATTERN = Pattern.compile("F([1-9]|1[0-2])");
    private static final Pattern LETTER_PATTERN = Pattern.compile("[A-Z]");
    private static final String LETTERS_WITH_OTHER_USES = "ACFVXZ";

    public static ShortcutKey plain(String keyName) {
        return new ShortcutKey(keyName, false);
    }

    public static ShortcutKey withControl(String keyName) {
        return new ShortcutKey(keyName, true);
    }

    public static Optional<ShortcutKey> parse(String storedText) {
        String text = storedText.trim().toUpperCase(Locale.ROOT);
        boolean hasControl = text.startsWith(CONTROL_PREFIX);
        ShortcutKey key = new ShortcutKey(hasControl ? text.substring(CONTROL_PREFIX.length()) : text, hasControl);
        return key.isAssignable() ? Optional.of(key) : Optional.empty();
    }

    public boolean isAssignable() {
        boolean isFunctionKey = !isWithControl && FUNCTION_KEY_PATTERN.matcher(keyName).matches();
        boolean isFreeLetter = isWithControl
                && LETTER_PATTERN.matcher(keyName).matches()
                && !LETTERS_WITH_OTHER_USES.contains(keyName);
        return isFunctionKey || isFreeLetter;
    }

    public String storedText() {
        return isWithControl ? CONTROL_PREFIX + keyName : keyName;
    }
}
