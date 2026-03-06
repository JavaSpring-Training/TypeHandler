package com.acme.demo.typehandlerdemo.handle.resolve.support;

import com.acme.demo.typehandlerdemo.handle.SupportsType;
import com.acme.demo.typehandlerdemo.handle.resolve.ResolutionStrategy;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class StubStrategy implements ResolutionStrategy {

    @NonNull
    private final String name;

    @Override
    public @NonNull String getName() {
        return name;
    }

    @Override
    public <TYPE, H extends SupportsType<? extends TYPE>> H resolve(List<? extends H> candidates, TYPE value) {
        // Not used by unit tests
        return null;
    }
}
