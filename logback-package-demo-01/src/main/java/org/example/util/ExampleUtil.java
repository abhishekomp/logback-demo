package org.example.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ExampleUtil {

    //Create a logger for this class
    private static final Logger logger = LoggerFactory.getLogger(ExampleUtil.class);

    // This class can contain utility methods for the application
    public static String formatMessage(String message) {
        return "Formatted: " + message;
    }

    public static int add(int a, int b) {
        return a + b;
    }

    public static String getGreeting(String name) {
        logger.trace("Entering getGreeting with name={}", name);
        logger.debug("Preparing greeting for name={}", name);
        logger.info("Generating greeting for {}", name);
        logger.warn("This is a WARN level log in getGreeting for name={}", name);
        logger.error("This is an ERROR level log in getGreeting for name={}", name);

        // Simulate some processing
        return "Hello, " + name + "!";
    }
}
