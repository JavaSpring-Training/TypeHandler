package com.acme.demo.typehandlerdemo.handle.resolve.support;

import com.acme.demo.typehandlerdemo.handle.SupportsType;
import org.jspecify.annotations.NonNull;

/**
 * Simple candidate implementation that participates in resolution.
 * Identity matters in assertions (we assertSame on instance).
 *
 * @param <T>
 */
public class Candidate<T> implements SupportsType<T> {

    private final Class<? extends T> supported;

    public Candidate(Class<? extends T> supported) {
        this.supported = supported;
    }

    @Override
    public @NonNull Class<? extends T> supportedType() {
        return supported;
    }

    public String toString() {
        return "Candidate<" + supported.getSimpleName() + ">";
    }

}
