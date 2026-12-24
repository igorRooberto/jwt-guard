package com.igor.jwt_guard;

import org.springframework.boot.SpringApplication;

public class TestJwtGuardApplication {

	public static void main(String[] args) {
		SpringApplication.from(JwtGuardApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
