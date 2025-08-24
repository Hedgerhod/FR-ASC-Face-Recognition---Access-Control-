package com.fracs.user_service.services;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.fracs.user_service.configs.exceptions.TokenRefreshException;
import com.fracs.user_service.repositories.IRefreshTokenRepository;
import com.fracs.user_service.repositories.IUserDeviceRepository;
import com.fracs.user_service.repositories.IUserRepository;
import com.fracs.user_service.repositories.IUserRoleRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.entities.RefreshToken;
import vn.edu.fpt.model.entities.User;
import vn.edu.fpt.model.entities.UserDevice;

@Service
@Slf4j
public class RefreshTokenService {

  @Value("${fracs.app.jwtRefreshExpirationMs}")
  private Long refreshTokenDurationMs;

  @Autowired
  private IRefreshTokenRepository refreshTokenRepository;

  @Autowired
  private IUserRepository userRepository;

  @Autowired
  private IUserDeviceRepository userDeviceRepository;

  @Autowired
  private IUserRoleRepository userRoleRepository;

  @PersistenceContext
  private EntityManager entityManager;

  @Autowired
  private DeviceInfoService deviceInfoService;

  /**
   * Find refresh token by token string
   * 
   * @param token - token string to find
   * @return Optional<RefreshToken> - refresh token object if found
   */
  public Optional<RefreshToken> findByToken(String token) {
    return refreshTokenRepository.findByToken(token);
  }

  /**
   * Create new refresh token for user with current device
   * 
   * @param userId - ID of user to create refresh token for
   * @return RefreshToken - newly created refresh token
   */
  public RefreshToken createRefreshToken(UUID userId) {
    // Get current request
    HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();

    // Find user by ID
    Optional<User> userOpt = userRepository.findById(userId);
    if (!userOpt.isPresent()) {
      throw new RuntimeException("User not found with ID: " + userId);
    }

    // Get or create device information
    UserDevice userDevice = deviceInfoService.getCurrentOrCreateUserDevice(request, userOpt.get());

    // Delete old refresh token for this device (if exists)
    Optional<RefreshToken> existingToken = refreshTokenRepository.findByUserAndUserDevice(userOpt.get(), userDevice);
    existingToken.ifPresent(token -> refreshTokenRepository.delete(token));

    // Create new refresh token
    RefreshToken refreshToken = RefreshToken.builder()
        .user(userOpt.get())
        .userDevice(userDevice)
        .expiryDate(Instant.now().plusMillis(refreshTokenDurationMs))
        .token(UUID.randomUUID().toString())
        .build();

    return refreshTokenRepository.save(refreshToken);
  }

  /**
   * Verify refresh token validity
   * 
   * @param token - refresh token to verify
   * @return RefreshToken - token if valid
   * @throws RuntimeException if token is expired
   */
  public RefreshToken verifyExpiration(RefreshToken token) {
    if (token.getExpiryDate().compareTo(Instant.now()) < 0) {
      refreshTokenRepository.delete(token);
      throw new TokenRefreshException(token.getToken(), "Refresh token has expired. Please log in again!");
    }
    return token;
  }

  /**
   * Delete refresh token by user ID
   *
   * @param userId - ID of user to delete refresh token for
   */
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void deleteByUserId(UUID userId) {
    log.info("Deleting refresh tokens and user devices for user ID: {}", userId);

    Optional<User> userOpt = userRepository.findById(userId);
    if (userOpt.isEmpty()) {
      log.warn("User not found for refresh token deletion: {}", userId);
      return;
    }

    User user = userOpt.get();
    refreshTokenRepository.deleteByUser(user);

    // Also delete user devices which have FK constraint to Users table
    List<UserDevice> userDevices = userDeviceRepository.findByUser(user);
    if (!userDevices.isEmpty()) {
      userDeviceRepository.deleteAll(userDevices);
    }

    // Flush the changes to ensure they are persisted immediately
    entityManager.flush();
    log.info("Completed deletion of {} refresh tokens and user devices for user ID: {}", userDevices.size(), userId);
  }
}
