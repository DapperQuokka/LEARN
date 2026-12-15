package com.dapperquokka.spring_core_demo.rest;

import com.dapperquokka.spring_core_demo.common.Coach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CoachController {

    private Coach myCoach;

    private Coach anotherCoach;

    @Autowired
    public CoachController(
            @Qualifier("cricketCoach") Coach coach,
            @Qualifier("cricketCoach") Coach otherCoach
    ) {

        System.out.println("In constructor: " + getClass().getSimpleName());

        myCoach = coach;
        anotherCoach = otherCoach;
    }

    @GetMapping("/dailyworkout")
    public String getDailyWorkout() {
        return myCoach.getDailyWorkout();
    }

    @GetMapping("/check")
    public String checkCoach() {
        return "Comparing beans: myCoach == anotherCoach, " + (myCoach == anotherCoach) ;
    }
}
