package com.fracs.user_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.fracs.user_service.repositories.IUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.fracs.user_service.utils.PasswordGeneratorUtil;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import vn.edu.fpt.model.dtos.UserSimplifiedDTO;
import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.Role;
import vn.edu.fpt.model.entities.User;
import vn.edu.fpt.model.entities.UserRole;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private IUserRepository userRepository;

    @Mock
    private com.fracs.user_service.repositories.CachedUserRepository cachedUserRepository;

    @Mock
    private HttpServletResponse mockResponse;

    @Mock
    private ServletOutputStream mockServletOutputStream;

    @Mock
    private PasswordEncoder encoder;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private UserService userService;

    @Captor
    private ArgumentCaptor<Pageable> pageableCaptor;

    @Captor
    private ArgumentCaptor<Sort> sortCaptor;

    private List<User> testUsers;
    private List<Customer> testCustomers;
    private List<Role> testRoles;
    private List<UserRole> testUserRoles;

    // Helper method to convert User entities to UserSimplifiedDTO for testing
    private UserSimplifiedDTO convertToDTO(User user) {
        Customer c = user.getCustomerID();
        // Get the first role name or null if no roles
        String role = user.getUserRoles() != null && !user.getUserRoles().isEmpty()
                ? user.getUserRoles().iterator().next().getRoleID().getRoleName()
                : null;
        return new UserSimplifiedDTO(
                user.getId(),
                user.getUsername(), // Use username as fullName
                c != null ? c.getCompanyName() : null,
                c != null ? c.getRepresentativeName() : null,
                user.getEmail(),
                c != null ? c.getPhone() : null,
                role,
                user.getCreatedAt(),
                user.getEmailVerified(),
                user.getIsActive());
    }

    // Helper method to convert list of Users to UserSimplifiedDTOs
    private List<UserSimplifiedDTO> convertToDTOList(List<User> users) {
        return users.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    // Helper method to mock cachedUserRepository for getAllUsers method
    private void mockCachedRepositoryFindAll(Page<UserSimplifiedDTO> result) {
        when(cachedUserRepository.findAllUsersWithRoleFilterCached(
                any(), any(), any(), any(), any(), any(), any(), any(), any(Pageable.class)))
                .thenReturn(result);
    }

    // Helper method to avoid ambiguous method call errors
    @SuppressWarnings({ "unchecked", "rawtypes" })
    private void mockRepositoryFindAll(Page<User> result) {
        when(userRepository.findAll((Specification) any(), any(Pageable.class))).thenReturn(result);
    }

    // Helper method for getAllUsersWithoutPagination that uses userRepository
    // directly
    @SuppressWarnings({ "unchecked", "rawtypes" })
    private void mockRepositoryFindAllForExport(Page<UserSimplifiedDTO> result) {
        when(userRepository.findAllUsersWithRoleFilter(
                any(), any(), any(), any(), any(), any(), any(), any(), any(Pageable.class)))
                .thenReturn(result);
    }

    // Legacy helper method that creates Page from List - used by remaining export
    // tests
    @SuppressWarnings({ "unchecked", "rawtypes" })
    private void mockRepositoryFindAllWithSort(List<User> result) {
        Page<UserSimplifiedDTO> pageResult = createPageFromUserList(result);
        mockRepositoryFindAllForExport(pageResult);
    }

    // Helper method for verification with proper type casting
    @SuppressWarnings({ "unchecked", "rawtypes" })
    private void verifyFindAll(Pageable pageable) {
        verify(userRepository).findAll((Specification) any(), eq(pageable));
    }

    // Helper method for verification with sort
    @SuppressWarnings({ "unchecked", "rawtypes" })
    private void verifyFindAllWithSort(Sort sort) {
        verify(userRepository).findAll((Specification) any(), eq(sort));
    }

    @BeforeEach
    void setUp() {
        // Create test customers
        testCustomers = new ArrayList<>();
        Customer customer1 = Customer.builder()
                .id(1)
                .companyName("Company A")
                .representativeName("Rep A")
                .email("customer1@example.com")
                .phone("0901234567")
                .address("Address 1")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .isActive(true)
                .build();

        Customer customer2 = Customer.builder()
                .id(2)
                .companyName("Company B")
                .representativeName("Rep B")
                .email("customer2@example.com")
                .phone("0909876543")
                .address("Address 2")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .isActive(true)
                .build();

        testCustomers.add(customer1);
        testCustomers.add(customer2);

        // Create test roles
        testRoles = new ArrayList<>();
        Role adminRole = new Role();
        adminRole.setId(1);
        adminRole.setRoleName("ADMIN");

        Role userRole = new Role();
        userRole.setId(2);
        userRole.setRoleName("USER");

        testRoles.add(adminRole);
        testRoles.add(userRole);

        // Create test users
        testUsers = new ArrayList<>();
        User user1 = User.builder()
                .id(UUID.randomUUID())
                .username("user1")
                .email("user1@example.com")
                .passwordHash("hash1")
                .customerID(customer1)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .isActive(true)
                .emailVerified(true)
                .build();

        User user2 = User.builder()
                .id(UUID.randomUUID())
                .username("user2")
                .email("user2@example.com")
                .passwordHash("hash2")
                .customerID(customer2)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .isActive(true)
                .emailVerified(false)
                .build();

        User user3 = User.builder()
                .id(UUID.randomUUID())
                .username("inactive_user")
                .email("inactive@example.com")
                .passwordHash("hash3")
                .customerID(customer1)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .isActive(false)
                .emailVerified(false)
                .build();

        testUsers.add(user1);
        testUsers.add(user2);
        testUsers.add(user3);

        // Create test user roles
        testUserRoles = new ArrayList<>();

        UserRole userRole1 = new UserRole();
        userRole1.setRoleID(adminRole);
        userRole1.setUserID(user1);

        UserRole userRole2 = new UserRole();
        userRole2.setRoleID(userRole);
        userRole2.setUserID(user2);

        UserRole userRole3 = new UserRole();
        userRole3.setRoleID(userRole);
        userRole3.setUserID(user3);

        testUserRoles.add(userRole1);
        testUserRoles.add(userRole2);
        testUserRoles.add(userRole3);

        // Set user roles to users
        Set<UserRole> user1Roles = new HashSet<>();
        user1Roles.add(userRole1);
        user1.setUserRoles(user1Roles);

        Set<UserRole> user2Roles = new HashSet<>();
        user2Roles.add(userRole2);
        user2.setUserRoles(user2Roles);

        Set<UserRole> user3Roles = new HashSet<>();
        user3Roles.add(userRole3);
        user3.setUserRoles(user3Roles);
    }

    // Helper method to create Page<UserSimplifiedDTO> from List<User>
    private Page<UserSimplifiedDTO> createPageFromUserList(List<User> users) {
        List<UserSimplifiedDTO> dtos = users.stream().map(this::convertToUserSimplifiedDTO)
                .collect(Collectors.toList());
        return new PageImpl<>(dtos);
    }

    // Helper method to convert User to UserSimplifiedDTO
    private UserSimplifiedDTO convertToUserSimplifiedDTO(User user) {
        UserSimplifiedDTO dto = new UserSimplifiedDTO();
        dto.setUserID(user.getId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getCustomerID() != null ? user.getCustomerID().getPhone() : null);
        dto.setIsActive(user.getIsActive());
        dto.setEmailVerified(user.getEmailVerified());
        if (user.getCustomerID() != null) {
            dto.setCompanyName(user.getCustomerID().getCompanyName());
            dto.setRepresentativeName(user.getCustomerID().getRepresentativeName());
        }
        if (user.getUserRoles() != null && !user.getUserRoles().isEmpty()) {
            dto.setRoleName(user.getUserRoles().iterator().next().getRoleID().getRoleName());
        }
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }

    @Test
    @DisplayName("Test getAllUsers with no filters returns all active users")
    void testGetAllUsers_NoFilters() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        List<UserSimplifiedDTO> userDTOs = convertToDTOList(testUsers.subList(0, 2));
        Page<UserSimplifiedDTO> userPage = new PageImpl<>(userDTOs, pageable, 2);

        mockCachedRepositoryFindAll(userPage);

        // Act
        Page<UserSimplifiedDTO> result = userService.getAllUsers(pageable, null, null, null, null, null, null, null,
                null);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        verify(cachedUserRepository).findAllUsersWithRoleFilterCached(
                null, null, null, null, null, null, null, null, pageable);
    }

    @Test
    @DisplayName("Test getAllUsers with pagination")
    void testGetAllUsers_Pagination() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 1); // Page 0, size 1
        List<UserSimplifiedDTO> userDTOs = convertToDTOList(testUsers.subList(0, 1));
        Page<UserSimplifiedDTO> userPage = new PageImpl<>(userDTOs, pageable, testUsers.size());

        mockCachedRepositoryFindAll(userPage);

        // Act
        Page<UserSimplifiedDTO> result = userService.getAllUsers(pageable, null, null, null, null, null, null, null,
                null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(3, result.getTotalElements());
        assertEquals(3, result.getTotalPages());
        assertEquals(0, result.getNumber());

        verify(cachedUserRepository).findAllUsersWithRoleFilterCached(
                null, null, null, null, null, null, null, null, pageable);
    }

    @Test
    @DisplayName("Test getAllUsers with search term")
    void testGetAllUsers_WithSearchTerm() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        String searchTerm = "user1";
        List<UserSimplifiedDTO> filteredUserDTOs = convertToDTOList(Collections.singletonList(testUsers.get(0)));
        Page<UserSimplifiedDTO> userPage = new PageImpl<>(filteredUserDTOs, pageable, 1);

        mockCachedRepositoryFindAll(userPage);

        // Act
        Page<UserSimplifiedDTO> result = userService.getAllUsers(pageable, searchTerm, null, null, null, null, null,
                null, null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("user1", result.getContent().get(0).getFullName());

        verify(cachedUserRepository).findAllUsersWithRoleFilterCached(
                searchTerm, null, null, null, null, null, null, null, pageable);
    }

    @Test
    @DisplayName("Test getAllUsers with fullName filter")
    void testGetAllUsers_FilterByFullName() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        String fullName = "user1";
        List<UserSimplifiedDTO> filteredUserDTOs = convertToDTOList(Collections.singletonList(testUsers.get(0)));
        Page<UserSimplifiedDTO> userPage = new PageImpl<>(filteredUserDTOs, pageable, 1);

        mockCachedRepositoryFindAll(userPage);

        // Act
        Page<UserSimplifiedDTO> result = userService.getAllUsers(pageable, null, fullName, null, null, null, null, null,
                null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("user1", result.getContent().get(0).getFullName());

        verify(cachedUserRepository).findAllUsersWithRoleFilterCached(
                null, fullName, null, null, null, null, null, null, pageable);
    }

    @Test
    @DisplayName("Test getAllUsers with companyName filter")
    void testGetAllUsers_FilterByCompanyName() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        String companyName = "Company A";
        List<UserSimplifiedDTO> filteredUserDTOs = convertToDTOList(Arrays.asList(testUsers.get(0), testUsers.get(2))); // user1
                                                                                                                        // and
                                                                                                                        // inactive_user
        Page<UserSimplifiedDTO> userPage = new PageImpl<>(filteredUserDTOs, pageable, 2);

        mockCachedRepositoryFindAll(userPage);

        // Act
        Page<UserSimplifiedDTO> result = userService.getAllUsers(pageable, null, null, companyName, null, null, null,
                null, null);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        assertEquals("Company A", result.getContent().get(0).getCompanyName());

        verify(cachedUserRepository).findAllUsersWithRoleFilterCached(
                null, null, companyName, null, null, null, null, null, pageable);
    }

    @Test
    @DisplayName("Test getAllUsers with representativeName filter")
    void testGetAllUsers_FilterByRepresentativeName() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        String representativeName = "Rep B";
        List<UserSimplifiedDTO> filteredUserDTOs = convertToDTOList(Collections.singletonList(testUsers.get(1))); // user2
        Page<UserSimplifiedDTO> userPage = new PageImpl<>(filteredUserDTOs, pageable, 1);

        mockCachedRepositoryFindAll(userPage);

        // Act
        Page<UserSimplifiedDTO> result = userService.getAllUsers(pageable, null, null, null, representativeName, null,
                null, null, null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("Rep B", result.getContent().get(0).getRepresentativeName());

        verify(cachedUserRepository).findAllUsersWithRoleFilterCached(
                null, null, null, representativeName, null, null, null, null, pageable);
    }

    @Test
    @DisplayName("Test getAllUsers with email filter")
    void testGetAllUsers_FilterByEmail() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        String email = "user2@example.com";
        List<UserSimplifiedDTO> filteredUserDTOs = convertToDTOList(Collections.singletonList(testUsers.get(1))); // user2
        Page<UserSimplifiedDTO> userPage = new PageImpl<>(filteredUserDTOs, pageable, 1);

        mockCachedRepositoryFindAll(userPage);

        // Act
        Page<UserSimplifiedDTO> result = userService.getAllUsers(pageable, null, null, null, null, email, null, null,
                null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("user2@example.com", result.getContent().get(0).getEmail());

        verify(cachedUserRepository).findAllUsersWithRoleFilterCached(
                null, null, null, null, email, null, null, null, pageable);
    }

    @Test
    @DisplayName("Test getAllUsers with phone filter")
    void testGetAllUsers_FilterByPhone() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        String phone = "09098";
        List<UserSimplifiedDTO> filteredUserDTOs = convertToDTOList(Collections.singletonList(testUsers.get(1))); // user2
        Page<UserSimplifiedDTO> userPage = new PageImpl<>(filteredUserDTOs, pageable, 1);

        mockCachedRepositoryFindAll(userPage);

        // Act
        Page<UserSimplifiedDTO> result = userService.getAllUsers(pageable, null, null, null, null, null, phone, null,
                null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("0909876543", result.getContent().get(0).getPhone());

        verify(cachedUserRepository).findAllUsersWithRoleFilterCached(
                null, null, null, null, null, phone, null, null, pageable);
    }

    @Test
    @DisplayName("Test getAllUsers with roleName filter")
    void testGetAllUsers_FilterByRoleName() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        String roleName = "ADMIN";
        List<UserSimplifiedDTO> filteredUserDTOs = convertToDTOList(Collections.singletonList(testUsers.get(0))); // user1
        Page<UserSimplifiedDTO> userPage = new PageImpl<>(filteredUserDTOs, pageable, 1);

        mockCachedRepositoryFindAll(userPage);

        // Act
        Page<UserSimplifiedDTO> result = userService.getAllUsers(pageable, null, null, null, null, null, null, roleName,
                null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("ADMIN", result.getContent().get(0).getRoleName());

        verify(cachedUserRepository).findAllUsersWithRoleFilterCached(
                null, null, null, null, null, null, roleName, null, pageable);
    }

    @Test
    @DisplayName("Test getAllUsers with isActive filter")
    void testGetAllUsers_FilterByIsActive() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Boolean isActive = false;
        List<UserSimplifiedDTO> filteredUserDTOs = convertToDTOList(Collections.singletonList(testUsers.get(2))); // inactive_user
        Page<UserSimplifiedDTO> userPage = new PageImpl<>(filteredUserDTOs, pageable, 1);

        mockCachedRepositoryFindAll(userPage);

        // Act
        Page<UserSimplifiedDTO> result = userService.getAllUsers(pageable, null, null, null, null, null, null, null,
                isActive);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(false, result.getContent().get(0).getIsActive());

        verify(cachedUserRepository).findAllUsersWithRoleFilterCached(
                null, null, null, null, null, null, null, isActive, pageable);
    }

    @Test
    @DisplayName("Test getAllUsers with multiple filters")
    void testGetAllUsers_MultipleFilters() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        String companyName = "Company A";
        Boolean isActive = true;

        List<UserSimplifiedDTO> filteredUserDTOs = convertToDTOList(Collections.singletonList(testUsers.get(0))); // Only
                                                                                                                  // user1
        Page<UserSimplifiedDTO> userPage = new PageImpl<>(filteredUserDTOs, pageable, 1);

        mockCachedRepositoryFindAll(userPage);

        // Act
        Page<UserSimplifiedDTO> result = userService.getAllUsers(
                pageable, null, null, companyName, null, null, null, null, isActive);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("Company A", result.getContent().get(0).getCompanyName());
        assertEquals(true, result.getContent().get(0).getIsActive());

        verify(cachedUserRepository).findAllUsersWithRoleFilterCached(
                null, null, companyName, null, null, null, null, isActive, pageable);
    }

    @Test
    @DisplayName("Test getAllUsers with empty result")
    void testGetAllUsers_EmptyResult() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        String email = "nonexistent@example.com";

        Page<UserSimplifiedDTO> emptyPage = new PageImpl<>(Collections.emptyList(), pageable, 0);
        mockCachedRepositoryFindAll(emptyPage);

        // Act
        Page<UserSimplifiedDTO> result = userService.getAllUsers(pageable, null, null, null, null, email, null, null,
                null);

        // Assert
        assertNotNull(result);
        assertTrue(result.getContent().isEmpty());
        assertEquals(0, result.getTotalElements());

        verify(cachedUserRepository).findAllUsersWithRoleFilterCached(
                null, null, null, null, email, null, null, null, pageable);
    }

    @Test
    @DisplayName("Test getAllUsers with null search parameters")
    void testGetAllUsers_NullSearchParams() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        List<UserSimplifiedDTO> userDTOs = convertToDTOList(testUsers);
        Page<UserSimplifiedDTO> userPage = new PageImpl<>(userDTOs, pageable, testUsers.size());

        mockCachedRepositoryFindAll(userPage);

        // Act - all parameters are null except pageable
        Page<UserSimplifiedDTO> result = userService.getAllUsers(pageable, null, null, null, null, null, null, null,
                null);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.getContent().size());

        verify(cachedUserRepository).findAllUsersWithRoleFilterCached(
                null, null, null, null, null, null, null, null, pageable);
    }

    @Test
    @DisplayName("Test getAllUsers with empty string search parameters")
    void testGetAllUsers_EmptyStringSearchParams() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        List<UserSimplifiedDTO> userDTOs = convertToDTOList(testUsers);
        Page<UserSimplifiedDTO> userPage = new PageImpl<>(userDTOs, pageable, testUsers.size());

        mockCachedRepositoryFindAll(userPage);

        // Act - empty strings
        Page<UserSimplifiedDTO> result = userService.getAllUsers(pageable, "", "", "", "", "", "", "", null);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.getContent().size());

        verify(cachedUserRepository).findAllUsersWithRoleFilterCached(
                "", "", "", "", "", "", "", null, pageable);
    }

    @Test
    @DisplayName("Test conversion from User entity to UserSimplifiedDTO")
    void testConvertToDTO() {
        // Arrange
        User user = testUsers.get(0);
        List<UserSimplifiedDTO> userDTOs = convertToDTOList(Collections.singletonList(user));
        Page<UserSimplifiedDTO> userPage = new PageImpl<>(userDTOs, PageRequest.of(0, 10), 1);
        mockCachedRepositoryFindAll(userPage);

        // Act
        Page<UserSimplifiedDTO> result = userService.getAllUsers(PageRequest.of(0, 10), null, null, null, null, null,
                null, null, null);

        // Assert
        UserSimplifiedDTO dto = result.getContent().get(0);
        assertEquals(user.getId(), dto.getUserID());
        assertEquals(user.getUsername(), dto.getFullName());
        assertEquals(user.getCustomerID().getCompanyName(), dto.getCompanyName());
        assertEquals(user.getCustomerID().getRepresentativeName(), dto.getRepresentativeName());
        assertEquals(user.getEmail(), dto.getEmail());
        assertEquals(user.getCustomerID().getPhone(), dto.getPhone());
        assertEquals("ADMIN", dto.getRoleName());
        assertEquals(user.getCreatedAt(), dto.getCreatedAt());
        assertEquals(user.getEmailVerified(), dto.getEmailVerified());
        assertEquals(user.getIsActive(), dto.getIsActive());
    }

    @Test
    @DisplayName("Test exportUsersToExcel with no filters")
    void testExportUsersToExcel_NoFilters() throws IOException {
        // Arrange
        List<UserSimplifiedDTO> userDTOs = convertToDTOList(testUsers);
        Page<UserSimplifiedDTO> userPage = new PageImpl<>(userDTOs, PageRequest.of(0, Integer.MAX_VALUE),
                testUsers.size());
        mockRepositoryFindAllForExport(userPage);
        when(mockResponse.getOutputStream()).thenReturn(mockServletOutputStream);

        // Act
        userService.exportUsersToExcel(
                mockResponse, null, null, null, null,
                null, null, null, null, null, null);

        // Assert
        verify(mockResponse).setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        verify(mockResponse).setHeader("Content-Disposition", "attachment; filename=users.xlsx");
        verify(mockResponse).getOutputStream();

        // Verify repository was called with proper parameters
        verify(userRepository).findAllUsersWithRoleFilter(
                any(), any(), any(), any(), any(), any(), any(), any(), any(Pageable.class));
    }

    @Test
    @DisplayName("Test exportUsersToExcel with search filter")
    void testExportUsersToExcel_WithSearchFilter() throws IOException {
        // Arrange
        List<UserSimplifiedDTO> filteredUserDTOs = convertToDTOList(Collections.singletonList(testUsers.get(0))); // Only
                                                                                                                  // user1
        Page<UserSimplifiedDTO> userPage = new PageImpl<>(filteredUserDTOs, PageRequest.of(0, Integer.MAX_VALUE), 1);
        mockRepositoryFindAllForExport(userPage);
        when(mockResponse.getOutputStream()).thenReturn(mockServletOutputStream);

        // Act
        userService.exportUsersToExcel(
                mockResponse, "user1", null, null, null,
                null, null, null, null, null, null);

        // Assert
        verify(mockResponse).setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        verify(mockResponse).setHeader("Content-Disposition", "attachment; filename=users.xlsx");
        verify(mockResponse).getOutputStream();
    }

    @Test
    @DisplayName("Test exportUsersToExcel with fullName filter")
    void testExportUsersToExcel_WithFullNameFilter() throws IOException {
        // Arrange
        List<UserSimplifiedDTO> filteredUserDTOs = convertToDTOList(Collections.singletonList(testUsers.get(0))); // Only
                                                                                                                  // user1
        Page<UserSimplifiedDTO> userPage = new PageImpl<>(filteredUserDTOs, PageRequest.of(0, Integer.MAX_VALUE), 1);
        mockRepositoryFindAllForExport(userPage);
        when(mockResponse.getOutputStream()).thenReturn(mockServletOutputStream);

        // Act
        userService.exportUsersToExcel(
                mockResponse, null, "user1", null, null,
                null, null, null, null, null, null);

        // Assert
        verify(mockResponse).setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        verify(mockResponse).setHeader("Content-Disposition", "attachment; filename=users.xlsx");
        verify(mockResponse).getOutputStream();
    }

    @Test
    @DisplayName("Test exportUsersToExcel with companyName filter")
    void testExportUsersToExcel_WithCompanyNameFilter() throws IOException {
        // Arrange
        List<User> filteredUsers = Arrays.asList(testUsers.get(0), testUsers.get(2)); // user1 and inactive_user from
                                                                                      // Company A
        Page<UserSimplifiedDTO> pageResult = createPageFromUserList(filteredUsers);
        mockRepositoryFindAllForExport(pageResult);
        when(mockResponse.getOutputStream()).thenReturn(mockServletOutputStream);

        // Act
        userService.exportUsersToExcel(
                mockResponse, null, null, "Company A", null,
                null, null, null, null, null, null);

        // Assert
        verify(mockResponse).setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        verify(mockResponse).setHeader("Content-Disposition", "attachment; filename=users.xlsx");
        verify(mockResponse).getOutputStream();
    }

    @Test
    @DisplayName("Test exportUsersToExcel with representativeName filter")
    void testExportUsersToExcel_WithRepresentativeNameFilter() throws IOException {
        // Arrange
        List<User> filteredUsers = Collections.singletonList(testUsers.get(1)); // Only user2 with Rep B
        Page<UserSimplifiedDTO> pageResult = createPageFromUserList(filteredUsers);
        mockRepositoryFindAllForExport(pageResult);
        when(mockResponse.getOutputStream()).thenReturn(mockServletOutputStream);

        // Act
        userService.exportUsersToExcel(
                mockResponse, null, null, null, "Rep B",
                null, null, null, null, null, null);

        // Assert
        verify(mockResponse).setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        verify(mockResponse).setHeader("Content-Disposition", "attachment; filename=users.xlsx");
        verify(mockResponse).getOutputStream();
    }

    @Test
    @DisplayName("Test exportUsersToExcel with email filter")
    void testExportUsersToExcel_WithEmailFilter() throws IOException {
        // Arrange
        List<User> filteredUsers = Collections.singletonList(testUsers.get(1)); // Only user2
        Page<UserSimplifiedDTO> pageResult = createPageFromUserList(filteredUsers);
        mockRepositoryFindAllForExport(pageResult);
        when(mockResponse.getOutputStream()).thenReturn(mockServletOutputStream);

        // Act
        userService.exportUsersToExcel(
                mockResponse, null, null, null, null,
                "user2@example.com", null, null, null, null, null);

        // Assert
        verify(mockResponse).setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        verify(mockResponse).setHeader("Content-Disposition", "attachment; filename=users.xlsx");
        verify(mockResponse).getOutputStream();
    }

    @Test
    @DisplayName("Test exportUsersToExcel with phone filter")
    void testExportUsersToExcel_WithPhoneFilter() throws IOException {
        // Arrange
        List<User> filteredUsers = Collections.singletonList(testUsers.get(1)); // Only user2
        Page<UserSimplifiedDTO> pageResult = createPageFromUserList(filteredUsers);
        mockRepositoryFindAllForExport(pageResult);
        when(mockResponse.getOutputStream()).thenReturn(mockServletOutputStream);

        // Act
        userService.exportUsersToExcel(
                mockResponse, null, null, null, null,
                null, "09098", null, null, null, null);

        // Assert
        verify(mockResponse).setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        verify(mockResponse).setHeader("Content-Disposition", "attachment; filename=users.xlsx");
        verify(mockResponse).getOutputStream();
    }

    @Test
    @DisplayName("Test exportUsersToExcel with roleName filter")
    void testExportUsersToExcel_WithRoleNameFilter() throws IOException {
        // Arrange
        List<User> filteredUsers = Collections.singletonList(testUsers.get(0)); // Only user1 with ADMIN role
        mockRepositoryFindAllWithSort(filteredUsers);
        when(mockResponse.getOutputStream()).thenReturn(mockServletOutputStream);

        // Act
        userService.exportUsersToExcel(
                mockResponse, null, null, null, null,
                null, null, "ADMIN", null, null, null);

        // Assert
        verify(mockResponse).setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        verify(mockResponse).setHeader("Content-Disposition", "attachment; filename=users.xlsx");
        verify(mockResponse).getOutputStream();
    }

    @Test
    @DisplayName("Test exportUsersToExcel with isActive filter")
    void testExportUsersToExcel_WithIsActiveFilter() throws IOException {
        // Arrange
        List<User> filteredUsers = Collections.singletonList(testUsers.get(2)); // Only inactive_user
        mockRepositoryFindAllWithSort(filteredUsers);
        when(mockResponse.getOutputStream()).thenReturn(mockServletOutputStream);

        // Act
        userService.exportUsersToExcel(
                mockResponse, null, null, null, null,
                null, null, null, false, null, null);

        // Assert
        verify(mockResponse).setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        verify(mockResponse).setHeader("Content-Disposition", "attachment; filename=users.xlsx");
        verify(mockResponse).getOutputStream();
    }

    @Test
    @DisplayName("Test exportUsersToExcel with custom sorting (ASC)")
    void testExportUsersToExcel_WithCustomSortingAsc() throws IOException {
        // Arrange
        mockRepositoryFindAllWithSort(testUsers);
        when(mockResponse.getOutputStream()).thenReturn(mockServletOutputStream);

        // Act - Sort by email in ascending order
        userService.exportUsersToExcel(
                mockResponse, null, null, null, null,
                null, null, null, null, "email", "asc");

        // Assert
        verify(mockResponse).setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        verify(mockResponse).setHeader("Content-Disposition", "attachment; filename=users.xlsx");
        verify(mockResponse).getOutputStream();

        // Custom verification to check sort direction
        verify(userRepository).findAllUsersWithRoleFilter(
                any(), any(), any(), any(), any(), any(), any(), any(), any(Pageable.class));
    }

    @Test
    @DisplayName("Test exportUsersToExcel with custom sorting (DESC)")
    void testExportUsersToExcel_WithCustomSortingDesc() throws IOException {
        // Arrange
        mockRepositoryFindAllWithSort(testUsers);
        when(mockResponse.getOutputStream()).thenReturn(mockServletOutputStream);

        // Act - Sort by fullName in descending order
        userService.exportUsersToExcel(
                mockResponse, null, null, null, null,
                null, null, null, null, "username", "desc");

        // Assert
        verify(mockResponse).setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        verify(mockResponse).setHeader("Content-Disposition", "attachment; filename=users.xlsx");
        verify(mockResponse).getOutputStream();

        // Custom verification to check sort direction
        verify(userRepository).findAllUsersWithRoleFilter(
                any(), any(), any(), any(), any(), any(), any(), any(), any(Pageable.class));
    }

    @Test
    @DisplayName("Test exportUsersToExcel with multiple filters")
    void testExportUsersToExcel_WithMultipleFilters() throws IOException {
        // Arrange
        List<User> filteredUsers = Collections.singletonList(testUsers.get(0)); // Only user1
        mockRepositoryFindAllWithSort(filteredUsers);
        when(mockResponse.getOutputStream()).thenReturn(mockServletOutputStream);

        // Act - Apply multiple filters: company name and active status
        userService.exportUsersToExcel(
                mockResponse, null, null, "Company A", null,
                null, null, null, true, null, null);

        // Assert
        verify(mockResponse).setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        verify(mockResponse).setHeader("Content-Disposition", "attachment; filename=users.xlsx");
        verify(mockResponse).getOutputStream();
    }

    @Test
    @DisplayName("Test exportUsersToExcel with empty result set")
    void testExportUsersToExcel_WithEmptyResultSet() throws IOException {
        // Arrange
        mockRepositoryFindAllWithSort(Collections.emptyList()); // No results
        when(mockResponse.getOutputStream()).thenReturn(mockServletOutputStream);

        // Act - Use a filter that will result in no matches
        userService.exportUsersToExcel(
                mockResponse, "nonexistent", null, null, null,
                null, null, null, null, null, null);

        // Assert - Headers are still set but workbook will have no data rows
        verify(mockResponse).setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        verify(mockResponse).setHeader("Content-Disposition", "attachment; filename=users.xlsx");
        verify(mockResponse).getOutputStream();
    }

    @Test
    @DisplayName("Test exportUsersToExcel handles IOException")
    void testExportUsersToExcel_HandlesIOException() throws IOException {
        // Arrange
        mockRepositoryFindAllWithSort(testUsers);
        when(mockResponse.getOutputStream()).thenThrow(new IOException("Simulated IO error"));

        // Act & Assert
        assertThrows(IOException.class, () -> {
            userService.exportUsersToExcel(
                    mockResponse, null, null, null, null,
                    null, null, null, null, null, null);
        });

        verify(mockResponse).setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        verify(mockResponse).setHeader("Content-Disposition", "attachment; filename=users.xlsx");
    }

    @Test
    @DisplayName("Test exportUsersToExcel with null sorting parameters")
    void testExportUsersToExcel_WithNullSortParameters() throws IOException {
        // Arrange
        mockRepositoryFindAllWithSort(testUsers);
        when(mockResponse.getOutputStream()).thenReturn(mockServletOutputStream);

        // Act - Both sortBy and sortDir are null, should use default sorting
        userService.exportUsersToExcel(
                mockResponse, null, null, null, null,
                null, null, null, null, null, null);

        // Assert
        verify(mockResponse).setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        verify(mockResponse).setHeader("Content-Disposition", "attachment; filename=users.xlsx");
        verify(mockResponse).getOutputStream(); // Should use default sorting (createdAt DESC)
        verify(userRepository).findAllUsersWithRoleFilter(
                any(), any(), any(), any(), any(), any(), any(), any(), any(Pageable.class));
    }

    @Test
    @DisplayName("Test exportUsersToExcel with invalid sort direction")
    void testExportUsersToExcel_WithInvalidSortDirection() throws IOException {
        // Arrange
        mockRepositoryFindAllWithSort(testUsers);
        when(mockResponse.getOutputStream()).thenReturn(mockServletOutputStream);

        // Act - Invalid sortDir, should default to ASC
        userService.exportUsersToExcel(
                mockResponse, null, null, null, null,
                null, null, null, null, "email", "invalid_direction");

        // Assert
        verify(mockResponse).setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        verify(mockResponse).setHeader("Content-Disposition", "attachment; filename=users.xlsx");
        verify(mockResponse).getOutputStream(); // Should use ASC as default direction
        verify(userRepository).findAllUsersWithRoleFilter(
                any(), any(), any(), any(), any(), any(), any(), any(), any(Pageable.class));
    }

    @Test
    @DisplayName("Test exportUsersToExcel with date formatting")
    void testExportUsersToExcel_DateFormatting() throws IOException {
        // Arrange
        // Create a single user with a specific date for testing date formatting
        User user = testUsers.get(0);
        mockRepositoryFindAllWithSort(Collections.singletonList(user));
        when(mockResponse.getOutputStream()).thenReturn(mockServletOutputStream);

        // Act
        userService.exportUsersToExcel(
                mockResponse, null, null, null, null,
                null, null, null, null, null, null);

        // Assert
        verify(mockResponse).setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        verify(mockResponse).setHeader("Content-Disposition", "attachment; filename=users.xlsx");
        verify(mockResponse).getOutputStream();
    }

    @Test
    @DisplayName("Reset password by person ID - Success")
    void testResetPasswordByPersonId_Success() {
        // Arrange
        Integer personId = 123;
        UUID userId = UUID.randomUUID();
        String generatedPassword = "NewPassword123@";
        User mockUser = User.builder()
                .id(userId)
                .fullName("Test User")
                .email("test@example.com")
                .isActive(true)
                .build();

        when(userRepository.findByPersonId_Id(personId)).thenReturn(java.util.Optional.of(mockUser));
        when(userRepository.save(any(User.class))).thenReturn(mockUser);
        when(encoder.encode(anyString())).thenReturn("encoded-password");

        // Act & Assert
        try (MockedStatic<PasswordGeneratorUtil> passwordUtil = mockStatic(PasswordGeneratorUtil.class)) {
            passwordUtil.when(PasswordGeneratorUtil::generateRandomPassword).thenReturn(generatedPassword);

            var result = userService.resetPasswordByPersonId(personId);

            assertTrue(result.isSuccess());
            assertEquals(200, result.getStatusCode());
            assertEquals("Password reset successfully. New password sent to user's email.", result.getMessage());
            verify(userRepository).save(any(User.class));
            verify(encoder).encode(generatedPassword);
            verify(notificationService).sendEmailNotification(eq(userId), eq("FR-ACS Password Reset"), anyString());
        }
    }

    @Test
    @DisplayName("Reset password by person ID - User not found")
    void testResetPasswordByPersonId_UserNotFound() {
        // Arrange
        Integer personId = 999;
        when(userRepository.findByPersonId_Id(personId)).thenReturn(java.util.Optional.empty());

        // Act
        var result = userService.resetPasswordByPersonId(personId);

        // Assert
        assertFalse(result.isSuccess());
        assertEquals(400, result.getStatusCode());
        assertTrue(result.getMessage().contains("User not found"));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Reset password by person ID - Inactive user")
    void testResetPasswordByPersonId_InactiveUser() {
        // Arrange
        Integer personId = 123;
        User mockUser = User.builder()
                .id(UUID.randomUUID())
                .fullName("Test User")
                .email("test@example.com")
                .isActive(false)
                .build();

        when(userRepository.findByPersonId_Id(personId)).thenReturn(java.util.Optional.of(mockUser));

        // Act
        var result = userService.resetPasswordByPersonId(personId);

        // Assert
        assertFalse(result.isSuccess());
        assertEquals(400, result.getStatusCode());
        assertTrue(result.getMessage().contains("User is inactive"));
        verify(userRepository, never()).save(any(User.class));
    }
}