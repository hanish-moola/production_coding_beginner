package com.example.filetransfer;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

class ConfigHygieneTest {

    @Disabled("BUG-7: remove this line when you fix it")
    @Test
    void passwordsComeFromEnvironmentNotSourceCode() throws Exception {
        assertThat(Files.readAllLines(Path.of("src/main/resources/application.yml")))
                .filteredOn(line -> line.trim().startsWith("password:"))
                .isNotEmpty()
                .allSatisfy(line -> assertThat(line.trim())
                        .as("password must be an ${ENV_VAR} placeholder with no default")
                        .matches("password:\\s*\\$\\{[A-Z_]+}"));
    }
}
