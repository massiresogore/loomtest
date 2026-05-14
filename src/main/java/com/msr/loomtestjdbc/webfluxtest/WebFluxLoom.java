package com.msr.loomtestjdbc.webfluxtest;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;


@Table(name = "loom")
public class WebFluxLoom {

    @Id
    private UUID id;

    @Column("author")
    private String author;

    @Column("framework_name")
    private String frameworkName ;

    public WebFluxLoom() {
    }

    public WebFluxLoom(UUID id, String author, String frameworkName) {
        this.id = id;
        this.author = author;
        this.frameworkName = frameworkName;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getFrameworkName() {
        return frameworkName;
    }

    public void setFrameworkName(String frameworkName) {
        this.frameworkName = frameworkName;
    }
}
