package com.msr.loomtestjdbc.webfluxtest;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import java.util.UUID;

public interface WebFluxLoomRepository extends ReactiveCrudRepository<WebFluxLoom, UUID> {
}
