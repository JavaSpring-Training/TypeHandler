package com.acme.demo.typehandlerdemo.handle.support;

import org.jspecify.annotations.NonNull;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Test-only {@link ColorHandler} implementation that handles the {@link BlueColor} subtype.
 *
 * <p>This handler is deliberately specific: by advertising {@code BlueColor.class} as its supported type, it is
 * intended to match only {@link BlueColor} instances and not other {@link Color} subtypes.
 *
 * <p>Primary testing purposes:
 * <ul>
 *     <li>Verity that subtype-specific handlers are selected over base-type (fallback) handlers when both are present</li>
 *     <li>Exercise "first match wins" and ordering semantics in {@code TypeHandlerList}</li>
 *     <li>confirm correct delegation of strongly-typed values to handler implementations</li>
 * </ul>
 *
 * <p>The {@link #handleColor(BlueColor)} implementation sipmly delegates to {@link BlueColor#name()} to provide
 * predictable, easily asserted output for tests.
 *
 * <p>This class is <strong>not</strong> intended for production use. Its behavior is deliberately simplistic
 * and exists solely to support unit tests of the TypeHandler resolution and dispatch infrastructure.
 */
@Order(0)
@Component
public class BlueColorHandler implements ColorHandler<BlueColor> {

    @Override
    public @NonNull Class<BlueColor> supportedType() {
        return BlueColor.class;
    }

    @Override
    public String handleColor(BlueColor color) {
        return color.name();
    }

}
