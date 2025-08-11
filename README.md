# logback-package-demo-01, 02, 03

This demo project shows how to use **Logback logging in a plain Java Maven project**, organize logs per package, and build a runnable JAR with all dependencies using the **Maven Shade Plugin**.  
It also demonstrates setting the log level dynamically at runtime via a system property.

---

## **Features**

- SLF4J + Logback logging framework in a plain Java application
- Console and file logging
- Per-package log level configuration via `logback.xml`
- Fully self-contained JAR with all dependencies (using Maven Shade Plugin)
- Supports dynamic log level changes using a JVM property at runtime
- Examples for running with `java -jar` and `java -cp`

---

## **Dependencies Overview**

- **`slf4j-api`**: The standard logging API you call from your code.
- **`logback-classic`**: Implements the SLF4J API, writes logs to console/file.
- **`maven-shade-plugin`**: Creates a “fat”/“uber” JAR bundling all dependencies so you can run with `java -jar ...` without needing to manage classpath arguments manually.

---

## **Logback Configuration (logback.xml)**

- Controls global and per-package log levels (e.g., DEBUG for one package, INFO for another)
- Defines appenders for both console and file output
- File appender overwrites previous logs on every run

```xml
<configuration>
    <!-- LOG_LEVEL is a system property (-DLOG_LEVEL=...) passed to JVM at launch -->
    <property name="LOG_LEVEL" value="${LOG_LEVEL:-INFO}"/>
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>
    <appender name="FILE" class="ch.qos.logback.core.FileAppender">
        <file>app.log</file>
        <append>false</append>
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss} %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>

    <!-- Per-package log levels -->
    <logger name="com.example.core" level="INFO" />
    <logger name="com.example.util" level="DEBUG" />

    <!-- Default logging level for all other packages -->
    <root level="${LOG_LEVEL}">
        <appender-ref ref="CONSOLE" />
        <appender-ref ref="FILE" />
    </root>
</configuration>
```
- `${LOG_LEVEL}` is a **Java system property**, e.g., `-DLOG_LEVEL=DEBUG`.
- To use an environment variable (uncommon), use `${env.LOG_LEVEL}` in XML.

---

## **Shade Plugin Notes**

- The `maven-shade-plugin` is required to produce a **fat JAR** that includes all your code and all 3rd party library dependencies.
- Without it, `java -jar ...` will fail if dependencies aren’t provided, usually with `NoClassDefFoundError`.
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

## **Build the Application**

```sh
mvn clean package
```
- Compiles the code
- Builds a shaded/fat jar

---

## **Running the Application**

### **A. Using `java -jar` (preferred, with Shade/Boot plugin)**

```sh
java -DLOG_LEVEL=DEBUG -jar target/logback-package-demo-03-1.0-SNAPSHOT.jar
```
- The `-DLOG_LEVEL=DEBUG` part sets the system property, so Logback logs at DEBUG level (or whatever you set).

**If you used the `<finalName>` or `<shadedArtifactAttached>` options, the file might be named `target/logback-package-demo-03-1.0-SNAPSHOT-shaded.jar` instead—use the file name actually present in your `target/` directory.**

---

### **B. Using `java -cp` and specifying main class**

If you did NOT use the Shade plugin, or want to run from a “skinny” jar:

```sh
java -DLOG_LEVEL=DEBUG -cp target/logback-package-demo-03-1.0-SNAPSHOT.jar:target/lib/* org.example.App
```

- You must include **all jars** in `target/lib` (if you manage dependencies yourselves); this is why Shade is so convenient!

---

### **C. Using Maven Exec Plugin (for dev/testing, not deploy)**

```sh
mvn clean compile exec:java -Dexec.mainClass="org.example.App" -DLOG_LEVEL=DEBUG
```
- Runs code without needing to build a jar.
- Maven will wire the classpath and dependencies for you automatically.

---

## **Notes**

- If you see `NoClassDefFoundError` when running with `java -jar`, your dependencies are not bundled—ensure you are using Shade or similar.
- Per-package log level control can be easily adjusted via the `<logger name="...">` entries in your `logback.xml`.
- The `app.log` file is overwritten with each run (`<append>false</append>`), providing a clean log for every launch.

---

## **Command Breakdown:**
### **Detailed Explanation for:**
```
mvn clean compile exec:java -Dexec.mainClass="com.example.App" -Dexec.args="" -DLOG_LEVEL=DEBUG
```

1. **`mvn`**  
   Invokes Maven, the Java build system.

2. **`clean`**  
   Deletes the `target/` directory for a fresh build.

3. **`compile`**  
   Compiles your Java code into the `target/classes` directory.

4. **`exec:java`**  
   Calls the `exec:java` goal from the Maven Exec Plugin, which runs a Java class’s `main()` without requiring a jar.

5. **`-Dexec.mainClass="com.example.App"`**  
   Tells the exec plugin which class to run (`public static void main(String[] args)`).

6. **`-Dexec.args=""`**  
   Passes arguments to your program’s `main()` method; `""` means no arguments.

7. **`-DLOG_LEVEL=DEBUG`**  
   Sets a **system property** passed to the spawned JVM (`System.getProperty("LOG_LEVEL") == "DEBUG"`), so tools like Logback can dynamically adjust behavior.

**What happens:**
- Maven cleans and builds your code.
- Spawns a JVM with the system property set, runs specified `main` class.
- Your logging config (logback.xml) can access the property as `${LOG_LEVEL}`.

---

## **Visual Steps**

- `mvn ...` —> compiles
- `exec:java` —> runs your app with classpath/deps set up
- `-Dexec.mainClass` —> specifies which `main` to run
- `-DLOG_LEVEL=DEBUG` —> logging system property passed to JVM
- Logback picks up `${LOG_LEVEL}` to adjust logging in real time

---

## **Summary Table**

| Command Type                   | For...                                   | Notes                              |
|---------------------------------|------------------------------------------|-------------------------------------|
| `java -jar ...`                 | Production/standalone use, fat JAR       | Needs all dependencies bundled      |
| `java -cp ... MainClass`        | Small demos, custom classpath            | Needs all dependencies listed       |
| `mvn exec:java ...`             | Dev use, skips JAR step                  | Maven sets up dependencies          |
| `-DLOG_LEVEL=DEBUG`             | Dynamic log level at runtime             | Passed as system property           |

---
