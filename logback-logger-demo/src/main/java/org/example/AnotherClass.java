package org.example;

import org.slf4j.Logger;

/**
 * AnotherClass class
 *
 * @author : kjss920
 * @since : 2025-09-19, Friday
 **/
public class AnotherClass {

    private static final String DEFAULT_NAME = "World";
    private static final Logger logger = org.slf4j.LoggerFactory.getLogger("wint-logger");

    public static void greet(String name) {
        logger.debug("[DEBUG] Hello {}", name);
        logger.info("[INFO] Hello {}", name);
        logger.warn("[WARN] Hello {}", name);
        logger.error("[ERROR] Hello {}", name);
    }
}
