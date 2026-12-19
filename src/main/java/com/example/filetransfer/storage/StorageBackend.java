package com.example.filetransfer.storage;

import java.io.IOException;

/** A place files can be read from and written to. Add a new one by implementing this and annotating it @Component. */
public interface StorageBackend {

    /** The prefix used in locations, e.g. {@code "local"} for {@code local:inbox/a.txt}. */
    String scheme();

    /** @throws java.nio.file.NoSuchFileException if nothing exists at {@code path} */
    byte[] read(String path) throws IOException;

    /** Creates or replaces the file at {@code path}. */
    void write(String path, byte[] content) throws IOException;

    boolean exists(String path) throws IOException;
}
