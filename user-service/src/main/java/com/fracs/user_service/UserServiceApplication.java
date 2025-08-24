package com.fracs.user_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

import vn.edu.fpt.common.audit.EnableAuditLogging;

@SpringBootApplication
@EntityScan(basePackages = { "vn.edu.fpt.model.entities", "vn.edu.fpt.model.entities" })
@ComponentScan(basePackages = { "com.fracs.user_service", "vn.edu.fpt" })
@EnableDiscoveryClient
@EnableFeignClients
@EnableAuditLogging
public class UserServiceApplication {
	public static void main(String[] args) {
		SpringApplication.run(UserServiceApplication.class, args);
	}

}
