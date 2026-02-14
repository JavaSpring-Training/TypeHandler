package com.acme.demo.typehandlerdemo.handle;

import lombok.NonNull;

/**
 * Strategy interface for handlers that perform side-effects (no return value).
 *
 * <p>Examples: publishing events, enqueuing messages, writing to storage, etc.
 *
 * <p>This keeps intent explicit and avoids overloading {@code Optional<OUTPUT>} (ambiguous)
 * or forcing {@code OUTPUT=Void} (null-return conventions) in {@code TypeHandler}.
 *
 * <p><b>Note</b> - There are 2 types of type handlers:
 * <ul>
 *     <li><b>Transformers:</b> These utilize {@link TypeHandler} due to callers expecting a return value.</li>
 *     <li><b>Processors / side-effect handlers:</b> These utilize {@link VoidTypeHandler} to do work
 *          (enqueue, emit events, etc.) and don't naturally "return" anything.</li>
 * </ul>
 */
public interface VoidTypeHandler<TYPE> extends SupportsType<TYPE> {

    /**
     * Returns the concrete runtime this handler supports.
     *
     * <p>The returned class must represent a subtype of {@code TYPE}. This method is used for runtime handler
     * selection and safe casting when multiple subtype-specific handlers are stored together.
     *
     * @return the {@link Class} object representing the supported subtype
     */
    @org.jspecify.annotations.NonNull Class<? extends TYPE> supportedType();

    /**
     * Determines whether this handler can handle the given value.
     *
     * <p>This method intentionally accepts {@code Object} rather than {@code TYPE} to allow safe interaction with
     * handlers whose supported type is an unknown type (i.e. {@code ? extends TYPE}), avoiding wildcard-capture
     * issues in generic collections.
     *
     * <p>The default implementation relies on {@link Class#isInstance(Object)} rather than exact class equality,
     * allowing subclasses of the supported type to be handled when appropriate.
     *
     * @param value a value to test (might be null)
     * @return true if {@code value} is an instance of {@link #supportedType()}
     */
    default boolean supports(Object value) {
        return supportedType().isInstance(value);
    }

    /**
     * Handles a value via side-effects.
     *
     * <p>This method represents the stable, base-type-facing entry point required by the Liskov Substitution principle.
     * Callers are expected to invoke {@link #supports(Object)} before calling this method.
     *
     * <p>Implementations that specialize on a specific subtype will typically delegate to a subtype-specific method
     * after performing a safe cast using {@link Class#cast(Object)}.
     *
     * @param value the value to handle
     */
    void handle(@NonNull TYPE value);

}
