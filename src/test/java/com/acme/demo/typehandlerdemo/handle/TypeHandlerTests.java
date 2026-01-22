package com.acme.demo.typehandlerdemo.handle;

import com.acme.demo.typehandlerdemo.handle.support.*;
import lombok.val;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class TypeHandlerTests {

    private static final Logger logger = LoggerFactory.getLogger(TypeHandlerTests.class);


    @Test
    @DisplayName("GIVEN an exact type match, WHNE supports is called, THEN the handler returns true")
    public void testSupportsExactType() {
        var handler = new BlueColorHandler();
        assertThat(handler.supports(new BlueColor())).isTrue();
        assertThat(handler.supports(new RedColor())).isFalse();
    }

    @Test
    @DisplayName("GIVEN a subtype of the supported type, WHEN supports is called, THEN the handler returns true")
    public void testSupportsSubClassOfSupportedType() {

    }

    @Test
    @DisplayName("GIVEN a type outside the supported hierarchy, WHEN supports is called, THEN the handler returns false")
    public void testUnsupportedType() {
        var handler = new BlueColorHandler();
        assertThat(handler.supports("not a color")).isFalse();
        assertThat(handler.supports(123)).isFalse();
    }

    @Test
    @DisplayName("GIVEN a null input, WHEN supports is called, THEN it returns false")
    public void testNullBehavior() {
        var handler = new BlueColorHandler();
        assertThat(handler.supports(null)).isFalse();
    }

}
