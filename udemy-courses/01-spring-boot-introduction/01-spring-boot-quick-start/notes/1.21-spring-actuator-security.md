# Spring Boot Actuator Security

Actuator endpoints describe the running process: beans, environment values, mappings, metrics, and thread dumps. On a laptop that is useful. On a network, the same URLs give away application internals. Spring Security is how you require a login before those URLs respond.

Exposure and security answer different questions. Exposure (`management.endpoints.web.exposure.include`) decides whether a URL exists. Security decides who may call a URL that exists.

## Add Spring Security

Add the starter next to Actuator. The parent POM manages the version.

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

Restart the app. With no `SecurityFilterChain` bean of your own, Spring Boot secures the web application, including Actuator:

- `GET /actuator/health` stays open. Load balancers and orchestrators can probe it without credentials. Only `GET` is open. Other methods on that path require a login.
- Every other Actuator URL requires authentication. That includes `/actuator`, `/actuator/info`, `/actuator/beans`, and `/actuator/mappings`.
- Your own controllers, such as `/hello`, require authentication too. Security applies to the whole app, and Boot's Actuator rule is the exception for health.

A browser request that is not allowed through gets the login form. A `curl` request with an `Authorization` header uses HTTP Basic. Both are enabled by the auto-configuration.

## The default user

Spring Boot creates one in-memory user so the app can start before you have a real user store.

- **Username:** `user`
- **Password:** a random value printed once at startup, at WARN level:

```text
Using generated security password: 78fa095d-3f4c-48b1-ad50-e24c31d5cf35

This generated password is for development use only. Your security configuration must be updated before running your application in production.
```

The line comes from `org.springframework.boot.security.autoconfigure`. If logging for that category is quieter than WARN, the password is not printed. Each restart generates a new one.

Try a secured endpoint:

```bash
curl -u user:<password-from-the-log> http://localhost:8080/actuator/beans
```

`/actuator/health` still returns `{"status":"UP"}` with no `-u`.

## Override the username and password

Set both properties to stop the generated password. Use this for local development.

```properties
spring.security.user.name=DapperQuokka
spring.security.user.password=123ABC
spring.security.user.roles=USER
```

`roles` is optional. The default role is `USER`, which Spring Security treats as `ROLE_USER`.

The password in `application.properties` is plain text on disk. Keep that file out of shared repositories, or use a local override (`application-local.properties`, an environment variable `SPRING_SECURITY_USER_PASSWORD`) so the secret is not committed. The log line about a generated password disappears once `spring.security.user.password` is set.

## Custom security

The property user is a single account in memory. A real application replaces it.

- **Users from a database.** Provide a `UserDetailsService` bean. Spring Security calls it with the username from the login form or the Basic header and checks the returned password and authorities.
- **Hashed passwords.** Store a hash, not the original password. A `PasswordEncoder` bean (bcrypt is the usual choice) hashes the submitted password and compares it to the stored value.
- **Roles.** Give operators `ROLE_ENDPOINT_ADMIN` and leave everyone else without it, then require that role on Actuator routes.

A custom `SecurityFilterChain` bean turns off Boot's Actuator rules completely. Health is no longer public unless your chain says so, and the rest of the app needs its own chain too. One chain can be limited to Actuator with `EndpointRequest`:

```java
@Configuration
public class ActuatorSecurityConfig {

    @Bean
    public SecurityFilterChain actuatorSecurity(HttpSecurity http) throws Exception {
        http.securityMatcher(EndpointRequest.toAnyEndpoint());
        http.authorizeHttpRequests(requests -> requests
                .requestMatchers(EndpointRequest.to(HealthEndpoint.class)).permitAll()
                .anyRequest().hasRole("ENDPOINT_ADMIN"));
        http.httpBasic(Customizer.withDefaults());
        return http.build();
    }
}
```

`EndpointRequest` lives in `org.springframework.boot.security.autoconfigure.actuate.web.servlet`. Because this bean exists, add a second `SecurityFilterChain` for `/hello` and the rest of the application. Order them with `@Order` so the Actuator matcher is considered first.

## Removing endpoints

Leaving health open is intentional. Hiding an endpoint is a separate switch from requiring a login.

| Goal | Property | Result |
| --- | --- | --- |
| Hide specific IDs that `include` would otherwise publish | `management.endpoints.web.exposure.exclude=beans,env` | Those URLs are not registered. Callers get 404. |
| Turn an endpoint off entirely | `management.endpoint.health.enabled=false` | The endpoint is not created, including for JMX. |
| Keep the URL, require a login | Spring Security, as above | Unauthenticated calls get the login page or 401. Authenticated calls get the JSON. |

`exclude` is a comma-separated list of endpoint IDs (`health`, `info`), and it wins over `include`:

```properties
management.endpoints.web.exposure.include=*
management.endpoints.web.exposure.exclude=health,info
```

That configuration publishes every Actuator endpoint except health and info. Dropping `health` also removes the URL a load balancer polls. Prefer excluding sensitive IDs (`env`, `beans`, `heapdump`) and leaving `health` exposed and unauthenticated.
