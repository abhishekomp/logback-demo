# Logback Learning Project

A hands-on, progressive learning project for **SLF4J + Logback logging in plain Java Maven projects**.  
Each module introduces one or two new concepts, building toward a fully production-ready setup.

---

## **Module Overview & Learning Path**

| Module | What it teaches | Key new concept |
|--------|----------------|-----------------|
| [`logback-logger-demo`](logback-logger-demo/) | Logger names, routing, additivity, MDC | Custom string loggers · `additivity` · MDC |
| [`logback-package-demo-01`](logback-package-demo-01/) | Basic console logging, per-package log levels, dynamic level via `-D` | `<logger>` hierarchy · `${LOG_LEVEL:-INFO}` |
| [`logback-package-demo-02`](logback-package-demo-02/) | Adding a FileAppender alongside ConsoleAppender | `FileAppender` · `<append>false` |
| [`logback-package-demo-03`](logback-package-demo-03/) | Fat JAR + RollingFileAppender + auto-reload + AsyncAppender | `maven-shade-plugin` · `RollingFileAppender` · `scan` · `AsyncAppender` |

**Recommended reading order:** logger-demo → 01 → 02 → 03

---

## **Topics Covered Across All Modules**

- SLF4J + Logback setup in a plain Java Maven project (no Spring Boot required)
- Console and file logging, color-highlighted output
- Per-package log level configuration via `logback.xml`
- Dynamic log level at runtime via JVM system property (`-DLOG_LEVEL=DEBUG`)
- Fully self-contained fat JAR with Maven Shade Plugin
- **MDC (Mapped Diagnostic Context)** — attaching request/user IDs to all log lines
- **RollingFileAppender** — production-grade log rotation by size and date
- **AsyncAppender** — non-blocking logging for high-throughput production apps
- **Config auto-reload** (`scan="true"`) — change log levels without restarting
- **Parameterized logging** (`{}` placeholders) for performance
- **`logback-test.xml`** — separate, quieter logging config for tests
- Appender additivity, logger hierarchy, root fallback

---

## **Why Two Dependencies? — SLF4J + Logback Explained**

Every module uses exactly two logging dependencies:

```xml
<dependency>
    <groupId>org.slf4j</groupId>
    <artifactId>slf4j-api</artifactId>       <!-- The API -->
</dependency>
<dependency>
    <groupId>ch.qos.logback</groupId>
    <artifactId>logback-classic</artifactId> <!-- The implementation -->
</dependency>
```

**Why both?**

| Library | Role | Analogy |
|---------|------|---------|
| `slf4j-api` | The logging **facade** / interface your code calls | JDBC API |
| `logback-classic` | The logging **implementation** that does the actual work | MySQL JDBC driver |

Your Java code only ever imports `org.slf4j.Logger` — never anything from `ch.qos.logback`.  
This means you can swap Logback for Log4j2 or java.util.logging later without changing your code at all.

**The "one binding" rule:**  
SLF4J allows exactly **one implementation** on the classpath at runtime.  
If you accidentally add both `logback-classic` AND `log4j-slf4j-impl`, SLF4J prints a warning and picks one arbitrarily.  
Always check with `mvn dependency:tree` if you see `SLF4J: Class path contains multiple SLF4J providers`.

---

## **`logback.xml` Naming — Convention or Requirement?**

> **Both.** It is a naming convention that Logback has turned into a hard requirement for auto-discovery.

When your application starts, Logback's `ContextInitializer` searches the **classpath** for config files in this exact order:

```
1. logback-test.xml   ← checked first (useful for tests)
2. logback.groovy     ← Groovy DSL config (if groovy is present)
3. logback.xml        ← standard XML config
4. (none found)       → falls back to BasicConfigurator: DEBUG to console, no file
```

**Why this matters:**
- The file **must** be named exactly `logback.xml` (or `logback-test.xml`) for Logback to find it automatically.
- Place it in `src/main/resources/` and Maven will put it on the classpath at `target/classes/logback.xml`.
- Place `logback-test.xml` in `src/test/resources/` — Maven puts test resources first in the test classpath, so it overrides `logback.xml` during `mvn test`.

**Override the location at runtime** (useful if you want to point to an external config file):
```sh
java -Dlogback.configurationFile=/etc/myapp/logback.xml -jar myapp.jar
```

**Quick check — what config is Logback actually using?** Add `debug="true"` temporarily:
```xml
<configuration debug="true">
    ...
</configuration>
```
Logback will print its own internal status messages showing which file it loaded and from where.

---

## **Shade Plugin Notes**

- The `maven-shade-plugin` is required to produce a **fat JAR** that includes all your code and all 3rd party library dependencies.
- Without it, `java -jar ...` will fail if dependencies aren't provided, usually with `NoClassDefFoundError`.
- When Maven Shade runs, it often replaces your default jar (`target/artifact-id-version.jar`) with the shaded jar.
- To always produce a `*-shaded.jar`, use:

```xml
<configuration>
    <finalName>${project.artifactId}-${project.version}-shaded</finalName>
    <shadedArtifactAttached>true</shadedArtifactAttached>
    <transformers>
        <transformer implementation="org.apache.maven.plugins.shade.resource.ManifestResourceTransformer">
            <mainClass>org.example.App</mainClass>
        </transformer>
    </transformers>
</configuration>
```

---

## **Running the Application**

### **A. Using `java -jar` (preferred for distribution)**

```sh
java -DLOG_LEVEL=DEBUG -jar target/logback-package-demo-03-1.0-SNAPSHOT.jar
```

### **B. Using Maven Exec Plugin (dev/testing, no JAR needed)**

```sh
mvn clean compile exec:java -Dexec.mainClass="org.example.App" -DLOG_LEVEL=DEBUG
```

### **C. Using `java -cp` (manual classpath)**

```sh
java -DLOG_LEVEL=DEBUG -cp target/logback-package-demo-03-1.0-SNAPSHOT.jar org.example.App
```

---

## **Summary Table**

| Command Type            | For...                              | Notes                          |
|-------------------------|-------------------------------------|--------------------------------|
| `java -jar ...`         | Production/standalone use, fat JAR  | Needs all dependencies bundled |
| `java -cp ... MainClass`| Small demos, custom classpath       | Needs all dependencies listed  |
| `mvn exec:java ...`     | Dev use, skips JAR step             | Maven sets up dependencies     |
| `-DLOG_LEVEL=DEBUG`     | Dynamic log level at runtime        | Passed as system property      |

---
