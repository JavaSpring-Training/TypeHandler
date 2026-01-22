package com.acme.demo.typehandlerdemo.handle.support;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

public class BlueColorHandler implements ColorHandler<BlueColor> {

    @Override
    public Class<BlueColor> supportedType() {
        return BlueColor.class;
    }

    @Override
    public String handleColor(BlueColor color) {
        return color.name();
    }

}
