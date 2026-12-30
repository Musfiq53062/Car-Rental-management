package rental;

import java.io.*;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.*;
import java.nio.file.attribute.PosixFilePermissions;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/** Single-instance, local properties snapshot. Data stays outside the repository. */
final class RentalStore implements AutoCloseable {
    private final Path file;
    private final FileChannel channel;
    private final FileLock lock;
    private Map<String, String> users = new LinkedHashMap<>();
    private Map<UUID, Reservation> reservations = new LinkedHashMap<>();
    private boolean closed;

    RentalStore(Path directory) throws IOException {
        Path dir = directory.toAbsolutePath().normalize();
        Files.createDirectories(dir);
        file = dir.resolve("rental.properties");
        channel = FileChannel.open(dir.resolve(".instance.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        FileLock acquired = null;
        try {
            acquired = channel.tryLock();
            if (acquired == null) throw new IOException("This data directory is already open.");
            lock = acquired;
            load();
        } catch (Exception e) {
            if (acquired != null) acquired.release();
            channel.close();
            if (e instanceof OverlappingFileLockException) throw new IOException("This data directory is already open.", e);
            if (e instanceof IOException io) throw io;
            throw new IOException("Invalid local store. It was not overwritten.", e);
        }
    }

    private void load() throws IOException {
        if (!Files.exists(file)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file)) { p.load(in); }
        if (!"1".equals(p.getProperty("format"))) throw new IOException("Unsupported storage format.");
        Map<String, String> loadedUsers = new LinkedHashMap<>();
        Map<UUID, Reservation> loadedReservations = new LinkedHashMap<>();
        for (String key : p.stringPropertyNames()) {
            if (key.equals("format")) continue;
            if (key.startsWith("user.")) {
                String name = key.substring(5);
                if (!name.matches("[a-z0-9_.-]{3,24}") || !PasswordHasher.validRecord(p.getProperty(key)))
                    throw new IOException("Malformed account record.");
                loadedUsers.put(name, p.getProperty(key));
            } else if (key.startsWith("reservation.")) {
                UUID id = UUID.fromString(key.substring(12));
                String[] value = p.getProperty(key).split("\\|", -1);
                if (value.length != 6) throw new IOException("Malformed reservation record.");
                Reservation r = new Reservation(id, value[0], value[1], LocalDate.parse(value[2]),
                        LocalDate.parse(value[3]), new BigDecimal(value[4]), Reservation.Status.valueOf(value[5]));
                Car car = Car.find(r.carId());
                if (r.days() < 1 || r.days() > 30 ||
                        car.dailyRate().multiply(BigDecimal.valueOf(r.days())).compareTo(r.total()) != 0)
                    throw new IOException("Invalid stored reservation.");
                loadedReservations.put(id, r);
            } else throw new IOException("Unknown storage key.");
        }
        for (Reservation r : loadedReservations.values()) {
            if (!loadedUsers.containsKey(r.username())) throw new IOException("Orphaned reservation.");
            for (Reservation other : loadedReservations.values()) {
                if (!r.id().equals(other.id()) && r.carId().equals(other.carId())
                        && r.status() == Reservation.Status.CONFIRMED && other.overlaps(r.start(), r.end()))
                    throw new IOException("Overlapping stored reservations.");
            }
        }
        users = loadedUsers; reservations = loadedReservations;
    }

    synchronized String credential(String username) { ensureOpen(); return users.get(username); }
    synchronized boolean exists(String username) { ensureOpen(); return users.containsKey(username); }
    synchronized List<Reservation> reservations() { ensureOpen(); return List.copyOf(reservations.values()); }

    synchronized void addUser(String name, String hash) throws IOException {
        ensureOpen();
        if (users.containsKey(name)) throw new IllegalArgumentException("Username already exists.");
        Map<String, String> next = new LinkedHashMap<>(users);
        next.put(name, hash); save(next, reservations); users = next;
    }

    synchronized void addReservation(Reservation r) throws IOException {
        ensureOpen();
        if (!users.containsKey(r.username())) throw new IllegalArgumentException("Sign in first.");
        if (reservations.values().stream().anyMatch(x -> x.carId().equals(r.carId()) && x.overlaps(r.start(), r.end())))
            throw new IllegalArgumentException("This vehicle is not available for those dates.");
        Map<UUID, Reservation> next = new LinkedHashMap<>(reservations);
        if (next.putIfAbsent(r.id(), r) != null) throw new IllegalStateException("Duplicate reservation ID.");
        save(users, next); reservations = next;
    }

    synchronized void cancel(String user, UUID id) throws IOException {
        ensureOpen();
        Reservation r = reservations.get(id);
        if (r == null || !r.username().equals(user)) throw new IllegalArgumentException("Reservation not found.");
        if (r.status() != Reservation.Status.CONFIRMED) throw new IllegalArgumentException("Reservation already cancelled.");
        Map<UUID, Reservation> next = new LinkedHashMap<>(reservations);
        next.put(id, r.cancel()); save(users, next); reservations = next;
    }

    private void save(Map<String, String> nextUsers, Map<UUID, Reservation> nextReservations) throws IOException {
        Properties p = new Properties(); p.setProperty("format", "1");
        nextUsers.forEach((user, hash) -> p.setProperty("user." + user, hash));
        nextReservations.forEach((id, r) -> p.setProperty("reservation." + id, String.join("|",
                r.username(), r.carId(), r.start().toString(), r.end().toString(),
                r.total().toPlainString(), r.status().name())));
        Path tmp = Files.createTempFile(file.getParent(), ".rental-", ".tmp");
        try {
            try { Files.setPosixFilePermissions(tmp, PosixFilePermissions.fromString("rw-------")); }
            catch (UnsupportedOperationException ignored) { /* Windows inherits directory ACL. */ }
            try (OutputStream out = Files.newOutputStream(tmp)) { p.store(out, "Local car rental demo"); }
            try { Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
            catch (AtomicMoveNotSupportedException e) { Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(tmp); } // only temporary files created by this app
    }

    private void ensureOpen() { if (closed) throw new IllegalStateException("Store is closed."); }
    @Override public synchronized void close() throws IOException {
        if (!closed) { closed = true; try { lock.release(); } finally { channel.close(); } }
    }
}
