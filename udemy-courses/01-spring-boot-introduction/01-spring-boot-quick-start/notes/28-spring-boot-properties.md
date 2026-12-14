# Spring Boot Properties

`application.properties` holds two kinds of keys. Custom keys, such as `coach.name`, are ones you invent and read with `@Value` or `@ConfigurationProperties`. Spring Boot properties are keys Boot already understands. Setting one changes a feature Boot built: the HTTP port, log levels, the datasource, Actuator exposure, or the default security user.

The same keys work in `application.yml`, as environment variables (`SERVER_PORT=7070`), and as command-line arguments (`--server.port=7070`). A later source replaces the same key from the file.

Boot documents them in the [Common Application Properties](https://docs.spring.io/spring-boot/appendix/application-properties/index.html) appendix. That list runs well over a thousand entries, and jars on the classpath can add more. The appendix groups them like this:

| Group | What it configures |
| --- | --- |
| Core | Logging, `info.*`, and other process-wide settings |
| Server | Embedded Tomcat, Jetty, or Undertow: port, context path, sessions |
| Web | Spring MVC and related HTTP behavior, including GraphQL |
| Security | The default user, OAuth2, and other security auto-configuration |
| Data | JDBC, JPA, MongoDB, Redis, and other data stores |
| Actuator | Management endpoints, health, and metrics |
| Integration | Messaging and other integration libraries, such as ActiveMQ |
| Devtools | Restart, live reload, and remote debug support |
| Testing | Mock MVC, test database replacement, and other test defaults |

Cache, mail, transactions, JSON, and Docker Compose each have their own section in the appendix as well. A property does nothing useful until the starter that reads it is on the classpath. `spring.datasource.url` is ignored without a JDBC starter. `management.endpoints.web.exposure.include` is ignored without Actuator.

## Core

Core keys include logging. Boot logs to the console at `INFO` until you change it. `logging.level.<logger>` sets one logger. The level applies to that logger and everything under it. Common levels, from quietest to most detail, are `ERROR`, `WARN`, `INFO`, `DEBUG`, and `TRACE`.

```properties
logging.level.org.springframework=DEBUG
logging.level.org.hibernate=TRACE
logging.level.com.dapperquokka=INFO
```

Console logging is the default. A file is written when you set a name or a directory:

```properties
# Exact file, relative to the directory you started the app from, or an absolute path
logging.file.name=spring-boot-demo.log
```

```properties
# Directory only. Boot writes spring.log inside it.
logging.file.path=/Users/justintran/development/spring-boot-demo
```

When both are set, Boot uses `logging.file.name` and ignores `logging.file.path`. Files roll over at 10 MB.

## Server

These keys configure the embedded HTTP server. The course examples are server properties. The appendix lists them under Server, separate from Web.

```properties
server.port=7070
server.servlet.context-path=/my-demo-application
server.servlet.session.timeout=15m
```

| Property | Default | Effect |
| --- | --- | --- |
| `server.port` | `8080` | Port Tomcat listens on. |
| `server.servlet.context-path` | empty, so the app is at `/` | Prefix added to every application URL. |
| `server.servlet.session.timeout` | `30m` | How long an HTTP session lives. A suffix of `m` is minutes. With no suffix, the number is seconds. |

With the values above, the hello route moves to:

http://localhost:7070/my-demo-application/hello

That URL is HTTP. HTTPS needs a certificate and `server.ssl.*` properties as well. Actuator paths sit under the context path too, so health becomes `/my-demo-application/actuator/health`.

## Actuator

These keys apply once `spring-boot-starter-actuator` is on the classpath. Endpoint IDs are names such as `health`, `info`, `beans`, and `mappings`.

```properties
management.endpoints.web.exposure.include=*
management.endpoints.web.exposure.exclude=beans,mappings
management.endpoints.web.base-path=/actuator
```

`include=*` publishes every endpoint ID. `exclude` then removes IDs from that set, and it wins when an ID appears in both. The ID for request mappings is `mappings`. `base-path` defaults to `/actuator` already, so the line above keeps the usual prefix. Set it to something else, such as `/management`, when you want a different URL. Health is then `/management/health`, still under `server.servlet.context-path` when that is set.

## Security

These keys apply once `spring-boot-starter-security` is on the classpath. They set the single in-memory user Boot creates.

```properties
spring.security.user.name=admin
spring.security.user.password=topsecret
```

The default name is `user`. Leave the password unset and Boot generates one and prints it at startup. A password in this file is plain text. Keep it in a local override or an environment variable (`SPRING_SECURITY_USER_PASSWORD`) so it is not committed.

## Data

These keys apply once a JDBC starter and a database driver are on the classpath. Boot then creates a `DataSource`.

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce
spring.datasource.username=dapperquokka
spring.datasource.password=123ABC
```

| Property | Role |
| --- | --- |
| `spring.datasource.url` | JDBC URL, including host, port, and database name. |
| `spring.datasource.username` | Login name for that database. |
| `spring.datasource.password` | Password for that login. |

The driver class is normally detected from the URL, so `com.mysql.cj.jdbc.Driver` does not need its own line when the MySQL driver jar is a dependency. Treat the password like the security password: local or environment-specific, outside git.

## Devtools, integration, and testing

The other groups are the same idea, with smaller surfaces:

- **Devtools.** Present when `spring-boot-devtools` is on the classpath. `spring.devtools.restart.enabled` defaults to `true`, so a classpath change restarts the process.
- **Integration.** Connection settings for libraries such as ActiveMQ (`spring.activemq.broker-url`). The starter has to be present before the keys are read.
- **Testing.** Keys such as `spring.test.mockmvc.print` change test slices only. They do not affect the running server.
