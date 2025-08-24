package vn.edu.fpt.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Data;

/**
 * Configuration properties for distributed tracing
 */
@Data
@ConfigurationProperties(prefix = "tracing")
public class TracingProperties {

    private boolean enabled = true;
    private Zipkin zipkin = new Zipkin();
    private Sampling sampling = new Sampling();

    @Data
    public static class Zipkin {
        private String baseUrl = "https://zipkin.fracs.tech";
        private String endpoint = "/api/v2/spans";

        public String getFullEndpoint() {
            return baseUrl + endpoint;
        }
    }

    @Data
    public static class Sampling {
        private float probability = 1.0f;
    }
}
