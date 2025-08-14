package com.bus.demo.application.usecases;

/**
 * A response object for use cases that don't return any data.
 */
public record NonResponse() {

    public static NonResponse instance() {
        return new NonResponse();
    }
}
