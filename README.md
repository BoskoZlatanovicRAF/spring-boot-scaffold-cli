# Spring Boot Scaffold CLI

A small Java CLI tool that automatically generates a standard Spring Boot folder structure inside an existing project.
It detects the project's base package by scanning for the class annotated with `@SpringBootApplication`, then creates common top-level directories and inserts template utility classes.

The tool works on macOS, Linux, and Windows.
It is compatible with **Java 8 and above**.

---

## Features

* Detects the base package automatically using `@SpringBootApplication`.
* Creates common Spring Boot directories:

  ```
  controller/
  service/
  repository/
  model/
  dto/
  config/
  mapper/
  exception/
  util/
  validation/
  endpoint/
  swagger/
  ```
* Generates:

    * `ExceptionUtils`
    * `HttpException`
    * `WebConfig` with a CORS configuration (that's just my liking)
* No hardcoded paths; fully platform-independent.
* Java 8+ compatible

---

## Requirements

* Java 8+ installed
* Maven installed
* A Spring Boot project where the main application class is annotated with `@SpringBootApplication`
* The scaffold JAR file built from this project

---

## Building the Scaffold CLI

Clone or copy this project, then build it using Maven:

```
mvn clean package
```

After the build completes, the JAR will be available at:

```
target/spring-boot-scaffold-1.0-jar-with-dependencies.jar
```

This is the file you will execute inside other Spring Boot projects.

---

## Usage

Navigate to the root of an existing Spring Boot project.
This directory must contain:

```
src/main/java/
```

Run:

```
java -jar path/to/spring-scaffold.jar init
```

Example:

```
java -jar ~/bin/spring-scaffold.jar init
```

---

## What Happens When You Run the CLI

1. It scans `src/main/java`.

2. It identifies the class containing `@SpringBootApplication`.

3. It determines the base package folder, for example:

   ```
   src/main/java/com/example/demo
   ```

4. It creates the predefined top-level directories inside the base package.

5. It generates:

    * `util/ExceptionUtils.java`
    * `exception/HttpException.java`
    * `config/WebConfig.java`

6. It prints a summary once the process is complete.

No existing files are overwritten.

---

## Notes on Generated Classes

The generated utility classes are minimal versions that expect:

* `spring-boot-starter-web`
* Lombok (`@Getter`)

These dependencies are common in Spring Boot projects.
If your project does not use them, the classes can be adjusted manually after generation.

---

## Removing Templates (Optional)

If you prefer not to generate any of the template classes, simply delete them after running the tool.
The directory structure generation does not depend on the templates.

---

## Example Project Structure After Running the Tool

```
src/main/java/com/example/demo/
    controller/
    service/
    repository/
    model/
    dto/
    config/
        WebConfig.java
    mapper/
    exception/
        HttpException.java
    util/
        ExceptionUtils.java
    validation/
    endpoint/
    swagger/
    DemoApplication.java
```

---

## License

This scaffold tool is free to use, modify, or redistribute.