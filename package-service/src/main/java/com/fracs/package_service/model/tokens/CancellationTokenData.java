package com.fracs.package_service.model.tokens;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fracs.package_service.model.responses.PackageCancellationQuoteResponseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Token data for package cancellation operations
 * Contains cached calculation results from cancellation quote
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CancellationTokenData {
    private long createdTime;
    private String userId;
    private Integer customerPackageId;
    private long validityHours;

    // Cached calculation results from quote API
    private PackageCancellationQuoteResponseDTO cachedQuoteResult;

    public CancellationTokenData(String userId, Integer customerPackageId, long validityHours,
            PackageCancellationQuoteResponseDTO quoteResult) {
        this.createdTime = System.currentTimeMillis();
        this.userId = userId;
        this.customerPackageId = customerPackageId;
        this.validityHours = validityHours;
        this.cachedQuoteResult = quoteResult;
    }

    public boolean isExpired() {
        return (System.currentTimeMillis() - createdTime) > (validityHours * 60 * 60 * 1000);
    }
}
