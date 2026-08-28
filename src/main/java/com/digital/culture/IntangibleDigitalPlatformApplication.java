package com.digital.culture;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

// 关键：扫描 mapper 包，让 MyBatis-Plus 找到 UserMapper
@MapperScan("com.digital.culture.mapper")
@SpringBootApplication
public class IntangibleDigitalPlatformApplication {

	public static void main(String[] args) {
		SpringApplication.run(IntangibleDigitalPlatformApplication.class, args);
	}

}