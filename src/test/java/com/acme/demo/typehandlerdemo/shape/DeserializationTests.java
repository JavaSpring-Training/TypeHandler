package com.acme.demo.typehandlerdemo.shape;

import lombok.val;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;


public class DeserializationTests {

    @Test
    public void test() {
        val json = "{\"type\": \"square\", \"name\": \"square\"}";
        val color = new ObjectMapper()
                .readerFor(Shape.class)
                .readValue(json);

        assertThat(color.getClass()).isEqualTo(SquareShape.class);
    }

}
