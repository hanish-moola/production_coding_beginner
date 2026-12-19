package com.example.filetransfer.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import com.example.filetransfer.config.TransferProperties;
import com.example.filetransfer.service.TransferException;
import com.sun.management.UnixOperatingSystemMXBean;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.util.unit.DataSize;

class LocalFileStorageTest {

    @TempDir
    Path tempDir;

    Path root;
    LocalFileStorage storage;

    @BeforeEach
    void setUp() throws Exception {
        root = Files.createDirectory(tempDir.resolve("root"));
        storage = new LocalFileStorage(new TransferProperties(root, DataSize.ofMegabytes(5)));
    }

    @Test
    void writeThenReadRoundTrips() throws Exception {
        storage.write("a.txt", bytes("hello"));

        assertThat(storage.read("a.txt")).isEqualTo(bytes("hello"));
        assertThat(storage.exists("a.txt")).isTrue();
    }

    @Test
    void writeCreatesMissingFolders() throws Exception {
        storage.write("deep/nested/a.txt", bytes("hi"));

        assertThat(root.resolve("deep/nested/a.txt")).hasContent("hi");
    }

    @Disabled("BUG-2: remove this line when you fix it")
    @Test
    void readingAMissingFileFails() {
        assertThatThrownBy(() -> storage.read("nope.txt")).isInstanceOf(NoSuchFileException.class);
    }

    @Disabled("BUG-1: remove this line when you fix it")
    @Test
    void refusesPathsOutsideTheRoot() throws Exception {
        Files.writeString(tempDir.resolve("secret.txt"), "top secret");

        assertThatThrownBy(() -> storage.read("../secret.txt")).isInstanceOf(TransferException.class);
        assertThatThrownBy(() -> storage.read(tempDir.resolve("secret.txt").toString()))
                .isInstanceOf(TransferException.class);
        assertThatThrownBy(() -> storage.write("../escaped.txt", bytes("x"))).isInstanceOf(TransferException.class);
        assertThat(tempDir.resolve("escaped.txt")).doesNotExist();
    }

    @Disabled("BUG-2: remove this line when you fix it")
    @Test
    void readDoesNotLeakFileHandles() throws Exception {
        assumeTrue(
                ManagementFactory.getOperatingSystemMXBean() instanceof UnixOperatingSystemMXBean,
                "file handle counting needs macOS or Linux");
        var os = (UnixOperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
        storage.write("a.txt", bytes("hello"));

        long before = os.getOpenFileDescriptorCount();
        for (int i = 0; i < 200; i++) {
            storage.read("a.txt");
        }

        assertThat(os.getOpenFileDescriptorCount() - before)
                .as("open file handles after 200 reads")
                .isLessThan(50);
    }

    private static byte[] bytes(String s) {
        return s.getBytes(StandardCharsets.UTF_8);
    }
}
