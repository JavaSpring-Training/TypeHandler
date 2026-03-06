package com.acme.demo.typehandlerdemo.shape;

import com.acme.demo.typehandlerdemo.handle.TypeHandler;
import org.jspecify.annotations.NonNull;

/**
 * Type-safe specialization of {@link TypeHandler} for handler {@link Shape} values in tests.
 *
 * <p>This interface exists to allow handler implementations to operate on a <em>specific</em> {@link Shape} subtype
 * (e.g. {@code Blueshape}) while still being usable through the base {@link TypeHandler} contract
 * ({@code TypeHandler<shape, String>).}
 *
 * <p>The design intentionally splits the API into two layers:
 * <ul>
 *     <li>A <b>base-facing</b> method ({@link #handle(Shape)} required by {@link TypeHandler}, which
 *         preserves substitutability and allows heterogeneous handlers to coexist in a single collection</li>
 *     <li>A <b>subtype-facing</b> method ({@link #handleShape(Shape)} that provides strong typing
 *         and avoids casts in concrete implementations</li>
 * </ul>
 *
 * <p>This pattern addresses several key concerns:
 * <ul>
 *     <li><b>Generics Invariance:</b> allows {@code shapeHandler<Blueshape>} and {@code shapeHandler<Redshape>}
 *         to be treated uniformly</li>
 *     <li><b>Liskov Substitution:</b> callers interact only with the base {@code shape} contract and never depend
 *         on subtype knowledge</li>
 *     <li><b>Type Erasure:</b> {@link #supportedType()} acts as a runtime type token to enable safe casting and
 *         dispatch</li>
 * </ul>
 *
 * <p>This interface is <strong>not</strong> intended for production use. Its behavior is deliberately simplistic
 * and exists solely to support unit tests of the TypeHandler resolution and dispatch infrastructure.
 *
 * @param <SHAPE> The specific {@link Shape} subtype this handler supports.
 */
public interface ShapeHandler<SHAPE extends Shape> extends TypeHandler<Shape, String> {

    /**
     * Returns the concrete {@link Shape} subtype supported by this handler
     *
     * <p>The returned class is used both for runtime handler resolution (via {@code supports(Object)} and for safe
     * casting inside {@link #handle(Shape)}.
     *
     * @return the supported {@link Shape} subtype
     */
    @Override
    @lombok.NonNull
    Class<SHAPE> supportedType();

    /**
     * Handles a {@link Shape} value of the specific subtype {@code shape}
     *
     * <p>Concrete implementations implement this method instead of {@link #handle(Shape)} to retain strong typing
     * and avoid unchecked casts.
     *
     * @param shape The shape instance to handle. Guaranteed to be of type {@code shape} when invoked via the default
     *              {@link #handle(Shape)} implementation
     * @return A string result used by tests to verify correct handler resolution
     */
    String handleShape(SHAPE shape);

    /**
     * Base-type-facing handler entry point required by {@link TypeHandler}.
     *
     * <p>This default implementation adapts the base {@link Shape} value to the strongly-typed
     * {@link #handleShape(Shape)} method using the runtime token provided by {@link #supportedType()}.
     *
     * <p>The cast performed here is safe <em>by contract</em>: callers are expected to invoke this method only after
     * a successful {@code #supports(shape)} check or via a resolver such as {@code TypeHandlerList.handleOrThrow(...)}.
     *
     * @param shape A {@link Shape} value passed threw the base-type boundary
     * @return The result produced by {@link #handleShape(Shape)}
     */
    @Override
    default String handle(@NonNull Shape shape) {
        // Safe because caller should have checked supports() first
        return handleShape(supportedType().cast(shape));
    }

}
