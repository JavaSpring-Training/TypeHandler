package com.acme.demo.typehandlerdemo.logging;

/**
 * Generic log payload for parametrized logging (SLF4J-style).
 *
 * <p>Encapsulates a message template and the corresponding argument list.
 * The template should use `{}` placeholders (not {@code String.format}).
 *
 * @param template
 * @param args
 */
public record LogEvent(String template, Object... args) {

    public static LogEvent of(String template, Object... args) {
        return new LogEvent(template, args);
    }

}
