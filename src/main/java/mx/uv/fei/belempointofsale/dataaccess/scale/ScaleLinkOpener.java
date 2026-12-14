package mx.uv.fei.belempointofsale.dataaccess.scale;

import java.util.List;

import mx.uv.fei.belempointofsale.dto.ScalePortDTO;


public interface ScaleLinkOpener {

    ScaleLink open(String portName, int baudRate) throws ScaleLinkException;

    List<ScalePortDTO> findPorts();
}
