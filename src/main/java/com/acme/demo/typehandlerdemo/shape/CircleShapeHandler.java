package com.acme.demo.typehandlerdemo.shape;

import org.jspecify.annotations.NonNull;

/**
 * Test-only {@link ShapeHandler} implementation that handles the {@link CircleShape} subtype.
 *
 * <p>This handler is deliberately specific: by advertising {@code CircleShape.class} as its supported type, it is
 * intended to match only {@link CircleShape} instances and not other {@link Shape} subtypes.
 *
 * <p>Primary testing purposes:
 * <ul>
 *     <li>Verity that subtype-specific handlers are selected over base-type (fallback) handlers when both are present</li>
 *     <li>Exercise "first match wins" and ordering semantics in {@code TypeHandlerList}</li>
 *     <li>confirm correct delegation of strongly-typed values to handler implementations</li>
 * </ul>
 *
 * <p>The {@link #handleShape(CircleShape)} implementation simply delegates to {@link CircleShape#name()} to provide
 * predictable, easily asserted output for tests.
 *
 * <p>This class is <strong>not</strong> intended for production use. Its behavior is deliberately simplistic
 * and exists solely to support unit tests of the TypeHandler resolution and dispatch infrastructure.
 */
public class CircleShapeHandler implements ShapeHandler<CircleShape> {

    @Override
    public @NonNull Class<CircleShape> supportedType() {
        return CircleShape.class;
    }

    @Override
    public String handleShape(CircleShape shape) {
        return shape.name();
    }

}
