# logback-package-demo-02 — Console + File Appender

This module builds on `logback-package-demo-01` by adding a **FileAppender** alongside the ConsoleAppender.  
It also demonstrates per-package log-level control: `org.example` at DEBUG, `org.example.util` at INFO.

> **Module progression:**  
> 01 → Console only  
> **02 → Console + File** ← you are here  
> 03 → Console + File + Fat JAR (Maven Shade) + dynamic log level

---

## What's New vs Demo-01

| Feature                    | demo-01 | demo-02 |
|----------------------------|---------|---------|
| Console logging            | ✅      | ✅      |
| File logging (`app.log`)   | ❌      | ✅      |
| Color-highlighted console  | ✅      | ✅      |
| `<append>false</append>`   | —       | ✅ (overwrite each run) |
| Dynamic log level property | ✅      | ❌ (hardcoded INFO)     |
| Maven Shade (fat jar)      | ❌      | ❌      |

---

## How the logback.xml Works

```xml
<configuration>
    <!-- CONSOLE: highlighted color output -->
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder class="ch.qos.logback.classic.encoder.PatternLayoutEncoder">
            <pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %highlight(%-5level %logger{36} - %msg)%n</pattern>
        </encoder>
    </appender>

    <!-- FILE: plain text, overwrites app.log on every run -->
    <appender name="FILE" class="ch.qos.logback.core.FileAppender">
        <file>app.log</file>
        <append>false</append>  <!-- false = overwrite; true = append -->
        <encoder class="ch.qos.logback.classic.encoder.PatternLayoutEncoder">
            <pattern>%d{yyyy-MM-dd HH:mm:ss} %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>

    <root level="INFO">
        <appender-ref ref="CONSOLE" />
        <appender-ref ref="FILE" />
    </root>

    <!-- org.example package at DEBUG (App.java's DEBUG messages will appear) -->
    <logger name="org.example" level="DEBUG"/>

    <!-- org.example.util at INFO (ExampleUtil's DEBUG/TRACE are suppressed) -->
    <logger name="org.example.util" level="INFO"/>
</configuration>
```

### Key concept: Per-package level override

Even though root is at INFO, `org.example` is at DEBUG → DEBUG logs from `App.java` appear.  
`org.example.util` is at INFO → DEBUG/TRACE from `ExampleUtil.java` are silenced.

```
org.example       → DEBUG   (App.java logs DEBUG and above)
org.example.util  → INFO    (ExampleUtil logs INFO and above, not DEBUG/TRACE)
root              → INFO    (everything else logs INFO and above)
```

---

## `<append>` Explained

| Value           | Behaviour                                              |
|-----------------|--------------------------------------------------------|
| `false`         | Overwrites `app.log` every time the app starts        |
| `true` (default)| Appends to `app.log` — entries accumulate across runs |

Use `false` for demos/development (clean log each run).  
Use `true` (or better: `RollingFileAppender`) for production (preserve history).

---

## Plain `FileAppender` vs `RollingFileAppender`

| Feature                  | FileAppender           | RollingFileAppender                  |
|--------------------------|------------------------|--------------------------------------|
| Rolls by size/date       | ❌                     | ✅                                   |
| Keeps history            | ❌                     | ✅ (configurable days/size)          |
| Production-ready         | ❌ (single growing file) | ✅ preferred                        |
| Complexity               | Simple                 | Slightly more XML                    |

See `logback-package-demo-03/src/main/resources/logback.xml` for a fully commented `RollingFileAppender` example (commented out, ready to enable).

---

## Running the Application

```sh
# Compile and run via Maven Exec Plugin
mvn clean compile exec:java -Dexec.mainClass="org.example.App"
```

After running, inspect the output:
- **Console** → highlighted color log lines
- **`app.log`** (in project root) → plain text, same messages

---

## Expected Console Output (root INFO, org.example DEBUG, org.example.util INFO)

```
... INFO  org.example.App        - Starting the application...
... DEBUG org.example.App        - This is a DEBUG level message (useful for debugging)
... INFO  org.example.App        - This is an INFO level message (routine app messages)
... WARN  org.example.App        - This is a WARN level message (something might be wrong)
... ERROR org.example.App        - This is an ERROR level message (something failed!)
... INFO  org.example.util.ExampleUtil - Generating greeting for Abhishek
... WARN  org.example.util.ExampleUtil - This is a WARN level log in getGreeting for name=Abhishek
... ERROR org.example.util.ExampleUtil - This is an ERROR level log in getGreeting for name=Abhishek
```

Notice:
- App's DEBUG appears because `org.example` is at DEBUG.
- ExampleUtil's DEBUG/TRACE do NOT appear because `org.example.util` is at INFO.
- ExampleUtil's TRACE (the `"Entering getGreeting"` line) does NOT appear — INFO suppresses it.

---

## Troubleshooting

| Symptom                                | Likely cause                                              |
|----------------------------------------|-----------------------------------------------------------|
| `app.log` not created                  | Working directory differs from expected; check where you run `mvn` from |
| App DEBUG not appearing                | `org.example` logger level might be above DEBUG in your logback.xml |
| ExampleUtil DEBUG appearing unexpectedly | `org.example.util` level set to DEBUG instead of INFO   |
| Log file grows unboundedly             | `<append>true</append>` without rolling — switch to `RollingFileAppender` |

---

## References

- [Logback FileAppender](https://logback.qos.ch/manual/appenders.html#FileAppender)
- [Logback RollingFileAppender](https://logback.qos.ch/manual/appenders.html#RollingFileAppender)
- [SLF4J Manual](https://www.slf4j.org/manual.html)

