package com.devlab.ordertracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class OrdertrackerApplication {

	public static void main(String[] args) {
		SpringApplication.run(OrdertrackerApplication.class, args);
	}

}
