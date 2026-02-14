package com.acme.demo.typehandlerdemo.handle.resolve;

import com.acme.demo.typehandlerdemo.handle.HandlerSerializer;
import com.acme.demo.typehandlerdemo.handle.SupportsType;
import com.acme.demo.typehandlerdemo.logging.LogEvent;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("typeHandlerResolutionLogMessage")
public class LogMessage {


    // GENERAL

    public static LogEvent noHandlerResolved(
            Object value, ResolutionStrategy strategy, List<? extends SupportsType<?>> handlers
    ) {
        return LogEvent.of(
                "No handler resolved. valueType={}, strategy={}, candidateCount={}",
                value == null ? "null" : value.getClass().getName(),
                strategy == null ? "null" : strategy.getClass().getSimpleName(),
                handlers == null ? "null" : handlers.size()
        );
    }

    public static LogEvent resolvedHandler(Object value, SupportsType<?> handler, ResolutionStrategy strategy) {
        // useful to leave at debug; can be noisy if called frequently.
        return LogEvent.of(
                "Resolved handler. valueType={}, handler={}, supportedType={}, strategy={}",
                value == null ? "null" : value.getClass().getName(),
                handler == null ? "null" : handler.getClass().getName(),
                handler == null ? "null" : handler.supportedType().getName(),
                strategy == null ? "null" : strategy.getClass().getSimpleName()
        );
    }

    public static LogEvent resolvedHandlerNotSupportingValue(Object value, SupportsType<?> handler, ResolutionStrategy strategy) {
        return LogEvent.of(
                "Resolved handler does not support value (invariant violated). valueType={}, handler={}, supportedType={}, strategy={}",
                value == null ? "null" : value.getClass().getName(),
                handler == null ? "null" : handler.getClass().getName(),
                handler == null ? "null" : handler.supportedType().getName(),
                strategy == null ? "null" : strategy.getClass().getSimpleName()
        );
    }

    // First Match Resolution

    public static LogEvent firstMatchEvaluating(Object value, Object handler) {
        return LogEvent.of(
                "FirstMatch: evaluating handler. valueType={}, handler={}",
                value == null ? "null" : value.getClass().getName(),
                handler == null ? "null" : handler.getClass().getSimpleName()
        );
    }

    public static LogEvent firstMatchResolved(Object value, Object handler) {
        return LogEvent.of(
                "FirstMatch: handler selected. valueType={}, handler={}",
                value == null ? "null" : value.getClass().getName(),
                handler == null ? "null" : handler.getClass().getSimpleName()
        );
    }

    public static LogEvent firstMatchNoMatch(Object value, List<? extends SupportsType<?>> candidates) {
        return LogEvent.of(
                "FirstMatch: no compatible handler found. valueType={}, candidateCount={}, candidates={}",
                value == null ? "null" : value.getClass().getName(),
                candidates == null ? "null" : candidates.size(),
                HandlerSerializer.toJson(candidates)
        );
    }

    // Most Specific Resolution

    public static LogEvent mostSpecificRejected(Class<?> runtimeType, Object handler, Class<?> supportedType) {
        return LogEvent.of(
                "MostSpecific: rejected candidate (not compatible). valueType={}, handler={}, supportedType={}",
                runtimeType == null ? "null" : runtimeType.getName(),
                handler == null ? "null" : handler.getClass().getSimpleName(),
                supportedType == null ? "null" : supportedType.getName()
        );
    }

    public static LogEvent mostSpecificCandidate(Class<?> runtimeType, Object handler, Class<?> supportedType, int distance) {
        return LogEvent.of(
                "MostSpecific: candidate compatible. valueType={}, handler={}, supportedType={}, distance={}",
                runtimeType == null ? "null" : runtimeType.getName(),
                handler == null ? "null" : handler.getClass().getSimpleName(),
                supportedType == null ? "null" : supportedType.getName(),
                distance
        );
    }

    public static LogEvent mostSpecificNewBest(Class<?> runtimeType, Object handler, Class<?> supportedType, int distance) {
        return LogEvent.of(
                "MostSpecific: new best candidate. valueType={}, supportedType={}, distance={}",
                runtimeType == null ? "null" : runtimeType.getName(),
                handler == null ? "null" : handler.getClass().getSimpleName(),
                supportedType == null ? "null" : supportedType.getName(),
                distance
        );
    }

    public static LogEvent mostSpecificTieKeptEarlier(Class<?> runtimeType, Object best, Object candidate, int distance) {
        return LogEvent.of(
                "MostSpecific: tie on distance; kept earlier candidate. valueType={}, keptHandler={}, droppedHandler={}, distance={}",
                runtimeType == null ? "null" : runtimeType.getName(),
                best == null ? "null" : best.getClass().getSimpleName(),
                candidate == null ? "null" : candidate.getClass().getSimpleName(),
                distance
        );
    }

    // TODO create serialized list of candidates
    public static LogEvent mostSpecificNoMatch(Class<?> runtimeType, List<? extends SupportsType<?>> candidates) {
        return LogEvent.of(
                "MostSpecific: no compatible handler found. valueType={}, candidateCount={}, candidates={}",
                runtimeType == null ? "null" : runtimeType.getName(),
                candidates == null ? "null" : candidates.size(),
                HandlerSerializer.toJson(candidates)
        );
    }

    public static LogEvent mostSpecificResolved(Class<?> runtimeType, Object handler, Class<?> supportedType, int distance, List<? extends SupportsType<?>> candidates) {
        return LogEvent.of(
                "MostSpecific: handler selected. valueType={}, handler={}, supportedType={}, distance={}, candidateCount={}, candidates={}",
                runtimeType == null ? "null" : runtimeType.getName(),
                handler == null ? "null" : handler.getClass().getSimpleName(),
                supportedType == null ? "null" : supportedType.getName(),
                distance,
                candidates == null ? "null" : candidates.size(),
                HandlerSerializer.toJson(candidates)
        );
    }

    // Utility

//    public static String serializeCandidateList(List<? extends SupportsType<?>> candidates) {
//        List<String> names = candidates.stream()
//                .map(candidate -> (candidate == null) ? "null" : candidate.getClass().getSimpleName())
//                .collect(Collectors.toList());
//
//        Gson gson = new Gson();
//        return gson.toJson(names);
//    }

}
