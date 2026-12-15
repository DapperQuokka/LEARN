# Dependency Injection

Dependency injection is how Spring's container performs inversion of control. A class lists the objects it needs. The container creates those objects, assembles them, and passes the finished graph in. The class uses its helpers immediately and does not construct them.

This follows the dependency inversion principle: a client depends on an abstraction (`Coach`) and delegates the choice of concrete class to something else. In Spring, that something else is the container. Injection is the mechanism. The principle is the reason the mechanism exists.

## The car factory

Ordering a car from a factory works the same way. You ask for a car. You do not collect the engine, the seats, and the wheels yourself. The factory builds those parts, assembles them, and hands you a car that is ready to drive.

A Spring bean is that car. You ask the container for a `Coach`. If the coach needs an assistant coach, a nurse, or a medical-staff collaborator, the container builds those first and wires them into the coach. The object you receive is complete.

## The coach and its helpers

`CricketCoach` can depend on other beans. Those dependencies are themselves created and injected by the container, so one request pulls in a whole graph.

```java
@Component
public class CricketCoach implements Coach {

    private final FortuneService fortuneService;

    public CricketCoach(FortuneService fortuneService) {
        this.fortuneService = fortuneService;
    }

    public String getDailyWorkout() {
        return "Practice fast bowling for 15 minutes. " + fortuneService.getFortune();
    }
}
```

`CoachController` from the inversion-of-control notes asks only for a `Coach`. The container sees that the chosen coach needs a `FortuneService`, creates that bean, passes it into `CricketCoach`, then passes the coach into the controller. Nothing in the controller mentions `FortuneService`.

## Injection types

Spring can supply a dependency through a constructor, a setter, or a field.

### Constructor injection

Use a constructor for dependencies the object cannot work without. The Spring team recommends this as the first choice. The dependency is assigned once, the field can be `final`, and the object is unusable until every required collaborator is present.

Since Spring Framework 4.3, a class with a single constructor does not need `@Autowired` on that constructor. The container calls it anyway. Add `@Autowired` when the class has more than one constructor and you need to mark which one Spring should call.

### Setter injection

Use a setter when the dependency is optional. If nobody provides one, the class keeps a default and still runs.

```java
@Component
public class CricketCoach implements Coach {

    private FortuneService fortuneService = () -> "Today is your lucky day";

    @Autowired
    public void setFortuneService(FortuneService fortuneService) {
        this.fortuneService = fortuneService;
    }
}
```

`@Autowired` on a setter asks the container to call it. Omit the annotation and the setter stays ordinary Java. The default fortune remains in place.

### Field injection

`@Autowired` on a field tells the container to set that field after construction. Examples and older code use it because it is short. Constructor injection remains the better default: the required collaborators are visible in the constructor, and tests can pass them in with `new`.

## Autowiring

Autowiring is the container matching a dependency to a bean and injecting it for you.

By default it matches on type. A constructor parameter of type `FortuneService` receives the bean whose class is `FortuneService`, or the bean whose class implements that interface. You do not name the bean at the injection point.

Startup fails with a clear error in two common cases:

- **No match.** Nothing in the context is a `FortuneService`. The usual fix is `@Component` on the implementation, or a `@Bean` method that returns one.
- **More than one match.** Both `HappyFortuneService` and `RandomFortuneService` implement `FortuneService`. Mark one `@Primary`, or name the one you want with `@Qualifier("happyFortuneService")` on the parameter. The bean's default name is the class name with a lowercase first letter.

```java
public CricketCoach(@Qualifier("happyFortuneService") FortuneService fortuneService) {
    this.fortuneService = fortuneService;
}
```

The scan that discovers `@Component` classes is the same one `@SpringBootApplication` turns on: the application class's package and every package under it.
