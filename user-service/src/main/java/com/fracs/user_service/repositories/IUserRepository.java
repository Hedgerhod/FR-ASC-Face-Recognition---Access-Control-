package com.fracs.user_service.repositories;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.edu.fpt.model.dtos.UserSimplifiedDTO;
import vn.edu.fpt.model.entities.User;

@Repository
public interface IUserRepository extends JpaRepository<User, UUID>, JpaSpecificationExecutor<User> {
        Optional<User> findById(UUID userId);

        Optional<User> findByUsernameAndPasswordHash(String username, String passwordHash);

        Optional<User> findByEmail(String email);

        @Query("SELECT u FROM User u LEFT JOIN FETCH u.userRoles ur LEFT JOIN FETCH ur.roleID  WHERE u.username = :username OR u.email = :username")
        Optional<User> findByUsername(@Param("username") String username);

        boolean existsByUsername(String username);

        boolean existsByEmail(String email);

        @Modifying
        @Query("UPDATE User u SET u.isActive = :status, u.updatedAt = :updateTime WHERE u.id = :userId AND u.isActive != :status")
        int updateUserStatus(@Param("userId") UUID userId, @Param("status") boolean status,
                        @Param("updateTime") Instant updateTime);

        @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u WHERE u.personId.id = :personId")
        boolean existsByPersonId(@Param("personId") Integer personId);

        @Query("SELECT u FROM User u WHERE u.personId.id = :personId")
        Optional<User> findByPersonId_Id(@Param("personId") Integer personId);

        // Check if email exists for a different person (exclude current person)
        @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u WHERE u.email = :email AND u.personId.id != :personId")
        boolean existsByEmailAndPersonIdNot(@Param("email") String email, @Param("personId") Integer personId);

        // Find user by person ID for email update operations
        @Query("SELECT u FROM User u WHERE u.personId.id = :personId")
        Optional<User> findByPersonId(@Param("personId") Integer personId);

        // Optimized query to fetch users directly as DTOs
        @Query(value = "SELECT new vn.edu.fpt.model.dtos.UserSimplifiedDTO(u.id, u.username, " +
                        "c.companyName, c.representativeName, u.email, c.phone, " +
                        "(SELECT r.roleName FROM vn.edu.fpt.model.entities.Role r " +
                        "JOIN vn.edu.fpt.model.entities.UserRole ur ON r.id = ur.roleID.id " +
                        "WHERE ur.userID.id = u.id), " +
                        "u.createdAt, u.emailVerified, u.isActive) " +
                        "FROM User u LEFT JOIN u.customerID c " +
                        "WHERE (:search IS NULL OR " +
                        "    LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                        "    LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                        "    LOWER(c.companyName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                        "    LOWER(c.representativeName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                        "    LOWER(c.phone) LIKE LOWER(CONCAT('%', :search, '%'))) " +
                        "AND (:fullName IS NULL OR LOWER(u.username) LIKE LOWER(CONCAT('%', :fullName, '%'))) " +
                        "AND (:companyName IS NULL OR LOWER(c.companyName) LIKE LOWER(CONCAT('%', :companyName, '%'))) "
                        +
                        "AND (:representativeName IS NULL OR LOWER(c.representativeName) LIKE LOWER(CONCAT('%', :representativeName, '%'))) "
                        +
                        "AND (:email IS NULL OR LOWER(u.email) LIKE LOWER(CONCAT('%', :email, '%'))) " +
                        "AND (:phone IS NULL OR LOWER(c.phone) LIKE LOWER(CONCAT('%', :phone, '%'))) " +
                        "AND (:isActive IS NULL OR u.isActive = :isActive)")
        Page<UserSimplifiedDTO> findAllUsersWithFilters(
                        @Param("search") String search,
                        @Param("fullName") String fullName,
                        @Param("companyName") String companyName,
                        @Param("representativeName") String representativeName,
                        @Param("email") String email,
                        @Param("phone") String phone,
                        @Param("isActive") Boolean isActive,
                        Pageable pageable);

        // Optimized query for role filtering (we need a separate query as it requires a
        // different join structure)
        @Query(value = "SELECT new vn.edu.fpt.model.dtos.UserSimplifiedDTO(u.id, u.username, " +
                        "c.companyName, c.representativeName, u.email, c.phone, " +
                        "r.roleName, u.createdAt, u.emailVerified, u.isActive) " +
                        "FROM User u " +
                        "LEFT JOIN u.customerID c " +
                        "JOIN u.userRoles ur " +
                        "JOIN ur.roleID r " +
                        "WHERE (:search IS NULL OR " +
                        "    LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                        "    LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                        "    LOWER(c.companyName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                        "    LOWER(c.representativeName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                        "    LOWER(c.phone) LIKE LOWER(CONCAT('%', :search, '%'))) " +
                        "AND (:fullName IS NULL OR LOWER(u.username) LIKE LOWER(CONCAT('%', :fullName, '%'))) " +
                        "AND (:companyName IS NULL OR LOWER(c.companyName) LIKE LOWER(CONCAT('%', :companyName, '%'))) "
                        +
                        "AND (:representativeName IS NULL OR LOWER(c.representativeName) LIKE LOWER(CONCAT('%', :representativeName, '%'))) "
                        +
                        "AND (:email IS NULL OR LOWER(u.email) LIKE LOWER(CONCAT('%', :email, '%'))) " +
                        "AND (:phone IS NULL OR LOWER(c.phone) LIKE LOWER(CONCAT('%', :phone, '%'))) " +
                        "AND ((:roleName IS NULL AND LOWER(r.roleName)  IN ('sale', 'customer')) OR (LOWER(:roleName) IN ('sale', 'customer') AND LOWER(r.roleName) LIKE LOWER(CONCAT('%', :roleName, '%')))) "
                        +
                        "AND (:isActive IS NULL OR u.isActive = :isActive)")
        Page<UserSimplifiedDTO> findAllUsersWithRoleFilter(
                        @Param("search") String search,
                        @Param("fullName") String fullName,
                        @Param("companyName") String companyName,
                        @Param("representativeName") String representativeName,
                        @Param("email") String email,
                        @Param("phone") String phone,
                        @Param("roleName") String roleName,
                        @Param("isActive") Boolean isActive,
                        Pageable pageable);

        // Find users by person IDs with specific role
        @Query("SELECT u FROM User u " +
                        "JOIN u.userRoles ur " +
                        "JOIN ur.roleID r " +
                        "WHERE u.personId.id IN :personIds AND LOWER(r.roleName) = LOWER(:roleName)")
        java.util.List<User> findByPersonIdInAndRolesName(@Param("personIds") java.util.List<Integer> personIds,
                        @Param("roleName") String roleName);

        // Timeout-safe user lookup with query hints
        @Query(value = "SELECT TOP 1 * FROM [User] u WHERE u.Id = :userId", nativeQuery = true)
        Optional<User> findByIdWithTimeout(@Param("userId") String userId);

        // Simplified user lookup for profile operations with minimal joins
        @Query("SELECT u FROM User u LEFT JOIN FETCH u.customerID WHERE u.id = :userId")
        Optional<User> findByIdForProfile(@Param("userId") UUID userId);

        // Ultra-fast query for audit logging - only fetch essential User fields
        @Query(value = "SELECT UserID, Username, Email, FullName, IsActive, CreatedAt, UpdatedAt FROM Users WHERE UserID = ?1", nativeQuery = true)
        Optional<Object[]> findByIdForAuditLog(UUID userId);

        // Even simpler version - just check if user exists for audit
        @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u WHERE u.id = :userId")
        boolean existsForAudit(@Param("userId") UUID userId);
}
