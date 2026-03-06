package com.acme.demo.typehandlerdemo.shape;

import org.jspecify.annotations.NonNull;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Test-only {@link ShapeHandler} implementation that handles the {@link SquareShape} subtype.
 *
 * <p>This handler is deliberately specific: by advertising {@code BlueShape.class} as its supported type, it is
 * intended to match only {@link SquareShape} instances and not other {@link Shape} subtypes.
 *
 * <p>Primary testing purposes:
 * <ul>
 *     <li>Verity that subtype-specific handlers are selected over base-type (fallback) handlers when both are present</li>
 *     <li>Exercise "first match wins" and ordering semantics in {@code TypeHandlerList}</li>
 *     <li>confirm correct delegation of strongly-typed values to handler implementations</li>
 * </ul>
 *
 * <p>The {@link #handleShape(SquareShape)} implementation simply delegates to {@link SquareShape#name()} to provide
 * predictable, easily asserted output for tests.
 *
 * <p>This class is <strong>not</strong> intended for production use. Its behavior is deliberately simplistic
 * and exists solely to support unit tests of the TypeHandler resolution and dispatch infrastructure.
 */
@Order(0)
@Component
public class SquareShapeHandler implements ShapeHandler<SquareShape> {

    @Override
    public @NonNull Class<SquareShape> supportedType() {
        return SquareShape.class;
    }

    @Override
    public String handleShape(SquareShape Shape) {
        return Shape.name();
    }

}
