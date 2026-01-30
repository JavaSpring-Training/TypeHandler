//package com.acme.demo.typehandlerdemo.handle.resolve;
//
//import lombok.NonNull;
//import lombok.RequiredArgsConstructor;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
/// / zookeeper ---     strategy = FIRST_MATCH
//
//
//
//
//@Configuration
//@RequiredArgsConstructor
//public class ResolutionStrategyConfig {
//
//
//    @NonNull
//    ResolutionStrategyProperties properties;
//
//    @Bean
//    public ResolutionStrategy resolutionStrategy() {
//        val constgructor properties.strategy.getDeclaringClass().newInstance();
//    }
//
//
//}
//
//
//enum ResolutionStrategies {
//    FIRST_MATCH(FirstMatchResolutionStrategy.class),
//    MOST_SPECIFIC(MostSpecificResolutionStrategy.class),
//
//    private final Class<ResolutionStrategy> resolutionClass;
//
//    ResolutionStrategies(Class<ResolutionStrategy> resolutionStrategyClass) {
//        this.resolutionClass = resolutionStrategyClass;
//    }
//}
