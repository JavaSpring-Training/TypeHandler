package com.acme.demo.typehandlerdemo;

public class AppException extends RuntimeException {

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
