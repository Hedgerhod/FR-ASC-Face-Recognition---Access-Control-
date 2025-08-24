package com.fracs.access_control_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fracs.access_control_service.repositories.CachedRoleRepository;

import vn.edu.fpt.model.entities.Role;

@ExtendWith(MockitoExtension.class)
class RoleServiceTest {

  @Mock
  private CachedRoleRepository cachedRoleRepository;

  @InjectMocks
  private RoleService roleService;

  @BeforeEach
  void setUp() {
    // Setup is done via @Mock and @InjectMocks annotations
  }

  @Test
  void getRoleIdByName_Success() {
    // Arrange
    String roleName = "ADMIN";
    Integer expectedRoleId = 1;
    when(cachedRoleRepository.getRoleIdByNameCached(roleName)).thenReturn(Optional.of(expectedRoleId));

    // Act
    Optional<Integer> result = roleService.getRoleIdByName(roleName);

    // Assert
    assertTrue(result.isPresent());
    assertEquals(expectedRoleId, result.get());
    verify(cachedRoleRepository).getRoleIdByNameCached(roleName);
  }

  @Test
  void getRoleIdByName_NotFound() {
    // Arrange
    String roleName = "NONEXISTENT";
    when(cachedRoleRepository.getRoleIdByNameCached(roleName)).thenReturn(Optional.empty());

    // Act
    Optional<Integer> result = roleService.getRoleIdByName(roleName);

    // Assert
    assertFalse(result.isPresent());
    verify(cachedRoleRepository).getRoleIdByNameCached(roleName);
  }

  @Test
  void getRoleIdByName_NullInput() {
    // Arrange
    when(cachedRoleRepository.getRoleIdByNameCached(null)).thenReturn(Optional.empty());

    // Act
    Optional<Integer> result = roleService.getRoleIdByName(null);

    // Assert
    assertFalse(result.isPresent());
    verify(cachedRoleRepository).getRoleIdByNameCached(null);
  }

  @Test
  void getRoleNameById_Success() {
    // Arrange
    Integer roleId = 1;
    String expectedRoleName = "ADMIN";
    when(cachedRoleRepository.getRoleNameByIdCached(roleId)).thenReturn(Optional.of(expectedRoleName));

    // Act
    Optional<String> result = roleService.getRoleNameById(roleId);

    // Assert
    assertTrue(result.isPresent());
    assertEquals(expectedRoleName, result.get());
    verify(cachedRoleRepository).getRoleNameByIdCached(roleId);
  }

  @Test
  void getRoleNameById_NotFound() {
    // Arrange
    Integer roleId = 999;
    when(cachedRoleRepository.getRoleNameByIdCached(roleId)).thenReturn(Optional.empty());

    // Act
    Optional<String> result = roleService.getRoleNameById(roleId);

    // Assert
    assertFalse(result.isPresent());
    verify(cachedRoleRepository).getRoleNameByIdCached(roleId);
  }

  @Test
  void getRoleNameById_NullInput() {
    // Arrange
    when(cachedRoleRepository.getRoleNameByIdCached(null)).thenReturn(Optional.empty());

    // Act
    Optional<String> result = roleService.getRoleNameById(null);

    // Assert
    assertFalse(result.isPresent());
    verify(cachedRoleRepository).getRoleNameByIdCached(null);
  }

  @Test
  void createRoleByName_Success() {
    // Arrange
    String roleName = "ADMIN";
    Integer roleId = 1;
    when(cachedRoleRepository.getRoleByNameCached(roleName.trim())).thenReturn(Optional.of(roleId));

    // Act
    Optional<Role> result = roleService.createRoleByName(roleName);

    // Assert
    assertTrue(result.isPresent());
    Role role = result.get();
    assertEquals(roleId, role.getId());
    assertEquals(roleName.trim(), role.getRoleName());
    verify(cachedRoleRepository).getRoleByNameCached(roleName.trim());
  }

  @Test
  void createRoleByName_WithTrimming() {
    // Arrange
    String roleName = "  ADMIN  ";
    Integer roleId = 1;
    when(cachedRoleRepository.getRoleByNameCached(roleName.trim())).thenReturn(Optional.of(roleId));

    // Act
    Optional<Role> result = roleService.createRoleByName(roleName);

    // Assert
    assertTrue(result.isPresent());
    Role role = result.get();
    assertEquals(roleId, role.getId());
    assertEquals(roleName.trim(), role.getRoleName());
    verify(cachedRoleRepository).getRoleByNameCached(roleName.trim());
  }

  @Test
  void createRoleByName_NotFound() {
    // Arrange
    String roleName = "NONEXISTENT";
    when(cachedRoleRepository.getRoleByNameCached(roleName)).thenReturn(Optional.empty());

    // Act
    Optional<Role> result = roleService.createRoleByName(roleName);

    // Assert
    assertFalse(result.isPresent());
    verify(cachedRoleRepository).getRoleByNameCached(roleName);
  }

  @Test
  void createRoleByName_NullInput() {
    // Act
    Optional<Role> result = roleService.createRoleByName(null);

    // Assert
    assertFalse(result.isPresent());
    verify(cachedRoleRepository, never()).getRoleByNameCached(any());
  }

  @Test
  void createRoleByName_EmptyInput() {
    // Act
    Optional<Role> result = roleService.createRoleByName("");

    // Assert
    assertFalse(result.isPresent());
    verify(cachedRoleRepository, never()).getRoleByNameCached(any());
  }

  @Test
  void createRoleByName_BlankInput() {
    // Act
    Optional<Role> result = roleService.createRoleByName("   ");

    // Assert
    assertFalse(result.isPresent());
    verify(cachedRoleRepository, never()).getRoleByNameCached(any());
  }

  @Test
  void createRoleByName_Exception() {
    // Arrange
    String roleName = "ADMIN";
    when(cachedRoleRepository.getRoleByNameCached(roleName))
        .thenThrow(new RuntimeException("Database connection error"));

    // Act
    Optional<Role> result = roleService.createRoleByName(roleName);

    // Assert
    assertFalse(result.isPresent());
    verify(cachedRoleRepository).getRoleByNameCached(roleName);
  }

  @Test
  void getRoleIdByName_Exception() {
    // Arrange
    String roleName = "ADMIN";
    when(cachedRoleRepository.getRoleIdByNameCached(roleName))
        .thenThrow(new RuntimeException("Cache error"));

    // Act & Assert
    assertThrows(RuntimeException.class, () -> roleService.getRoleIdByName(roleName));
    verify(cachedRoleRepository).getRoleIdByNameCached(roleName);
  }

  @Test
  void getRoleNameById_Exception() {
    // Arrange
    Integer roleId = 1;
    when(cachedRoleRepository.getRoleNameByIdCached(roleId))
        .thenThrow(new RuntimeException("Cache error"));

    // Act & Assert
    assertThrows(RuntimeException.class, () -> roleService.getRoleNameById(roleId));
    verify(cachedRoleRepository).getRoleNameByIdCached(roleId);
  }
}
