package mx.uv.fei.belempointofsale.dataaccess.scale;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;


public final class LineSplitter {

    private static final Pattern LINE_END = Pattern.compile("[\\r\\n\\u0003]+");
    private static final String NO_TEXT = "";

    private LineSplitter() {
    }

    public static boolean hasLineEnd(String received) {
        return LINE_END.matcher(received).find();
    }

    public static String firstLine(String received) {
        return lines(received).stream().findFirst().orElse(received.trim());
    }

    public static String lastCompleteLine(String received) {
        String completeLines = received;
        if (hasLineEnd(received)) {
            int lastEnd = lastLineEndIndex(received);
            completeLines = received.substring(0, lastEnd + 1);
        }
        List<String> lines = lines(completeLines);
        return lines.isEmpty() ? NO_TEXT : lines.getLast();
    }

    private static int lastLineEndIndex(String received) {
        int lastEnd = -1;
        for (int index = 0; index < received.length(); index++) {
            char character = received.charAt(index);
            if (character == '\r' || character == '\n' || character == '\u0003') {
                lastEnd = index;
            }
        }
        return lastEnd;
    }

    private static List<String> lines(String received) {
        return Arrays.stream(LINE_END.split(received))
                .map(LineSplitter::withoutControlCharacters)
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .toList();
    }

    private static String withoutControlCharacters(String line) {
        return line.replaceAll("[\\u0000-\\u001F\\u007F]", " ");
    }
}
