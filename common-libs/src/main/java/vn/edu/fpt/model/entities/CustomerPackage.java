package vn.edu.fpt.model.entities;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Nationalized;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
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
@Table(name = "CustomerPackages")
public class CustomerPackage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CustomerPackageID", nullable = false)
    private Integer id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "CustomerID", nullable = false)
    private Customer customerID;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "PackageID", nullable = false)
    private Package packageID;

    @Size(max = 255)
    @Nationalized
    @Column(name = "LocationName")
    private String locationName;

    @NotNull
    @Column(name = "StartDate", nullable = false)
    private LocalDate startDate;

    @NotNull
    @Column(name = "EndDate", nullable = false)
    private LocalDate endDate;

    @NotNull
    @Column(name = "MaxUsers", nullable = false)
    private Integer maxUsers;

    @NotNull
    @Column(name = "MaxFacesScansPerMonth", nullable = false)
    private Integer maxFacesScansPerMonth;

    @Size(max = 255)
    @Nationalized
    @Column(name = "Area")
    private String area;

    @Column(name = "Fee", precision = 18, scale = 2)
    private BigDecimal fee;

    @Size(max = 50)
    @Nationalized
    @ColumnDefault("'Active'")
    @Column(name = "Status", length = 50)
    private String status;

    @ColumnDefault("getdate()")
    @Column(name = "CreatedAt")
    private Instant createdAt;

    @ColumnDefault("getdate()")
    @Column(name = "UpdatedAt")
    private Instant updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "DiscountCodeID")
    private DiscountCode discountCodeID;

    @JsonIgnore
    @OneToMany(mappedBy = "customerPackageID")
    @Builder.Default
    private Set<ControlPoint> controlPoints = new LinkedHashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "customerPackageID")
    @Builder.Default
    private Set<RegisteredPerson> registeredPersons = new LinkedHashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "customerPackage")
    @Builder.Default
    private Set<FaceScanMonthlyUsage> faceScanMonthlyUsages = new LinkedHashSet<>();

}