package vn.edu.fpt.model.entities;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Nationalized;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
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
@Table(name = "Customers")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CustomerID", nullable = false)
    private Integer id;

    @Size(max = 255)
    @Nationalized
    @Column(name = "CompanyName", nullable = true)
    private String companyName;

    @Size(max = 255)
    @Nationalized
    @Column(name = "RepresentativeName")
    private String representativeName;

    @Size(max = 255)
    @Nationalized
    @Column(name = "Email")
    private String email;

    @Size(max = 50)
    @Nationalized
    @Column(name = "Phone", length = 50)
    private String phone;

    @Size(max = 500)
    @Nationalized
    @Column(name = "Address", length = 500)
    private String address;

    @ColumnDefault("getdate()")
    @Column(name = "CreatedAt")
    private Instant createdAt;

    @ColumnDefault("getdate()")
    @Column(name = "UpdatedAt")
    private Instant updatedAt;

    @ColumnDefault("1")
    @Column(name = "IsActive")
    private Boolean isActive;

    @JsonIgnore
    @OneToMany(mappedBy = "customerID")
    private Set<CustomerContact> customerContacts = new LinkedHashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "customerID")
    private Set<CustomerDiscountUsage> customerDiscountUsages = new LinkedHashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "customerID")
    private Set<CustomerPackage> customerPackages = new LinkedHashSet<>();

    @JsonIgnore
    @OneToOne(mappedBy = "customerID")
    private User user;

}