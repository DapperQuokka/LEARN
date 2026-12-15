# Inversion of Control

Inversion of Control (IoC) means application code stops constructing and holding the objects it uses. A container creates those objects, keeps them, and hands them over when the application asks.

In ordinary Java the caller decides:

```java
Coach coach = new CricketCoach();
coach.getDailyWorkout();
```

The line `new CricketCoach()` hard-wires one sport. Swapping in a tennis coach means editing every class that constructed a `CricketCoach`. IoC moves that decision out of those classes. They depend on a `Coach` type, and the container supplies a concrete coach at runtime.

## The coach scenario

The application needs a daily workout. It calls `getDailyWorkout()` on a `Coach`. Several implementations can satisfy that call:

```java
public interface Coach {
    String getDailyWorkout();
}

public class CricketCoach implements Coach {
    public String getDailyWorkout() {
        return "Practice fast bowling for 15 minutes";
    }
}

public class TennisCoach implements Coach {
    public String getDailyWorkout() {
        return "Practice your backhand volley";
    }
}
```

The application code stays the same when the sport changes. It asks for a `Coach`. Configuration decides whether that object is a `CricketCoach`, a `TennisCoach`, or a `HockeyCoach`. Adding a new sport means a new class and a configuration change, leaving the callers alone.

## The container is the object factory

Spring's container is that factory. You tell it which implementations exist and which one is active. When a component needs a `Coach`, the container constructs the chosen class, stores the instance, and returns it.

```text
application  --needs a Coach-->  Spring container  --reads config-->  CricketCoach
                                                                      TennisCoach
                                                                      HockeyCoach
```

The container in code is an `ApplicationContext`. At startup it reads the configuration, creates the objects (called beans), and wires them together. On shutdown it releases them. Your classes call methods on the beans. They do not call `new` for objects the container manages.

## What the container does

Two jobs sit together:

- **Create and manage objects (IoC).** The container decides when a bean is constructed, how long it lives, and when it is destroyed. The usual scope is one shared instance for the whole application (singleton). A prototype bean is a new instance on every request.
- **Inject dependencies (dependency injection).** If `CoachController` needs a `Coach`, the container passes the coach in through the constructor, a setter, or a field. The controller lists what it needs. The container fills it in. That is dependency injection, and it is how IoC shows up in application code.

```java
@RestController
public class CoachController {

    private final Coach coach;

    public CoachController(Coach coach) {
        this.coach = coach;
    }

    @GetMapping("/dailyworkout")
    public String dailyWorkout() {
        return coach.getDailyWorkout();
    }
}
```

`CoachController` never names `CricketCoach`. The constructor parameter is the injection point. Which class is passed in comes from configuration.

## Configuring the container

The container needs a recipe for each bean. Spring accepts three styles. A project can mix them. Boot applications use the two Java styles.

**XML (legacy).** A file such as `applicationContext.xml` lists classes. The container reads it at startup. You still see this in older codebases.

```xml
<bean id="myCoach" class="com.dapperquokka.CricketCoach"/>
```

**Java annotations (modern).** Mark a class with `@Component` (or `@Service`, `@Repository`, `@RestController`). `@SpringBootApplication` turns on a component scan of its package and the packages below it, so those classes become beans with no XML. When several classes implement `Coach`, mark the one that should be injected with `@Primary`, or name the one you want at the injection point with `@Qualifier`.

**Java source code (modern).** A class annotated with `@Configuration` declares beans explicitly. A `@Bean` method returns the instance the container should manage. Use this when the class comes from a library you cannot annotate, or when construction needs arguments you want to see in code.

```java
@Configuration
public class SportConfig {

    @Bean
    public Coach coach() {
        return new TennisCoach();
    }
}
```

Changing the sport is a change inside `coach()`, or a change of `@Primary` / `@Qualifier`. `CoachController` stays as it is.
