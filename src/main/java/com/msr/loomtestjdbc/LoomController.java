/*
package com.msr.loomtestjdbc;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLException;
import java.util.List;

@RestController
public class LoomController {

    private final LoomRepository repository;

    public LoomController(LoomRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/mvc")
    public List<LoomRequest> getMvc() throws SQLException {
        return repository.findAllWithLatency();
    }

}
*/
