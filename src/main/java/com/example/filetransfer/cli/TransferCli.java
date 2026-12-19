package com.example.filetransfer.cli;

import com.example.filetransfer.domain.Transfer;
import com.example.filetransfer.service.TransferException;
import com.example.filetransfer.service.TransferService;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Command-line entry point. Only active with the "cli" profile; see transfer.sh. */
@Component
@Profile("cli")
public class TransferCli implements ApplicationRunner, ExitCodeGenerator {

    static final String USAGE = "Usage: ./transfer.sh --from=<scheme:path> --to=<scheme:path> [--overwrite]";

    private final TransferService service;
    private int exitCode = 0;

    public TransferCli(TransferService service) {
        this.service = service;
    }

    @Override
    public void run(ApplicationArguments args) {
        String from = single(args, "from");
        String to = single(args, "to");
        if (from == null || to == null) {
            System.err.println(USAGE);
            exitCode = 2;
            return;
        }
        try {
            Transfer t = service.transfer(from, to, args.containsOption("overwrite"));
            System.out.printf("OK  #%d %s -> %s (%d bytes, sha256 %s)%n", t.id(), from, to, t.sizeBytes(), t.sha256());
        } catch (TransferException e) {
            System.err.printf("FAILED [%s] %s%n", e.reason(), e.getMessage());
            exitCode = 1;
        }
    }

    private static String single(ApplicationArguments args, String name) {
        List<String> values = args.getOptionValues(name);
        return values == null || values.isEmpty() ? null : values.get(0);
    }

    @Override
    public int getExitCode() {
        return exitCode;
    }
}
