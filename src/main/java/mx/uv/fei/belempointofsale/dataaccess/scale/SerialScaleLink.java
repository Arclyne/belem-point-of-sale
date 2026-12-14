package mx.uv.fei.belempointofsale.dataaccess.scale;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import com.fazecast.jSerialComm.SerialPort;


final class SerialScaleLink implements ScaleLink {

    private static final long ANSWER_WINDOW_MILLIS = 450;
    private static final long LISTEN_WINDOW_MILLIS = 700;
    private static final long QUIET_AFTER_LINE_MILLIS = 40;
    private static final int BUFFER_SIZE = 256;
    private static final int NO_BYTES = 0;
    private static final int PORT_FAILED = -1;
    private static final String WRITE_FAILED_MESSAGE = "Could not write to the scale on ";
    private static final String READ_FAILED_MESSAGE = "Could not read from the scale on ";

    private final SerialPort port;

    SerialScaleLink(SerialPort port) {
        this.port = port;
    }

    @Override
    public String exchange(ScaleRequest request) throws ScaleLinkException {
        String answer;
        if (request.isListenOnly()) {
            answer = LineSplitter.lastCompleteLine(read(LISTEN_WINDOW_MILLIS, false));
        } else {
            discardPendingBytes();
            byte[] command = request.bytes();
            if (port.writeBytes(command, command.length) != command.length) {
                throw new ScaleLinkException(WRITE_FAILED_MESSAGE + port.getSystemPortName());
            }
            answer = LineSplitter.firstLine(read(ANSWER_WINDOW_MILLIS, true));
        }
        return answer;
    }

    @Override
    public void close() {
        port.closePort();
    }

    private void discardPendingBytes() throws ScaleLinkException {
        byte[] buffer = new byte[BUFFER_SIZE];
        while (available() > NO_BYTES) {
            readInto(buffer);
        }
    }

    private String read(long windowMillis, boolean stopAfterLine) throws ScaleLinkException {
        ByteArrayOutputStream received = new ByteArrayOutputStream();
        byte[] buffer = new byte[BUFFER_SIZE];
        long deadline = System.currentTimeMillis() + windowMillis;
        boolean isDone = false;
        while (!isDone && System.currentTimeMillis() < deadline) {
            int count = readInto(buffer);
            if (count > NO_BYTES) {
                received.write(buffer, 0, count);
            }
            boolean hasLine = LineSplitter.hasLineEnd(received.toString(StandardCharsets.ISO_8859_1));
            if (stopAfterLine && hasLine) {
                pause(QUIET_AFTER_LINE_MILLIS);
                isDone = available() == NO_BYTES;
            }
        }
        return received.toString(StandardCharsets.ISO_8859_1);
    }

    private int available() throws ScaleLinkException {
        int count = port.bytesAvailable();
        if (count == PORT_FAILED) {
            throw new ScaleLinkException(READ_FAILED_MESSAGE + port.getSystemPortName());
        }
        return count;
    }

    private int readInto(byte[] buffer) throws ScaleLinkException {
        int count = port.readBytes(buffer, buffer.length);
        if (count == PORT_FAILED) {
            throw new ScaleLinkException(READ_FAILED_MESSAGE + port.getSystemPortName());
        }
        return count;
    }

    private static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
        }
    }
}
