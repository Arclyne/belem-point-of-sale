package mx.uv.fei.belempointofsale;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class SingleInstanceLockTest {

    private static final String LOCK_FILE_NAME = "abierto.lock";

    @TempDir
    Path temporaryDirectory;

    @Test
    void tryAcquire_LockAlreadyHeld_ReturnsEmpty() throws IOException {
        Path lockFile = temporaryDirectory.resolve(LOCK_FILE_NAME);
        try (SingleInstanceLock heldLock = SingleInstanceLock.tryAcquire(lockFile).orElseThrow()) {

            Optional<SingleInstanceLock> secondLock = SingleInstanceLock.tryAcquire(lockFile);

            assertTrue(secondLock.isEmpty());
        }
    }

    @Test
    void tryAcquire_LockReleased_AcquiresItAgain() throws IOException {
        Path lockFile = temporaryDirectory.resolve(LOCK_FILE_NAME);
        SingleInstanceLock.tryAcquire(lockFile).orElseThrow().close();

        Optional<SingleInstanceLock> secondLock = SingleInstanceLock.tryAcquire(lockFile);

        assertTrue(secondLock.isPresent());
        secondLock.get().close();
    }
}
