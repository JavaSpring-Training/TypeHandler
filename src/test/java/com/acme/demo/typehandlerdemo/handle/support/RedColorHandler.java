package com.acme.demo.typehandlerdemo.handle.support;

import org.jspecify.annotations.NonNull;

/**
 * Test-only {@link ColorHandler} implementation that handles the {@link RedColor} subtype.
 *
 * <p>This handler is deliberately specific: by advertising {@code RedColor.class} as its supported type, it is
 * intended to match only {@link RedColor} instances and not other {@link Color} subtypes.
 *
 * <p>Primary testing purposes:
 * <ul>
 *     <li>Verity that subtype-specific handlers are selected over base-type (fallback) handlers when both are present</li>
 *     <li>Exercise "first match wins" and ordering semantics in {@code TypeHandlerList}</li>
 *     <li>confirm correct delegation of strongly-typed values to handler implementations</li>
 * </ul>
 *
 * <p>The {@link #handleColor(RedColor)} implementation sipmly delegates to {@link RedColor#name()} to provide
 * predictable, easily asserted output for tests.
 *
 * <p>This class is <strong>not</strong> intended for production use. Its behavior is deliberately simplistic
 * and exists solely to support unit tests of the TypeHandler resolution and dispatch infrastructure.
 */
public class RedColorHandler implements ColorHandler<RedColor> {

    @Override
    public @NonNull Class<RedColor> supportedType() {
        return RedColor.class;
    }

    @Override
    public String handleColor(RedColor color) {
        return color.name();
    }

}
