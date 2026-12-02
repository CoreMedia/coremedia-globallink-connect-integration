package com.coremedia.labs.translation.gcc.facade.def;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;

/**
 * Handler for JUL Logger required for
 * {@link org.gs4tr.gcc.restclient.GCConfig#setLogger(java.util.logging.Logger)}.
 *
 * @since 2406.1
 */
@NullMarked
final class SLF4JHandler extends Handler {
  private final Logger slf4jLogger;

  private SLF4JHandler(String loggerName) {
    slf4jLogger = LoggerFactory.getLogger(loggerName);
    setLevel(Level.ALL);
    setFilter(null);
  }

  /**
   * Creates a JUL logger that forwards to SLF4J. The logger reports a level as
   * loggable only if SLF4J has the mapped level enabled. This lets JUL skip
   * creating and formatting records early, and follows runtime changes of the
   * SLF4J configuration.
   */
  public static java.util.logging.Logger getLogger(String name) {
    java.util.logging.Logger logger = new Slf4jAwareLogger(name, LoggerFactory.getLogger(name));
    logger.setLevel(Level.ALL);
    logger.setUseParentHandlers(false);
    logger.addHandler(new SLF4JHandler(name));
    return logger;
  }

  public static java.util.logging.Logger getLogger(Class<?> clazz) {
    return getLogger(clazz.getName());
  }

  @Override
  public void publish(@Nullable LogRecord record) {
    if (record == null) {
      return;
    }
    Level level = record.getLevel();
    String message = record.getMessage();
    Throwable thrown = record.getThrown();
    String messageWithLevel = "%s: %s".formatted(level.getName(), message);
    if (Level.SEVERE.equals(level)) {
      slf4jLogger.error(messageWithLevel, thrown);
    } else if (Level.WARNING.equals(level)) {
      slf4jLogger.warn(messageWithLevel, thrown);
    } else if (Level.INFO.equals(level)) {
      // Lower to `debug` because `info` for GCFacade is too verbose.
      slf4jLogger.debug(messageWithLevel, thrown);
    } else if (Level.CONFIG.equals(level) || Level.FINE.equals(level)) {
      slf4jLogger.debug(messageWithLevel, thrown);
    } else {
      slf4jLogger.trace(messageWithLevel, thrown);
    }
  }

  @Override
  public void flush() {
    // No-op
  }

  @Override
  public void close() {
    // No-op
  }

  private static final class Slf4jAwareLogger extends java.util.logging.Logger {
    private final Logger slf4jLogger;

    private Slf4jAwareLogger(String name, Logger slf4jLogger) {
      super(name, null);
      this.slf4jLogger = slf4jLogger;
    }

    @Override
    public boolean isLoggable(Level level) {
      if (Level.OFF.equals(level)) {
        return false;
      }
      if (Level.SEVERE.equals(level)) {
        return slf4jLogger.isErrorEnabled();
      }
      if (Level.WARNING.equals(level)) {
        return slf4jLogger.isWarnEnabled();
      }
      if (Level.INFO.equals(level) || Level.CONFIG.equals(level) || Level.FINE.equals(level)) {
        return slf4jLogger.isDebugEnabled();
      }
      return slf4jLogger.isTraceEnabled();
    }
  }
}
