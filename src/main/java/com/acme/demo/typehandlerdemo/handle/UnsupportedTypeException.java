package com.acme.demo.typehandlerdemo.handle;

import com.acme.demo.typehandlerdemo.AppException;

/**
 * Exception thrown when a value is provided to a {@link TypeHandler} that cannot legally handle it.
 *
 * <p>This is typically used as a guardrail around dynamic handler resolution: you resolve a handler based on runtime
 * type (via {@code supports(...)} / {@code supportedType()}), and if no compatible handler exists -- or a caller
 * attempts to invoke a handler with an incompatible value -- you fail fast with a precise, debuggable message.
 *
 * <p>Design notes:
 * <ul>
 *     <li><b>Liskov Substitution Principle:</b> the base-facing API ({@code handle(TYPE)} should not silently accept
 *          incompatible inputs. This exception is an explicit signal that a precondition was violated.
 *          (Usually: caller didn't check {@code supports(...)}, or resolution failed).</li>
 *     <li><b>Type erasure workaround:</b> because generic type parameters are not available at runtime, the
 *          exception message carries runtime type clues: the expected {@link Class} and the handler instance
 *          involved.</li>
 * </ul>
 */
public class UnsupportedTypeException extends AppException {

    /**
     * Constructs an excepting describing a mismatch between a provided value and what a handler expects
     * to handle.
     *
     * @param provided
     *      The value that was supplied (maybe {@code null}); included to aid debugging of runtime dispatch issues
     * @param expected
     *      The runtime type that was expected for this handler (often the result of {@code handler.supportedType()}
     *      or a base-type boundary contract).
     * @param handler
     *      The handler that was selected (or attempted) for invocation; included in the message to pinpoint which
     *      strategy failed.
     */
    public UnsupportedTypeException(Object provided, Class<?> expected, Object handler) {
        // Message intentionally includes the expected runtime type token, the handler, and the actual provided
        // value to make "wrong handler / wrong type" issues diagnosable when subtype-specific handlers coexist
        // in a single registry
        super(String.format("Unsupported type; expected (%s) for handler (%s), but (%s) was provided", expected, handler, provided));
    }

}
