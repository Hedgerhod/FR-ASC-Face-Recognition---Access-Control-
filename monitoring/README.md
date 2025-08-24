# FRACS Monitoring with Prometheus & Grafana

This directory contains the monitoring setup for the FRACS (Facial Recognition Access Control System) microservices using Prometheus for metrics collection and Grafana for visualization.

## 🏗️ Architecture

- **Prometheus**: Metrics collection and storage
- **Grafana**: Metrics visualization and dashboards
- **AlertManager**: Alert handling and notification
- **Micrometer**: Metrics instrumentation for Spring Boot applications

## 🚀 Quick Start

### 1. Start Monitoring Stack

```bash
cd monitoring
docker-compose up -d
```

### 2. Access Interfaces

- **Grafana**: http://localhost:3000 (admin/admin123)
- **Prometheus**: http://localhost:9090
- **AlertManager**: http://localhost:9093

### 3. Configure Services

Add the following configuration to each microservice's `application.properties`:

```properties
# Management and Actuator Configuration
management.endpoints.web.exposure.include=health,info,metrics,prometheus
management.endpoint.health.show-details=when-authorized
management.endpoint.metrics.enabled=true
management.endpoint.prometheus.enabled=true

# Metrics Configuration
management.metrics.export.prometheus.enabled=true
management.metrics.distribution.percentiles-histogram.http.server.requests=true
management.metrics.distribution.percentiles.http.server.requests=0.5,0.9,0.95,0.99
management.metrics.tags.application=${spring.application.name}
management.metrics.tags.environment=${spring.profiles.active:default}

# Custom metrics
management.metrics.enable.jvm=true
management.metrics.enable.system=true
management.metrics.enable.web.server=true
management.metrics.enable.database=true
```

## 📊 Available Metrics

### Default Spring Boot Metrics

- **HTTP requests**: Request count, duration, status codes
- **JVM metrics**: Memory usage, GC, thread pools
- **System metrics**: CPU usage, disk space
- **Database metrics**: Connection pools, query execution

### Custom FRACS Metrics

- **Access Control**: 
  - `fracs.access.attempts` - Total access attempts
  - `fracs.access.granted` - Successful access grants
  - `fracs.access.denied` - Denied access attempts

- **Face Detection**:
  - `fracs.face.detection.attempts` - Face detection attempts
  - `fracs.face.detection.success` - Successful face detections
  - `fracs.face.detection.failure` - Failed face detections

- **Database Operations**:
  - `fracs.database.query.duration` - Database query execution time

## 🎛️ Grafana Dashboards

### FRACS Microservices Dashboard

The included dashboard provides:

1. **Service Health Status** - Up/Down status of all services
2. **HTTP Request Metrics** - Request rate and response times
3. **JVM Memory Usage** - Heap usage across services
4. **Database Connections** - Connection pool metrics
5. **CPU Usage** - System and process CPU utilization
6. **Garbage Collection** - GC duration and frequency

### Custom Dashboard Creation

1. Access Grafana at http://localhost:3000
2. Navigate to "+" → "Dashboard"
3. Add panels with Prometheus queries
4. Save and organize in folders

## 🔍 Prometheus Queries Examples

### Basic Service Health
```promql
up{job=~"fracs-.*"}
```

### Request Rate per Service
```promql
rate(http_server_requests_seconds_count{job=~"fracs-.*"}[5m])
```

### 95th Percentile Response Time
```promql
histogram_quantile(0.95, rate(http_server_requests_seconds_bucket{job=~"fracs-.*"}[5m]))
```

### Memory Usage
```promql
jvm_memory_used_bytes{job=~"fracs-.*", area="heap"}
```

### Custom Access Control Metrics
```promql
rate(fracs_access_attempts_total[5m])
```

## 🚨 Alerting

### Available Alert Rules

Create alert rules in Prometheus for:

- Service down detection
- High response times
- Memory usage thresholds
- Error rate spikes
- Database connection issues

### Example Alert Rule

```yaml
groups:
  - name: fracs-alerts
    rules:
      - alert: ServiceDown
        expr: up{job=~"fracs-.*"} == 0
        for: 1m
        labels:
          severity: critical
        annotations:
          summary: "FRACS service is down"
          description: "{{ $labels.job }} has been down for more than 1 minute"
```

## 🛠️ Usage in Code

### Using Custom Metrics

```java
@Autowired
private FracsMetrics fracsMetrics;

public void processAccessRequest() {
    fracsMetrics.incrementAccessAttempts();
    
    if (accessGranted) {
        fracsMetrics.incrementAccessGranted();
    } else {
        fracsMetrics.incrementAccessDenied();
    }
}
```

### Using @Timed Annotation

```java
@Timed(value = "user.authentication", description = "User authentication time")
public boolean authenticateUser(String username, String password) {
    // Authentication logic
    return true;
}
```

### Manual Timer Usage

```java
@Autowired
private FracsMetrics fracsMetrics;

public void performDatabaseQuery() {
    Timer.Sample sample = fracsMetrics.startDatabaseTimer();
    try {
        // Database operation
        // Your actual database code here
    } finally {
        fracsMetrics.stopDatabaseTimer(sample);
    }
}
```

## 📁 Directory Structure

```
monitoring/
├── docker-compose.yml           # Docker setup for monitoring stack
├── prometheus/
│   └── prometheus.yml          # Prometheus configuration
├── grafana/
│   ├── dashboards/
│   │   └── fracs-microservices.json
│   └── provisioning/
│       ├── datasources/
│       │   └── prometheus.yml
│       └── dashboards/
│           └── dashboard.yml
└── alertmanager/
    └── alertmanager.yml        # Alert routing configuration
```

## 🔧 Configuration Files

### Service Ports

Ensure your services are running on these ports (or update Prometheus config):

- API Gateway: 8080
- User Service: 8081
- Access Control Service: 8082
- Access Management Service: 8083
- Control Point Service: 8084
- Notification Service: 8085
- Package Service: 8086
- Payment Service: 8087
- Eureka Server: 8761

### Network Configuration

If running services in Docker, ensure they're on the same network or update the Prometheus targets in `prometheus.yml`.

## 📈 Best Practices

1. **Metric Naming**: Follow Prometheus naming conventions
2. **Labels**: Use consistent labels across services
3. **Cardinality**: Avoid high-cardinality labels
4. **Retention**: Configure appropriate data retention periods
5. **Alerting**: Set up meaningful alerts, not just monitoring

## 🐛 Troubleshooting

### Common Issues

1. **Metrics not appearing**: Check that actuator endpoints are exposed
2. **Connection errors**: Verify network connectivity between services
3. **High memory usage**: Tune Prometheus retention settings
4. **Missing dashboards**: Check Grafana provisioning configuration

### Debug Commands

```bash
# Check if metrics endpoint is accessible
curl http://localhost:8080/actuator/prometheus

# Check Prometheus targets
curl http://localhost:9090/api/v1/targets

# Check Grafana health
curl http://localhost:3000/api/health
```

## 📚 Additional Resources

- [Micrometer Documentation](https://micrometer.io/docs)
- [Prometheus Documentation](https://prometheus.io/docs/)
- [Grafana Documentation](https://grafana.com/docs/)
- [Spring Boot Actuator](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html)
