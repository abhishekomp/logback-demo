package org.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FeatureScenarioLoggerDemo {
    // Explicit string logger name!
    private static final Logger log = LoggerFactory.getLogger("wint-logger");

    public static void demo() {
        log.info("INFO from explicit logger (should show).");
        log.debug("DEBUG from explicit logger (should show).");
        log.warn("WARN from explicit logger (should show).");
    }
}