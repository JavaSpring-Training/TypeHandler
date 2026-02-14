package com.acme.demo.typehandlerdemo.handle.support;

import lombok.NonNull;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Test-only {@link ColorHandler} implementation that acts as a <em>catch-all</em> handler
 * for the base {@link Color} type.
 *
 * <p>This handler is intentionally broad: by advertising {@code Color.class} as its supported type, it will match
 * <strong>any</strong> {@link Color} instance (including all subtypes). As a result, it serves as a deterministic
 * fallback in unit tests where no more specific handler (e.g. {@code ColorHandler<RedColor>} or
 * {@code ColorHandler<BlueColor>} is present.
 *
 * <p>Primary testing purposes:
 * <ul>
 *     <li>Verify that handler resolution falls back to a base-type handler when no subtype-specific handler
 *          exists.</li>
 *     <li>Assert "first match wins" and ordering semantics when combined with more specific handlers.</li>
 *     <li>Provide a predictable, non-null handler for tests that require a default resolution path.</li>
 * </ul>
 *
 * <p>This class is <strong>not</strong> intended for production use. Its behavior is deliberately simplistic
 * and exists solely to support unit tests of the TypeHandler resolution and dispatch infrastructure.
 */
@Order(1)
@Component
public class AnyColorHandler implements ColorHandler<Color> {

    @Override
    public @NonNull Class<Color> supportedType() {
        return Color.class;
    }

    @Override
    public String handleColor(Color value) {
        return "any";
    }

}
