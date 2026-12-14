package com.dapperquokka.spring_boot_demo.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RestControllerDemo {

	@GetMapping("/hello")
	public String hello() {
		return "Hello, World!";
	}

	// inject properties for: coach.name and team.name
	@Value("${coach.name}")
	private String coachName;

	@Value("${team.name}")
	private String teamName;

	@GetMapping("/teaminfo")
	public String teamInfo() {
		return "Coach: " + coachName + ", Team Name: " + teamName;
	}
}
