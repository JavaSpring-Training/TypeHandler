package com.acme.demo.typehandlerdemo.handle;

import lombok.NoArgsConstructor;

import java.util.*;

/**
 * Utility responsible for serializing handlers into a log-friendly,
 * human-readable representation.
 *
 * <p>Results are cached per handler list instance under the assumption that
 * handler collections are stable for the lifetime of the application.
 */
@NoArgsConstructor
public class HandlerSerializer {

    /**
     * Cache keyed by handler list identity.
     * Weak keys ensure we do not retain lists longer than necessary.
     */
    private static final Map<List<?>, String> CACHE = Collections.synchronizedMap(new WeakHashMap<>());


    /**
     * Serializes the given handler list into a JSON-like string containing
     * handler and supported type information.
     *
     * <p>Example output:
     * <pre>
     *     [
     *         { "handler": "BlueColorHandler", "supports": "BlueColor" },
     *         { "handler": "AnyColorHandler", "supports": "Color" }
     *     ]
     * </pre>
     *
     * @param handlers list of handlers to serialize
     * @return cached serialized representation
     */
    public static String toJson(List<? extends SupportsType<?>> handlers) {
        if (handlers == null) return "null";

        // Fast path: cached
        String cached = CACHE.get(handlers);
        if (cached != null) return cached;

        String serialized = serialize(handlers);
        CACHE.put(handlers, serialized);
        return serialized;
    }

    private static String serialize(List<? extends SupportsType<?>> handlers) {
        StringBuilder sb = new StringBuilder();
        sb.append('[');

        Iterator<? extends SupportsType<?>> it = handlers.iterator();
        while (it.hasNext()) {
            SupportsType<?> handler = it.next();

            String handlerName = handler == null ? "null" : handler.getClass().getSimpleName();
            String supportedType = handler.supportedType().getSimpleName();

            sb.append("{\"handler\":\"")
                    .append(handlerName)
                    .append("\", \"supports\":\"")
                    .append(supportedType)
                    .append("\"}");

            if (it.hasNext()) {
                sb.append(',');
            }
        }

        sb.append(']');
        return sb.toString();
    }

}
