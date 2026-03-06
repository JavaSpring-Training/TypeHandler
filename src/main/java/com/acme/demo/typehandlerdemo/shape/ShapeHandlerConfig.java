package com.acme.demo.typehandlerdemo.shape;

import com.acme.demo.typehandlerdemo.handle.resolve.ResolutionStrategyList;
import lombok.val;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class ShapeHandlerConfig {

    @Bean
    public ShapeHandlerList shapeHandlerList(List<ShapeHandler<? extends Shape>> handlers, ResolutionProperties config,
                                             ResolutionStrategyList strategies) throws Exception {
        val strategy = strategies.getOrThrow(config.resolutionStrategy);
        return new ShapeHandlerList(handlers, strategy);
    }

}
