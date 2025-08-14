package com.bus.demo.application.usecases;

/**
 * Generic interface for all use cases in the application.
 *
 * @param <REQUEST> The type of request object for this use case
 * @param <RESPONSE> The type of response object for this use case
 */
@FunctionalInterface
public interface UseCase<REQUEST, RESPONSE> {

    /**
     * Executes the use case with the given request and returns a response.
     *
     * @param request The request object containing all necessary data for the use case
     * @return The response object containing the result of the use case execution
     */
    RESPONSE execute(final REQUEST request);
}
