package mx.uv.fei.belempointofsale;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Optional;


public final class SingleInstanceLock implements AutoCloseable {

    private final FileChannel channel;
    private final FileLock lock;

    private SingleInstanceLock(FileChannel channel, FileLock lock) {
        this.channel = channel;
        this.lock = lock;
    }

    public static Optional<SingleInstanceLock> tryAcquire(Path lockFile) throws IOException {
        FileChannel channel = FileChannel.open(lockFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        Optional<SingleInstanceLock> acquiredLock = Optional.empty();
        try {
            acquiredLock = Optional.ofNullable(channel.tryLock()).map(lock -> new SingleInstanceLock(channel, lock));
        } catch (OverlappingFileLockException _) {
            acquiredLock = Optional.empty();
        }
        if (acquiredLock.isEmpty()) {
            channel.close();
        }
        return acquiredLock;
    }

    @Override
    public void close() throws IOException {
        lock.release();
        channel.close();
    }
}
