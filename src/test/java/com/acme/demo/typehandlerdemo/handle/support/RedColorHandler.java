package com.acme.demo.typehandlerdemo.handle.support;

import org.springframework.stereotype.Component;

@Component
public class RedColorHandler implements ColorHandler<RedColor> {

    @Override
    public Class<RedColor> supportedType() {
        return RedColor.class;
    }

    @Override
    public String handleColor(RedColor color) {
        return "Red color handler: The color is " + color.name() + "; makes me angry";
    }

}
