package com.acme.demo.typehandlerdemo.handle.support;

import com.acme.demo.typehandlerdemo.handle.TypeHandler;
import org.jspecify.annotations.NonNull;

public interface ColorHandler<C extends Color> extends TypeHandler<Color, String> {

    @Override
    Class<C> supportedType();

    String handleColor(C color);

    @Override
    default String handle(@NonNull Color color) {
        // Safe because caller should have checked supports() first
        return handleColor(supportedType().cast(color));
    }

}
