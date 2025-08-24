package vn.edu.fpt.fracs.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Data;

@ConfigurationProperties(prefix = "fracs.app")
@Data
public class JwtProperties {
    private String jwtSecret;
}
