# 📚 Logback & SLF4J Logging: Logger Names, Appenders, and Routing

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

- [Logback Manuals: Loggers](https://logback.qos.ch/manual/architecture.html#loggerContext)
- [Logback: Appenders, Additivity, and Logger Hierarchies](https://logback.qos.ch/manual/appenders.html)
- [SLF4J: Logging facade](https://www.slf4j.org/manual.html)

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
