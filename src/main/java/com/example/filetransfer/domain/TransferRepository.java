package com.example.filetransfer.domain;

import java.util.List;
import org.springframework.data.repository.ListCrudRepository;

/** Spring writes the implementation of this interface for us at startup. */
public interface TransferRepository extends ListCrudRepository<Transfer, Long> {

    List<Transfer> findTop50ByOrderByIdDesc();
}
