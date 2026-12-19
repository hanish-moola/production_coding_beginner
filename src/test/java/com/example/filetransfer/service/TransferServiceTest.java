package com.example.filetransfer.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.filetransfer.config.TransferProperties;
import com.example.filetransfer.domain.Transfer;
import com.example.filetransfer.domain.TransferRepository;
import com.example.filetransfer.domain.TransferStatus;
import com.example.filetransfer.service.TransferException.Reason;
import com.example.filetransfer.storage.LocalFileStorage;
import com.example.filetransfer.storage.StorageBackend;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.springframework.util.unit.DataSize;

/** Unit tests: real local storage in a temp folder, an in-memory fake instead of Postgres, a mocked repository. */
class TransferServiceTest {

    static final int MAX_BYTES = 100;

    @TempDir
    Path root;

    FakeStorage db = new FakeStorage();
    TransferRepository repository = mock(TransferRepository.class);
    TransferService service;

    @BeforeEach
    void setUp() {
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));
        var properties = new TransferProperties(root, DataSize.ofBytes(MAX_BYTES));
        service = new TransferService(List.of(new LocalFileStorage(properties), db), repository, properties);
    }

    @Test
    void copiesLocalFileIntoDbAndRecordsSuccess() throws Exception {
        Files.writeString(root.resolve("a.txt"), "hello");

        Transfer result = service.transfer("local:a.txt", "db:a.txt", false);

        assertThat(db.files.get("a.txt")).asString().isEqualTo("hello");
        assertThat(result.status()).isEqualTo(TransferStatus.SUCCEEDED);
        assertThat(result.sizeBytes()).isEqualTo(5);
        assertThat(result.sha256()).isEqualTo("2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824");
    }

    @Test
    void rejectsUnknownStorage() {
        assertThatThrownBy(() -> service.transfer("ftp:a.txt", "db:a.txt", false))
                .isInstanceOf(TransferException.class)
                .extracting("reason")
                .isEqualTo(Reason.INVALID_LOCATION);
    }

    @Test
    void missingSourceIsNotFound() {
        assertThatThrownBy(() -> service.transfer("local:nope.txt", "db:a.txt", false))
                .isInstanceOf(TransferException.class)
                .extracting("reason")
                .isEqualTo(Reason.NOT_FOUND);
    }

    @Test
    void overwriteFlagReplacesExistingDestination() throws Exception {
        Files.writeString(root.resolve("a.txt"), "new");
        db.files.put("a.txt", "old".getBytes());

        service.transfer("local:a.txt", "db:a.txt", true);

        assertThat(db.files.get("a.txt")).asString().isEqualTo("new");
    }

    @Disabled("BUG-3: remove this line when you fix it")
    @Test
    void fileExactlyAtTheLimitIsAllowed() throws Exception {
        Files.write(root.resolve("a.bin"), new byte[MAX_BYTES]);

        Transfer result = service.transfer("local:a.bin", "db:a.bin", false);

        assertThat(result.status()).isEqualTo(TransferStatus.SUCCEEDED);
    }

    @Disabled("BUG-3: remove this line when you fix it")
    @Test
    void oversizedFileIsRejectedWhateverItsSource() {
        db.files.put("big.bin", new byte[MAX_BYTES + 1]);

        assertThatThrownBy(() -> service.transfer("db:big.bin", "local:big.bin", false))
                .isInstanceOf(TransferException.class)
                .extracting("reason")
                .isEqualTo(Reason.TOO_LARGE);
        assertThat(root.resolve("big.bin")).doesNotExist();
    }

    @Disabled("BUG-4: remove this line when you fix it")
    @Test
    void failedWriteIsRecordedAsFailed() throws Exception {
        Files.writeString(root.resolve("a.txt"), "hello");
        db.failWrites = true;

        assertThatThrownBy(() -> service.transfer("local:a.txt", "db:a.txt", false))
                .isInstanceOf(TransferException.class);

        var saved = ArgumentCaptor.forClass(Transfer.class);
        verify(repository, atLeastOnce()).save(saved.capture());
        Transfer last = saved.getValue();
        assertThat(last.status()).isEqualTo(TransferStatus.FAILED);
        assertThat(last.error()).contains("disk full");
    }

    @Disabled("BUG-5: remove this line when you fix it")
    @Test
    void existingDestinationIsNotOverwrittenByDefault() throws Exception {
        Files.writeString(root.resolve("a.txt"), "new");
        db.files.put("a.txt", "old".getBytes());

        assertThatThrownBy(() -> service.transfer("local:a.txt", "db:a.txt", false))
                .isInstanceOf(TransferException.class)
                .extracting("reason")
                .isEqualTo(Reason.ALREADY_EXISTS);
        assertThat(db.files.get("a.txt")).asString().isEqualTo("old");
    }

    @Disabled("BUG-8: remove this line when you fix it")
    @Test
    void corruptedWriteIsDetected() throws Exception {
        Files.writeString(root.resolve("a.txt"), "hello");
        db.corruptWrites = true;

        assertThatThrownBy(() -> service.transfer("local:a.txt", "db:a.txt", false))
                .isInstanceOf(TransferException.class)
                .extracting("reason")
                .isEqualTo(Reason.CHECKSUM_MISMATCH);
    }

    /** Stands in for Postgres so these tests run in milliseconds without Docker. */
    static class FakeStorage implements StorageBackend {
        final Map<String, byte[]> files = new HashMap<>();
        boolean failWrites;
        boolean corruptWrites;

        @Override
        public String scheme() {
            return "db";
        }

        @Override
        public byte[] read(String path) throws IOException {
            byte[] content = files.get(path);
            if (content == null) {
                throw new NoSuchFileException(path);
            }
            return content;
        }

        @Override
        public void write(String path, byte[] content) throws IOException {
            if (failWrites) {
                throw new IOException("disk full");
            }
            byte[] copy = content.clone();
            if (corruptWrites && copy.length > 0) {
                copy[0] ^= 1;
            }
            files.put(path, copy);
        }

        @Override
        public boolean exists(String path) {
            return files.containsKey(path);
        }
    }
}
