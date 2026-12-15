package com.dapperquokka.spring_core_demo.common;

// Treating this class as a third-party class, which has not been annotated with @Component
// We cannot come into this class and add a @Component annotation ourselves
// Use the @Bean annotation in a @Configuration class to turn this into a bean
public class SwimCoach implements Coach {

    public SwimCoach() {
        System.out.println("In constructor: " + getClass().getSimpleName());
    }

    @Override
    public String getDailyWorkout() {
        return "Swim 100 meters as a warm up";
    }
}
