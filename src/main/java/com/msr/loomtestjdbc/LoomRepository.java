/*
package com.msr.loomtestjdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class LoomRepository {


    private final JdbcTemplate jdbcTemplate;

    public LoomRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // pg_sleep(0.1) simule 100ms de latence I/O réelle côté DB
    public List<LoomRequest> findAllWithLatency() {
        return jdbcTemplate.query(
                "SELECT id, author, framework FROM loom WHERE pg_sleep(0.1) IS NOT NULL",
                (rs, rowNum) -> new LoomRequest(
                        UUID.fromString(rs.getString("id")),
                        rs.getString("author"),
                        rs.getString("framework")
                )
        );
    }

}
*/
