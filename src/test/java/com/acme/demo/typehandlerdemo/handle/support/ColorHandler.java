package com.acme.demo.typehandlerdemo.handle.support;

import com.acme.demo.typehandlerdemo.handle.TypeHandler;
import org.jspecify.annotations.NonNull;

/**
 * Type-safe specialization of {@link TypeHandler} for handler {@link Color} values in tests.
 *
 * <p>This interface exists to allow handler implementations to operate on a <em>specific</em> {@link Color} subtype
 * (e.g. {@code Bluecolor}) while still being usable through the base {@link TypeHandler} contract
 * ({@code TypeHandler<Color, String>).}
 *
 * <p>The design intentionally splits the API into two layers:
 * <ul>
 *     <li>A <b>base-facing</b> method ({@link #handle(Color)} required by {@link TypeHandler}, which
 *         preserves substitutability and allows heterogeneous handlers to coexist in a single collection</li>
 *     <li>A <b>subtype-facing</b> method ({@link #handleColor(Color)} that provides strong typing
 *         and avoids casts in concrete implementations</li>
 * </ul>
 *
 * <p>This pattern addresses several key concerns:
 * <ul>
 *     <li><b>Generics Invariance:</b> allows {@code ColorHandler<BlueColor>} and {@code ColorHandler<RedColor>}
 *         to be treated uniformly</li>
 *     <li><b>Liskov Substitution:</b> callers interact only with the base {@code Color} contract and never depend
 *         on subtype knowledge</li>
 *     <li><b>Type Erasure:</b> {@link #supportedType()} acts as a runtime type token to enable safe casting and
 *         dispatch</li>
 * </ul>
 *
 * <p>This interface is <strong>not</strong> intended for production use. Its behavior is deliberately simplistic
 * and exists solely to support unit tests of the TypeHandler resolution and dispatch infrastructure.
 *
 * @param <COLOR> The specific {@link Color} subtype this handler supports.
 */
public interface ColorHandler<COLOR extends Color> extends TypeHandler<Color, String> {

    /**
     * Returns the concrete {@link Color} subtype supported by this handler
     *
     * <p>The returned class is used both for runtime handler resolution (via {@code supports(Object)} and for safe
     * casting inside {@link #handle(Color)}.
     *
     * @return the supported {@link Color} subtype
     */
    @Override
    @lombok.NonNull
    Class<COLOR> supportedType();

    /**
     * Handles a {@link Color} value of the specific subtype {@code COLOR}
     *
     * <p>Concrete implementations implement this method instead of {@link #handle(Color)} to retain strong typing
     * and avoid unchecked casts.
     *
     * @param color The color instance to handle. Guaranteed to be of type {@code COLOR} when invoked via the default
     *              {@link #handle(Color)} implementation
     * @return A string result used by tests to verify correct handler resolution
     */
    String handleColor(COLOR color);

    /**
     * Base-type-facing handler entry point required by {@link TypeHandler}.
     *
     * <p>This default implementation adapts the base {@link Color} value to the strongly-typed
     * {@link #handleColor(Color)} method using the runtime token provided by {@link #supportedType()}.
     *
     * <p>The cast performed here is safe <em>by contract</em>: callers are expected to invoke this method only after
     * a successful {@code #supports(color)} check or via a resolver such as {@code TypeHandlerList.handleOrThrow(...)}.
     *
     * @param color A {@link Color} value passed threw the base-type boundary
     * @return The result produced by {@link #handleColor(Color)}
     */
    @Override
    default String handle(@NonNull Color color) {
        // Safe because caller should have checked supports() first
        return handleColor(supportedType().cast(color));
    }

}
