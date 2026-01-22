package com.acme.demo.typehandlerdemo.handle.support;


public class RedColorHandler implements ColorHandler<RedColor> {

    @Override
    public Class<RedColor> supportedType() {
        return RedColor.class;
    }

    @Override
    public String handleColor(RedColor color) {
        return color.name();
    }

}
