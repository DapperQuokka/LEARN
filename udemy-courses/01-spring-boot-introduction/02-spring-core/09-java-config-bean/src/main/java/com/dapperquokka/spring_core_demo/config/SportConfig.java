package com.dapperquokka.spring_core_demo.config;

import com.dapperquokka.spring_core_demo.common.Coach;
import com.dapperquokka.spring_core_demo.common.SwimCoach;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SportConfig {

    // Create a bean using the @Bean annotation
    @Bean("aquatic")
    // add a custom bean id of "aquatic" to our SwimCoach object
    public Coach swimCoach() {
        return new SwimCoach();
    }
}
