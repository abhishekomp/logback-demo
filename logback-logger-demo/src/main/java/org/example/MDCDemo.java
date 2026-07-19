package org.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

/**
 * MDCDemo — demonstrates Mapped Diagnostic Context (MDC).
 *
 * MDC lets you attach key-value pairs (like requestId, userId) to the current
 * thread's logging context. Every log statement emitted from that thread will
 * automatically include those values — no need to pass them as arguments.
 *
 * This is extremely useful in web/API applications where you want to correlate
 * all log lines for a single HTTP request by a unique request ID.
 *
 * IMPORTANT: MDC is thread-local. Always clear it when done (especially in
 * thread-pool / async environments) to prevent context leakage to the next task.
 *
 * @author : kjss920
 */
public class MDCDemo {

    // Uses the class-based logger — falls under org.example → INFO and above will show
    private static final Logger log = LoggerFactory.getLogger(MDCDemo.class);

    public static void demo() {
        System.out.println("\n--- MDC Demo: two simulated requests ---");

        // Simulate two separate user requests (in a real app these run on different threads)
        simulateRequest("user-001", "REQ-ABC-111");
        simulateRequest("user-002", "REQ-XYZ-999");

        // After clear, MDC values are gone — the pattern shows N/A for requestId/userId
        log.info("All requests processed. MDC context is now empty.");
    }

    /**
     * Simulates handling a single HTTP-like request.
     * We put requestId and userId into MDC at the start, and always clean up in finally.
     */
    private static void simulateRequest(String userId, String requestId) {
        // --- Set MDC context for this "request" ---
        MDC.put("requestId", requestId);
        MDC.put("userId", userId);

        try {
            log.info("Received request — starting processing");
            log.debug("Validating input parameters");
            processOrder(userId, 42);
            log.info("Request completed successfully");
        } catch (Exception e) {
            log.error("Request failed with unexpected error", e);
        } finally {
            // ALWAYS clear MDC — thread pools reuse threads, so leftover context
            // from request A would bleed into unrelated request B!
            MDC.clear();
            log.debug("MDC cleared (this line has no context values in pattern)");
        }
    }

    /**
     * A nested method that adds even more MDC context mid-request.
     * Shows how you can enrich the context as you drill deeper into business logic.
     */
    private static void processOrder(String userId, int orderId) {
        // Add orderId to existing MDC context
        MDC.put("orderId", String.valueOf(orderId));
        try {
            log.info("Processing order for user");
            log.debug("Fetching order details from DB");
            // Simulate an occasional slow query warning
            log.warn("Order lookup took longer than 200ms — consider caching");
        } finally {
            // Only remove the key we added here; leave requestId/userId for the caller
            MDC.remove("orderId");
        }
    }
}

