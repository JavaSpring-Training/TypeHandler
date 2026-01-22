package com.acme.demo.typehandlerdemo.handle.support;

import org.springframework.stereotype.Component;

@Component
public class BlueColorHandler implements ColorHandler<BlueColor> {

    @Override
    public Class<BlueColor> supportedType() {
        return BlueColor.class;
    }

    @Override
    public String handleColor(BlueColor color) {
        return "Blue color handler: The color is: " + color.name() + "; makes me calm";
    }

}
