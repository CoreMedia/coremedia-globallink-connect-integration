package com.coremedia.labs.translation.gcc.facade.def;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import java.util.logging.Level;
import java.util.logging.Logger;

import static org.assertj.core.api.Assertions.assertThat;

class SLF4JHandlerTest {
  @Test
  @DisplayName("Should not treat levels as loggable that SLF4J has disabled")
  void shouldRespectSlf4jLevels() {
    String name = "test.slf4j.handler.disabled";
    Logger logger = SLF4JHandler.getLogger(name);
    ch.qos.logback.classic.Logger backend = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(name);
    backend.setLevel(ch.qos.logback.classic.Level.WARN);
    try {
      assertThat(logger.isLoggable(Level.INFO)).isFalse();
      assertThat(logger.isLoggable(Level.WARNING)).isTrue();
      backend.setLevel(ch.qos.logback.classic.Level.DEBUG);
      assertThat(logger.isLoggable(Level.INFO)).isTrue();
    } finally {
      backend.setLevel(null);
    }
  }
}
