package com.dapperquokka.spring_boot_demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RestControllerDemo {

	@GetMapping("/hello")
	public String hello() {
		return "Hello, World!";
	}
}
