# logback-package-demo-03 — Fat JAR + Dynamic Log Level

This module is the **final, production-ready** step of the demo series.  
It wraps the console + file logging setup from demo-02 with:
- **Maven Shade Plugin** → bundles all dependencies into a single runnable "fat JAR"
- **Dynamic log level** → set log level at JVM startup via `-DLOG_LEVEL=...`
- **RollingFileAppender** → commented example for production-grade log rotation

> **Module progression:**  
> 01 → Console only  
> 02 → Console + File  
> **03 → Console + File + Fat JAR + Dynamic Level** ← you are here

---

## Why You Need a Fat JAR

When you run `java -jar myapp.jar`, Java only looks for classes inside that JAR.  
If your app uses SLF4J + Logback (or any library), those classes aren't in your code — they're in separate dependency JARs.

| Without Shade Plugin                             | With Shade Plugin                        |
|--------------------------------------------------|------------------------------------------|
| `java -jar` crashes with `NoClassDefFoundError` | `java -jar` works out of the box         |
| Must pass `-cp dep1.jar:dep2.jar:...` manually  | All deps bundled — one self-contained JAR |
| Hard to ship / deploy                            | Easy to ship: copy one file              |

---

## Project Structure

```
logback-package-demo-03/
├── pom.xml                          ← Shade + Exec plugins configured here
└── src/
    └── main/
        ├── java/org/example/
        │   ├── App.java             ← Main entry point
        │   └── util/ExampleUtil.java
        └── resources/
            └── logback.xml          ← Console + File appender; RollingFileAppender example
```

---

## Dynamic Log Level via System Property

### How it works

`logback.xml` reads a JVM system property and uses it as the log level:

```xml
<!-- Default to INFO if -DLOG_LEVEL is not provided -->
<property name="LOG_LEVEL" value="${LOG_LEVEL:-INFO}"/>

<root level="${LOG_LEVEL}">
    <appender-ref ref="CONSOLE"/>
    <appender-ref ref="FILE"/>
</root>
```

### Set the level at startup

```sh
# Run at DEBUG level
java -DLOG_LEVEL=DEBUG -jar target/logback-package-demo-03-1.0-SNAPSHOT.jar

# Run at ERROR level (minimal output)
java -DLOG_LEVEL=ERROR -jar target/logback-package-demo-03-1.0-SNAPSHOT.jar

# Use default (INFO)
java -jar target/logback-package-demo-03-1.0-SNAPSHOT.jar
```

### Level priority (lowest → highest)

```
TRACE < DEBUG < INFO < WARN < ERROR
```

Setting `INFO` means: show INFO, WARN, ERROR → hide TRACE and DEBUG.

---

## Maven Shade Plugin — How It Works

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-shade-plugin</artifactId>
    <version>3.2.4</version>
    <executions>
        <execution>
            <phase>package</phase>   <!-- runs automatically during mvn package -->
            <goals><goal>shade</goal></goals>
        </execution>
    </executions>
    <configuration>
        <transformers>
            <!-- Sets Main-Class in MANIFEST.MF so java -jar works -->
            <transformer implementation="org.apache.maven.plugins.shade.resource.ManifestResourceTransformer">
                <mainClass>org.example.App</mainClass>
            </transformer>
        </transformers>
    </configuration>
</plugin>
```

After running `mvn package`:
- `target/logback-package-demo-03-1.0-SNAPSHOT.jar` → the **fat JAR** (runs with `java -jar`)
- `target/original-logback-package-demo-03-1.0-SNAPSHOT.jar` → your code only (not runnable alone)

---

## RollingFileAppender — Production Log Rotation

The included `logback.xml` has a **commented-out RollingFileAppender** block.  
Uncomment it and swap `FILE` for `ROLLING_FILE` in the `<root>` to enable it.

```xml
<appender name="ROLLING_FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
    <file>app.log</file>
    <rollingPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy">
        <!-- Roll daily AND when file exceeds 10 MB. Compress old files (.gz) -->
        <fileNamePattern>logs/app.%d{yyyy-MM-dd}.%i.log.gz</fileNamePattern>
        <maxFileSize>10MB</maxFileSize>  <!-- Max size of a single log file -->
        <maxHistory>30</maxHistory>      <!-- Keep 30 days of archived logs -->
        <totalSizeCap>1GB</totalSizeCap> <!-- Delete oldest archives if total > 1 GB -->
    </rollingPolicy>
    <encoder>
        <pattern>%d{yyyy-MM-dd HH:mm:ss} %-5level %logger{36} - %msg%n</pattern>
    </encoder>
</appender>
```

| Policy Setting      | Purpose                                              |
|---------------------|------------------------------------------------------|
| `fileNamePattern`   | Pattern for archived file names (date + index + .gz) |
| `maxFileSize`       | Rolls file when it exceeds this size                 |
| `maxHistory`        | Days to keep archived files                          |
| `totalSizeCap`      | Hard cap on total disk usage by all archived logs    |

---

## Config Auto-Reload (`scan="true"`)

The `<configuration>` element in this module's `logback.xml` uses `scan="true"`:

```xml
<configuration scan="true" scanPeriod="30 seconds">
```

**What it does:** Logback watches the config file for changes and reloads it automatically — **no JVM restart needed**.

**Why this matters in production:**  
Imagine your app is running in production and you notice a bug. You need DEBUG logs to diagnose it.  
Without auto-reload: you must redeploy or restart — causing downtime.  
With `scan="true"`: change `level="DEBUG"` in `logback.xml`, save the file, wait up to 30 seconds → Logback applies the change live.

| Setting | Meaning |
|---------|---------|
| `scan="true"` | Enable file watching |
| `scanPeriod="30 seconds"` | Check for changes every 30 seconds (default: 1 minute) |
| `scanPeriod="10 seconds"` | Faster response, but slightly more I/O overhead |

> ⚠️ Auto-reload only works when Logback can access the config file on the filesystem.  
> If your config is deep inside a fat JAR (like the shaded JAR), changes to the file won't be detected.  
> Use `scan` for server deployments where `logback.xml` is an external file or on the exploded classpath.

---

## AsyncAppender — Non-Blocking Logging

By default, every `logger.info(...)` call blocks your application thread until the log message is written to disk.  
In a high-throughput application (e.g., thousands of HTTP requests/second), this becomes a bottleneck.

**AsyncAppender** solves this by writing logs on a dedicated background thread:

```xml
<appender name="ASYNC_FILE" class="ch.qos.logback.classic.AsyncAppender">
    <appender-ref ref="FILE"/>   <!-- wrap any other appender -->
    <queueSize>512</queueSize>   <!-- in-memory buffer size -->
    <discardingThreshold>0</discardingThreshold>  <!-- 0 = never drop events -->
</appender>
```

**How it works:**

```
Application thread:   logger.info("msg") → put in queue → returns immediately ✅
Background thread:                                       → drains queue → writes to FILE
```

**Key settings explained:**

| Setting | Default | Description |
|---------|---------|-------------|
| `queueSize` | 256 | Max events buffered in memory. Increase if bursts of logging spike beyond 256. |
| `discardingThreshold` | 20 | When queue is this % from full, TRACE/DEBUG/INFO are silently dropped to protect the queue. Set to `0` to never drop. |
| `includeCallerData` | false | `true` adds class/method/line number, but is expensive. Leave `false` in production. |
| `maxFlushTime` | 1000 ms | How long to wait for the queue to drain on JVM shutdown. |

**When to use AsyncAppender:**
- High-throughput services processing many requests per second
- When file I/O latency is measurably impacting response times
- With `RollingFileAppender` (disk rolls can cause brief pauses)

**When NOT to use it:**
- Short-lived CLI tools (queue may not flush before JVM exits)
- When you need guaranteed delivery of every single log event (use `discardingThreshold=0` and larger `queueSize`)

The `logback.xml` in this module has a commented-out `ASYNC_FILE` appender block ready to enable.

---

## What You'll See on First Run (Logback's Internal Status Output)

When you run the fat JAR for the first time, you may see several internal Logback status lines **before** your app logs. This happens because the `scan="true"` attribute causes a WARN (can't watch a file inside a JAR), which triggers Logback to print all its startup INFO messages too:

```
|-INFO  ... Could NOT find resource [logback-test.xml]        ← search order step 1
|-INFO  ... Found resource [logback.xml] at [jar:file:.../..jar!/logback.xml]  ← found at step 3
|-WARN  ... URL [jar:file:.../..jar!/logback.xml] is not of type file
|-WARN  ... Watching .xml files requires that the main configuration file is reachable as a URL
```

**This output is actually a great learning tool** — it shows Logback's classpath search order happening live:
1. Tries `logback-test.xml` → not found (it's on test classpath only, not in the fat JAR)
2. Tries `logback.xml` → found **inside the JAR**
3. Tries to set up file watching for `scan="true"` → fails (file is inside a JAR, not on the filesystem) → warns

The WARN is harmless. The app still runs and logs correctly.  
`scan="true"` is useful when you deploy with `logback.xml` as an **external file** (not embedded in the JAR):
```sh
java -Dlogback.configurationFile=/etc/myapp/logback.xml -jar myapp.jar
```

**To suppress the startup status output**, you can silence it by adding `<statusListener>` or simply ignore it — it only appears at startup.  
**To intentionally show it** (useful for debugging config loading issues), add `debug="true"`:
```xml
<configuration debug="true" scan="true" scanPeriod="30 seconds">
```

---

## Build and Run### Build

```sh
mvn clean package
```

### Run — All Methods

```sh
# A. Fat JAR (preferred for distribution / running on a server)
java -DLOG_LEVEL=DEBUG -jar target/logback-package-demo-03-1.0-SNAPSHOT.jar

# B. Maven Exec Plugin (dev / quick testing, no JAR needed)
mvn clean compile exec:java -Dexec.mainClass="org.example.App" -DLOG_LEVEL=DEBUG

# C. java -cp (manual classpath — Shade makes this unnecessary)
java -DLOG_LEVEL=DEBUG -cp target/logback-package-demo-03-1.0-SNAPSHOT.jar org.example.App
```

---

## Common Errors & Fixes

| Error                             | Cause                                              | Fix                                           |
|-----------------------------------|----------------------------------------------------|-----------------------------------------------|
| `NoClassDefFoundError`            | Running skinny JAR without Shade plugin            | Add Shade plugin and re-run `mvn package`     |
| `no main manifest attribute`      | `MANIFEST.MF` missing `Main-Class`                | Add `ManifestResourceTransformer` to Shade config |
| Log level not changing            | `-DLOG_LEVEL` not forwarded to the right JVM       | Use `java -DLOG_LEVEL=...` not `DLOG_LEVEL=...` |
| `app.log` in wrong directory      | JAR run from a different working directory         | `app.log` is created relative to your `pwd`   |

---

## Summary Table

| What                    | How                                                        |
|-------------------------|------------------------------------------------------------|
| Build fat JAR           | `mvn clean package`                                        |
| Run fat JAR             | `java -jar target/...jar`                                  |
| Set log level at runtime| `java -DLOG_LEVEL=DEBUG -jar ...`                          |
| Use Maven Exec (no jar) | `mvn exec:java -Dexec.mainClass="org.example.App"`        |
| Enable rolling logs     | Uncomment `ROLLING_FILE` appender in `logback.xml`        |

---

## References

- [Logback Appenders](https://logback.qos.ch/manual/appenders.html)
- [Maven Shade Plugin](https://maven.apache.org/plugins/maven-shade-plugin/)
- [Maven Exec Plugin](https://www.mojohaus.org/exec-maven-plugin/)
- [SLF4J Manual](https://www.slf4j.org/manual.html)

