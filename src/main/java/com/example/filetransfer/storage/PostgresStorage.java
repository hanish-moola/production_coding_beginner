package com.example.filetransfer.storage;

import java.nio.file.NoSuchFileException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** Stores files as rows in the {@code stored_files} table. */
@Component
public class PostgresStorage implements StorageBackend {

    private final JdbcClient jdbc;

    public PostgresStorage(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public String scheme() {
        return "db";
    }

    @Override
    public byte[] read(String name) throws NoSuchFileException {
        return jdbc.sql("SELECT content FROM stored_files WHERE name = ?")
                .param(name)
                .query(byte[].class)
                .optional()
                .orElseThrow(() -> new NoSuchFileException("db:" + name));
    }

    @Override
    public void write(String name, byte[] content) {
        jdbc.sql("""
                        INSERT INTO stored_files (name, content, size_bytes) VALUES (?, ?, ?)
                        ON CONFLICT (name) DO UPDATE
                            SET content = EXCLUDED.content, size_bytes = EXCLUDED.size_bytes, updated_at = now()
                        """).params(name, content, content.length).update();
    }

    @Override
    public boolean exists(String name) {
        return jdbc.sql("SELECT count(*) FROM stored_files WHERE name = ?")
                        .param(name)
                        .query(Long.class)
                        .single()
                > 0;
    }
}
