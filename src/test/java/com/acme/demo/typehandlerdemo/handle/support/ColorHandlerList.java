package com.acme.demo.typehandlerdemo.handle.support;


import com.acme.demo.typehandlerdemo.handle.TypeHandlerList;

import java.util.List;


public class ColorHandlerList extends TypeHandlerList<Color, String, ColorHandler<? extends Color>> {

    public ColorHandlerList(List<ColorHandler<? extends Color>> handlers) {
        super(handlers);
    }

}
