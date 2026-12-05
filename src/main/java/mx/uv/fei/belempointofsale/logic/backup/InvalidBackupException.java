package mx.uv.fei.belempointofsale.logic.backup;

import java.nio.file.Path;


public final class InvalidBackupException extends Exception {

    private static final long serialVersionUID = 1L;
    private static final String MESSAGE = "The file is not a usable backup: ";

    public InvalidBackupException(Path file) {
        super(MESSAGE + file);
    }
}
