# Java Maven Logging with Logback — Guide & Reference

This document explains:
- How to set up Logback logging in a plain Java Maven project (not Spring Boot)
- What “INFO and above” or “DEBUG and above” really mean, and best practices for picking log levels
- How to change the logging level at runtime using Maven and system properties

---

## **1. Using Logback in a Plain Java Maven Project**

### **Context**

- You don’t need Spring Boot to use modern logging!
- Logback is a robust logging backend, typically used via the SLF4J API.
- Java applications use `Logger logger = LoggerFactory.getLogger(...)` and call `logger.info()`, `logger.debug()` etc., instead of `System.out.println`.

### **Project Structure Example**

```
logback-demo/
├── pom.xml
└── src/
    └── main/
        ├── java/
        │    └── com/example/App.java
        └── resources/
            └── logback.xml
```

### **pom.xml Example**

```xml
<dependencies>
    <!-- SLF4J API: Used in your code -->
    <dependency>
        <groupId>org.slf4j</groupId>
        <artifactId>slf4j-api</artifactId>
        <version>2.0.12</version>
    </dependency>
    <!-- Logback implementation: does the actual work -->
    <dependency>
        <groupId>ch.qos.logback</groupId>
        <artifactId>logback-classic</artifactId>
        <version>1.4.14</version>
    </dependency>
</dependencies>
```

### **Example logback.xml**

```xml
<configuration>
    <!-- LOG_LEVEL can be controlled at runtime with a -D system property -->
    <property name="LOG_LEVEL" value="${LOG_LEVEL:-INFO}"/>
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{HH:mm:ss} %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>
    <root level="${LOG_LEVEL}">
        <appender-ref ref="CONSOLE" />
    </root>
</configuration>
```

### **Example App.java**

```java
package com.example;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class App {
    private static final Logger logger = LoggerFactory.getLogger(App.class);

    public static void main(String[] args) {
        logger.trace("TRACE message");
        logger.debug("DEBUG message");
        logger.info("INFO message");
        logger.warn("WARN message");
        logger.error("ERROR message");
    }
}
```

---

## **2. Logging Levels: "INFO and above", "DEBUG and above", and Best Practices**

### **What do the log levels mean?**

| Level   | Shown if root level is...   |
|---------|-----------------------------|
| TRACE   | TRACE                       |
| DEBUG   | DEBUG, TRACE                |
| INFO    | INFO, DEBUG, TRACE          |
| WARN    | WARN, INFO, DEBUG, TRACE    |
| ERROR   | ERROR, WARN, INFO, ...      |

- **INFO and above** means: show `INFO`, `WARN`, `ERROR` (hide `DEBUG` and `TRACE`)
- **DEBUG and above** means: show `DEBUG`, `INFO`, `WARN`, `ERROR` (hide `TRACE`)
- **DEBUG** is for deep troubleshooting during development; **INFO** is best for most production logs

### **Best Practices**

- Use **ERROR** only for actual failures that need attention.
- Use **WARN** for unusual or problematic conditions that aren't errors.
- Use **INFO** for major lifecycle events (start, stop, major result, summaries).
- Use **DEBUG** for step-by-step troubleshooting (usually off in production).
- Use **TRACE** for very fine-grained ("noisier than DEBUG") logging.
- Never log sensitive personal/customer data at any level.

---

## **3. Changing Log Level at Runtime with Maven and System Properties**

### **How it Works**

- Logback can read a property from the JVM (e.g., `${LOG_LEVEL}`).
- You set this property with the `-DLOG_LEVEL=...` flag.

### **How To Run**

**Using Maven’s Exec Plugin (no fat jar needed):**
```sh
mvn clean compile exec:java -Dexec.mainClass="com.example.App" -DLOG_LEVEL=DEBUG
```
- `-Dexec.mainClass="..."` tells Maven which class to run.
- `-DLOG_LEVEL=DEBUG` sets the system property used by Logback.

**Using java -jar with a fat/uber jar (made by the Shade plugin):**
```sh
java -DLOG_LEVEL=DEBUG -jar target/logback-demo-1.0-SNAPSHOT.jar
```
or set to `INFO`, `ERROR`, etc., as needed.

### **`exec:java` Command – Full Explanation**

```sh
mvn clean compile exec:java -Dexec.mainClass="com.example.App" -Dexec.args="" -DLOG_LEVEL=DEBUG
```
- **`mvn`**: Runs Maven.
- **`clean`**: Deletes previous `target/` build artifacts.
- **`compile`**: Compiles your code.
- **`exec:java`**: Maven Exec Plugin runs a main class.
- **`-Dexec.mainClass`**: Which main method to run.
- **`-Dexec.args=""`**: Arguments to pass to main (here, none).
- **`-DLOG_LEVEL=DEBUG`**: A system property, available to Logback as `${LOG_LEVEL}`.
- The property is looked up by Logback at runtime and determines the level printed to the console or log file.

### **How LOG_LEVEL is set and used**

- With `java`:  
  `java -DLOG_LEVEL=DEBUG ...` directly sets a JVM system property.
- With `mvn exec:java`:  
  `-DLOG_LEVEL=DEBUG` is passed, and Maven forwards it to the spawned JVM process.

---

## **Extra: logback.xml Comments For LOG_LEVEL**

```xml
<!--
  LOG_LEVEL is a Java system property (e.g., -DLOG_LEVEL=DEBUG).
  If not set, defaults to INFO.
  For OS environment variables, use ${env.LOG_LEVEL}.
-->
<property name="LOG_LEVEL" value="${LOG_LEVEL:-INFO}"/>
```

---

## **Summary Table**

| Scenario            | Command/example                            | What happens / result                         |
|---------------------|--------------------------------------------|-----------------------------------------------|
| Run with Maven exec | `mvn compile exec:java -Dexec.mainClass=... -DLOG_LEVEL=DEBUG` | Runs with log level DEBUG (via system property)|
| Run with jar        | `java -DLOG_LEVEL=ERROR -jar myapp.jar`    | Runs with log level ERROR                     |
| Default behavior    | If no -DLOG_LEVEL, falls back to level in xml| Usually INFO                                  |

---
