package com.acme.demo.typehandlerdemo.handle.resolve;

import com.acme.demo.typehandlerdemo.handle.SupportsType;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * {@link ResolutionStrategy} implementation that selects the <em>most specific</em>
 * compatible handler for a given runtime type.
 *
 * <p>A handler is considered more specific if it's {@code supportedType()} is closer
 * to the runtime type of the value in the Java type hierarchy.
 *
 * <p>For example, the following hierarchy:
 * <pre>
 *     Color
 *        ↑
 *     PrimaryColor
 *        ↑
 *     BlueColor
 * </pre>
 *
 * <p>And handlers supporting {@code Color}, {@code PrimaryColor}, and {@code BlueColor}, a
 * value of type {@code BlueColor} will resolve to the {@code BlueColor} handler, regardless
 * of list order.
 *
 * <h3>Resolution Algorithm</h3>
 * <ul>
 *     <li><b>Deterministic:</b> resolution does not depend on iteration order beyond explicit tie-breaking</li>
 *     <li><b>Order-independent:</b> more specific handlers win even if less specific handlers appear earlier
 *         in the list</li>
 *     <li><b>Extensible:</b> adding new, more specific handlers does not require modifying existing
 *         resolution logic</li>
 * </ul>
 *
 * <p>This strategy is particularly well-suited for polymorphic handler hierarchies where fallback handlers
 * (base types) should exist but never override more specific behavior.
 */
@Component
public class MostSpecificResolutionStrategy implements ResolutionStrategy {

    /**
     *
     * @param type       the runtime type we want to handle (might be null)
     * @param candidates available handlers (ordered or unordered depending on strategy)
     * @param <TYPE>     the base type of the type being handled
     * @param <H>        the concrete handler type
     * @return The most specific compatible handler, or {@code null} if no
     * handler supports the provided type.
     */
    @Override
    public <TYPE, H extends SupportsType<? extends TYPE>> H resolve(List<? extends H> candidates, TYPE type) {

        // A null value can never be supported by Class#isInstance,
        // so treat it as non-resolvable at the strategy level
        if (type == null) return null;

        // Capture the runtime type once to avoid repeated reflective calls
        Class<?> runtimeType = type.getClass();

        // Track the currently best matching handler and its type distance
        // Lower distance means a more specific match
        H best = null;
        int bestDistance = Integer.MAX_VALUE;

        // Evaluate each candidate independently; resolution is side-effect free
        for (H h : candidates) {

            // Retrieve the handler's declared supported type token
            Class<?> supported = h.supportedType();

            // Skip handlers whose supported type is not compatible with the runtime value
            if (!supported.isInstance(type)) {
                continue;
            }

            // Compute the inheritence/interface distance between the runtime
            // type and the handler's supported type
            int d = typeDistance(runtimeType, supported);

            // Prefer the handler with the smallest distance (closest match).
            // Ties are intentionally left unresolved here and will fall back
            // to list order to ensure deterministic behavior
            if (d < bestDistance) {
                bestDistance = d;
                best = h;
            }
            // tie-breaker: keep earliest in list order on equal distance
        }

        return best;
    }

    /**
     * Returns the shortest inheritance/interface path length from {@code from} to {@code to}.
     * Uses BFS (breadth-first search) over superclass and interfaces.
     */
    static int typeDistance(Class<?> from, Class<?> to) {
        if (from.equals(to)) return 0;
        if (!to.isAssignableFrom(from)) return Integer.MAX_VALUE;

        record Node(Class<?> type, int distance) {
        }

        Deque<Node> q = new ArrayDeque<>();
        Set<Class<?>> visited = new HashSet<>();

        // ✅ seed BFS
        q.addLast(new Node(from, 0));
        visited.add(from);

        while (!q.isEmpty()) {
            Node node = q.removeFirst();
            Class<?> current = node.type();

            if (current.equals(to)) {
                return node.distance();
            }

            Class<?> sup = current.getSuperclass();
            if (sup != null && visited.add(sup)) {
                q.addLast(new Node(sup, node.distance() + 1));
            }

            for (Class<?> itf : current.getInterfaces()) {
                if (visited.add(itf)) {
                    q.addLast(new Node(itf, node.distance() + 1));
                }
            }
        }

        return Integer.MAX_VALUE;
    }

}
