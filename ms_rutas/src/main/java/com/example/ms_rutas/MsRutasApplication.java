package com.example.ms_rutas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableJpaAuditing
@EnableScheduling
public class MsRutasApplication {

	public static void main(String[] args) {
		SpringApplication.run(MsRutasApplication.class, args);
	}

}
