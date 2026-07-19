package org.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entry point for the logback-logger-demo module.
 *
 * Demonstrates three key scenarios:
 *  1. Package/class-based loggers vs explicit string loggers
 *  2. Logger routing (additivity, hierarchy, root fallback)
 *  3. MDC (Mapped Diagnostic Context) for adding per-request/per-user context
 *
 * Run this with:
 *   mvn compile exec:java -Dexec.mainClass="org.example.App"
 *
 * NOTE on what WILL and WON'T appear in console:
 *  - App (org.example logger) is set to INFO → INFO shows; DEBUG does NOT.
 *  - wint-logger is set to DEBUG with additivity=false → all its messages show.
 *  - MDCDemo (org.example logger) is set to INFO → INFO/WARN/ERROR show.
 */
public class App {
    // Package/class-based logger — name is "org.example.App"
    private static final Logger log = LoggerFactory.getLogger(App.class);

    public static void main(String[] args) {

        // --- Scenario 1: Package logger (org.example is configured at INFO) ---
        System.out.println("=== Scenario 1: Package/class logger (org.example at INFO) ===");
        log.info("This is an INFO from App (package logger) — WILL show.");
        log.debug("This is a DEBUG from App (package logger) — will NOT show (below INFO).");

        // --- PARAMETERIZED LOGGING TIP (important for performance!) ---
        // BAD:  log.debug("User: " + "Abhishek"); // String is always built, even if DEBUG is off!
        // GOOD: log.debug("User: {}", "Abhishek"); // {} placeholder: string built ONLY if DEBUG is enabled
        String user = "Abhishek";
        log.info("Hello, {}! This is parameterized logging — use {{}} placeholders, not + concatenation.", user);

        // --- Scenario 2: Explicit string ("wint-logger") vs package logger ---
        System.out.println("\n=== Scenario 2: Explicit string logger (wint-logger at DEBUG) ===");
        FeatureScenarioLoggerDemo.demo();
        AnotherClass.greet("Abhishek");

        // --- Scenario 3: MDC — attach request/user context to all log lines ---
        System.out.println("\n=== Scenario 3: MDC (Mapped Diagnostic Context) ===");
        MDCDemo.demo();
    }
}