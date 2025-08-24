package vn.edu.fpt.model.entities;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Nationalized;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
@Table(name = "RegisteredPersons")
public class RegisteredPerson {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "RegisteredPersonID", nullable = false)
    private Integer id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "CustomerPackageID", nullable = false)
    private CustomerPackage customerPackageID;

    @Size(max = 255)
    @NotNull
    @Nationalized
    @Column(name = "FullName", nullable = false)
    private String fullName;

    @Size(max = 100)
    @Nationalized
    @Column(name = "IdentifierCode", length = 100)
    private String identifierCode;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "RoleID", nullable = false)
    private Role role;

    @Column(name = "FaceImageHash")
    private byte[] faceImageHash;

    @ColumnDefault("getdate()")
    @Column(name = "RegisterDate")
    private Instant registerDate;

    @ColumnDefault("1")
    @Column(name = "IsActive")
    private Boolean isActive;

    @ColumnDefault("getdate()")
    @Column(name = "CreatedAt")
    private Instant createdAt;

    @ColumnDefault("getdate()")
    @Column(name = "UpdatedAt")
    private Instant updatedAt;

    @Size(max = 500)
    @Nationalized
    @Column(name = "FaceImageUrl", length = 500)
    private String faceImageUrl;

    @Size(max = 255)
    @Nationalized
    @Column(name = "FaceId")
    private String faceId;

    @Size(max = 50)
    @Nationalized
    @Column(name = "Phone", length = 50)
    private String phone;

    @NotNull
    @ColumnDefault("1")
    @Column(name = "IsRegistered", nullable = false)
    @Builder.Default
    private Boolean isRegistered = false;

    @OneToMany(mappedBy = "registeredPersonID")
    @Builder.Default
    private Set<AccessLog> accessLogs = new LinkedHashSet<>();

    @OneToMany(mappedBy = "registeredPersonID")
    @Builder.Default
    private Set<RegisteredPersonAccess> registeredPersonAccesses = new LinkedHashSet<>();

    @OneToMany(mappedBy = "guardId")
    @Builder.Default
    private Set<GuardSchedules> guardSchedules = new LinkedHashSet<>();

    @OneToOne(mappedBy = "personId", fetch = FetchType.LAZY)
    private User user;
}