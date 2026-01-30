package com.acme.demo.typehandlerdemo.handle;

import com.acme.demo.typehandlerdemo.handle.resolve.FirstMatchResolutionStrategy;
import com.acme.demo.typehandlerdemo.handle.support.*;
import lombok.val;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class TypeHandlerListTests {

    @Test
    @DisplayName("GIVEN multiple handlers, WHEN findFor is called, THEN the correct handler is resolved")
    public void testFindForResolvesCorrectHandler() {
        var list = new ColorHandlerList(List.of(
                new RedColorHandler(),
                new BlueColorHandler()
        ), new FirstMatchResolutionStrategy());

        var redHandler = list.findFor(new RedColor());
        assertThat(redHandler).isNotNull();
        assertThat(redHandler.supportedType()).isEqualTo(RedColor.class);

        var blueHandler = list.findFor(new BlueColor());
        assertThat(blueHandler).isNotNull();
        assertThat(blueHandler.supportedType()).isEqualTo(BlueColor.class);
    }

    @Test
    @DisplayName("GIVEN no matching handler exists, WHEN findFor is called, THEN it returns null")
    public void testFindForReturnsNullWhenNoMatch() {
        var list = new ColorHandlerList(List.of(new BlueColorHandler()), new FirstMatchResolutionStrategy());
        assertThat(list.findFor(new RedColor())).isNull();
    }

    @Test
    @DisplayName("GIVEN no handlers are registered, WHEN findFor is called, THEN it returns null")
    public void testFindForReturnsNullForEmptyHandlers() {
        var list = new ColorHandlerList(List.of(), new FirstMatchResolutionStrategy());
        assertThat(list.findFor(new BlueColor())).isNull();
    }

    @Test
    @DisplayName("GIVEN a null input, WHEN findFor is called, THEN it returns null")
    public void testFindForReturnsNullForNullInput() {
        val list = new ColorHandlerList(List.of(
                new BlueColorHandler(),
                new RedColorHandler()
        ), new FirstMatchResolutionStrategy());
        assertThat(list.findFor(null)).isNull();
    }

    @Test
    @DisplayName("GIVEN multiple matching handlers, WHEN resolution occurs, THEN the first match wins")
    public void testFirstMatchWins() {
        val blue = new BlueColor();

        // Base first: base wins
        val list1 = new ColorHandlerList(List.of(
                new AnyColorHandler(),
                new BlueColorHandler()
        ), new FirstMatchResolutionStrategy());
        assertThat(Color.class)
                .isEqualTo(list1.findFor(blue).supportedType());

        // Specific first: specific wins
        val list2 = new ColorHandlerList(List.of(
                new BlueColorHandler(),
                new AnyColorHandler()
        ), new FirstMatchResolutionStrategy());
        assertThat(BlueColor.class)
                .isEqualTo(list2.findFor(blue).supportedType());
    }

    @Test
    @DisplayName("GIVEN a resolvable handler, WHEN resolveThenHandle is called, THEN the expected output is returned")
    public void testResolveThenHandleReturnsExpectedOutput() {
        val list = new ColorHandlerList(List.of(
                new BlueColorHandler(),
                new RedColorHandler()
        ), new FirstMatchResolutionStrategy());

        val color = new BlueColor();
        val handler = list.findFor(color);
        assertThat(handler).isNotNull();

        // We know supports is true by definition for findFor, so handle should succeed
        val out = handler.handle(color);
        assertThat("blue").isEqualTo(out);
    }

    @Test
    @DisplayName("GIVEN no handler can resolve the input, WHEN resolution is attempted, THEN an UnsupportedTypeException is thrown")
    public void testWhenResolutionFailsThrowUnsupportedTypeException() {
        val list = new ColorHandlerList(List.of(
                new BlueColorHandler()
        ), new FirstMatchResolutionStrategy());

        assertThatThrownBy(() -> {
            list.handleOrThrow(new RedColor());
        })
                .isInstanceOf(UnsupportedTypeException.class)
                .hasMessageContaining("");
    }

}
