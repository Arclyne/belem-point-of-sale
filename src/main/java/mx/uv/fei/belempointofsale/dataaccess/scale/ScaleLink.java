package mx.uv.fei.belempointofsale.dataaccess.scale;


public interface ScaleLink extends AutoCloseable {

    String exchange(ScaleRequest request) throws ScaleLinkException;

    @Override
    void close();
}
