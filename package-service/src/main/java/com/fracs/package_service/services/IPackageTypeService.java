package com.fracs.package_service.services;

import java.util.List;
import java.util.Optional;

import com.fracs.package_service.model.requests.PackageTypeCreateDTO;
import com.fracs.package_service.model.requests.PackageTypeUpdateDTO;
import com.fracs.package_service.model.requests.PackageTypeWithPackagesUpdateDTO;
import com.fracs.package_service.model.responses.PackageTypeResponseDTO;
import com.fracs.package_service.model.responses.PackageTypeWithPackagesUpdateResponseDTO;

import vn.edu.fpt.model.entities.PackageType;
import vn.edu.fpt.model.dtos.PackageTypeWithCountDTO;

/**
 * Interface for Package Type Service operations
 * This interface defines all the methods for managing package types
 */
public interface IPackageTypeService {

    /**
     * Create a new package type
     * 
     * @param packageTypeDTO the package type data
     * @param userId         the ID of the user creating the package type
     * @return the created package type
     */
    PackageTypeResponseDTO createPackageType(PackageTypeCreateDTO packageTypeDTO, String userId);

    /**
     * Get all package types based on user role
     * 
     * @param roles User roles from X-Roles header
     * @return list of package types filtered by the user's role
     */
    List<PackageTypeResponseDTO> getAllPackageTypes(String roles);

    /**
     * Get package type by ID
     * 
     * @param id the package type ID
     * @return the package type if found
     */
    Optional<PackageTypeResponseDTO> getPackageTypeById(Integer id);

    /**
     * Update package type
     * 
     * @param id             the package type ID
     * @param packageTypeDTO the updated package type data
     * @param userId         the ID of the user updating the package type
     * @return the updated package type
     */
    PackageTypeResponseDTO updatePackageType(Integer id, PackageTypeUpdateDTO packageTypeDTO, String userId);

    /**
     * Activate package type
     * 
     * @param id     the package type ID
     * @param userId the ID of the user activating the package type
     * @return the activated package type
     */
    PackageTypeResponseDTO activatePackageType(Integer id, String userId);

    /**
     * Deactivate package type
     * 
     * @param id     the package type ID
     * @param userId the ID of the user deactivating the package type
     * @return the deactivated package type
     */
    PackageTypeResponseDTO deactivatePackageType(Integer id, String userId);

    /**
     * Update package type with its associated packages
     * 
     * @param updateDTO the update data including package type and packages
     * @param userId    the ID of the user performing the update
     * @return the updated package type with packages
     */
    PackageTypeWithPackagesUpdateResponseDTO updatePackageTypeWithPackages(
            PackageTypeWithPackagesUpdateDTO updateDTO, String userId);

    /**
     * Get package type entity by ID (for internal use)
     * 
     * @param id the package type ID
     * @return the package type entity
     */
    PackageType getPackageTypeEntityById(Integer id);

    /**
     * Get all package types with package count for statistics
     * Returns package types with count of how many packages use each type
     *
     * @return list of package types with usage count
     */
    List<PackageTypeWithCountDTO> getAllPackageTypesWithCount();
}
