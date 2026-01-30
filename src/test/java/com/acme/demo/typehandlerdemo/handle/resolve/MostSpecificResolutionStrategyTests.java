package com.acme.demo.typehandlerdemo.handle.resolve;

import com.acme.demo.typehandlerdemo.handle.resolve.support.Candidate;
import com.acme.demo.typehandlerdemo.handle.support.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Unit tests for {@link MostSpecificResolutionStrategyTests}.
 *
 * <p>These tests verify the behavior of the "most specific wins" resolution policy, where the handler
 * whose supported type is closest to the runtime type of the value is selected.
 *
 * <p>The purpose of these tests is to lock in the following contract:
 * <ul>
 *     <li>More specific handlers are preferred over base-type handlers</li>
 *     <li>Exact type matches are preferred over supertypes</li>
 *     <li>List order does <b>not</b> affect resolution when specificity differs</li>
 *     <li>List order is used as a deterministic tie-breaker when specificity is equal</li>
 *     <li>{@code null} is returned when no handler matches or the value is {@code null}</li>
 * </ul>
 *
 * <p>These tests exercise both class and interface hierarchies to ensure correctness of the type-distance
 * calculation used during resolution.
 *
 * <p>As with other strategy tests, execution semantics and exception behavior are deliberately excluded
 * and are validated elsewhere.
 */
public class MostSpecificResolutionStrategyTests {

    private final ResolutionStrategy strategy = new MostSpecificResolutionStrategy();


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
    @DisplayName("GIVEN base and specific handlers WHEN value is subtype THEN most specific still wins (order independent)")
    void givenBaseAndSpecificHandlers_whenSubtypeValue_thenMostSpecificWins() {
        Candidate<Color> base = new Candidate<>(Color.class);
        Candidate<Color> primary = new Candidate<>(PrimaryColor.class);
        Candidate<Color> blue = new Candidate<>(BlueColor.class);

        // BlueColor matches all, but BlueColor.class is most specific
        assertSame(blue, strategy.resolve(List.of(base, primary, blue), new BlueColor()));
    }

    @Test
    @DisplayName("GIVEN list order where base appears first WHEN value is subtype THEN most specific wins")
    void givenBaseFirst_whenSubtypeValue_thenMostSpecificWins() {
        Candidate<Color> base = new Candidate<>(Color.class);
        Candidate<Color> blue = new Candidate<>(BlueColor.class);

        // Even though base is first, the most specific match should be selected
        assertSame(blue, strategy.resolve(List.of(base, blue), new BlueColor()));
    }

    @Test
    @DisplayName("GIVEN deeper subtype WHEN handler supports exact runtime type THEN exact match wins (distance 0)")
    void givenDeeperSubtype_whenHandlerExists_thenExactWins() {
        Candidate<Color> blue = new Candidate<>(BlueColor.class);
        Candidate<Color> specialBlue = new Candidate<>(SpecialBlueColor.class);

        // SpecialBlueColor is-a BlueColor; exact match should win
        assertSame(specialBlue, strategy.resolve(List.of(blue, specialBlue), new SpecialBlueColor()));
    }

    @Test
    @DisplayName("GIVEN two equally specific candidates WHEN resolve THEN tie breaks by list order (first wins)")
    void givenEqualSpecificity_whenResolve_thenFirstInListWinsTie() {
        Candidate<Color> blue1 = new Candidate<>(BlueColor.class);
        Candidate<Color> blue2 = new Candidate<>(BlueColor.class);

        assertSame(blue1, strategy.resolve(List.of(blue1, blue2), new BlueColor()));
        assertSame(blue2, strategy.resolve(List.of(blue2, blue1), new BlueColor()));
    }

    @Test
    @DisplayName("GIVEN interface hierarchy WHEN resolve THEN prefers closest interface over base type")
    void givenInterfaceHierarchy_whenResolve_thenClosestInterfaceBeatsBase() {
        Candidate<Color> base = new Candidate<>(Color.class);
        Candidate<Color> primary = new Candidate<>(PrimaryColor.class);

        // BlueColor implements PrimaryColor (which extends Color)
        // Most specific should choose PrimaryColor over Color
        assertSame(primary, strategy.resolve(List.of(base, primary), new BlueColor()));
    }
}
