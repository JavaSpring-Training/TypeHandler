package com.acme.demo.typehandlerdemo.handle.support;


import com.acme.demo.typehandlerdemo.handle.TypeHandler;

public class AnyColorHandler implements ColorHandler<Color> {

    @Override public Class<Color> supportedType() {
        return Color.class;
    }

    @Override public String handleColor(Color value) {
        return "any";
    }

}
