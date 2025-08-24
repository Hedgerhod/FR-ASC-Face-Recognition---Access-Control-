package vn.edu.fpt.model.entities;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Nationalized;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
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
@Table(name = "Packages")
public class Package {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PackageID", nullable = false)
    private Integer id;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "PackageTypeID", nullable = false)
    private PackageType packageType;

    @NotNull
    @Column(name = "DurationMonths", nullable = false)
    private Integer durationMonths;

    @NotNull
    @Column(name = "Fee", nullable = false, precision = 18, scale = 2)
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

    @OneToMany(mappedBy = "packageID")
    private Set<CustomerPackage> customerPackages = new LinkedHashSet<>();

    @OneToMany(mappedBy = "packageID")
    private Set<PackageHistory> packageHistories = new LinkedHashSet<>();
}