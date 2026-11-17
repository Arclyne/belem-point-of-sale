package mx.uv.fei.belempointofsale.dataaccess;


public final class DataAccessException extends Exception {

    private static final long serialVersionUID = 1L;

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
