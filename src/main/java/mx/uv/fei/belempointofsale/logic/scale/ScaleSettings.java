package mx.uv.fei.belempointofsale.logic.scale;


public record ScaleSettings(ScaleMode mode, String portName, ScaleProtocol protocol, int baudRate) {

    public static final int DEFAULT_BAUD_RATE = 9600;
    private static final String NO_PORT = "";

    public static ScaleSettings none() {
        return new ScaleSettings(ScaleMode.NONE, NO_PORT, ScaleProtocol.AUTOMATIC, DEFAULT_BAUD_RATE);
    }

    public ScaleSettings withMode(ScaleMode newMode) {
        return new ScaleSettings(newMode, portName, protocol, baudRate);
    }

    public ScaleSettings withPort(String newPortName) {
        return new ScaleSettings(mode, newPortName, protocol, baudRate);
    }

    public ScaleSettings withProtocol(ScaleProtocol newProtocol) {
        return new ScaleSettings(mode, portName, newProtocol, baudRate);
    }

    public ScaleSettings withBaudRate(int newBaudRate) {
        return new ScaleSettings(mode, portName, protocol, newBaudRate);
    }

    public boolean hasPort() {
        return !portName.isBlank();
    }
}
