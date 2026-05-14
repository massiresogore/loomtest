package com.msr.loomtestjdbc.webfluxtest;



import com.msr.loomtestjdbc.LoomRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.time.Duration;

@RestController
public class WebFluxController {

    private final WebFluxLoomRepository repository;

    public WebFluxController(WebFluxLoomRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/reactive")
    public Flux<LoomRequest> getReactive() {
        // Simule 100ms de latence I/O de manière non-bloquante
        return Flux.just(1L)
                .delayElements(Duration.ofMillis(100))
                .flatMap(i -> repository.findAll())
                .map(loom-> new LoomRequest(loom.getId(), loom.getAuthor(), loom.getFrameworkName()));
    }
}