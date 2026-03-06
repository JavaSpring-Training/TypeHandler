package com.acme.demo.typehandlerdemo.handle;

import com.acme.demo.typehandlerdemo.handle.resolve.FirstMatchResolutionStrategy;
import com.acme.demo.typehandlerdemo.handle.support.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Demonstrates Spring Boot "bean automation":
 * - Spring discovers all handler beans
 * - Injects them as List<...>
 * - Resolver/list class stays close to modification (OCP)
 * - Ordering can be controlled with @Order
 */
@SpringBootTest(classes = SpringBootHandlerWiringTests.TestApp.class)
public class SpringBootHandlerWiringTests {

    // Resolver under test (wired by Spring)
    @Autowired
    private ColorHandlerList colorHandlers;

    // Also verify the raw injected list to assert discovery/order directly
    @Autowired
    private List<TypeHandler<? extends Color, String>> injectedHandlers;


    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EnableConfigurationProperties
    @ComponentScan
    static class TestApp {
        @Bean
        ColorHandlerList colorHandlers(List<ColorHandler<? extends Color>> handlers) {
            return new ColorHandlerList(handlers, new FirstMatchResolutionStrategy());
        }
    }

    @Test
    @DisplayName("Given Spring context, WHEHN handler beans are discovered, THEN they are injected as a list")
    void testSpringDiscoversAllHandlerBeansAndInjectsAsList() {
        assertThat(injectedHandlers).isNotNull();
        assertThat(injectedHandlers.size()).isEqualTo(2);

        assertThat(injectedHandlers.stream().anyMatch(h -> h.getClass() == AnyColorHandler.class)).isTrue();
        assertThat(injectedHandlers.stream().anyMatch(h -> h.getClass() == BlueColorHandler.class)).isTrue();
    }

    @Test
    @DisplayName("GIVEN ordered handlers, WHEN multiple handlers match, THEN the highest-precedence handler wins")
    void testOrderControlsPrecedenceFirstMatchWins() {
        // Both handlers support Blue
        // BlueHandler must win because it has higher precedence (@Order(0)).
        assertThat("blue").isEqualTo(colorHandlers.handleOrThrow(new BlueColor()));
    }

    @Test
    @DisplayName("GIVEN no matching specific handler, WHEN a request is handled, THEN the base handler is selected")
    void testBaseHandlerIsUsedWhenNoSpecificHandlerExists() {
        // No Red-specific handler bean exists in this context.
        // AnyColorHandler should be selected.
        assertThat("any").isEqualTo(colorHandlers.handleOrThrow(new RedColor()));
    }

}
