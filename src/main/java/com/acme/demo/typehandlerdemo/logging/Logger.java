package com.acme.demo.typehandlerdemo.logging;

/**
 * Logging helpers for emitting {@link LogEvent} instances using SLF4J's parameterized
 * logging (i.e., `{}` templates + arguments).
 *
 * <p>This utility enables one-liner call sites while preserving SLF4J's lazy formatting
 * behavior (message formatting is skipped when the log level is disabled).
 *
 * <p>Example:
 * <pre>
 *     {@code Logger.warn(logger, LogMessage.noHandlerResolved(value, strategy, handlers));}
 * </pre>
 *
 * <h3>Static imports</h3>
 * <p>For cleaner call sites, individual logging methods can be statically imported:
 * <pre>
 *     {@code
 *          import static com.acme.log.logEvents.warn;
 *          import static com.acme.handle.LogMessage.noHandlerResolved;
 *
 *          warn(logger, noHandlerResolved(value, resolutionStrategy, handlers);
 *     }
 * </pre>
 *
 * <p>This class is intentionally small and does not centralize domain message creation. Domain-specific
 * wording should live in domain-specific "LogMessage" factories that return {@link LogEvent}.
 */
public final class Logger {

    private Logger() {
        // Utility class
    }

//    public static void log(org.slf4j.Logger logger, LogEvent event) {
//        if (logger == null || event == null) return;
//
//        switch (event.level()) {
//            case INFO -> logger.info(event.template(), event.args());
//            case DEBUG -> logger.debug(event.template(), event.args());
//            case TRACE -> logger.trace(event.template(), event.args());
//            case WARN -> logger.warn(event.template(), event.args());
//            case ERROR -> logger.error(event.template(), event.args());
//            default -> {
//            }
//        }
//    }

    public static void trace(org.slf4j.Logger logger, LogEvent event) {
        if (logger == null || event == null) return;
        logger.trace(event.template(), event.args());
    }

    public static void debug(org.slf4j.Logger logger, LogEvent event) {
        if (logger == null || event == null) return;
        logger.debug(event.template(), event.args());
    }

    public static void info(org.slf4j.Logger logger, LogEvent event) {
        if (logger == null || event == null) return;
        logger.info(event.template(), event.args());
    }

    public static void warn(org.slf4j.Logger logger, LogEvent event) {
        if (logger == null || event == null) return;
        logger.warn(event.template(), event.args());
    }

    public static void error(org.slf4j.Logger logger, LogEvent event) {
        if (logger == null || event == null) return;
        logger.error(event.template(), event.args());
    }

    public static void error(org.slf4j.Logger logger, Throwable t, LogEvent event) {
        if (logger == null || event == null) return;
        logger.error(event.template(), appendThrowable(event.args(), t));
    }

    /**
     * Appends a throwable as the final vararg element, allowing SLF4J to treat it as the cause.
     * SLF4J recognizes a {@link Throwable} as the last argument and logs its stack trace.
     */
    private static Object[] appendThrowable(Object[] args, Throwable t) {
        if (t == null) return args;

        Object[] safeArgs = (args == null) ? new Object[0] : args;
        Object[] combined = new Object[safeArgs.length + 1];

        System.arraycopy(safeArgs, 0, combined, 0, safeArgs.length);
        combined[safeArgs.length] = t;

        return combined;
    }

}
