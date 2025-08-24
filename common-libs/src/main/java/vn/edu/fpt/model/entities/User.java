package vn.edu.fpt.model.entities;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Nationalized;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "Users")
public class User {
    @Id
    @ColumnDefault("newid()")
    @Column(name = "UserID", nullable = false)
    private UUID id;

    @NotNull
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "CustomerID", nullable = false)
    private Customer customerID;

    @Size(max = 100)
    @Nationalized
    @Column(name = "Username", nullable = true, length = 100)
    private String username;

    @Size(max = 256)
    @Nationalized
    @Column(name = "PasswordHash", nullable = true, length = 256)
    private String passwordHash;

    @Size(max = 255)
    @NotNull
    @Nationalized
    @Column(name = "Email", nullable = false)
    private String email;

    @Size(max = 255)
    @Nationalized
    @Column(name = "FullName")
    private String fullName;

    @ColumnDefault("getdate()")
    @Column(name = "CreatedAt")
    private Instant createdAt;

    @ColumnDefault("getdate()")
    @Column(name = "UpdatedAt")
    private Instant updatedAt;
    @ColumnDefault("1")
    @Column(name = "IsActive")
    private Boolean isActive;

    @ColumnDefault("0")
    @Column(name = "EmailVerified")
    private Boolean emailVerified;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PersonId", nullable = true)
    private RegisteredPerson personId;

    @OneToMany(mappedBy = "userID")
    @Builder.Default
    private Set<AuditLog> auditLogs = new LinkedHashSet<>();

    @OneToMany(mappedBy = "changedBy")
    @Builder.Default
    private Set<PackageHistory> packageHistories = new LinkedHashSet<>();

    @OneToMany(mappedBy = "userID")
    @Builder.Default
    private Set<UserRole> userRoles = new LinkedHashSet<>();

}
