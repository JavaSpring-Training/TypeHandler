package com.acme.demo.typehandlerdemo.handle.resolve;

import com.acme.demo.typehandlerdemo.handle.resolve.support.Candidate;
import com.acme.demo.typehandlerdemo.handle.support.BlueColor;
import com.acme.demo.typehandlerdemo.handle.support.Color;
import com.acme.demo.typehandlerdemo.handle.support.PrimaryColor;
import com.acme.demo.typehandlerdemo.handle.support.RedColor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Unit tests for {@link FirstMatchResolutionStrategy}.
 *
 * <p>These tests verify the behavior of the "first match wins" resolution policy, where handlers
 * are evaluated in the order provided and the first compatible handler is selected.
 *
 * <p>The purpose of these tests is to lock in the following contract:
 * <ul>
 *     <li>Resolution is <b>order-dependent</b></li>
 *     <li>Resolution is <b>deterministic</b> given a stable candidate order</li>
 *     <li>Resolution stops at the first compatible handler</li>
 *     <li>{@code null} is returned when no handler matches or the value is {@code null}</li>
 * </ul>
 *
 * <p>These tests intentionally do <b>not</b> verify handler execution behavior, error handling, or
 * orchestration logic. Those concerns are covered by {@code TypeHandlerList} and related tests.
 */
public class FirstMatchResolutionStrategyTests {

    private final ResolutionStrategy strategy = new FirstMatchResolutionStrategy();


    @Test
    @DisplayName("GIVEN null value WHEN resolve THEN returns null")
    void givenNullValue_whenResolve_thenReturnsNull() {
        Candidate<Color> anyColor = new Candidate<>(Color.class);
        assertNull(strategy.resolve(List.of(anyColor), null));
    }

    @Test
    @DisplayName("GIVEN no compatible handlers WHEN resolve THEN returns null")
    void givenNoCompatibleHandlers_whenResolve_thenReturnsNull() {
        Candidate<Color> supportsRed = new Candidate<>(RedColor.class);
        assertNull(strategy.resolve(List.of(supportsRed), new BlueColor()));
    }

    @Test
    @DisplayName("GIVEN multiple compatible handlers WHEN resolve THEN first match wins (order dependent)")
    void givenMultipleCompatibleHandlers_whenResolve_thenFirstMatchWins() {
        Candidate<Color> base = new Candidate<>(Color.class);
        Candidate<Color> primary = new Candidate<>(PrimaryColor.class);
        Candidate<Color> blue = new Candidate<>(BlueColor.class);

        // All three match BlueColor at runtime; first in list should win
        assertSame(base, strategy.resolve(List.of(base, primary, blue), new BlueColor()));
        assertSame(primary, strategy.resolve(List.of(primary, base, blue), new BlueColor()));
        assertSame(blue, strategy.resolve(List.of(blue, base, primary), new BlueColor()));
    }

}
