package mx.uv.fei.belempointofsale.dataaccess.scale;

import java.nio.charset.StandardCharsets;


public enum ScaleRequest {
    LETTER_P("P"),
    LETTER_W("W"),
    ENQ("\u0005"),
    LISTEN("");

    private final String command;

    ScaleRequest(String command) {
        this.command = command;
    }

    public byte[] bytes() {
        return command.getBytes(StandardCharsets.US_ASCII);
    }

    public boolean isListenOnly() {
        return command.isEmpty();
    }
}
