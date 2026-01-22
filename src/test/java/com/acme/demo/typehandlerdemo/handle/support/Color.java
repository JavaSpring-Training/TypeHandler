package com.acme.demo.typehandlerdemo.handle.support;

/**
 * Minimal domain abstraction representing a color, used exclusively for testing
 * type-based handler resolution.
 *
 * <p>This interface intentionally contains only the smallest amount of behavior necessary to distinguish
 * concrete color subtypes at runtime. ITs primary role is to act as the <em>base type</em> in
 * {@code TypeHandler} and {@code ColorHandler} tests.
 *
 * <p>By keeping this interface simple, tests can focus on verifying handler selection, ordering, and dispatch
 * semantics rather than domain complexity.
 *
 * <p>Typical testing scenarios include:
 * <ul>
 *     <li>Using {@code Color.class} as a fallback supported type for base handlers</li>
 *     <li>Introducing concrete subtypes (e.g. {@code BlueColor}, {@code RedColor}) to validate subtype-specific
 *         resolution</li>
 *     <li>Ensuring correct behavior of "first match wins" and Open/Closed extension via new handlers</li>
 * </ul>
 *
 * <p>This interface is <strong>not</strong> intended for production use. Its behavior is deliberately simplistic
 * and exists solely to support unit tests of the TypeHandler resolution and dispatch infrastructure.
 */
public interface Color {

    public String name();

}
