package com.acme.demo.typehandlerdemo.handle;

import com.acme.demo.typehandlerdemo.handle.support.*;
import lombok.val;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class TypeHandlerTests {

    private static final Logger logger = LoggerFactory.getLogger(TypeHandlerTests.class);


    @Test
    public void testSupportsExactType() {
        var handler = new BlueColorHandler();
        assertThat(handler.supports(new BlueColor())).isTrue();
        assertThat(handler.supports(new RedColor())).isFalse();
    }

    @Test
    public void testSupportsSubClassOfSupportedType() {

    }

    @Test
    public void testUnsupportedType() {
        var handler = new BlueColorHandler();
        assertThat(handler.supports("not a color")).isFalse();
        assertThat(handler.supports(123)).isFalse();
    }

    @Test
    public void testNullBehavior() {
        var handler = new BlueColorHandler();
        assertThat(handler.supports(null)).isFalse();
    }




//    @Test
//    public void testTypeHandlerConcrete() {
//        val handler = new BlueColorHandler();
//
//        assertThat(handler.supportedType())
//                .describedAs("Blue handler should correctly identify the Blue Color as it's supported type.")
//                .isEqualTo(BlueColor.class);
//
//        assertThat(handler.supports(new BlueColor()))
//                .describedAs("The abstracted supports() method should support the type identified by supportedType()")
//                .isTrue();
//    }
//
//    @Test
//
//    public void testHandlerList() {
//        val handlers = new ColorHandlerList(List.of(
//                new RedColorHandler()
//                , new BlueColorHandler()
//        ));
//
//        val red = new RedColor();
//        val blue = new BlueColor();
//
//        val redHandler = handlers.findFor(red);
//        if (redHandler != null) System.out.println(redHandler.handle(red));
//
//        val blueHandler = handlers.findFor(blue);
//        if (blueHandler != null) System.out.println(blueHandler.handle(blue));
//
//        assertThat(redHandler).isInstanceOf(RedColorHandler.class);
//        assertThat(blueHandler).isInstanceOf(BlueColorHandler.class);
//
//        return;
//
//    }


}
