package com.fracs.package_service.services;

import com.fracs.package_service.model.requests.PackageRenewalRequestDTO;
import com.fracs.package_service.model.responses.PackageRenewalConfirmResponseDTO;
import com.fracs.package_service.model.responses.PackageRenewalQuoteResponseDTO;
import com.fracs.package_service.model.responses.PaymentResponseDTO;
import com.fracs.package_service.model.tokens.RenewalTokenData;

import vn.edu.fpt.model.entities.CustomerPackage;

/**
 * Interface for PackageRenewalService
 * Defines all public methods for package renewal management
 */
public interface IPackageRenewalService {

    /**
     * Get renewal quote for a customer package
     * 
     * @param request The package renewal request
     * @return The renewal quote response
     */
    PackageRenewalQuoteResponseDTO getRenewalQuote(PackageRenewalRequestDTO request);

    /**
     * Confirm renewal fast without payment processing
     * 
     * @param renewalToken The renewal token
     * @return The renewal confirmation response
     */
    PackageRenewalConfirmResponseDTO confirmRenewalFast(String renewalToken);

    /**
     * Cancel renewal
     * 
     * @param renewalToken The renewal token
     * @param userId       The user ID
     * @return The renewal cancellation response
     */
    PackageRenewalConfirmResponseDTO cancelRenewal(String renewalToken, String userId);

    /**
     * Perform ultra fast renewal confirmation
     * 
     * @param tokenData The renewal token data
     * @return The updated customer package
     */
    CustomerPackage performUltraFastRenewalConfirm(RenewalTokenData tokenData);

    /**
     * Create payment from renewal token
     * 
     * @param renewalToken The renewal token
     * @param userId       The user ID
     * @return The payment response
     */
    PaymentResponseDTO createPaymentFromRenewalToken(String renewalToken, String userId);
}
