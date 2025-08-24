package vn.edu.fpt.fracs.commonlibs.metrics;

import org.springframework.stereotype.Component;

import io.micrometer.core.annotation.Timed;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;

/**
 * Custom metrics helper for FRACS services
 * Provides commonly used metrics across microservices
 */
@Component
public class FracsMetrics {

    private final Counter accessAttempts;
    private final Counter accessDenied;
    private final Counter accessGranted;
    private final Timer databaseQueryTimer;
    private final Counter faceDetectionAttempts;
    private final Counter faceDetectionSuccess;
    private final Counter faceDetectionFailure;
    private final MeterRegistry meterRegistry;

    public FracsMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        // Access Control Metrics
        this.accessAttempts = Counter.builder("fracs.access.attempts")
                .description("Total number of access attempts")
                .register(meterRegistry);

        this.accessDenied = Counter.builder("fracs.access.denied")
                .description("Number of denied access attempts")
                .register(meterRegistry);

        this.accessGranted = Counter.builder("fracs.access.granted")
                .description("Number of granted access attempts")
                .register(meterRegistry);

        // Database Metrics
        this.databaseQueryTimer = Timer.builder("fracs.database.query.duration")
                .description("Database query execution time")
                .register(meterRegistry);

        // Face Detection Metrics
        this.faceDetectionAttempts = Counter.builder("fracs.face.detection.attempts")
                .description("Total face detection attempts")
                .register(meterRegistry);

        this.faceDetectionSuccess = Counter.builder("fracs.face.detection.success")
                .description("Successful face detections")
                .register(meterRegistry);

        this.faceDetectionFailure = Counter.builder("fracs.face.detection.failure")
                .description("Failed face detections")
                .register(meterRegistry);
    }

    // Access Control Methods
    public void incrementAccessAttempts() {
        accessAttempts.increment();
    }

    public void incrementAccessDenied() {
        accessDenied.increment();
    }

    public void incrementAccessGranted() {
        accessGranted.increment();
    }

    // Database Methods
    public Timer.Sample startDatabaseTimer() {
        return Timer.start(meterRegistry);
    }

    public void stopDatabaseTimer(Timer.Sample sample) {
        sample.stop(databaseQueryTimer);
    }

    // Face Detection Methods
    public void incrementFaceDetectionAttempts() {
        faceDetectionAttempts.increment();
    }

    public void incrementFaceDetectionSuccess() {
        faceDetectionSuccess.increment();
    }

    public void incrementFaceDetectionFailure() {
        faceDetectionFailure.increment();
    }

    /**
     * Example of using @Timed annotation for automatic method timing
     */
    @Timed(value = "fracs.business.operation", description = "Time taken for business operations")
    public void businessOperation() {
        // Your business logic here
    }

    /**
     * Example method showing manual timer usage
     */
    public void exampleDatabaseOperation() {
        Timer.Sample sample = startDatabaseTimer();
        try {
            // Your database operation here
            Thread.sleep(100); // Simulated work
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            stopDatabaseTimer(sample);
        }
    }
}
