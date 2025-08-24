package com.fracs.package_service.model.tokens;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Token data for package upgrade operations
 * Contains cached calculation results from upgrade quote
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class UpgradeTokenData {
    private String token;
    private Integer customerPackageId;
    private Integer newPackageId;
    private Integer discountCodeId;
    private BigDecimal upgradeAmount;
    private BigDecimal finalAmount;
    private BigDecimal discountAmount;
    private String discountCodeName;
    private Integer newDurationMonths;
    private String newEndDate; // Changed from LocalDate to String for Redis compatibility
    private boolean durationChanged;
    private long expiresAt;

    public boolean isExpired() {
        return System.currentTimeMillis() > expiresAt;
    }
}
