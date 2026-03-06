package com.acme.demo.typehandlerdemo.handle.resolve;

import com.google.common.collect.ForwardingList;
import lombok.NonNull;
import lombok.val;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

/**
 * A first-class collection of {@link ResolutionStrategy} instances.
 *
 * <p>This wrapper exists to:
 * <ul>
 *     <li>Centralize resolution-strategy lookup logic</li>
 *     <li>Prevent accidental mutation of the underlying strategy list</li>
 *     <li>Provide intention-revealing operations beyond raw List access</li>
 * </ul>
 *
 * <p>The list of strategies is captured once at construction time and made immutable
 * via {@link List#copyOf(Collection)} to ensure deterministic behavior at runtime.
 *
 * <p>This component is typically auto-wired by Spring, allowing multiple {@link ResolutionStrategy}
 * beans to be discovered and managed centrally.
 */
@Component
public class ResolutionStrategyList extends ForwardingList<ResolutionStrategy> {

    /**
     * Immutable snapshot of all available resolution strategies.
     *
     * <p>Order is preserved from injection time and may be significant for strategies
     * that rely on precedence.
     */
    @NonNull
    protected final List<ResolutionStrategy> strategies;


    public ResolutionStrategyList(@NonNull List<ResolutionStrategy> strategies) {
        // defensive copy ensures immutability and protects against external mutation
        this.strategies = List.copyOf(strategies);
    }


    @NonNull
    @Override
    protected List<ResolutionStrategy> delegate() {
        return strategies;
    }

    /**
     * Finds a {@link ResolutionStrategy} by its declared name.
     *
     * <p>Strategy names are expected to be unique.
     *
     * @param name the logical name of the strategy (e.g. "first-match", "most-specific", etc.)
     * @return the matching strategy, or {@code null} if no strategy with the given name exists.
     */
    public ResolutionStrategy findByName(String name) {
        if (name == null) return null;

        return strategies.stream()
                .filter(s -> name.equals(s.getName()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Retrieves a {@link ResolutionStrategy} by its configured name.
     *
     * <p>This method performs a lookup against the registered strategies and fails
     * fast if no matching strategy is found. It is typically used during configuration
     * or initialization when selecting the active resolution policy for a particular
     * domain.
     *
     * @param name the logical name of the resolution strategy (for example "first-match" or "most-specific")
     * @return the matching {@link ResolutionStrategy}
     * @throws IllegalArgumentException if no strategy with the given name exists
     */
    public ResolutionStrategy getOrThrow(String name) throws Exception {
        val strategy = findByName(name);

        if (strategy == null) {
            throw new IllegalArgumentException("Unknown resolution strategy: " + name);
        }

        return strategy;
    }

}
