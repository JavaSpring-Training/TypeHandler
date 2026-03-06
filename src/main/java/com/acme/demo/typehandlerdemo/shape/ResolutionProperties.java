package com.acme.demo.typehandlerdemo.shape;

import com.acme.demo.typehandlerdemo.handle.resolve.ResolutionStrategy;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties controlling shape handler resolution behavior.
 *
 * <p>This class represents externally configurable settings that determine which
 * {@link ResolutionStrategy} is active at runtime for ShapeHandler resolution.
 *
 * <p>Typically bound from application configuration.
 *
 * <p>The value must correspond to the logical name returned by {@link ResolutionStrategy#getName()}
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.shape")
public class ResolutionProperties {

    /**
     * The logical name of the resolution strategy to utilize.
     *
     * <p>IF unset or invalid, fallback behavior should be defined by the auto-configuration layer.
     */
    public String resolutionStrategy;

}
