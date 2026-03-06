package com.acme.demo.typehandlerdemo.handle.resolve;

import com.acme.demo.typehandlerdemo.handle.SupportsType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;

import static com.acme.demo.typehandlerdemo.handle.resolve.LogMessage.*;
import static com.acme.demo.typehandlerdemo.logging.Logger.debug;
import static com.acme.demo.typehandlerdemo.logging.Logger.trace;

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

    private static final Logger logger = LoggerFactory.getLogger(MostSpecificResolutionStrategy.class);


    @Override
    public String getName() {
        return "most-specific";
    }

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
        for (H candidate : candidates) {

            // Retrieve the handler's declared supported type token
            Class<?> supported = candidate.supportedType();

            // Skip handlers whose supported type is not compatible with the runtime value
            if (!supported.isInstance(type)) {
                trace(logger, mostSpecificRejected(runtimeType, candidate, supported));
                continue;
            }

            // Compute the inheritence/interface distance between the runtime
            // type and the handler's supported type
            int distance = typeDistance(runtimeType, supported);

            trace(logger, mostSpecificCandidate(runtimeType, candidate, supported, distance));

            // Prefer the handler with the smallest distance (closest match).
            // Ties are intentionally left unresolved here and will fall back
            // to list order to ensure deterministic behavior
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;

                trace(logger, mostSpecificNewBest(runtimeType, candidate, supported, distance));
            }
            // tie-breaker: keep earliest in list order on equal distance
            else if (distance == bestDistance) {
                trace(logger, mostSpecificTieKeptEarlier(runtimeType, best, candidate, distance));
            }
        }

        // Final outcome logging
        if (best == null) {
            debug(logger, mostSpecificNoMatch(runtimeType, candidates));
        }

        if (best == null) {
            debug(logger, mostSpecificNoMatch(runtimeType, candidates));
            return null; // fail fast and avoid dereferencing best
        }

        debug(logger, mostSpecificResolved(runtimeType, best, best.supportedType(), bestDistance, candidates));

        return best;
    }

    /**
     * Returns the shortest inheritance/interface path length from {@code from} to {@code to}.
     * Uses BFS (breadth-first search) over superclass and interfaces.
     */
    static int typeDistance(Class<?> from, Class<?> to) {
        // Fast path; exact type match means zero distance
        if (from.equals(to)) return 0;

        // If 'to' is not assignable from 'from', there is no valid path in the type hierarchy
        if (!to.isAssignableFrom(from)) return Integer.MAX_VALUE;

        // Queue ensures breadth-first traversal, so the first time we encounter
        // the target type is the shortest path
        Deque<Node> q = new ArrayDeque<>();

        // Track visited types to avoid infinite loops in complex interface graphs
        Set<Class<?>> visited = new HashSet<>();

        // Seed the BFS with the starting runtime type at distance 0
        q.addLast(new Node(from, 0));
        visited.add(from);

        while (!q.isEmpty()) {
            Node node = q.removeFirst();
            Class<?> current = node.type();

            // If we've reached the target supported type, return the distance accumulated so far
            if (current.equals(to)) {
                return node.distance();
            }

            // Visit the superclass (if any), increasing distance by one
            Class<?> sup = current.getSuperclass();
            if (sup != null && visited.add(sup)) {
                q.addLast(new Node(sup, node.distance() + 1));
            }

            // Visit all directly implemented interfaces, also increasing distance.
            // Interfaces are treated the same as superclasses for distance purposes.
            for (Class<?> itf : current.getInterfaces()) {
                if (visited.add(itf)) {
                    q.addLast(new Node(itf, node.distance() + 1));
                }
            }
        }

        // Defensive fallback: should not be reached due to the assignable check above,
        // but returning MAX_VALUE preserves the "not compatible" semantic.
        return Integer.MAX_VALUE;
    }

    /**
     * Treat the Java hierarchy as a graph:
     * <ul>
     *     <li>Nodes are classes and interfaces</li>
     *     <li>Edges connect a type to its superclass and implemented interfaces</li>
     * </ul>
     *
     * <p>\We perform a breadth-first search (BFS) starting from the runtime type to find
     * the shortest path to the supported type.
     */
    record Node(Class<?> type, int distance) {
    }

}
