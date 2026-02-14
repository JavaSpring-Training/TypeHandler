package com.acme.demo.typehandlerdemo.handle;

import com.acme.demo.typehandlerdemo.handle.resolve.ResolutionStrategy;
import com.google.common.collect.ForwardingList;
import com.google.gson.Gson;
import lombok.NonNull;
import lombok.val;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.stream.Collectors;

import static com.acme.demo.typehandlerdemo.handle.resolve.LogMessage.*;
import static com.acme.demo.typehandlerdemo.logging.Logger.*;

/**
 * Abstract registry and delegating collection for {@link TypeHandler} instances.
 *
 * <p>This class acts as a type-safe resolver for a heterogeneous set of subtype-specific handlers
 * (e.g. {@code ColorHandler<Red>}) that all operate on a common base type.
 *
 * <p>The design intentionally combines:
 * <ul>
 *     <li><b>Generics with bounded wildcards</b> to allow handlers for different subtypes to coexist in a single
 *          list</li>
 *     <li><b>Polymorphism</b> to defer behavior selection to runtime</li>
 *     <li><b>Open/Closed Principle</b> by allowing new handlers to be added without modifying resolution logic</li>
 *     <li><b>Liskov Substitution Principle</b> by interacting with handlers only through their stable
 *          {@code TypeHandler} contract</li>
 * </ul>
 *
 * <p>Extending {@link ForwardingList} allows this class to hehave like a {@link List} of handlers while centralizing
 * handling logic.
 *
 * <h3>Construction</h3>
 * <p>Instances are constructed with:
 * <ul>
 *     <li><b>a list of handlers</b> - treated as an immutable, ordered collection representing the available candidates
 *          for resolution</li>
 *     <li><b>a resolution strategy</b> - defining how a matching handler is selected (for example, "first match wins"
 *          or "most specific wins")</li>
 * </ul>
 *
 * <p>The handler list is expected to be defensively copied at construction time to prevent external mutation and to
 * preserve deterministic behavior.
 *
 * @param <TYPE>    The common base type handled by all registered handlers (e.g. {@code Color})
 * @param <OUTPUT>  The output type produced by the handlers
 * @param <HANDLER> The concrete handler type, which may support any subtype of {@code TYPE}.
 *                  The {@code ? extends TYPE} bound is critical to allowing subtype-specific handlers
 *                  (e.g. {@code TypeHandler<Red>} and {@code TypeHandler<Blue>}) to coexist in the same collection.
 */
public abstract class TypeHandlerList<TYPE, OUTPUT,
        HANDLER extends TypeHandler<? extends TYPE, OUTPUT>>
        extends ForwardingList<HANDLER>
        implements HandlerSummary {

    private static final Logger logger = LoggerFactory.getLogger(TypeHandlerList.class);

    @NonNull
    protected final List<HANDLER> handlers;

    @NonNull
    protected final ResolutionStrategy resolutionStrategy;


    public TypeHandlerList(@NonNull List<HANDLER> handlers, @NonNull ResolutionStrategy resolutionStrategy) {
        this.handlers = List.copyOf(handlers);
        this.resolutionStrategy = resolutionStrategy;
    }

    /**
     * Provides the delegate list for {@link ForwardingList}.
     *
     * <p>This allows {@code TypeHandlerList} to expose standard {@link List} behavior while retaining control over
     * how the handlers are stored and resolved.
     *
     * @return the underlying handler list
     */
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
     * Resolves the first handler capable of processing the given value.
     *
     * <p>Handler section is performed using {@link TypeHandler#supports(Object)}, which relies on runtime checks
     * rather than generic type parameters. This avoids wildcard-capture issues and preserves substitutability when
     * handlers support different subtypes of {@code TYPE}.
     *
     * <p>If no suitable handler is found, this method logs an error and returns {@code null}. Callers may choose to
     * handle this case explicitly or enforce non-null resolution at a higher level.
     *
     * @param type the value to resolve a handler for
     * @return the first matching handler, or {@code null} if none is found
     */
    protected HANDLER findFor(TYPE type) {
        return resolutionStrategy.resolve(handlers, type);
    }

    /**
     * Resolves and invokes a handler for the provide value, or throws a
     * {@link UnsupportedTypeException} if no compatible handler exists.
     *
     * <p> This is the safe, convenience entry point most callers want: it centralizes
     * "resolve -> validate -> handle" in one place and ensures that subtype-specific
     * handlers are only invoked with compatible values.
     *
     * @param value The value to be handled. The runtime type of this value is used to resolve and appropriate
     *              {@link TypeHandler}. A {@code null} value is treated as unsupported and will result in an exception.
     * @return The output produced by the resolved handler for the given value.
     * @throws UnsupportedTypeException If no handler supports the runtime type of {@code value}, or if handler
     *                                  resolution fails for any reason.
     */
    public OUTPUT handleOrThrow(TYPE value) {
        // Null is never "supported" by Class#isInstance, so treat it as unsupported
        if (value == null) {
            throw new UnsupportedTypeException(null, Object.class, null);
        }
        val handler = findFor(value);

        if (handler == null) {
            // no handler matched the runtime type
            warn(logger, noHandlerResolved(value, resolutionStrategy, handlers));
            throw new UnsupportedTypeException(null, Object.class, null);
        }

        debug(logger, resolvedHandler(value, handler, resolutionStrategy));

        // Defensive: findFor() should already ensure this, but keep the boundary strict.
        if (!handler.supports(value)) {
            error(logger, resolvedHandlerNotSupportingValue(value, handler, resolutionStrategy));
            throw new UnsupportedTypeException(null, Object.class, null);
        }

        // Handler extends TypeHandler<? extends TYPE, OUTPUT>, so the input type is a captured subtype.
        // We can't call handler.handle(value) directly type adapting the type.
        // Cast through the base-facing TypeHandler<TYPE, OUTPUT> boundary.
        @SuppressWarnings("unchecked")
        TypeHandler<TYPE, OUTPUT> baseHandler = (TypeHandler<TYPE, OUTPUT>) handler;

        return baseHandler.handle(value);
    }

    private String serializeCandidateList(List<? extends SupportsType<?>> candidates) {
        List<String> names = candidates.stream()
                .map(candidate -> (candidate == null) ? "null" : candidate.getClass().getSimpleName())
                .collect(Collectors.toList());

        Gson gson = new Gson();
        return gson.toJson(names);
    }

//    /**
//     * Lazily serialize, knowing the {@link HandlerSerializer} maintains
//     * cache of handler sets.
//     *
//     * @return JSON summary of the configured handlers
//     */
//    @Override
//    public String toJson() {
//        return HandlerSerializer.toJson(handlers);
//    }

}
