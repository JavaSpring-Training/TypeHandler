package com.acme.demo.typehandlerdemo.handle.resolve;

import com.acme.demo.typehandlerdemo.handle.resolve.support.StubStrategy;
import lombok.val;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * These tests assume:
 *
 * <ul>
 *     <li>ResolutionStrategyList wraps an injected {@code List<ResolutionStrategy>} with {@code List.copyOf}</li>
 *     <li>delegate() returns the wrapped list</li>
 *     <li>{@code findByName(String)} exists and uses String equality (equals), not ==</li>
 *     <li>(optional)</li>
 * </ul>
 */
public class ResolutionStrategyListTests {

    @Test
    @DisplayName("GIVEN a strategy name, WHEN a matching strategy exists, THEN findByName returns the same instane")
    void findByName_returnsMatchingStrategyInstance() {
        val first = new StubStrategy("first-match");
        val most = new StubStrategy("most-specific");

        val list = new ResolutionStrategyList(List.of(first, most));

        assertSame(first, list.findByName("first-match"));
        assertSame(most, list.findByName("most-specific"));
    }

    @Test
    @DisplayName("GIVEN an unknown strategy name, WHEN findByName is called, THEN it returns null")
    void findByName_returnsNullWhenMissing() {
        val list = new ResolutionStrategyList(
                List.of(new StubStrategy("first-match"))
        );

        assertNull(list.findByName("does-not-exist"));
    }

    @Test
    @DisplayName("GIVEN a null strategy name, WHEN findByName is called, THEN it returns null")
    void findByName_returnsNullForNullInput() {
        val list = new ResolutionStrategyList(
                List.of(new StubStrategy("first-match"))
        );

        assertNull(list.findByName(null));
    }

}
