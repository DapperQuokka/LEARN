# Custom Application Properties

Application code needs values that change between machines: a coach name, a team name, a port, a feature flag. Those values belong in configuration, so a new environment can change them without a code edit.

Spring Boot reads `src/main/resources/application.properties` at startup and adds every key to the `Environment`. Keys you invent are treated the same as Boot's own keys (`server.port`, `spring.application.name`). The file can also be `application.yml`. Pick one format for the project. If both files exist in the same directory, the `.properties` file wins.

## Define the keys

Add any keys you need. Dots group related names:

```properties
coach.name=Mickey Mouse
team.name=The Mouse Club
```

A missing file is fine: Boot still starts, and only its built-in defaults apply. A key you later inject and forget to define is a startup failure. The context refuses to create the bean and reports that the placeholder could not be resolved.

## Inject with `@Value`

`@Value` reads one key into a field or constructor parameter. The class must be a Spring bean (`@RestController`, `@Service`, `@Component`, or a class created with `@Bean`). A plain `new CoachController()` skips injection.

```java
@RestController
public class CoachController {

    @Value("${coach.name}")
    private String coachName;

    @Value("${team.name}")
    private String teamName;

    @GetMapping("/teaminfo")
    public String teamInfo() {
        return "Coach: " + coachName + ", Team: " + teamName;
    }
}
```

`GET /teaminfo` returns `Coach: Mickey Mouse, Team: The Mouse Club`.

Constructor parameters work the same way, and they keep the fields `final`:

```java
public CoachController(
        @Value("${coach.name}") String coachName,
        @Value("${team.name}") String teamName) {
    this.coachName = coachName;
    this.teamName = teamName;
}
```

Give a placeholder a default with a colon. The default is used only when the key is absent:

```java
@Value("${coach.name:Unknown}")
private String coachName;
```

Boot converts simple types. `@Value("${team.size:11}")` on an `int` field parses the text `11`. Lists, durations, and nested groups get awkward with one placeholder each. Those fit `@ConfigurationProperties` better.

Write the name inside `@Value` in kebab case (`${demo.item-price}`). That form also matches `demo.itemPrice` in the file and `DEMO_ITEMPRICE` in the environment. `@Value("${demo.itemPrice}")` still matches the camel-case key and the environment variable, and it skips `demo.item-price`.

## Override a value

The file inside the project is the lowest source you normally care about. A later source replaces the same key:

| Source | Example |
| --- | --- |
| `application.properties` in `src/main/resources` | `coach.name=Mickey Mouse` |
| Profile file, when that profile is active | `application-prod.properties` |
| Environment variable | `COACH_NAME=Ada` |
| Command-line argument | `--coach.name=Ada` |

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments=--coach.name=Ada
```

`/teaminfo` then shows Ada, and the file is left unchanged. Profile files load when you set `spring.profiles.active=prod`.

## Group keys with `@ConfigurationProperties`

Several related keys are easier as one typed object than as a list of `@Value` annotations. Boot binds every key under a prefix onto a class:

```properties
team.name=The Mouse Club
team.coach=Mickey Mouse
```

```java
@ConfigurationProperties(prefix = "team")
public class TeamProperties {

    private String name;
    private String coach;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCoach() { return coach; }
    public void setCoach(String coach) { this.coach = coach; }
}
```

Register the class once, on the application class:

```java
@SpringBootApplication
@EnableConfigurationProperties(TeamProperties.class)
public class SpringBootDemoApplication {
    // ...
}
```

Inject `TeamProperties` into the controller like any other bean. A record or a class with one constructor binds through that constructor. A class with setters binds through the setters.

The prefix on the annotation is kebab case (`team`, or `my.main-project.person`). These file and environment forms all bind to a `firstName` field under that prefix:

| Form | Example |
| --- | --- |
| Kebab case, preferred in `.properties` and YAML | `my.main-project.person.first-name` |
| Camel case | `my.main-project.person.firstName` |
| Underscores | `my.main-project.person.first_name` |
| Environment variable | `MY_MAINPROJECT_PERSON_FIRSTNAME` |

`@ConfigurationProperties` supports that relaxed binding fully, and IDEs can autocomplete the keys if you add the optional `spring-boot-configuration-processor` dependency. `@Value` has limited relaxed binding and no metadata. `@Value` does evaluate Spring Expression Language in the annotation. `@ConfigurationProperties` binds the text as data and does not evaluate expressions.
