package com.acme.demo.typehandlerdemo.handle;

import com.google.common.collect.ForwardingList;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Registry + delegating list for side-effect-only handlers.
 *
 * <p>Same resolution semantics as {@link TypeHandlerList}, but {@code handleOrThrow}
 * returns {@code void} and invokes {@link VoidTypeHandler#handle(Object)}.
 */
@NoArgsConstructor
@RequiredArgsConstructor
public abstract class VoidTypeHandlerList<TYPE, HANDLER extends VoidTypeHandler<? extends TYPE>> extends ForwardingList<HANDLER> {

    private static final Logger logger = LoggerFactory.getLogger(VoidTypeHandlerList.class);

    @NonNull
    protected List<HANDLER> handlers;


    @NonNull
    @Override
    protected List<HANDLER> delegate() {
        return handlers;
    }

    /**
     * @param value the value to resolve a handler for (may be null)
     * @return the first matching handler, or null if none match
     */
    public HANDLER findFor(TYPE value) {
        val handler = handlers.stream()
                .filter(h -> h.supports(value))
                .findFirst()
                .orElse(null);

        if (handler == null) {
            logger.error("Could not resolve handler for {}", value);
        }

        return handler;
    }

    /**
     * Resolves and invokes a handler for the provided value, or throws a
     * {@link UnsupportedTypeException} if no compatible handler exists.
     *
     * @param value the value to be handled (null is treated as unsupported)
     * @throws UnsupportedTypeException if no handler supports {@code value}'s runtime type
     */
    public void handleOrThrow(TYPE value) {
        if (value == null) {
            throw new UnsupportedTypeException(null, Object.class, null);
        }

        HANDLER handler = findFor(value);
        if (handler == null) {
            throw new UnsupportedTypeException(null, value.getClass(), null);
        }

        if (!handler.supports(value)) {
            throw new UnsupportedTypeException(value, handler.supportedType(), handler);
        }

        @SuppressWarnings("unchecked")
        VoidTypeHandler<TYPE> baseHandler = (VoidTypeHandler<TYPE>) handler;

        baseHandler.handle(value);
    }

}
