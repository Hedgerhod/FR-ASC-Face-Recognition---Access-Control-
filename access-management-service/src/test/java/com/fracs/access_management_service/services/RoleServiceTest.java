package com.fracs.access_management_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fracs.access_management_service.repositories.CachedRoleRepository;

import vn.edu.fpt.model.entities.Role;

@ExtendWith(MockitoExtension.class)
class RoleServiceTest {

  @Mock
  private CachedRoleRepository cachedRoleRepository;

  @InjectMocks
  private RoleService roleService;

  private static final String TEST_ROLE_NAME = "SALES";
  private static final Integer TEST_ROLE_ID = 1;

  @BeforeEach
  void setup() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void getRoleIdByName_withValidRoleName_shouldReturnRoleId() {
    // Arrange
    when(cachedRoleRepository.getRoleIdByNameCached(TEST_ROLE_NAME))
        .thenReturn(Optional.of(TEST_ROLE_ID));

    // Act
    Optional<Integer> result = roleService.getRoleIdByName(TEST_ROLE_NAME);

    // Assert
    assertTrue(result.isPresent());
    assertEquals(TEST_ROLE_ID, result.get());
    verify(cachedRoleRepository).getRoleIdByNameCached(TEST_ROLE_NAME);
  }

  @Test
  void getRoleIdByName_withInvalidRoleName_shouldReturnEmpty() {
    // Arrange
    String invalidRoleName = "INVALID_ROLE";
    when(cachedRoleRepository.getRoleIdByNameCached(invalidRoleName))
        .thenReturn(Optional.empty());

    // Act
    Optional<Integer> result = roleService.getRoleIdByName(invalidRoleName);

    // Assert
    assertFalse(result.isPresent());
    verify(cachedRoleRepository).getRoleIdByNameCached(invalidRoleName);
  }

  @Test
  void getRoleNameById_withValidRoleId_shouldReturnRoleName() {
    // Arrange
    when(cachedRoleRepository.getRoleNameByIdCached(TEST_ROLE_ID))
        .thenReturn(Optional.of(TEST_ROLE_NAME));

    // Act
    Optional<String> result = roleService.getRoleNameById(TEST_ROLE_ID);

    // Assert
    assertTrue(result.isPresent());
    assertEquals(TEST_ROLE_NAME, result.get());
    verify(cachedRoleRepository).getRoleNameByIdCached(TEST_ROLE_ID);
  }

  @Test
  void getRoleNameById_withInvalidRoleId_shouldReturnEmpty() {
    // Arrange
    Integer invalidRoleId = 999;
    when(cachedRoleRepository.getRoleNameByIdCached(invalidRoleId))
        .thenReturn(Optional.empty());

    // Act
    Optional<String> result = roleService.getRoleNameById(invalidRoleId);

    // Assert
    assertFalse(result.isPresent());
    verify(cachedRoleRepository).getRoleNameByIdCached(invalidRoleId);
  }

  @Test
  void createRoleByName_withValidRoleName_shouldReturnRoleObject() {
    // Arrange
    when(cachedRoleRepository.getRoleByNameCached(TEST_ROLE_NAME))
        .thenReturn(Optional.of(TEST_ROLE_ID));

    // Act
    Optional<Role> result = roleService.createRoleByName(TEST_ROLE_NAME);

    // Assert
    assertTrue(result.isPresent());
    Role role = result.get();
    assertEquals(TEST_ROLE_ID, role.getId());
    assertEquals(TEST_ROLE_NAME, role.getRoleName());
    verify(cachedRoleRepository).getRoleByNameCached(TEST_ROLE_NAME);
  }

  @Test
  void createRoleByName_withTrimmedRoleName_shouldReturnRoleObjectWithTrimmedName() {
    // Arrange
    String roleNameWithSpaces = "  " + TEST_ROLE_NAME + "  ";
    when(cachedRoleRepository.getRoleByNameCached(roleNameWithSpaces))
        .thenReturn(Optional.of(TEST_ROLE_ID));

    // Act
    Optional<Role> result = roleService.createRoleByName(roleNameWithSpaces);

    // Assert
    assertTrue(result.isPresent());
    Role role = result.get();
    assertEquals(TEST_ROLE_ID, role.getId());
    assertEquals(TEST_ROLE_NAME, role.getRoleName()); // Should be trimmed
    verify(cachedRoleRepository).getRoleByNameCached(roleNameWithSpaces);
  }

  @Test
  void createRoleByName_withInvalidRoleName_shouldReturnEmpty() {
    // Arrange
    String invalidRoleName = "INVALID_ROLE";
    when(cachedRoleRepository.getRoleByNameCached(invalidRoleName))
        .thenReturn(Optional.empty());

    // Act
    Optional<Role> result = roleService.createRoleByName(invalidRoleName);

    // Assert
    assertFalse(result.isPresent());
    verify(cachedRoleRepository).getRoleByNameCached(invalidRoleName);
  }

  @Test
  void createRoleByName_withNullRoleName_shouldReturnEmpty() {
    // Act
    Optional<Role> result = roleService.createRoleByName(null);

    // Assert
    assertFalse(result.isPresent());
    verify(cachedRoleRepository, never()).getRoleByNameCached(any());
  }

  @Test
  void createRoleByName_withEmptyRoleName_shouldReturnEmpty() {
    // Act
    Optional<Role> result = roleService.createRoleByName("");

    // Assert
    assertFalse(result.isPresent());
    verify(cachedRoleRepository, never()).getRoleByNameCached(any());
  }

  @Test
  void createRoleByName_withWhitespaceOnlyRoleName_shouldReturnEmpty() {
    // Act
    Optional<Role> result = roleService.createRoleByName("   ");

    // Assert
    assertFalse(result.isPresent());
    verify(cachedRoleRepository, never()).getRoleByNameCached(any());
  }

  @Test
  void createRoleByName_whenRepositoryThrowsException_shouldReturnEmpty() {
    // Arrange
    when(cachedRoleRepository.getRoleByNameCached(TEST_ROLE_NAME))
        .thenThrow(new RuntimeException("Database error"));

    // Act
    Optional<Role> result = roleService.createRoleByName(TEST_ROLE_NAME);

    // Assert
    assertFalse(result.isPresent());
    verify(cachedRoleRepository).getRoleByNameCached(TEST_ROLE_NAME);
  }
}
