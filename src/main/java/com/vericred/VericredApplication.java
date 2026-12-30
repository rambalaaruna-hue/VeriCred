package com.vericred;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
@EnableScheduling
@SpringBootApplication
public class VericredApplication {

	public static void main(String[] args) {
		SpringApplication.run(VericredApplication.class, args);
	}

}
