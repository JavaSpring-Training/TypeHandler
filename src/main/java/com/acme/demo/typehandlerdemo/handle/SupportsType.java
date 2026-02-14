package com.acme.demo.typehandlerdemo.handle;

import lombok.NonNull;

/**
 * Minimal contract or components that declare support for a specific runtime type (or subtype) and can
 * determine whether a given value is compatible.
 *
 * <p>This interface intentionally contains only the type-support concerns required for handler resolution:
 * <ul>
 *     <li>declaring the supported {@link Class} token</li>
 *     <li>testing whether a runtime value is an instance of that type</li>
 * </ul>
 *
 * <p>It serves as a common abstraction for both value-returning handlers ({@code TypeHandler}) and
 * side-effect-only handlers ({@code VoidTypeHandler}), allowing resolution policies to be implemented
 * independently of handler execution semantics.
 *
 * <h3>Design Rationale</h3>
 * <ul>
 *     <li><b>Separation of concerns:</b> isolates type-matching logic from handler execution</li>
 *     <li><b>Reuse:</b> enables shared resolution strategies across different handler families</li>
 *     <li><b>Type erasure friendly:</b> explicitly carries runtime type information via a {@link Class} token</li>
 * </ul>
 *
 * <p>Implementations are expected to return a stable and non-null type token from {@link #supportedType()}.
 *
 * @param <TYPE> the base type this component can evaluate support for
 */
public interface SupportsType<TYPE> {

    /**
     * Returns the runtime {@link Class} token representing the type (or subtype) supported by this component.
     *
     * <p>The returned class is used for runtime resolution and must be compatible with the generic
     * {@code TYPE} parameter.
     *
     * @return the supported runtime type token
     */
    @NonNull
    Class<? extends TYPE> supportedType();

    /**
     * Determines whether this component supports handling the given runtime value.
     *
     * <p>The default implementation delegates to {@link Class#isInstance(Object)} using the value returned
     * by {@link #supportedType()}.
     *
     * @param value the runtime value to test; might be {@code null}
     * @return {@code true} if the value is a non-null instance of the supported type,
     * otherwise, {@code false}
     */
    default boolean supports(Object value) {
        return value != null && supportedType().isInstance(value);
    }

}
