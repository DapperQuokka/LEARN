# What is Maven?

Apache Maven is a build and project-management tool for Java (and other JVM languages). Its most common job is compiling the project, running tests, packaging an artifact, and downloading the libraries that code depends on.

It is convention-driven. A project follows a standard directory layout and a fixed build lifecycle, and a single config file, `pom.xml`, describes what is different about this project: its name, its dependencies, and any plugins that customize the build.

## The problem Maven solves

A Java application almost always needs other people's libraries: Spring, Hibernate, Commons Logging, Jackson for JSON, a JDBC driver, and so on. Each library ships as one or more JAR files.

Doing that by hand means:

- **Finding each JAR.** Download it from the project's website or a Maven page, including the exact version you intend to use.
- **Putting it on the classpath.** Add the file to the IDE build path and to whatever script runs the app. Compile and runtime classpaths can drift apart.
- **Chasing transitive libraries.** Spring itself needs other JARs. Those need still others. A missing one shows up as `ClassNotFoundException` or `NoClassDefFoundError` at runtime.
- **Upgrading.** A version bump means repeating the download and replacing files in every project that copied them in.

Shared network drives of JARs and checked-in `lib/` folders were common workarounds. They are brittle: versions go stale, and two projects can silently use different copies of the same library.

## How Maven handles dependencies

You declare dependencies in `pom.xml`. You name the projects you use; Maven fetches the JARs and puts them on the compile and runtime classpaths.

A dependency is identified by **coordinates**:

| Coordinate | Meaning | Example |
| --- | --- | --- |
| `groupId` | Organization or project group | `org.springframework` |
| `artifactId` | The library name | `spring-context` |
| `version` | The release to use | `6.1.14` |

Optional fields:

- **`scope`** controls when the JAR is needed. `compile` (the default) is on the classpath for compiling and running. `test` is only for tests (JUnit). `provided` is needed to compile but supplied by the runtime (a servlet API on an external Tomcat). `runtime` is needed to run but not to compile.
- **`type`** is usually `jar`.

```xml
<dependency>
    <groupId>org.springframework</groupId>
    <artifactId>spring-context</artifactId>
    <version>6.1.14</version>
</dependency>
```

After that declaration, `mvn compile` and the IDE (once it imports the Maven project) can resolve `org.springframework` classes. You do not download the JAR yourself or edit a build path by hand.

## How Maven finds a JAR

Maven reads `pom.xml`, then resolves each dependency in order:

1. **Local repository.** On your machine this is `~/.m2/repository`, laid out by group, artifact, and version. A later build reuses what is already there.
2. **Remote repositories.** If the artifact is missing locally, Maven downloads it. The default remote is [Maven Central](https://repo.maven.apache.org/maven2/). Companies often add a private repository (Nexus, Artifactory) that proxies Central and hosts internal libraries.
3. **Install into the local repository.** The downloaded JAR and its POM are stored under `~/.m2/repository` so the next build can work offline for that artifact.
4. **Use it for this build.** Maven constructs the classpath from those files and compiles, tests, or runs the project.

Each artifact's own POM lists *its* dependencies. Maven reads those too and repeats the lookup. That is transitive dependency resolution.

## Transitive dependencies

When Maven retrieves a library, it also retrieves the libraries that library needs, and the libraries those need, until the graph is complete.

If your POM depends on Spring Context, Maven also brings in Spring Core, Spring Beans, Spring Expression, and the logging API those modules require. You declare the library you import in code; supporting JARs follow from the published POMs.

Useful commands and controls:

- `mvn dependency:tree` prints the full graph, including which declaration pulled a JAR in.
- **Version mediation.** If two paths ask for different versions of the same artifact, Maven picks the version nearest the root of the tree. A direct dependency in your POM wins over a transitive one. You can also declare the version explicitly, or use a `<dependencyManagement>` block (Spring Boot's parent POM does this) to pin versions in one place.
- **Exclusions.** If a transitive library conflicts with one you chose, exclude it from that dependency and declare the replacement yourself.
- **Scopes propagate with limits.** A transitive `test` dependency does not leak onto your runtime classpath.

## Project layout and the POM

Maven expects a standard tree, so plugins and IDEs know where code lives without extra configuration:

```text
my-app/
  pom.xml
  src/main/java/          application source
  src/main/resources/     config, templates, static files
  src/test/java/          test source
  src/test/resources/     test config
  target/                 compiled classes and the packaged artifact
```

The POM also identifies *your* project with its own `groupId`, `artifactId`, and `version`. Packaging is `jar` by default, or `war` / `pom` for web apps and parent projects. A `<parent>` element inherits dependency versions and plugin settings; Spring Boot apps typically parent `spring-boot-starter-parent`.

Properties (`<properties>`, including `java.version`) and profiles (`<profiles>`) keep environment-specific settings in the same file.

## Building and running

You do not assemble the classpath yourself. Maven reads `pom.xml`, resolves JARs as above, and runs a **lifecycle**: an ordered sequence of phases. Later phases run the earlier ones first.

| Phase | What it does |
| --- | --- |
| `validate` | Check that the project is complete enough to build |
| `compile` | Compile `src/main/java` to `target/classes` |
| `test` | Compile and run unit tests |
| `package` | Bundle classes and resources into a JAR or WAR under `target/` |
| `verify` | Run integration checks |
| `install` | Copy the artifact into `~/.m2/repository` so other local projects can depend on it |
| `deploy` | Upload the artifact to a remote repository |

Plugins do the real work. The compiler plugin compiles, Surefire runs tests, the jar plugin packages. Binding is already set for the default lifecycle; you add plugins (for example the Spring Boot plugin) when you need extra behavior such as `spring-boot:run` or a repackaged executable JAR.

Everyday commands:

- `mvn compile` — compile main sources
- `mvn test` — compile and run tests
- `mvn package` — build the JAR or WAR
- `mvn spring-boot:run` — run a Spring Boot app with the resolved classpath (needs the Spring Boot Maven plugin)
- `mvn clean package` — delete `target/` and build again

The IDE imports the same POM, so the editor's build path matches what the command line uses.
