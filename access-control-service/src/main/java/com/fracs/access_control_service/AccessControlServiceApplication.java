package com.fracs.access_control_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

import io.github.cdimascio.dotenv.Dotenv;
import vn.edu.fpt.common.audit.EnableAuditLogging;

@SpringBootApplication
@EntityScan(basePackages = { "vn.edu.fpt.model.entities", "vn.edu.fpt.model.entities" })
@ComponentScan(basePackages = { "com.fracs.access_control_service", "vn.edu.fpt" })
@EnableDiscoveryClient
@EnableFeignClients
@EnableAuditLogging
public class AccessControlServiceApplication {

	public static void main(String[] args) {
		Dotenv dotenv = Dotenv.configure().load();
		dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
		SpringApplication.run(AccessControlServiceApplication.class, args);
	}

}
