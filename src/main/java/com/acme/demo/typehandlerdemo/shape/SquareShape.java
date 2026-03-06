package com.acme.demo.typehandlerdemo.shape;

import com.fasterxml.jackson.annotation.JsonTypeName;

/**
 * Simple {@link Shape} implementation used exclusively for testing type-based handler resolution.
 *
 * <p>This class represents a concrete {@code Shape} subtype and is intentionally minimal. Its primary purpose is
 * to serve as a distinct runtime type when exercising {@code TypeHandler} and {@code ShapeHandler} resolution
 * logic in unit and integration tests.
 *
 * <p>Typical test scenarios include:
 * <ul>
 *     <li>Verifying that subtype-specific handlers (e.g. {@code ShapeHandler<BlueShape>}) are selected over
 *         base-type handlers</li>
 *     <li>Ensuring fallback behavior when no specific handler exists</li>
 *     <li>Validating ordering and precedence rules in handler lists</li>
 * </ul>
 *
 * <p>This class is <strong>not</strong> intended for production use. Its behavior is deliberately simplistic
 * and exists solely to support unit tests of the TypeHandler resolution and dispatch infrastructure.
 */
@JsonTypeName("blue")
public class SquareShape extends RectangleShape {

    @Override
    public String name() {
        return "square";
    }

}
