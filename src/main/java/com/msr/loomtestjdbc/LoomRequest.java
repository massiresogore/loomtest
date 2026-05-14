package com.msr.loomtestjdbc;


import java.util.UUID;

public record LoomRequest(UUID id, String author, String frameworkName) {
}
