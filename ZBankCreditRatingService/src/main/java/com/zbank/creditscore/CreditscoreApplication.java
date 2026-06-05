package com.zbank.creditscore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class CreditscoreApplication {

	public static void main(String[] args) {
		SpringApplication.run(CreditscoreApplication.class, args);
	}

}
