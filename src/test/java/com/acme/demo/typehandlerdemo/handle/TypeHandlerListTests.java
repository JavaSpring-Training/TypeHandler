package com.acme.demo.typehandlerdemo.handle;

import com.acme.demo.typehandlerdemo.handle.support.*;
import lombok.val;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class TypeHandlerListTests {

    @Test
    public void testFindForResolvesCorrectHandler() {
        var list = new ColorHandlerList(List.of(
                new RedColorHandler(),
                new BlueColorHandler()
        ));

        var redHandler = list.findFor(new RedColor());
        assertThat(redHandler).isNotNull();
        assertThat(redHandler.supportedType()).isEqualTo(RedColor.class);

        var blueHandler = list.findFor(new BlueColor());
        assertThat(blueHandler).isNotNull();
        assertThat(blueHandler.supportedType()).isEqualTo(BlueColor.class);
    }

    @Test
    public void testFindForReturnsNullWhenNoMatch() {
        var list = new ColorHandlerList(List.of(new BlueColorHandler()));
        assertThat(list.findFor(new RedColor())).isNull();
    }

    @Test
    public void testFindForReturnsNullForEmptyHandlers() {
        var list = new ColorHandlerList(List.of());
        assertThat(list.findFor(new BlueColor())).isNull();
    }

    @Test
    public void testFindForReturnsNullForNullInput() {
        val list = new ColorHandlerList(List.of(
                new BlueColorHandler(),
                new RedColorHandler()
        ));
        assertThat(list.findFor(null)).isNull();
    }

    @Test
    public void testFirstMatchWins() {
        val blue = new BlueColor();

        // Base first: base wins
        val list1 = new ColorHandlerList(List.of(
                new AnyColorHandler(),
                new BlueColorHandler()
        ));
        assertThat(Color.class)
                .isEqualTo(list1.findFor(blue).supportedType());

        // Specific first: specific wins
        val list2 = new ColorHandlerList(List.of(
                new BlueColorHandler(),
                new AnyColorHandler()
        ));
        assertThat(BlueColor.class)
                .isEqualTo(list2.findFor(blue).supportedType());
    }

    @Test
    public void testResolveThenHandleReturnsExpectedOutput() {
        val list = new ColorHandlerList(List.of(
                new BlueColorHandler(),
                new RedColorHandler()
        ));

        val color = new BlueColor();
        val handler = list.findFor(color);
        assertThat(handler).isNotNull();

        // We know supports is true by definition for findFor, so handle should succeed
        val out = handler.handle(color);
        assertThat("blue").isEqualTo(out);
    }

    @Test
    public void testWhenResolutionFailsThrowUnsupportedTypeException() {
        val list = new ColorHandlerList(List.of(
                new BlueColorHandler()
        ));
        val color = new RedColor();

        val handler = list.findFor(color);
        assertThat(handler).isNull();

        assertThatThrownBy(() -> {

        })
                .isInstanceOf(UnsupportedTypeException.class)
                .hasMessageContaining("");
    }

}
