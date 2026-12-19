package com.example.filetransfer.api;

import com.example.filetransfer.domain.Transfer;
import com.example.filetransfer.domain.TransferRepository;
import com.example.filetransfer.service.TransferService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    private final TransferService service;
    private final TransferRepository transfers;

    public TransferController(TransferService service, TransferRepository transfers) {
        this.service = service;
        this.transfers = transfers;
    }

    @PostMapping
    public ResponseEntity<TransferResponse> create(@Valid @RequestBody TransferRequest request) {
        try {
            Transfer transfer = service.transfer(request.from(), request.to(), request.overwrite());
            return ResponseEntity.created(URI.create("/api/transfers/" + transfer.id()))
                    .body(TransferResponse.from(transfer));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok().build();
        }
    }

    @GetMapping
    public List<TransferResponse> list() {
        return transfers.findTop50ByOrderByIdDesc().stream()
                .map(TransferResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public TransferResponse get(@PathVariable long id) {
        return transfers
                .findById(id)
                .map(TransferResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No transfer with id " + id));
    }
}
