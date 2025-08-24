package vn.edu.fpt.model.entities;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "RegionMappings")
public class RegionMapping {
    @Id
    @Column(name = "RegionCode", length = 10, nullable = false)
    private String regionCode;

    @Column(name = "BaseURL", length = 200, nullable = false)
    private String baseUrl;

    @Column(name = "Description", length = 100)
    private String description;
}

