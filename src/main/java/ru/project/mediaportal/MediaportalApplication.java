package ru.project.mediaportal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class MediaportalApplication {

	public static void main(String[] args) {
		SpringApplication.run(MediaportalApplication.class, args);
	}

}
