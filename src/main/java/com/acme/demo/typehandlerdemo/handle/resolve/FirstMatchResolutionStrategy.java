package com.acme.demo.typehandlerdemo.handle.resolve;

import com.acme.demo.typehandlerdemo.handle.SupportsType;
import lombok.val;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.acme.demo.typehandlerdemo.handle.resolve.LogMessage.firstMatchEvaluating;
import static com.acme.demo.typehandlerdemo.handle.resolve.LogMessage.firstMatchResolved;
import static com.acme.demo.typehandlerdemo.logging.Logger.debug;
import static com.acme.demo.typehandlerdemo.logging.Logger.trace;

/**
 * {@link ResolutionStrategy} implementation that selects the <em>first</em> compatible
 * handler encountered in the candidate list.
 *
 * <p>A handler is considered compatible if its {@code SupportedType()} matches the runtime type
 * value via {@link Class#isInstance(Object)}.
 *
 * <h3>Resolution Characteristics</h3>
 * <ul>
 *     <li><b>Order-dependent:</b> the order of the candidate list directly determines which
 *         handler is selected</li>
 *     <li><b>Deterministic:</b> given a stable list order, resolution is predictable and
 *         repeatable</li>
 *     <li><b>Fast:</b> stops at the first match without additional analysis</li>
 * </ul>
 *
 * <h3>When to Use</h3>
 * <ul>
 *     <li>When  handler precedence is explicitly defined via ordering (for example, Spring {@code @Order})</li>
 *     <li>When performance is more important than specificity</li>
 *     <li>When fallback handlers are intentionally placed after more specific handlers</li>
 * </ul>
 *
 * <h3>Trade-Offs</h3>
 * <ul>
 *     <li>More specific handlers can be shadowed by less specific ones if ordering is incorrect</li>
 *     <li>Changes to handler ordering may affect behavior</li>
 *     <li>Less resilient to future extensions compared to {@link MostSpecificResolutionStrategy}</li>
 * </ul>
 *
 * <p>This strategy is simple and efficient, but relies on careful ordering discipline. It is best suited
 * for systems where precedence rules are explicit, stable, and well-tested.
 */
@Primary
@Component
public class FirstMatchResolutionStrategy implements ResolutionStrategy {

    private static final Logger logger = LoggerFactory.getLogger(FirstMatchResolutionStrategy.class);

    
    @Override
    public String getName() {
        return "first-match";
    }

    /**
     * Resolves the first handler in the candidate list whose {@code SupportedType()}
     * matches the provided runtime type.
     *
     * <p>Handlers are evaluated in the order provided by the caller. As soon as a compatible
     * handler is found, resolution stops and that handler is returned.
     *
     * @param candidates ordered list of available handlers to consider
     * @param value      the runtime value we want to handle (might be null)
     * @param <TYPE>     the base type of the value being handled
     * @param <H>        the concrete handler type
     * @return The first compatible handler encountered, or {@code null} if
     * no handler supports the provided value
     */
    @Override
    public <TYPE, H extends SupportsType<? extends TYPE>> H resolve(List<? extends H> candidates, TYPE value) {
        if (value == null) return null;

        val handler = candidates.stream()
                .peek(h -> trace(logger, firstMatchEvaluating(value, h)))
                .filter(h -> h.supports(value))
                .findFirst()
                .orElse(null);

        if (handler != null) {
            debug(logger, firstMatchResolved(value, handler));
        }

        return handler;
    }

}
