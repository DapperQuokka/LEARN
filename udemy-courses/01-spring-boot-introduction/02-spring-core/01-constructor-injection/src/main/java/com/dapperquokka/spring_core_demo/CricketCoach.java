package com.dapperquokka.spring_core_demo;

import org.springframework.stereotype.Component;

@Component
public class CricketCoach implements Coach {

    @Override
    public String getDailyWorkout() {
        return "Practice 15 minutes of fast bowling";
    }
}
