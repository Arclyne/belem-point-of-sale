package mx.uv.fei.belempointofsale.dataaccess.scale;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import com.fazecast.jSerialComm.SerialPort;
import mx.uv.fei.belempointofsale.dto.ScalePortDTO;


public final class SerialScaleLinkOpener implements ScaleLinkOpener {

    private static final int DATA_BITS = 8;
    private static final int READ_TIMEOUT_MILLIS = 50;
    private static final int WRITE_TIMEOUT_MILLIS = 300;
    private static final String OPEN_FAILED_MESSAGE = "Could not open the port ";

    @Override
    public ScaleLink open(String portName, int baudRate) throws ScaleLinkException {
        SerialPort port = SerialPort.getCommPort(portName);
        port.setComPortParameters(baudRate, DATA_BITS, SerialPort.ONE_STOP_BIT, SerialPort.NO_PARITY);
        port.setFlowControl(SerialPort.FLOW_CONTROL_DISABLED);
        port.setComPortTimeouts(
                SerialPort.TIMEOUT_READ_SEMI_BLOCKING | SerialPort.TIMEOUT_WRITE_BLOCKING,
                READ_TIMEOUT_MILLIS,
                WRITE_TIMEOUT_MILLIS);
        if (!port.openPort()) {
            throw new ScaleLinkException(OPEN_FAILED_MESSAGE + portName);
        }
        return new SerialScaleLink(port);
    }

    @Override
    public List<ScalePortDTO> findPorts() {
        return Arrays.stream(SerialPort.getCommPorts())
                .map(port -> new ScalePortDTO(port.getSystemPortName(), port.getPortDescription()))
                .sorted(Comparator.comparing(ScalePortDTO::name))
                .toList();
    }
}
