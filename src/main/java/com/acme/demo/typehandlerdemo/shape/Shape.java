package com.acme.demo.typehandlerdemo.shape;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * Minimal domain abstraction representing a Shape, used exclusively for testing
 * type-based handler resolution.
 *
 * <p>This interface intentionally contains only the smallest amount of behavior necessary to distinguish
 * concrete Shape subtypes at runtime. ITs primary role is to act as the <em>base type</em> in
 * {@code TypeHandler} and {@code ShapeHandler} tests.
 *
 * <p>By keeping this interface simple, tests can focus on verifying handler selection, ordering, and dispatch
 * semantics rather than domain complexity.
 *
 * <p>Typical testing scenarios include:
 * <ul>
 *     <li>Using {@code Shape.class} as a fallback supported type for base handlers</li>
 *     <li>Introducing concrete subtypes (e.g. {@code SquareShape}, {@code CircleShape}) to validate subtype-specific
 *         resolution</li>
 *     <li>Ensuring correct behavior of "first match wins" and Open/Closed extension via new handlers</li>
 * </ul>
 *
 * <p>This interface is <strong>not</strong> intended for production use. Its behavior is deliberately simplistic
 * and exists solely to support unit tests of the TypeHandler resolution and dispatch infrastructure.
 */
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = SquareShape.class, name = "square"),
        @JsonSubTypes.Type(value = CircleShape.class, name = "circle")
})
public interface Shape {

    public String name();

}
