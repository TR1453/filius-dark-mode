package filius.rahmenprogramm;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Durable replacement: prepare, back up, then atomically replace the destination. */
public final class AtomicFiles {
    private AtomicFiles() { }
    @FunctionalInterface
    public interface Writer { void write(Path temporary) throws IOException; }

    public static String digest(Path file) throws IOException {
        if (!Files.exists(file)) return "missing";
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            try (var input = Files.newInputStream(file)) {
                byte[] buffer = new byte[65536];
                for (int count; (count = input.read(buffer)) != -1;) digest.update(buffer, 0, count);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException impossible) { throw new IOException(impossible); }
    }

    public static String replace(Path destination, String expectedDigest, Writer writer) throws IOException {
        Path target = destination.toAbsolutePath().normalize();
        Path parent = target.getParent();
        Files.createDirectories(parent);
        // Keep the lock file: deleting it would allow processes to lock different inodes.
        Path lockFile = parent.resolve("." + target.getFileName() + ".lock");
        try (FileChannel channel = FileChannel.open(lockFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                FileLock lock = channel.tryLock()) {
            if (lock == null) throw new IOException("Die Datei wird gerade von einer anderen Filius-Instanz gespeichert.");
            if (expectedDigest != null && !expectedDigest.equals(digest(target)))
                throw new IOException("Die Datei wurde ausserhalb dieses Fensters geaendert. Bitte unter einem neuen Namen speichern.");
            Path temporary = Files.createTempFile(parent, ".filius-save-", ".tmp");
            Path backup = null;
            try {
                writer.write(temporary);
                force(temporary);
                String writtenDigest = digest(temporary);
                if (Files.exists(target)) {
                    backup = Files.createTempFile(parent, ".filius-backup-", ".tmp");
                    Files.copy(target, backup, StandardCopyOption.REPLACE_EXISTING);
                    force(backup);
                    Files.move(backup, parent.resolve(target.getFileName() + ".bak"),
                            StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                    backup = null;
                }
                // No non-atomic fallback: an unsupported destination must leave the original intact.
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                return writtenDigest;
            } finally {
                Files.deleteIfExists(temporary);
                if (backup != null) Files.deleteIfExists(backup);
            }
        }
    }

    private static void force(Path path) throws IOException {
        try (FileChannel file = FileChannel.open(path, StandardOpenOption.WRITE)) { file.force(true); }
    }
}
