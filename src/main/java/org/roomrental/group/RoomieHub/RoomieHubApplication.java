package org.roomrental.group.RoomieHub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
public class RoomieHubApplication {
	public static void main(String[] args) {
		SpringApplication.run(RoomieHubApplication.class, args);
	}
}
