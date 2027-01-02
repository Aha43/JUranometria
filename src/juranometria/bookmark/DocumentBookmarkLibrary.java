package juranometria.bookmark;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Clock;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * The bookmark library kept as one local document (#497 ruling 7;
 * docs/decisions/bookmarks.md, sections 7-9): {@code bookmarks.json} in
 * the folder {@link BookmarkFolder} names, with {@code bookmarks.json.bak}
 * as the last library that read as usable.
 *
 * <p><b>One protocol for every change (#783;
 * docs/decisions/bookmark-integration.md, section 5).</b> The application
 * and its local integration may have this document open at once, so every
 * change, a restore and a recovery included, is the same five steps: take
 * {@code bookmarks.lock} beside the document; read the document as it now
 * is, and adopt it if its bytes are not the ones this library last read or
 * wrote; check and apply the change to that; keep the result; release the
 * lock, and only then tell the listeners. A change therefore never starts
 * from a stale document, whichever program made the one before it.
 *
 * <p><b>The write.</b> The whole document goes to a temporary file of this
 * writer's own beside it and is forced to the disk; the current document,
 * if it reads as usable, is copied over the backup; then the temporary
 * file is moved onto the document atomically - refused, never copied,
 * where the file system cannot move atomically. An interruption at any
 * point leaves the previous library as the document or the backup. A
 * temporary file left by a writer that died is removed by the next writer
 * to hold the lock, and by nobody else.
 *
 * <p><b>The start.</b> A missing document is an empty library; nothing is
 * written until the reader adds something. A document that cannot be read
 * is kept unchanged and never overwritten: the library is
 * {@link LibraryState.Unreadable}, offering the backup if it reads as
 * usable. A document from a later version is {@link LibraryState.Newer}:
 * never reinterpreted, never written.
 */
public final class DocumentBookmarkLibrary extends TreeBookmarkLibrary {

    static final String DOCUMENT = "bookmarks.json";
    static final String BACKUP = "bookmarks.json.bak";
    static final String PART = "bookmarks.json.part";
    static final String LOCK = "bookmarks.lock";

    private static final DateTimeFormatter STAMP =
            DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC);

    /**
     * One lock a folder inside this program: the file lock keeps other
     * programs out, and cannot be taken twice by one.
     */
    private static final Map<Path, ReentrantLock> IN_PROGRAM = new ConcurrentHashMap<>();

    /** A move the file system performs atomically or refuses (a seam for tests). */
    interface Mover {
        void move(Path from, Path to) throws IOException;
    }

    private final Path folder;
    private final String writtenBy;
    private final Clock clock;
    private final Mover mover;
    /** The document's bytes as this library last read or wrote them; null for none. */
    private byte[] seen;
    /** How long a change waits for another writer before it is refused. */
    long lockWaitMillis = 5_000;
    private ReentrantLock held;
    private FileChannel lockChannel;
    private FileLock fileLock;

    private DocumentBookmarkLibrary(Path folder, String writtenBy, Supplier<String> ids,
                                    Clock clock, Mover mover, LibraryState initial, byte[] seen) {
        super(ids, initial);
        this.folder = folder;
        this.writtenBy = writtenBy;
        this.clock = clock;
        this.mover = mover;
        this.seen = seen;
    }

    /**
     * Opens the library in a folder, as the application's start does.
     * Never throws: a folder or document that cannot be read is an
     * {@link LibraryState.Unreadable} library, so bookmarks can never stop
     * the atlas from starting. It writes and deletes nothing.
     */
    public static DocumentBookmarkLibrary open(Path folder, String writtenBy) {
        return open(folder, writtenBy, () -> UUID.randomUUID().toString(), Clock.systemUTC(),
                DocumentBookmarkLibrary::atomicMove);
    }

    static DocumentBookmarkLibrary open(Path folder, String writtenBy, Supplier<String> ids,
                                        Clock clock, Mover mover) {
        LibraryState initial;
        byte[] seen = null;
        try {
            seen = bytes(folder);
            initial = read(folder, writtenBy, seen);
        } catch (IOException | RuntimeException unreadable) {
            initial = new LibraryState.Unreadable("the bookmark folder cannot be read: "
                    + unreadable.getMessage(), Optional.empty());
        }
        return new DocumentBookmarkLibrary(folder, writtenBy, ids, clock, mover, initial, seen);
    }

    /** The document's bytes now; null if there is no document. */
    private static byte[] bytes(Path folder) throws IOException {
        Path document = folder.resolve(DOCUMENT);
        return Files.exists(document) ? Files.readAllBytes(document) : null;
    }

    private static LibraryState read(Path folder, String writtenBy, byte[] bytes) throws IOException {
        if (bytes == null) {
            return new LibraryState.Available(Library.empty(writtenBy));
        }
        String text;
        try {
            text = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
        } catch (java.nio.charset.CharacterCodingException notUtf8) {
            return unreadable(folder, "the document is not UTF-8 text");
        }
        return switch (BookmarkDocument.read(text)) {
            case BookmarkDocument.Usable u -> new LibraryState.Available(u.library());
            case BookmarkDocument.Newer n -> new LibraryState.Newer(n.version(), n.writtenBy());
            case BookmarkDocument.NotOurs n -> unreadable(folder, n.reason());
        };
    }

    private static LibraryState unreadable(Path folder, String reason) throws IOException {
        Path backup = folder.resolve(BACKUP);
        Optional<LibraryState.BackupOffer> offer = Optional.empty();
        if (Files.exists(backup) && BookmarkDocument.read(
                Files.readString(backup, StandardCharsets.UTF_8)) instanceof BookmarkDocument.Usable u) {
            offer = Optional.of(new LibraryState.BackupOffer(u.library().bookmarks().size(),
                    u.library().folders().size(), Files.getLastModifiedTime(backup).toInstant()));
        }
        return new LibraryState.Unreadable(reason, offer);
    }

    /** The folder this library keeps its document in. */
    public Path folder() {
        return folder;
    }

    /**
     * Steps one and two of every change: the lock, then the document as it
     * now is. Before the first document exists there is no folder to lock
     * in, and none is made for a change that may turn out to keep
     * nothing; {@link #write} takes the lock then.
     */
    @Override
    protected void enter() throws IOException {
        if (!Files.isDirectory(folder)) {
            return;
        }
        lock();
        try {
            sweep();
            adoptWhatIsThere();
        } catch (IOException | RuntimeException failed) {
            unlock();
            throw failed;
        }
    }

    @Override
    protected void leave() {
        unlock();
    }

    private void adoptWhatIsThere() {
        byte[] now;
        LibraryState next;
        try {
            now = bytes(folder);
            if (Arrays.equals(now, seen)) {
                return;
            }
            next = read(folder, writtenBy, now);
        } catch (IOException | RuntimeException unreadable) {
            now = null;
            next = new LibraryState.Unreadable("the bookmark folder cannot be read: "
                    + unreadable.getMessage(), Optional.empty());
        }
        seen = now;
        state = next;
        stateChanged();
    }

    /** Removes temporary files of writers that died: holding the lock, any there is one. */
    private void sweep() throws IOException {
        try (var parts = Files.newDirectoryStream(folder, PART + "*")) {
            for (Path part : parts) {
                Files.deleteIfExists(part);
            }
        }
    }

    private void lock() throws IOException {
        Path key = folder.toAbsolutePath().normalize();
        ReentrantLock inProgram = IN_PROGRAM.computeIfAbsent(key, k -> new ReentrantLock());
        long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(lockWaitMillis);
        try {
            if (!inProgram.tryLock(lockWaitMillis, TimeUnit.MILLISECONDS)) {
                throw busy();
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw busy();
        }
        FileChannel channel = null;
        try {
            channel = FileChannel.open(folder.resolve(LOCK), StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE);
            FileLock got = null;
            while (got == null) {
                try {
                    got = channel.tryLock();
                } catch (OverlappingFileLockException another) {
                    got = null;
                }
                if (got == null) {
                    if (System.nanoTime() > deadline) {
                        throw busy();
                    }
                    try {
                        Thread.sleep(20);
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                        throw busy();
                    }
                }
            }
            held = inProgram;
            lockChannel = channel;
            fileLock = got;
        } catch (IOException | RuntimeException failed) {
            if (channel != null) {
                try {
                    channel.close();
                } catch (IOException ignored) {
                    // the failure that matters is the one being thrown
                }
            }
            inProgram.unlock();
            throw failed;
        }
    }

    private static IOException busy() {
        return new IOException("the bookmark library is in use by another JUranometria program;"
                + " nothing was changed");
    }

    private void unlock() {
        if (held == null) {
            return;
        }
        try {
            fileLock.release();
        } catch (IOException | RuntimeException ignored) {
            // closing the channel releases it too
        }
        try {
            lockChannel.close();
        } catch (IOException ignored) {
            // nothing more can be done for a lock file that will not close
        }
        ReentrantLock inProgram = held;
        held = null;
        lockChannel = null;
        fileLock = null;
        inProgram.unlock();
    }

    @Override
    protected void keep(Library next) throws IOException {
        write(BookmarkDocument.text(next.writtenBy(writtenBy)));
    }

    @Override
    protected void adopt(Library next) throws IOException {
        super.adopt(next.writtenBy(writtenBy));
    }

    private void write(String text) throws IOException {
        byte[] content = text.getBytes(StandardCharsets.UTF_8);
        Files.createDirectories(folder);
        if (held == null) {
            // The first document of all: the folder did not exist when the
            // change began, so the lock is taken here, and the change is
            // refused if another program made a document in the meantime.
            lock();
            if (!Arrays.equals(bytes(folder), seen)) {
                throw new IOException("another JUranometria program made this bookmark library at"
                        + " the same moment; nothing was saved");
            }
        }
        Path document = folder.resolve(DOCUMENT);
        Path part = folder.resolve(PART + "-" + UUID.randomUUID());
        try {
            try (FileChannel channel = FileChannel.open(part, StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)) {
                ByteBuffer bytes = ByteBuffer.wrap(content);
                while (bytes.hasRemaining()) {
                    channel.write(bytes);
                }
                channel.force(true);
            }
            if (Files.exists(document) && BookmarkDocument.read(
                    Files.readString(document, StandardCharsets.UTF_8)) instanceof BookmarkDocument.Usable) {
                Files.copy(document, folder.resolve(BACKUP), StandardCopyOption.REPLACE_EXISTING);
            }
            mover.move(part, document);
            seen = content;
        } finally {
            Files.deleteIfExists(part);
        }
    }

    private static void atomicMove(Path from, Path to) throws IOException {
        try {
            Files.move(from, to, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException notAtomic) {
            throw new IOException("this folder cannot replace a file atomically, so nothing was"
                    + " replaced: " + to.getParent(), notAtomic);
        }
    }

    /** Exports the document as it now is, another program's changes included. */
    @Override
    public void exportTo(Path destination) throws IOException {
        guarded(() -> {
            String text = BookmarkDocument.text(available());
            Path parent = destination.toAbsolutePath().getParent();
            Path part = Files.createTempFile(parent, destination.getFileName() + ".", ".part");
            try {
                Files.writeString(part, text, StandardCharsets.UTF_8);
                mover.move(part, destination);
            } finally {
                Files.deleteIfExists(part);
            }
            return null;
        });
    }

    @Override
    public RestoreSummary inspect(Path source) throws IOException {
        return summary(source);
    }

    static RestoreSummary summary(Path source) throws IOException {
        String text;
        try {
            text = Files.readString(source, StandardCharsets.UTF_8);
        } catch (java.nio.charset.CharacterCodingException notUtf8) {
            return new RestoreSummary.Refused("the file is not UTF-8 text");
        }
        return switch (BookmarkDocument.read(text)) {
            case BookmarkDocument.Usable u -> new RestoreSummary.Restorable(
                    u.library().bookmarks().size(), u.library().folders().size(),
                    u.library().kept().size(), u.library().writtenBy());
            case BookmarkDocument.Newer n -> new RestoreSummary.Refused(
                    "the file was written by a newer JUranometria (bookmark format version "
                            + n.version() + ")");
            case BookmarkDocument.NotOurs n -> new RestoreSummary.Refused(n.reason());
        };
    }

    /**
     * Replaces the library with a validated source. Allowed on an available
     * library and on an unreadable one - a restore from an export is a way
     * back from a damaged document, which is kept, as the current document
     * always is, beside the library. Refused for a newer document, which is
     * never written. The state it decides on is the document's as read
     * under the lock (#783), not what this library held before: the copy
     * it keeps is of the document another program may just have saved.
     */
    @Override
    public Path restoreFrom(Path source) throws IOException {
        return guarded(() -> {
            if (!(state instanceof LibraryState.Available) && !(state instanceof LibraryState.Unreadable)) {
                throw new IllegalStateException("the bookmark library cannot be changed now: " + state);
            }
            if (!(BookmarkDocument.read(Files.readString(source, StandardCharsets.UTF_8))
                    instanceof BookmarkDocument.Usable u)) {
                throw new IOException("not a restorable bookmark library: " + source);
            }
            Files.createDirectories(folder);
            Path kept = folder.resolve("bookmarks-before-restore-" + STAMP.format(clock.instant()) + ".json");
            Path document = folder.resolve(DOCUMENT);
            if (Files.exists(document)) {
                Files.copy(document, kept, StandardCopyOption.REPLACE_EXISTING);
            } else {
                Files.writeString(kept, BookmarkDocument.text(Library.empty(writtenBy)), StandardCharsets.UTF_8);
            }
            Library restored = u.library().writtenBy(writtenBy);
            write(BookmarkDocument.text(restored));
            state = new LibraryState.Available(restored);
            stateChanged();
            return kept;
        });
    }

    @Override
    public void recoverFromBackup(LibraryState.BackupOffer offered) throws IOException {
        guarded(() -> {
            if (state instanceof LibraryState.Available) {
                // Read under the lock, the document is usable: another
                // program recovered or restored it. It is adopted as it
                // is, and nothing is replaced.
                return null;
            }
            // The offer is made again from the backup as it now is: the
            // one shown to the reader may be of a backup since replaced.
            LibraryState now = read(folder, writtenBy, seen);
            if (!(now instanceof LibraryState.Unreadable unreadable) || unreadable.backup().isEmpty()) {
                throw new IllegalStateException("there is no unreadable document with a backup to recover");
            }
            if (!unreadable.backup().get().equals(offered)) {
                state = now;
                stateChanged();
                throw new IOException("the backup is no longer the one that was offered; nothing was"
                        + " replaced");
            }
            Path backup = folder.resolve(BACKUP);
            String text = Files.readString(backup, StandardCharsets.UTF_8);
            if (!(BookmarkDocument.read(text) instanceof BookmarkDocument.Usable u)) {
                throw new IOException("the backup no longer reads as a usable library");
            }
            Path document = folder.resolve(DOCUMENT);
            Path damaged = folder.resolve("bookmarks-unreadable-" + STAMP.format(clock.instant()) + ".json");
            Files.copy(document, damaged, StandardCopyOption.REPLACE_EXISTING);
            Path part = folder.resolve(PART + "-" + UUID.randomUUID());
            try {
                Files.writeString(part, text, StandardCharsets.UTF_8);
                mover.move(part, document);
                seen = text.getBytes(StandardCharsets.UTF_8);
            } finally {
                Files.deleteIfExists(part);
            }
            state = new LibraryState.Available(u.library());
            stateChanged();
            return null;
        });
    }
}
