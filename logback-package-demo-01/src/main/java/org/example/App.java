package org.example;

import org.example.util.ExampleUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class App {
    // Create a logger for this class
    private static final Logger logger = LoggerFactory.getLogger(App.class);

    public static void main(String[] args) {

        logger.info("Starting the application...");

        // Log messages at different levels
        logger.trace("This is a TRACE level message (fine-grained, usually hidden)");
        logger.debug("This is a DEBUG level message (useful for debugging)");
        logger.info("This is an INFO level message (routine app messages)");
        logger.warn("This is a WARN level message (something might be wrong)");
        logger.error("This is an ERROR level message (something failed!)");

        ExampleUtil.getGreeting("Abhishek");

        for (int i = 1; i <= 3; i++) {
            logger.info("Processing item {}", i);
            try {
                if (i == 2) {
                    throw new RuntimeException("Simulated failure");
                }
            } catch (Exception e) {
                logger.error("Error processing item {}", i, e);
            }
        }
        logger.info("App finished.");
    }
}