package com.fracs.package_service.services;

import com.fracs.package_service.model.requests.PackageCancellationConfirmDTO;
import com.fracs.package_service.model.requests.PackageCancellationRequestDTO;
import com.fracs.package_service.model.responses.PackageCancellationConfirmResponseDTO;
import com.fracs.package_service.model.responses.PackageCancellationQuoteResponseDTO;

/**
 * Interface for PackageCancellationService
 * Defines all public methods for package cancellation management
 */
public interface IPackageCancellationService {

    /**
     * Generate cancellation quote
     * 
     * @param request The package cancellation request
     * @param userId  The user ID
     * @return The cancellation quote response
     */
    PackageCancellationQuoteResponseDTO generateCancellationQuote(PackageCancellationRequestDTO request, String userId);

    /**
     * Confirm cancellation fast with DTO
     * 
     * @param confirmDTO The cancellation confirmation DTO
     * @param userId     The user ID
     * @return The cancellation confirmation response
     */
    PackageCancellationConfirmResponseDTO confirmCancellationFast(PackageCancellationConfirmDTO confirmDTO,
            String userId);

    /**
     * Confirm cancellation fast with token
     * 
     * @param cancellationToken The cancellation token
     * @param userId            The user ID
     * @return The cancellation confirmation response
     */
    PackageCancellationConfirmResponseDTO confirmCancellationFast(String cancellationToken, String userId);

    /**
     * Confirm cancellation
     * 
     * @param cancellationToken The cancellation token
     * @return The cancellation confirmation response
     */
    PackageCancellationConfirmResponseDTO confirmCancellation(String cancellationToken);

    /**
     * Cancel cancellation
     * 
     * @param cancellationToken The cancellation token
     * @param userId            The user ID
     * @return The cancellation confirmation response
     */
    PackageCancellationConfirmResponseDTO cancelCancellation(String cancellationToken, String userId);
}
