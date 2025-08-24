package com.fracs.user_service.configs;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import lombok.extern.slf4j.Slf4j;

/**
 * Simple Circuit Breaker Implementation
 * Provides failsafe mechanisms without external dependencies
 */
@Slf4j
public class CircuitBreakerConfig {
  private final String name;
  private final int minimumNumberOfCalls;
  private final float failureRateThreshold;
  private final Duration waitDurationInOpenState;

  private final AtomicInteger successCount = new AtomicInteger(0);
  private final AtomicInteger failureCount = new AtomicInteger(0);
  private final AtomicLong lastFailureTime = new AtomicLong(0);

  private volatile State state = State.CLOSED;

  public enum State {
    CLOSED, OPEN, HALF_OPEN
  }

  public CircuitBreakerConfig(String name, int minimumNumberOfCalls,
                              float failureRateThreshold, Duration waitDurationInOpenState) {
    this.name = name;
    this.minimumNumberOfCalls = minimumNumberOfCalls;
    this.failureRateThreshold = failureRateThreshold;
    this.waitDurationInOpenState = waitDurationInOpenState;
  }

  public boolean isCallPermitted() {
    if (state == State.CLOSED) {
      return true;
    }

    if (state == State.OPEN) {
      if (Instant.now().toEpochMilli() - lastFailureTime.get() >= waitDurationInOpenState.toMillis()) {
        state = State.HALF_OPEN;
        log.info("{} Circuit Breaker transitioning from OPEN to HALF_OPEN", name);
        return true;
      }
      return false;
    }

    // HALF_OPEN state
    return true;
  }

  public void recordSuccess() {
    successCount.incrementAndGet();

    if (state == State.HALF_OPEN) {
      state = State.CLOSED;
      resetCounts();
      log.info("{} Circuit Breaker transitioning from HALF_OPEN to CLOSED", name);
    }
  }

  public void recordFailure() {
    failureCount.incrementAndGet();
    lastFailureTime.set(Instant.now().toEpochMilli());

    int totalCalls = successCount.get() + failureCount.get();

    if (totalCalls >= minimumNumberOfCalls) {
      float currentFailureRate = (float) failureCount.get() / totalCalls * 100;

      if (currentFailureRate >= failureRateThreshold) {
        if (state != State.OPEN) {
          state = State.OPEN;
          log.warn("{} Circuit Breaker transitioning to OPEN. Failure rate: {}%",
              name, currentFailureRate);
        }
      }
    }

    if (state == State.HALF_OPEN) {
      state = State.OPEN;
      log.warn("{} Circuit Breaker transitioning from HALF_OPEN to OPEN due to failure", name);
    }
  }

  public State getState() {
    return state;
  }

  public String getName() {
    return name;
  }

  public float getCurrentFailureRate() {
    int totalCalls = successCount.get() + failureCount.get();
    if (totalCalls == 0)
      return 0.0f;
    return (float) failureCount.get() / totalCalls * 100;
  }

  private void resetCounts() {
    successCount.set(0);
    failureCount.set(0);
  }

  public void reset() {
    state = State.CLOSED;
    resetCounts();
    lastFailureTime.set(0);
    log.info("{} Circuit Breaker manually reset to CLOSED", name);
  }
}
