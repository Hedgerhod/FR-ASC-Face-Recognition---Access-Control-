package vn.edu.fpt.model.entities;

import java.time.Instant;
import java.time.LocalDate;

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
import jakarta.persistence.Table;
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
@Table(name = "FaceScanMonthlyUsage")
public class FaceScanMonthlyUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "UsageID", nullable = false)
    private Integer id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "CustomerPackageID", nullable = false)
    private CustomerPackage customerPackage;

    @NotNull
    @Column(name = "CycleStartDate", nullable = false)
    private LocalDate cycleStartDate;

    @NotNull
    @Column(name = "CycleEndDate", nullable = false)
    private LocalDate cycleEndDate;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "TotalScansUsed", nullable = false)
    private Integer totalScansUsed;

    @NotNull
    @Column(name = "MaxScansAllowed", nullable = false)
    private Integer maxScansAllowed;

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

    // Helper methods
    public Integer getRemainingScans() {
        return maxScansAllowed - totalScansUsed;
    }

    public boolean isLimitReached() {
        return totalScansUsed >= maxScansAllowed;
    }

    public boolean isCycleExpired() {
        return LocalDate.now().isAfter(cycleEndDate) || LocalDate.now().isEqual(cycleEndDate);
    }

    public boolean isCycleActive() {
        LocalDate now = LocalDate.now();
        return (now.isAfter(cycleStartDate) || now.isEqual(cycleStartDate)) &&
                now.isBefore(cycleEndDate) &&
                "Active".equals(status);
    }
}
