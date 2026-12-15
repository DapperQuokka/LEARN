package com.dapperquokka.spring_core_demo.common;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
public class CricketCoach implements Coach {

    public CricketCoach() {
        System.out.println("In constructor: " + getClass().getSimpleName());
    }

    // define our init method
    @PostConstruct
    public void startup() {
        System.out.println("In startup: " + getClass().getSimpleName());
    }

    // define our destroy method
    @PreDestroy
    public void shutdown() {
        System.out.println("In shutdown: " + getClass().getSimpleName());
    }

    @Override
    public String getDailyWorkout() {
        return "Practice 15 minutes of fast bowling :-)";
    }
}
