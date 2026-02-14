package com.acme.demo.typehandlerdemo.handle;

import lombok.NonNull;

/**
 * Generic strategy interface for handling values of a given base type.
 *
 * <p>This interface is designed to support subtype-specific handlers (e.g., {@code TypeHandler<Blue>} and
 * {@code TypeHandler<Red>}) that return a value, while still allowing all handlers to be treated uniformly
 * at the base-type boundary (e.g. {@code TypeHandler<Color>}).
 *
 * <p><Key design considerations:
 * <ul>
 *      <li><b>Generics & variance:</b> Implementations may specialize on a subtype of {@code Type}, but the interface
 *          itself operates at the {@code TYPE} boundary to preserve substitutability.</li>
 *      <li><b>Liskov Substitution Principle:</b> Any implementation must be usable wherever a
 *          {@code TypeHandler<Type, OUTPUT>} is expected, without strengthening preconditions or violating caller
 *          expectations.</li>
 *      <li><b>Open/Closed Principle:</b> New handlers can be introduced without modifying existing resolution or
 *          dispatch logic.</li>
 *      <li><b>Type erasure workaround:</b> {@link #supportedType()} acts as a runtime type token, enabling safe
 *          runtime dispatch despite Java's type erasure.</li>
 *
 * <p><b>Note</b> - There are 2 types of type handlers:
 * <ul>
 *     <li><b>Transformers:</b> These utilize {@link TypeHandler} due to callers expecting a return value.</li>
 *     <li><b>Processors / side-effect handlers:</b> These utilize {@link VoidTypeHandler} to do work
 *          (enqueue, emit events, etc.) and don't naturally "return" anything.</li>
 * </ul>
 *
 * @param <TYPE>   The common base type that this handler operates on (e.g. {@code Color}).
 *                 Implementation amy internally support a specific subtype of this base.
 * @param <OUTPUT> The result type produced by this handler.
 */
public interface TypeHandler<TYPE, OUTPUT> extends SupportsType<TYPE> {

    /**
     * Returns the concrete runtime type this handler supports.
     *
     * <p>The returned class must represent a subtype of {@code TYPE}. This method is used for runtime handler selection
     * and safe casting when multiple subtype-specific handlers are stored together.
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
     * @param value the value to test
     * @return {@code true} if this handler supports the runtime type of {@code value}, {@code false} otherwise
     */
    default boolean supports(Object value) {
        return supportedType().isInstance(value);
    }

    /**
     * Handles the given value
     *
     * <p>This method represents the stable, base-type-facing entry point required by the Liskov Substitution principle.
     * Callers are expected to invoke {@link #supports(Object)} before calling this method.
     *
     * <p>Implementations that specialize on a specific subtype will typically delegate to a subtype-specific method
     * after performing a safe cast using {@link Class#cast(Object)}.
     *
     * @param value a value of the base type {@code TYPE} to handle
     * @return the result of handling the value
     */
    OUTPUT handle(@NonNull TYPE value);

}
