package com.example.filetransfer.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.filetransfer.TestcontainersConfiguration;
import java.nio.file.NoSuchFileException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class PostgresStorageIntegrationTest {

    @Autowired
    PostgresStorage storage;

    @Test
    void writeReadAndReplace() throws Exception {
        storage.write("pg-test.txt", "one".getBytes());
        assertThat(storage.exists("pg-test.txt")).isTrue();
        assertThat(storage.read("pg-test.txt")).asString().isEqualTo("one");

        storage.write("pg-test.txt", "two".getBytes());
        assertThat(storage.read("pg-test.txt")).asString().isEqualTo("two");
    }

    @Test
    void readingAMissingRowFails() {
        assertThat(storage.exists("missing")).isFalse();
        assertThatThrownBy(() -> storage.read("missing")).isInstanceOf(NoSuchFileException.class);
    }
}
