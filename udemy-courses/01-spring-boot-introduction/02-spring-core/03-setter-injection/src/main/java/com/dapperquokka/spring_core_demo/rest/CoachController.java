package com.dapperquokka.spring_core_demo.rest;

import com.dapperquokka.spring_core_demo.common.Coach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CoachController {

    private Coach myCoach;

    // you don't have to just use a setter method, any method will work with setter injection
    @Autowired
    public void doSomeStuff(Coach coach) {
        this.myCoach = coach;
    }

    /*
        @Autowired
        public void doSomeStuff(Coach coach) {
            this.myCoach = coach;
        }
     */

    @GetMapping("/dailyworkout")
    public String getDailyWorkout() {
        return myCoach.getDailyWorkout();
    }
}
