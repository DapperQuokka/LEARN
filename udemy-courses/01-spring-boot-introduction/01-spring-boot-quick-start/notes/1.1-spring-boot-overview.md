# Spring Boot

Spring Boot is an opinionated layer on top of the Spring Framework. It keeps Spring’s programming model and adds defaults, dependency bundles, and an embedded server so an application can start with very little manual setup.

## Spring in a nutshell

The Spring Framework is a widely used Java application framework. Its core idea is an **Inversion of Control (IoC)** container: the framework creates objects (beans) and wires them together, instead of application code constructing every dependency itself.

Common pieces of the framework:

- **Dependency injection.** Collaborators are declared (usually with `@Autowired`, constructor injection, or `@Bean` methods) and Spring supplies them.
- **Aspect-oriented programming.** Cross-cutting behavior such as transactions (`@Transactional`) and security is applied around business methods.
- **Spring MVC.** Request mapping, controller methods, validation, and view or JSON rendering for web applications.
- **Data access.** Integration with JDBC, JPA, and transaction management so persistence code stays small.
- **A large ecosystem.** Security, messaging, batch processing, and integration with databases, caches, and external APIs.

Spring supplies the building blocks. Configuring those blocks by hand is the part Spring Boot is meant to shrink.

## The problem with a traditional Spring setup

A classic Spring application works, but the path to a running server is long:

- **JAR dependencies.** Each library (Spring MVC, Jackson, a database driver, a connection pool, validation) must be chosen and kept on compatible versions. Conflicts show up as classpath errors at startup or at runtime.
- **Configuration.** Beans, component scanning, view resolvers, and data sources are declared explicitly, historically in XML and later with `@Configuration` classes. Missing one bean often fails only when a request hits that path.
- **An external servlet container.** The app is packaged (often as a WAR) and deployed to a separately installed server such as Tomcat, Jetty, or JBoss/WildFly. Local setup, port configuration, and server versions become part of the project.
- **Boilerplate before features.** A new web endpoint needs the container, the Spring web stack, JSON handling, and a main configuration before any business logic runs.

## How Spring Boot addresses it

Spring Boot is a convention-over-configuration toolkit for Spring. It does not replace Spring; it starts a Spring application with sensible defaults and lets you override them.

- **Easier start.** A single main class annotated with `@SpringBootApplication` bootstraps the container. That annotation combines:
  - `@Configuration` — this class can define beans
  - `@EnableAutoConfiguration` — Spring Boot may configure beans automatically
  - `@ComponentScan` — classes in this package and below are picked up as components
- **Starters.** Curated dependency sets such as `spring-boot-starter-web`, `spring-boot-starter-data-jpa`, and `spring-boot-starter-security` pull in a consistent group of libraries. You add the starter; the build tool brings the matching transitive dependencies.
- **Dependency management.** The `spring-boot-starter-parent` POM (Maven) or the Spring Boot BOM (Gradle) fixes versions of Spring and common third-party libraries so they are tested together. That removes most manual version alignment.
- **Auto-configuration.** At startup, Spring Boot inspects the classpath and `application.properties` / `application.yml`. If it finds a web starter, it configures a `DispatcherServlet` and an embedded server. If it finds a JDBC driver and a URL, it configures a `DataSource`. Auto-configuration backs off when you define your own bean of the same type.
- **Embedded HTTP server.** `spring-boot-starter-web` includes Apache Tomcat by default. Jetty or Undertow can be used instead by swapping the embedded-server dependency. The process listens for HTTP itself; a separate server install is unnecessary for development and for many production deployments.
- **Production extras.** Actuator (`spring-boot-starter-actuator`) adds health, metrics, and info endpoints. Profiles (`spring.profiles.active`) switch configuration between local, test, and production.

Typical run flow:

1. `main` calls `SpringApplication.run(...)`.
2. The environment loads property sources (defaults, `application.yml`, environment variables, command-line args).
3. Auto-configuration and your `@Component` / `@Bean` definitions populate the context.
4. The embedded server starts and registers the dispatcher servlet.
5. The application is ready to take requests.

## Spring Boot and the Spring Framework

Spring Boot uses the Spring Framework underneath. Controllers are still `@RestController` or `@Controller` methods. Services are still `@Service` beans. Transactions, security, and data access are still Spring’s.

What Boot adds is the packaging and startup experience: starters, auto-configuration, the embedded server, and opinionated property names (`server.port`, `spring.datasource.url`, and so on). When a default is wrong, you override it with a property or an explicit `@Bean`. The rest of the application is ordinary Spring.

## Spring Initializr

[Spring Initializr](https://start.spring.io) generates a buildable project so you can skip the empty-directory setup.

You choose:

- **Build tool** — Maven or Gradle
- **Language** — Java, Kotlin, or Groovy
- **Spring Boot version**
- **Project metadata** — group, artifact, name, package, Java version
- **Dependencies** — starters such as Spring Web, Spring Data JPA, Lombok, or Validation

The download is a normal Maven or Gradle project:

- A build file (`pom.xml` or `build.gradle`) with the selected starters and the Spring Boot plugin
- An application class with `main` and `@SpringBootApplication`
- `src/main/resources/application.properties` (or `.yml`)
- A basic test class that loads the Spring context

Import that project into an IDE (IntelliJ IDEA, Eclipse, VS Code) and run the main class.

## Embedded server

Boot packages a servlet container inside the application.

- **Default:** Apache Tomcat, via `spring-boot-starter-tomcat`, which `spring-boot-starter-web` brings in.
- **Alternatives:** exclude Tomcat and add `spring-boot-starter-jetty` or `spring-boot-starter-undertow`.
- **Port and address:** `server.port` (default `8080`) and `server.address`.
- **Self-contained process:** one JVM starts the app and the server. Shutdown of the process stops both.

Because the server is a library on the classpath, local development does not require installing or aligning an external Tomcat. The same artifact can run in CI, on a VM, or in a container.

## Running a Spring Boot application

The app is a standard Java process with a `main` method.

From the IDE, run the class that contains:

```java
@SpringBootApplication
public class DemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
```

From the command line, after a build:

- Maven: `./mvnw spring-boot:run` during development, or `java -jar target/app.jar` for the packaged jar
- Gradle: `./gradlew bootRun`, or `java -jar build/libs/app.jar`

Arguments and environment variables override `application.properties`. For example, `java -jar app.jar --server.port=9090` starts on port 9090.

Tests use `@SpringBootTest` to start a context (and optionally a random web port) without a separate server install.

## Deploying a Spring Boot application

Two common shapes:

**Executable JAR (the usual Boot style).** The Spring Boot build plugin produces a fat JAR: application classes, dependencies, and a loader that starts the embedded server. Deploy by copying the JAR and running `java -jar`. This fits virtual machines, containers, and many PaaS setups. One artifact, one process, no external servlet container.

**WAR on an external server.** Boot can still build a traditional WAR for Tomcat, Jetty, or JBoss/WildFly:

- Package as `war` in Maven or Gradle.
- Extend `SpringBootServletInitializer` and override `configure` so the external container can bootstrap the Spring context.
- Mark the embedded server dependency as `provided` so the external container supplies the servlet API and the server itself.

External deployment is useful when the organization already standardizes on an application server. For new services, the executable JAR is the path Boot is designed around.
