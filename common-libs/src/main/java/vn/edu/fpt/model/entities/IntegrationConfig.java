package vn.edu.fpt.model.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "IntegrationConfigs")
public class IntegrationConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IntegrationID", nullable = false)
    private Integer id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "CustomerID", nullable = false)
    private Customer customer;

    @Column(name = "ClientID", length = 100, nullable = false)
    private String clientId;

    @Column(name = "ClientSecret", length = 200, nullable = false)
    private String clientSecret;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "Region", referencedColumnName = "RegionCode", nullable = false)
    private RegionMapping region;

    @Column(name = "CreatedAt")
    private java.time.OffsetDateTime createdAt;

    @Column(name = "UpdatedAt")
    private java.time.OffsetDateTime updatedAt;

    @Column(name = "Name", length = 100, nullable = false)
    private String name;

}
