package com.fracs.package_service.services;

import com.fracs.package_service.model.requests.PackageUpgradeConfirmDTO;
import com.fracs.package_service.model.requests.PackageUpgradeRequestDTO;
import com.fracs.package_service.model.responses.PackageUpgradeCancelResponseDTO;
import com.fracs.package_service.model.responses.PackageUpgradeConfirmResponseDTO;
import com.fracs.package_service.model.responses.PackageUpgradeQuoteResponseDTO;
import com.fracs.package_service.model.responses.PaymentResponseDTO;

/**
 * Interface for Package Upgrade Service operations
 * This interface defines all the methods for managing package upgrades
 */
public interface IPackageUpgradeService {

    /**
     * Get upgrade quote with pricing information
     * 
     * @param requestDTO Upgrade request details
     * @param userId     User ID from header
     * @return Upgrade quote with pricing breakdown
     */
    PackageUpgradeQuoteResponseDTO getUpgradeQuote(PackageUpgradeRequestDTO requestDTO, String userId);

    /**
     * Confirm upgrade using confirm DTO (fast confirmation)
     * 
     * @param confirmDTO the confirmation DTO
     * @param userId     User ID from header
     * @return Upgrade confirmation response
     */
    PackageUpgradeConfirmResponseDTO confirmUpgradeFast(PackageUpgradeConfirmDTO confirmDTO, String userId);

    /**
     * Confirm upgrade using upgrade token
     * 
     * @param upgradeToken the upgrade token
     * @return Upgrade confirmation response
     */
    PackageUpgradeConfirmResponseDTO confirmUpgrade(String upgradeToken);

    /**
     * Cancel upgrade process
     * 
     * @param upgradeToken the upgrade token
     * @param userId       User ID from header
     * @return Upgrade cancellation response
     */
    PackageUpgradeCancelResponseDTO cancelUpgrade(String upgradeToken, String userId);

    /**
     * Create payment from upgrade token
     * 
     * @param upgradeToken the upgrade token
     * @param userId       User ID from header
     * @return Payment response
     */
    PaymentResponseDTO createPaymentFromUpgradeToken(String upgradeToken, String userId);

    /**
     * Get upgrade token by payment ID
     * 
     * @param paymentId the payment ID
     * @return the upgrade token
     */
    String getUpgradeTokenByPaymentId(String paymentId);
}
