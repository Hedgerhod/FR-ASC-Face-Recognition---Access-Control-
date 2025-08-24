package vn.edu.fpt.model.entities;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Nationalized;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "PackageTypes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class PackageType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PackageTypeID", nullable = false)
    private Integer id;

    @NotNull
    @Size(max = 255)
    @Nationalized
    @Column(name = "PackageName", nullable = false)
    private String packageName; // Basic, Standard, Premium

    @NotNull
    @Column(name = "MaxUsers", nullable = false)
    private Integer maxUsers;

    @NotNull
    @Column(name = "MaxFacesScansPerMonth", nullable = false)
    private Integer maxFacesScansPerMonth;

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

    @OneToMany(mappedBy = "packageType")
    private Set<Package> packages = new LinkedHashSet<>();
}
