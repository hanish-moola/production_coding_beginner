package com.example.filetransfer.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.filetransfer.TestcontainersConfiguration;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/** Full stack: HTTP request -> controller -> service -> real Postgres (in Docker) and a temp folder. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class TransferApiIntegrationTest {

    @TempDir
    static Path localRoot;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("transfer.local-root", localRoot::toString);
    }

    @Autowired
    MockMvc mvc;

    @Test
    void roundTripLocalToDbAndBack() throws Exception {
        Files.writeString(localRoot.resolve("api.txt"), "round trip");

        mvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"from": "local:api.txt", "to": "db:api.txt"}"""))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.status").value("SUCCEEDED"))
                .andExpect(jsonPath("$.sizeBytes").value(10));

        mvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"from": "db:api.txt", "to": "local:out/api.txt"}"""))
                .andExpect(status().isCreated());

        org.assertj.core.api.Assertions.assertThat(localRoot.resolve("out/api.txt"))
                .hasContent("round trip");
        mvc.perform(get("/api/transfers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].to").value("local:out/api.txt"));
    }

    @Test
    void blankFieldsAreABadRequest() throws Exception {
        mvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"from": "", "to": "db:x"}"""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unknownTransferIdIs404() throws Exception {
        mvc.perform(get("/api/transfers/999999")).andExpect(status().isNotFound());
    }

    @Disabled("BUG-6: remove this line when you fix it")
    @Test
    void failedTransferReturnsAnErrorStatus() throws Exception {
        mvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"from": "local:does-not-exist.txt", "to": "db:x.txt"}"""))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.reason").value("NOT_FOUND"));
    }
}
