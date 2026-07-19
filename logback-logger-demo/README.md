# 📚 Logback & SLF4J Logging: Logger Names, Appenders, Routing, MDC & Best Practices

---

## 1. **Logger Names: Packages, Classes, or Strings**

- **Logger names can be anything:**
    - *Conventionally*, logger names correspond to the package or class (e.g. `"org.example.SomeClass"`), so you can control logging at the package/class level.
    - **Custom strings** (e.g. `"dmdp-feature-scenario-logger"`) are allowed. These are handy for framework, scenario, or subsystem-specific logging that isn’t tied to a code package.

  ### **Code Examples**
  ```java
  // Package/class-based logger (common convention)
  private static final Logger log = LoggerFactory.getLogger(MyClass.class);
  // Custom string logger
  private static final Logger log = LoggerFactory.getLogger("dmdp-feature-scenario-logger");
  ```

---

## 2. **Logger Routing: How Log Events Find Their Config**

- Logback checks for the **most specific logger** first (`org.example.SomeClass`), then moves up to less specific (`org.example`), ending at **root** if nothing matches.
- **additivity="false"** stops a log event from "bubbling up" to parent/root loggers.
- Sibling and parent loggers can have different appenders and levels.

---

## 3. **Appenders and appender-ref: Where Logs Go**

- **Appenders** define destinations (console, file, etc.).
- **appender-ref** connects a logger to an appender.
- If a logger has **no appender-ref** (and additivity is true), its log events "bubble up" to its parent until one with an appender-ref is found, or to `<root>`.

---

## 4. **What Is the `<root>` Logger?**

- **Root** is the fallback logger; every log ends up here unless caught by a more specific logger with `additivity="false"`.
- Must always specify at least one appender-ref under `<root>` or nothing will print.

---

## 5. **Examples: Logger Matching and Routing**

### **logback.xml Example**

```xml
<appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
    <encoder>
        <pattern>%d{HH:mm:ss} %-5level [%logger] - %msg%n</pattern>
    </encoder>
</appender>

<!-- Logger with a custom string name -->
<logger name="dmdp-feature-scenario-logger" level="DEBUG" additivity="false">
    <appender-ref ref="CONSOLE"/>
</logger>

<!-- Package logger (controls all org.example.* loggers) -->
<logger name="org.example" level="INFO"/>
<!-- No appender-ref: uses root's appenders. -->

<!-- Root fallback -->
<root level="WARN">
    <appender-ref ref="CONSOLE"/>
</root>
```

### **How Log Events Are Routed**

**A. Matching by Class/Package**
- Logging from `"org.example.MyClass"` at INFO:
    - Found: `<logger name="org.example" ...>` (level INFO)
    - No appender-ref, so bubbles up to `<root>`
    - Appears on CONSOLE (level WARN at root, but INFO at package, so INFO appears).

**B. Matching Explicit String Logger**
- Logging from `"dmdp-feature-scenario-logger"` at DEBUG:
    - Found: Custom logger config, DEBUG level, only logs to CONSOLE.
    - Logs do NOT go up to root (because `additivity="false"`).

---

## 6. **Logger Name Patterns and Effects**

| Logger Definition             | Applies To                                 | Example Use                                 |
|-------------------------------|--------------------------------------------|---------------------------------------------|
| `<logger name="org.example">` | All classes in `org.example` package tree  | Control application logs by subsystem       |
| `<logger name="dmdp-feature-scenario-logger">` | Only loggers explicitly named as such | Scenario/test-specific logs                  |
| `<root ...>`                  | Everything, as fallback                    | System-wide catch-all logging               |

---

## 7. **Additivity: Letting Logs “Bubble Up”**

- **additivity="false":**  
  Log events stop here, go only to this logger’s appender(s).
- **additivity not set or "true":**  
  Logs go to this logger’s appender(s) AND up to parent/root appenders.

---

## 8. **Console vs. File vs. Sifting Appender**

- Use a **ConsoleAppender** to log to the console for general use or debugging.
- Use a **FileAppender** to write logs to files. Can have different files for different loggers!
- Use a **SiftingAppender** to dynamically create files (e.g., per test, per thread) based on context.

**Example from sifting:**
```xml
<sift>
    <appender name="FILE-${testname}-REQ-RES" class="ch.qos.logback.core.FileAppender">
        <file>./target/logs/${testname}-req-res.log</file>
    </appender>
</sift>
```

---

## 9. **Best Practices for Teams and Larger Projects**

- **Use package/class names for most loggers.**
- **Use explicit string loggers for scenario/test logging, or for logical groupings not tied to Java hierarchy.**
- **Configure additivity, levels, and appenders to suit your logging and separation needs.**
- **ALWAYS define a root logger.**
- **Don’t repeat appender-ref unless you want that log in multiple destinations.**

---

## 10. **Troubleshooting Tips**

- If logs aren’t appearing:
    - Is there a matching logger for the name?
    - Is the log level high enough?
    - Is additivity set to `false` somewhere in the hierarchy?
    - Is there an appender-ref in root?

---

## 11. **Summary Table**

| Where you log from            | Logger name used                 | Which config matches?                      |
|-------------------------------|----------------------------------|--------------------------------------------|
| `LoggerFactory.getLogger(App.class)`          | "org.example.App"              | Looks for org.example.App, then org.example, then root |
| `LoggerFactory.getLogger("dmdp-feature-scenario-logger")` | "dmdp-feature-scenario-logger" | Exact match for that name                  |
| `LoggerFactory.getLogger("other")`            | "other"                        | Not found—falls through to root logger     |

---

## 12. **References**

- See section 18 below for the full reference list.

---

## 13. **Code Example**

```java
// PACKAGE LOGGER
private static final Logger packageLog = LoggerFactory.getLogger(MyClass.class);
packageLog.info("This logs at the package/class level!");

// CUSTOM LOGGER
private static final Logger customLog = LoggerFactory.getLogger("dmdp-feature-scenario-logger");
customLog.info("This logs to the explicit custom logger!");
```

---

With this README, any Java developer new to Logback and SLF4J can understand how log routing by logger name works, how logger/appender-ref/root interact, and how to control and troubleshoot their output!

---

## 14. **⚡ Parameterized Logging — Performance Tip**

One of the most common Logback mistakes is using string concatenation in log calls:

```java
// ❌ BAD — the string is ALWAYS built, even if DEBUG is disabled!
logger.debug("User object: " + user.toString());  // toString() called regardless of level

// ✅ GOOD — {} placeholder; string is built ONLY if DEBUG is enabled
logger.debug("User object: {}", user);

// ✅ GOOD — multiple placeholders
logger.debug("Processing item {} of {} for user {}", index, total, userId);

// ✅ GOOD (SLF4J 2.0+ / Logback 1.3+) — supplier/lambda for truly expensive operations
// The lambda is evaluated ONLY if DEBUG is enabled
logger.atDebug().log(() -> "Expensive data: " + buildExpensiveString());
```

**Why it matters:**  
In production (usually INFO level), DEBUG calls are extremely frequent but suppressed.  
With `+` concatenation, every suppressed DEBUG call still pays the cost of string building.  
With `{}` placeholders or lambdas, suppressed calls have near-zero overhead.

---

## 15. **🛡️ Level Guard (`isXxxEnabled`) — When to Use**

`isDebugEnabled()` is the old-school guard for protecting expensive computations.  
With `{}` placeholders it's rarely needed, but use it when building the argument itself is expensive:

```java
// Only needed when computing the argument is expensive and {} won't help
if (logger.isDebugEnabled()) {
    logger.debug("Full object graph: {}", buildVeryExpensiveReport());
}

// SLF4J 2.0+ replaces the above pattern cleanly:
logger.atDebug().log(() -> "Full object graph: " + buildVeryExpensiveReport());
```

| Pattern                         | When to use                                      |
|---------------------------------|--------------------------------------------------|
| `logger.debug("msg {}", val)`   | Most cases — fast and idiomatic                  |
| `if (isDebugEnabled()) {...}`   | When the argument computation itself is expensive|
| `logger.atDebug().log(() -> ...)` | SLF4J 2.0+ lazy supplier — best for expensive ops|

---

## 16. **🗂️ MDC — Mapped Diagnostic Context**

MDC is one of Logback's most powerful real-world features.  
It lets you attach key-value pairs (like `requestId`, `userId`, `traceId`) to the **current thread's context**.  
Every log line emitted from that thread then automatically carries those values — no need to pass them as arguments.

### Why MDC is important

In a web application, hundreds of log lines may be interleaved across threads.  
Without MDC you cannot tell which lines belong to which HTTP request.  
With MDC + a correlation/request ID, you can grep all lines for a single request:

```sh
grep "REQ-ABC-111" app.log
```

### How to use MDC

```java
import org.slf4j.MDC;

// Put context values before any logging in the "request scope"
MDC.put("requestId", "REQ-ABC-111");
MDC.put("userId", "user-001");

try {
    logger.info("Processing started");   // automatically includes requestId + userId
    logger.warn("Slow response");        // same
} finally {
    // ⚠️ ALWAYS clear MDC — threads are reused in thread pools!
    // Forgetting this means the next task on the same thread inherits stale context.
    MDC.clear();
}
```

### Expose MDC values in the log pattern

Add `%X{key}` to your logback.xml pattern:

```xml
<pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{30} [reqId=%X{requestId:-N/A}] - %msg%n</pattern>
```

`%X{requestId:-N/A}` means: print the MDC value for `requestId`, or `N/A` if not set.

### Sample output with MDC

```
2025-09-19 10:00:01 [main] INFO  org.example.MDCDemo [reqId=REQ-ABC-111 user=user-001] - Processing started
2025-09-19 10:00:01 [main] WARN  org.example.MDCDemo [reqId=REQ-ABC-111 user=user-001] - Slow response
2025-09-19 10:00:02 [main] INFO  org.example.MDCDemo [reqId=N/A         user=N/A      ] - All requests processed. MDC cleared.
```

### MDC gotchas

| Gotcha                          | Fix                                              |
|---------------------------------|--------------------------------------------------|
| Forgetting `MDC.clear()`        | Use `try-finally` — always                       |
| MDC leaking between threads     | MDC is thread-local; it does NOT propagate to child threads automatically |
| Async logging                   | Use `MDCAdapter` or propagate MDC snapshot manually |

### See it in action

`MDCDemo.java` in this module runs two simulated requests, each with its own `requestId` and `userId` in MDC.  
The `logback.xml` STDOUT_MDC appender shows these values in every log line.

---

## 17. **📄 logback-test.xml — Separate Config for Tests**

Place a `logback-test.xml` in `src/test/resources/` to give tests a quieter logging config.

**Is the filename a convention or a requirement?**  
Both. Logback's `ContextInitializer` searches the classpath in this **exact fixed order**:

```
1. logback-test.xml   ← test classpath first (Maven puts test/resources before main/resources)
2. logback.groovy     ← Groovy DSL (if available)
3. logback.xml        ← standard config
4. (none found)       → BasicConfigurator fallback: DEBUG to console
```

The names are **hardcoded** in Logback's source code — they are not configurable.  
If you name your file `my-logback.xml`, it will NOT be found automatically.  
(You can still point to it explicitly with `-Dlogback.configurationFile=path/to/my-logback.xml`.)

```xml
<!-- src/test/resources/logback-test.xml -->
<configuration>
    <appender name="TEST_STDOUT" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>TEST | %-5level [%logger{25}] - %msg%n</pattern>
        </encoder>
    </appender>
    <!-- Silence application DEBUG during tests -->
    <logger name="org.example" level="WARN"/>
    <root level="WARN">
        <appender-ref ref="TEST_STDOUT"/>
    </root>
</configuration>
```

A `logback-test.xml` is already included in `src/test/resources/` of every module in this project.

---

## 18. **References**

- [Logback Manuals: Loggers](https://logback.qos.ch/manual/architecture.html#loggerContext)
- [Logback: Appenders, Additivity, and Logger Hierarchies](https://logback.qos.ch/manual/appenders.html)
- [Logback: MDC](https://logback.qos.ch/manual/mdc.html)
- [SLF4J: Logging facade](https://www.slf4j.org/manual.html)
- [SLF4J 2.0 Fluent API (lazy logging)](https://www.slf4j.org/api/org/slf4j/Logger.html#atDebug())

