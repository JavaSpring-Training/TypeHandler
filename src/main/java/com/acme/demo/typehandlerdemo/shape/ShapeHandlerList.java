package com.acme.demo.typehandlerdemo.shape;


import com.acme.demo.typehandlerdemo.handle.TypeHandlerList;
import com.acme.demo.typehandlerdemo.handle.resolve.ResolutionStrategy;

import java.util.List;

/**
 * Test-focused {@link TypeHandlerList} specialization for resolving and invoking
 * {@link ShapeHandler} implementations.
 *
 * <p>This class provides a strongly named, domain-specific wrapper around a heterogeneous collection
 * of subtype handlers such as {@code ShapeHandler<SquareShape>} and {@code ShapeHandler<CircleShape>}.
 *
 * <p>Key responsibilities:
 * <ul>
 *     <li>Accept a {@link List} of {@link ShapeHandler} instances</li>
 *     <li>Expose the resolution and dispatch behavior implemented by {@link TypeHandlerList}
 *         (e.g. {@code findFor(...)} / {@code handleOrThrow(...)}</li>
 *     <li>Provide a single, stable entry point for callers and tests so they do not need to depend
 *         on raw handler lists or resolution rules directly.</li>
 * </ul>
 *
 * <p>The {@code ShapeHandler<? extends Shape>} generic parameter is intentional: it allows handlers for specific
 * {@link Shape} subtypes to coexist in one list while still preserving a base-type-facing contract through
 * {@link com.acme.demo.typehandlerdemo.handle.TypeHandler}.
 *
 * <p>This class is intended for use in unit and integration tests to verify:
 * <ul>
 *     <li>Subtype-specific resolution</li>
 *     <li>Fallback behavior when only a base handler is present</li>
 *     <li>Ordering/precedence semantics ("first match wins")</li>
 * </ul>
 *
 * <p>This class is <strong>not</strong> intended for production use. Its behavior is deliberately simplistic
 * and exists solely to support unit tests of the TypeHandler resolution and dispatch infrastructure.
 */
public class ShapeHandlerList extends TypeHandlerList<Shape, String, ShapeHandler<? extends Shape>> {

    /**
     * Constructs a new handler list backed by the provided handlers.
     *
     * <p>In a Spring Boot context, this constructor is commonly used for constructor injection of all
     * {@link ShapeHandler} beans, enabling Open/Closed extensibility: adding a new handler bean automatically extends
     * behavior without modifying this class.
     *
     * <p>Note that we perform a defensive copy of the provided list to prevent further direct access to ther
     * underlying collection.
     *
     * @param handlers The available {@link ShapeHandler} implementations. This list order determines precedence when
     *                 multiple handlers match
     */
    public ShapeHandlerList(List<ShapeHandler<? extends Shape>> handlers, ResolutionStrategy resolutionStrategy) {
        super(List.copyOf(handlers), resolutionStrategy);
    }

}
