package com.acme.demo.typehandlerdemo.handle;

import com.acme.demo.typehandlerdemo.handle.resolve.ResolutionStrategy;
import com.google.common.collect.ForwardingList;
import lombok.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Registry + delegating list for side-effect-only handlers.
 *
 * <p>Same resolution semantics as {@link TypeHandlerList}, but {@code handleOrThrow}
 * returns {@code void} and invokes {@link VoidTypeHandler#handle(Object)}.
 *
 * <h3>Construction</h3>
 * <p>Instances are constructed with:
 * <ul>
 *     <li><b>a list of handlers</b> - the available side-effect handlers</li>
 *     <li><b>a resolution strategy</b> - defining how the appropriate handler is selected
 *         for a given runtime value</li>
 * </ul>
 */
public abstract class VoidTypeHandlerList<TYPE, HANDLER extends VoidTypeHandler<? extends TYPE>>
        extends ForwardingList<HANDLER>
        implements HandlerSummary {

    private static final Logger logger = LoggerFactory.getLogger(VoidTypeHandlerList.class);

    @NonNull
    protected final List<HANDLER> handlers;

    @NonNull
    protected final ResolutionStrategy resolutionStrategy;


    public VoidTypeHandlerList(@NonNull List<HANDLER> handlers, @NonNull ResolutionStrategy resolutionStrategy) {
        this.handlers = List.copyOf(handlers);
        this.resolutionStrategy = resolutionStrategy;
    }

    @NonNull
    @Override
    protected List<HANDLER> delegate() {
        return handlers;
    }

    @NonNull
    @Override
    public List<HANDLER> getHandlers() {
        return handlers;
    }

    /**
     * @param type the value to resolve a handler for (might be null)
     * @return the first matching handler, or null if none match
     */
    public HANDLER findFor(TYPE type) {
        return resolutionStrategy.resolve(handlers, type);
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
