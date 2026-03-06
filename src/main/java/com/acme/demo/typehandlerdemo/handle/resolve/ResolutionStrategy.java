package com.acme.demo.typehandlerdemo.handle.resolve;

import com.acme.demo.typehandlerdemo.handle.SupportsType;
import com.acme.demo.typehandlerdemo.handle.TypeHandler;

import java.util.List;
// TODO ExactTypeOnlyResolutionStrategy
// TODO MostSpecificExactThenAssignableResolutionStrategy
// TODO PriorityFirstResolutionStrategy
// TODO SpecificityFirstThenPriorityResolutionStrategy
// TODO PreferConcreteOverInterfaceResolutionStrategy
// TODO SealedHierarchyResolutionStrategy (opt-in strictness)
// TODO CompositeResolutionStrategy (pipeline)
// TODO BestScoreResolutionStrategy
// TODO AllMatchResolutionStrategy

/**
 * Strategy interface responsible for selecting the most appropriate
 * {@link TypeHandler} for a given runtime value from a set of candidates.
 *
 * <p>A {@code ResolutionStategy} encapsulates <em>only</em> the
 * <b>selection policy</b> -- for example:
 * <ul>
 *     <li>"first matching handler wins"</li>
 *     <li>"most specific supported type wins"</li>
 *     <li>"highest priority wins"</li>
 * </ul>
 *
 * <p>It deliberately does <b>not</b>:
 * <ul>
 *     <li>own or mange the handler collection</li>
 *     <li>enforce error-handling or fail-fast behavior</li>
 *     <li>log, throw exceptions, or define fallback semantics</li>
 * </ul>
 *
 * <p>Those responsibilities belong to higher-level orchestrators such as
 * {@code TypeHandlerList}, allowing resolution policies to remain
 * reusable, testable, and interchangeable.
 *
 * <p>This separation enables:
 * <ul>
 *     <li><b>Open/Closed Principle:</b> new resolution strategies can be added without modifying existing
 *         handler lists.</li>
 *     <li><b>Single Responsibility Principle:</b> resolution logic is isolated from orchestration and
 *         error semantics.</li>
 *     <li><b>Spring DI Integration:</b> policies can be injected, swapped, or selected via configuration</li>
 * </ul>
 *
 * <p>Implementations are expected to be deterministic and side-effect free.
 */
public interface ResolutionStrategy {

    String getName();

    /**
     * Selects the best handler for the provided value
     *
     * @param value      the runtime value we want to handle (might be null)
     * @param candidates available handlers (ordered or unordered depending on strategy)
     * @param <TYPE>     the base type supported by the handlers
     * @return the selected handler or null if none match
     */
    <TYPE, H extends SupportsType<? extends TYPE>> H resolve(List<? extends H> candidates, TYPE value);

}
