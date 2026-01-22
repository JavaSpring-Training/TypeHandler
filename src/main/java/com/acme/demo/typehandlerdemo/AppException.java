package com.acme.demo.typehandlerdemo;

/**
 * Base class for all application-specific runtime exceptions.
 *
 * <p>This exception serves as a common root for domain validation, and application-layer
 * errors that represent incorrect usage, unsupported operations, or invalid state within
 * the application.
 *
 * <p>Design intent:
 * <ul>
 *     <li>Unchecked by default ({@link RuntimeException}) to avoid polluting method signatures.</li>
 *     <li>Framework-agnostic: contains no HTTP, logging, or transport concerns.</li>
 *     <li>Intended to be extended by more specific exception types.</li>
 * </ul>
 *
 * <p>In a Spring Boot application, instances of this exception (or its subclasses) are typically
 * translated to appropriate error responses by a global {@code @ControllerAdvice}.
 */
public abstract class AppException extends RuntimeException {

    /**
     * Constructs a new exception with {@code null} as its detail message.
     */
    public AppException() {
        super();
    }

    /**
     * Constructs a new exception with the specified detail message.
     *
     * @param message the detail message
     */
    public AppException(String message) {
        super(message);
    }

    /**
     * Constructs a new exception with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause   the cause
     */
    public AppException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs a new exception with the specified cause and a detail message
     * of {@code (cause==null ? null : cause.toString())}.
     *
     * @param cause the cause
     */
    public AppException(Throwable cause) {
        super(cause);
    }

}
