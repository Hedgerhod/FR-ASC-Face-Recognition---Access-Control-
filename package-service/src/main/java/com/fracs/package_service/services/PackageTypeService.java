package com.fracs.package_service.services;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.package_service.model.dtos.PackageDTO;
import com.fracs.package_service.model.requests.PackageSimpleUpdateDTO;
import com.fracs.package_service.model.requests.PackageTypeCreateDTO;
import com.fracs.package_service.model.requests.PackageTypeUpdateDTO;
import com.fracs.package_service.model.requests.PackageTypeWithPackagesUpdateDTO;
import com.fracs.package_service.model.responses.PackageResponseDTO;
import com.fracs.package_service.model.responses.PackageTypeResponseDTO;
import com.fracs.package_service.model.responses.PackageTypeWithPackagesUpdateResponseDTO;
import com.fracs.package_service.repositories.IPackageRepository;
import com.fracs.package_service.repositories.IPackageTypeRepository;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.PackageTypeWithCountDTO;
import vn.edu.fpt.model.entities.Package;
import vn.edu.fpt.model.entities.PackageType;

@Service
@Slf4j
public class PackageTypeService implements IPackageTypeService {

    @Autowired
    private IPackageTypeRepository packageTypeRepository;

    @Autowired
    private IPackageRepository packageRepository;

    @Autowired
    private IPackageHistoryService packageHistoryService;

    /**
     * Create a new package type
     * 
     * @param packageTypeDTO the package type data
     * @param userId         the ID of the user creating the package type
     * @return the created package type
     */
    @Transactional
    public PackageTypeResponseDTO createPackageType(PackageTypeCreateDTO packageTypeDTO, String userId) {
        log.info("Creating new package type: {}", packageTypeDTO.getPackageName());

        // Check if package type already exists
        if (packageTypeRepository.existsByPackageName(packageTypeDTO.getPackageName())) {
            throw new RuntimeException(
                    "Package type with name '" + packageTypeDTO.getPackageName() + "' already exists");
        }

        // Create new package type entity
        PackageType newPackageType = PackageType.builder()
                .packageName(packageTypeDTO.getPackageName())
                .maxUsers(packageTypeDTO.getMaxUsers())
                .status(packageTypeDTO.getStatus())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        // Save the package type
        newPackageType = packageTypeRepository.save(newPackageType);
        log.info("Package type created successfully with ID: {}", newPackageType.getId());

        // Convert and return DTO
        return convertToDTO(newPackageType);
    }

    /**
     * Get all package types based on user role
     * - Customers see only active package types
     * - Admin and Sale users see all package types
     *
     * @param roles User roles from X-Roles header
     * @return list of package types filtered by the user's role
     */
    public List<PackageTypeResponseDTO> getAllPackageTypes(String roles) {
        boolean isAdminOrSale = roles != null &&
                (roles.contains("ADMIN") || roles.contains("ROLE_ADMIN") ||
                        roles.contains("SALES") || roles.contains("ROLE_SALES") ||
                        roles.contains("SALE") || roles.contains("ROLE_SALE"));

        // If user is admin or sales, return all package types
        if (isAdminOrSale) {
            log.info("User has admin or sales role - returning all package types");
            return packageTypeRepository.findAll().stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        }
        // For customers, only return active package types
        else {
            log.info("User is customer - returning only active package types");
            return packageTypeRepository.findAllActive().stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        }
    }

    /**
     * Get package type by ID with associated packages
     * 
     * @param id the package type ID
     * @return the package type with packages if found
     */
    public Optional<PackageTypeResponseDTO> getPackageTypeById(Integer id) {
        return packageTypeRepository.findById(id)
                .map(packageType -> {
                    // Fetch all packages belonging to this package type
                    List<Package> packages = packageRepository.findByPackageTypeIdWithPackageType(id);

                    // Convert packages to DTOs
                    List<PackageDTO> packageDTOs = packages.stream()
                            .map(this::convertPackageToDTO)
                            .collect(Collectors.toList());

                    // Convert package type to DTO and include packages
                    return convertToDTOWithPackages(packageType, packageDTOs);
                });
    }

    /**
     * Update package type
     * 
     * @param id             the package type ID
     * @param packageTypeDTO the updated package type data
     * @param userId         the ID of the user updating the package type
     * @return the updated package type
     */
    @Transactional
    public PackageTypeResponseDTO updatePackageType(Integer id, PackageTypeUpdateDTO packageTypeDTO, String userId) {
        log.info("Updating package type with ID: {}", id);

        PackageType existingPackageType = packageTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Package type not found with ID: " + id));

        // Update fields if provided
        if (packageTypeDTO.getPackageName() != null) {
            // Check if new package name already exists (excluding current record)
            Optional<PackageType> existingByName = packageTypeRepository
                    .findByPackageName(packageTypeDTO.getPackageName());
            if (existingByName.isPresent() && !existingByName.get().getId().equals(id)) {
                throw new RuntimeException(
                        "Package type with name '" + packageTypeDTO.getPackageName() + "' already exists");
            }
            existingPackageType.setPackageName(packageTypeDTO.getPackageName());
        }

        if (packageTypeDTO.getMaxUsers() != null) {
            existingPackageType.setMaxUsers(packageTypeDTO.getMaxUsers());
        }

        if (packageTypeDTO.getStatus() != null) {
            existingPackageType.setStatus(packageTypeDTO.getStatus());
        }

        existingPackageType.setUpdatedAt(Instant.now());

        // Save the updated package type
        PackageType updatedPackageType = packageTypeRepository.save(existingPackageType);
        log.info("Package type updated successfully");

        return convertToDTO(updatedPackageType);
    }

    /**
     * Activate package type
     * 
     * @param id     the package type ID
     * @param userId the ID of the user activating the package type
     * @return the activated package type
     */
    @Transactional
    public PackageTypeResponseDTO activatePackageType(Integer id, String userId) {
        log.info("Activating package type with ID: {}", id);

        PackageType packageType = packageTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Package type not found with ID: " + id));

        packageType.setStatus("Active");
        packageType.setUpdatedAt(Instant.now());

        PackageType updatedPackageType = packageTypeRepository.save(packageType);
        log.info("Package type activated successfully");

        return convertToDTO(updatedPackageType);
    }

    /**
     * Deactivate package type
     * 
     * @param id     the package type ID
     * @param userId the ID of the user deactivating the package type
     * @return the deactivated package type
     */
    @Transactional
    public PackageTypeResponseDTO deactivatePackageType(Integer id, String userId) {
        log.info("Deactivating package type with ID: {}", id);

        PackageType packageType = packageTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Package type not found with ID: " + id));

        packageType.setStatus("Inactive");
        packageType.setUpdatedAt(Instant.now());

        PackageType updatedPackageType = packageTypeRepository.save(packageType);
        log.info("Package type deactivated successfully");

        return convertToDTO(updatedPackageType);
    }

    /**
     * Update package type with associated packages (OPTIMIZED VERSION)
     * Compares and tracks changes for both PackageType and individual packages
     * Uses async history logging and batch processing for better performance
     * 
     * @param updateDTO the update data containing PackageType and packages info
     * @param userId    the ID of the user updating the package type
     * @return the updated package type with all associated packages
     */
    @Transactional
    public PackageTypeWithPackagesUpdateResponseDTO updatePackageTypeWithPackages(
            PackageTypeWithPackagesUpdateDTO updateDTO, String userId) {

        log.info("Updating package type with ID: {} and {} packages by user: {}",
                updateDTO.getId(), updateDTO.getPackages().size(), userId);

        long startTime = System.currentTimeMillis();

        // Get existing PackageType
        PackageType existingPackageType = packageTypeRepository.findById(updateDTO.getId())
                .orElseThrow(() -> new RuntimeException("Package type not found with ID: " + updateDTO.getId()));

        // Early exit if no changes needed
        if (isNoChangesNeeded(updateDTO, existingPackageType)) {
            log.info("No changes detected for package type ID: {}", updateDTO.getId());
            return buildNoChangesResponse(existingPackageType, updateDTO);
        }

        // Get all existing packages for this package type (optimized query)
        List<Package> existingPackages = packageRepository.findByPackageTypeIdWithPackageType(updateDTO.getId());
        Map<Integer, Package> existingPackageMap = existingPackages.stream()
                .collect(Collectors.toMap(Package::getId, pkg -> pkg));

        // Track changes efficiently
        List<String> changesSummary = new ArrayList<>();

        // Process PackageType changes
        boolean packageTypeChanged = false;
        Integer oldMaxUsers = existingPackageType.getMaxUsers();
        Integer newMaxUsers = updateDTO.getMaxUsers() != null ? updateDTO.getMaxUsers() : oldMaxUsers;
        boolean maxUsersChanged = !oldMaxUsers.equals(newMaxUsers);
        Integer oldMaxFacesScans = existingPackageType.getMaxFacesScansPerMonth();
        Integer newMaxFacesScans = updateDTO.getMaxFacesScansPerMonth() != null ? updateDTO.getMaxFacesScansPerMonth()
                : oldMaxFacesScans;
        boolean maxFacesScansChanged = !oldMaxFacesScans.equals(newMaxFacesScans);

        if (maxUsersChanged) {
            changesSummary.add(String.format("PackageType maxUsers changed from %d to %d", oldMaxUsers, newMaxUsers));
            log.info("MaxUsers changed from {} to {}, will log history asynchronously", oldMaxUsers, newMaxUsers);
        }

        if (maxFacesScansChanged) {
            changesSummary.add(String.format("PackageType maxFacesScansPerMonth changed from %d to %d",
                    oldMaxFacesScans, newMaxFacesScans));
            log.info("MaxFacesScansPerMonth changed from {} to {}, will log history asynchronously", oldMaxFacesScans,
                    newMaxFacesScans);
        }

        // Update PackageType fields (batch all changes)
        packageTypeChanged = updatePackageTypeFields(updateDTO, existingPackageType, changesSummary);

        // Process package changes in batches
        BatchUpdateResult batchResult = processBatchPackageUpdates(updateDTO.getPackages(),
                existingPackageMap, maxUsersChanged, oldMaxUsers, newMaxUsers, maxFacesScansChanged, oldMaxFacesScans,
                newMaxFacesScans, existingPackageType, userId);

        // Save all changes in optimized batches
        if (packageTypeChanged) {
            existingPackageType.setUpdatedAt(Instant.now());
            packageTypeRepository.save(existingPackageType);
            log.debug("PackageType updated successfully");
        }

        // Save only updated existing packages (new packages are already saved
        // individually)
        if (!batchResult.changedPackages.isEmpty()) {
            packageRepository.saveAll(batchResult.changedPackages);
            log.debug("Updated {} existing packages successfully", batchResult.changedPackages.size());
        }

        // Async history logging (non-blocking)
        if ((maxUsersChanged || maxFacesScansChanged) && !existingPackages.isEmpty()) {
            StringBuilder oldValueBuilder = new StringBuilder();
            StringBuilder newValueBuilder = new StringBuilder();

            if (maxUsersChanged) {
                oldValueBuilder.append("maxUsers: ").append(oldMaxUsers);
                newValueBuilder.append("maxUsers: ").append(newMaxUsers);
            }

            if (maxFacesScansChanged) {
                if (oldValueBuilder.length() > 0) {
                    oldValueBuilder.append(", ");
                    newValueBuilder.append(", ");
                }
                oldValueBuilder.append("maxFacesScansPerMonth: ").append(oldMaxFacesScans);
                newValueBuilder.append("maxFacesScansPerMonth: ").append(newMaxFacesScans);
            }

            packageHistoryService.logPackageTypeChangesAsync(existingPackages, "PACKAGE_TYPE_UPDATE",
                    oldValueBuilder.toString(), newValueBuilder.toString(), userId);
        }

        if (!batchResult.changedPackages.isEmpty()) {
            packageHistoryService.logIndividualPackageChangesAsync(batchResult.packageChanges, "UPDATE", userId);
        }

        if (!batchResult.newlyCreatedPackages.isEmpty()) {
            packageHistoryService.logPackageChangesAsync(batchResult.newlyCreatedPackages, "CREATE", userId);
        }

        // Build response
        changesSummary.addAll(batchResult.changesSummary);
        PackageTypeWithPackagesUpdateResponseDTO response = buildOptimizedResponse(
                existingPackageType, batchResult.updatedPackages, batchResult.packagesUpdated, changesSummary);

        long endTime = System.currentTimeMillis();
        log.info("Package type update completed in {} ms", endTime - startTime);

        return response;
    }

    /**
     * Check if any changes are actually needed (early exit optimization)
     */
    private boolean isNoChangesNeeded(PackageTypeWithPackagesUpdateDTO updateDTO, PackageType existingPackageType) {
        // Check PackageType changes
        boolean packageTypeUnchanged = (updateDTO.getPackageName() == null ||
                updateDTO.getPackageName().equals(existingPackageType.getPackageName())) &&
                (updateDTO.getMaxUsers() == null ||
                        updateDTO.getMaxUsers().equals(existingPackageType.getMaxUsers()))
                &&
                (updateDTO.getMaxFacesScansPerMonth() == null ||
                        updateDTO.getMaxFacesScansPerMonth().equals(existingPackageType.getMaxFacesScansPerMonth()))
                &&
                (updateDTO.getStatus() == null ||
                        updateDTO.getStatus().equals(existingPackageType.getStatus()));

        // If PackageType unchanged and no packages to update, return early
        return packageTypeUnchanged && (updateDTO.getPackages() == null || updateDTO.getPackages().isEmpty());
    }

    /**
     * Update PackageType fields efficiently
     */
    private boolean updatePackageTypeFields(PackageTypeWithPackagesUpdateDTO updateDTO,
            PackageType existingPackageType, List<String> changesSummary) {

        boolean changed = false;

        if (updateDTO.getPackageName() != null &&
                !updateDTO.getPackageName().equals(existingPackageType.getPackageName())) {
            // Check for duplicate name (optimized query)
            if (packageTypeRepository.existsByPackageNameAndIdNot(updateDTO.getPackageName(), updateDTO.getId())) {
                throw new RuntimeException(
                        "Package type with name '" + updateDTO.getPackageName() + "' already exists");
            }
            existingPackageType.setPackageName(updateDTO.getPackageName());
            changed = true;
            changesSummary.add(String.format("PackageType name changed to '%s'", updateDTO.getPackageName()));
        }

        if (updateDTO.getMaxUsers() != null) {
            existingPackageType.setMaxUsers(updateDTO.getMaxUsers());
            changed = true;
            changesSummary.add(String.format("PackageType maxUsers changed to %d", updateDTO.getMaxUsers()));
        }

        if (updateDTO.getMaxFacesScansPerMonth() != null) {
            existingPackageType.setMaxFacesScansPerMonth(updateDTO.getMaxFacesScansPerMonth());
            changed = true;
            changesSummary.add(String.format("PackageType maxFacesScansPerMonth changed to %d",
                    updateDTO.getMaxFacesScansPerMonth()));
        }

        if (updateDTO.getStatus() != null && !updateDTO.getStatus().equals(existingPackageType.getStatus())) {
            existingPackageType.setStatus(updateDTO.getStatus());
            changed = true;
            changesSummary.add(String.format("PackageType status changed to '%s'", updateDTO.getStatus()));
        }

        return changed;
    }

    /**
     * Process package updates in batches for better performance
     * Also handles creation of new packages if they don't exist
     */
    private BatchUpdateResult processBatchPackageUpdates(List<PackageSimpleUpdateDTO> packageUpdates,
            Map<Integer, Package> existingPackageMap, boolean maxUsersChanged,
            Integer oldMaxUsers, Integer newMaxUsers, boolean maxFacesScansChanged, Integer oldMaxFacesScans,
            Integer newMaxFacesScans, PackageType packageType, String userId) {

        BatchUpdateResult result = new BatchUpdateResult();
        List<PackageSimpleUpdateDTO> packagesToUpdate = new ArrayList<>();
        List<PackageSimpleUpdateDTO> packagesToCreate = new ArrayList<>();

        // Phân tách packages thành nhóm tạo mới và cập nhật
        for (PackageSimpleUpdateDTO packageUpdateDTO : packageUpdates) {
            if (packageUpdateDTO.getId() == null || !existingPackageMap.containsKey(packageUpdateDTO.getId())) {
                packagesToCreate.add(packageUpdateDTO);
            } else {
                packagesToUpdate.add(packageUpdateDTO);
            }
        }

        // Tạo packages mới
        if (!packagesToCreate.isEmpty()) {
            log.info("Creating {} new packages for package type ID: {}", packagesToCreate.size(), packageType.getId());

            for (PackageSimpleUpdateDTO newPackageDTO : packagesToCreate) {
                try {
                    Package newPackage = Package.builder()
                            .packageType(packageType)
                            .durationMonths(newPackageDTO.getDurationMonths())
                            .fee(newPackageDTO.getFee())
                            .status(newPackageDTO.getStatus() != null ? newPackageDTO.getStatus() : "Active")
                            .createdAt(Instant.now())
                            .updatedAt(Instant.now())
                            .build();

                    Package savedPackage = packageRepository.save(newPackage);
                    result.updatedPackages.add(savedPackage);
                    result.newlyCreatedPackages.add(savedPackage);
                    result.packagesUpdated++;
                    result.changesSummary
                            .add(String.format("Created new package with duration: %d months, fee: %s, status: %s",
                                    savedPackage.getDurationMonths(), savedPackage.getFee(), savedPackage.getStatus()));

                    log.info("Created new package with ID: {} for package type: {}",
                            savedPackage.getId(), packageType.getPackageName());

                } catch (Exception e) {
                    log.error("Failed to create new package: {}", e.getMessage());
                    result.changesSummary.add(String.format("Failed to create package: %s", e.getMessage()));
                }
            }
        }

        // Cập nhật packages hiện có
        for (PackageSimpleUpdateDTO packageUpdateDTO : packagesToUpdate) {
            Package existingPackage = existingPackageMap.get(packageUpdateDTO.getId());
            if (existingPackage == null) {
                log.warn("Package with ID {} not found in existing map, skipping", packageUpdateDTO.getId());
                continue;
            }

            // Track individual package changes efficiently
            StringBuilder changesBuilder = new StringBuilder();
            boolean packageChanged = false;

            // Check and apply changes in batch
            if (packageUpdateDTO.getDurationMonths() != null &&
                    !packageUpdateDTO.getDurationMonths().equals(existingPackage.getDurationMonths())) {
                changesBuilder.append("duration: ").append(existingPackage.getDurationMonths())
                        .append("→").append(packageUpdateDTO.getDurationMonths()).append("; ");
                existingPackage.setDurationMonths(packageUpdateDTO.getDurationMonths());
                packageChanged = true;
            }

            if (packageUpdateDTO.getFee() != null &&
                    existingPackage.getFee().compareTo(packageUpdateDTO.getFee()) != 0) {
                changesBuilder.append("fee: ").append(existingPackage.getFee())
                        .append("→").append(packageUpdateDTO.getFee()).append("; ");
                existingPackage.setFee(packageUpdateDTO.getFee());
                packageChanged = true;
            }

            if (packageUpdateDTO.getStatus() != null &&
                    !packageUpdateDTO.getStatus().equals(existingPackage.getStatus())) {
                changesBuilder.append("status: ").append(existingPackage.getStatus())
                        .append("→").append(packageUpdateDTO.getStatus()).append("; ");
                existingPackage.setStatus(packageUpdateDTO.getStatus());
                packageChanged = true;
            }

            if (packageChanged) {
                existingPackage.setUpdatedAt(Instant.now());
                result.packagesUpdated++;
                result.changedPackages.add(existingPackage);
                result.packageChanges.put(existingPackage, changesBuilder.toString().trim());
                result.changesSummary.add(String.format("Package ID %d: %s",
                        existingPackage.getId(), changesBuilder.toString().trim()));
            }

            result.updatedPackages.add(existingPackage);
        }

        return result;
    }

    /**
     * Build response with optimized DTO conversion
     */
    private PackageTypeWithPackagesUpdateResponseDTO buildOptimizedResponse(
            PackageType packageType, List<Package> packages, int packagesUpdated, List<String> changesSummary) {

        // Convert to DTOs efficiently
        PackageTypeResponseDTO packageTypeDTO = convertToDTO(packageType);
        List<PackageResponseDTO> packageDTOs = packages.stream()
                .map(this::convertPackageToResponseDTO)
                .collect(Collectors.toList());

        String message = String.format("Successfully updated package type '%s' with %d package changes",
                packageType.getPackageName(), packagesUpdated);

        if (changesSummary.isEmpty()) {
            changesSummary.add("No changes were made");
        }

        return PackageTypeWithPackagesUpdateResponseDTO.builder()
                .packageType(packageTypeDTO)
                .packages(packageDTOs)
                .totalPackagesUpdated(packagesUpdated)
                .message(message)
                .changesSummary(changesSummary)
                .build();
    }

    /**
     * Build response for cases where no changes are needed
     */
    private PackageTypeWithPackagesUpdateResponseDTO buildNoChangesResponse(
            PackageType packageType, PackageTypeWithPackagesUpdateDTO updateDTO) {

        List<Package> existingPackages = packageRepository.findByPackageTypeIdWithPackageType(updateDTO.getId());

        return buildOptimizedResponse(packageType, existingPackages, 0,
                java.util.Arrays.asList("No changes were made"));
    }

    /**
     * Helper class to batch update results
     */
    private static class BatchUpdateResult {
        List<Package> updatedPackages = new ArrayList<>();
        List<Package> changedPackages = new ArrayList<>();
        List<Package> newlyCreatedPackages = new ArrayList<>();
        List<String> changesSummary = new ArrayList<>();
        java.util.Map<Package, String> packageChanges = new java.util.HashMap<>();
        int packagesUpdated = 0;
    }

    /**
     * Convert package type entity to DTO
     * 
     * @param packageType the package type entity
     * @return the package type DTO
     */
    private PackageTypeResponseDTO convertToDTO(PackageType packageType) {
        // Format the timestamps as ISO string
        String createdAtISO = packageType.getCreatedAt() != null ? packageType.getCreatedAt().toString() : null;
        String updatedAtISO = packageType.getUpdatedAt() != null ? packageType.getUpdatedAt().toString() : null;

        return PackageTypeResponseDTO.builder()
                .id(packageType.getId())
                .packageName(packageType.getPackageName())
                .maxUsers(packageType.getMaxUsers())
                .maxFacesScansPerMonth(packageType.getMaxFacesScansPerMonth())
                .status(packageType.getStatus())
                .createdAt(createdAtISO)
                .updatedAt(updatedAtISO)
                .build();
    }

    /**
     * Get package type entity by ID (for internal use)
     * 
     * @param id the package type ID
     * @return the package type entity
     */
    public PackageType getPackageTypeEntityById(Integer id) {
        return packageTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Package type not found with ID: " + id));
    }

    /**
     * Convert Package entity to PackageDTO
     * 
     * @param packageEntity the package entity
     * @return the package DTO
     */
    private PackageDTO convertPackageToDTO(Package packageEntity) {
        String createdAtISO = packageEntity.getCreatedAt() != null ? packageEntity.getCreatedAt().toString() : null;
        String updatedAtISO = packageEntity.getUpdatedAt() != null ? packageEntity.getUpdatedAt().toString() : null;

        return PackageDTO.builder()
                .id(packageEntity.getId())
                .packageName(packageEntity.getPackageType().getPackageName())
                .maxUsers(packageEntity.getPackageType().getMaxUsers())
                .durationMonths(packageEntity.getDurationMonths())
                .fee(packageEntity.getFee())
                .status(packageEntity.getStatus())
                .createdAt(createdAtISO)
                .updatedAt(updatedAtISO)
                .build();
    }

    /**
     * Convert package type entity to DTO with packages included
     * 
     * @param packageType the package type entity
     * @param packages    the list of package DTOs
     * @return the package type DTO with packages
     */
    private PackageTypeResponseDTO convertToDTOWithPackages(PackageType packageType, List<PackageDTO> packages) {
        String createdAtISO = packageType.getCreatedAt() != null ? packageType.getCreatedAt().toString() : null;
        String updatedAtISO = packageType.getUpdatedAt() != null ? packageType.getUpdatedAt().toString() : null;

        return PackageTypeResponseDTO.builder()
                .id(packageType.getId())
                .packageName(packageType.getPackageName())
                .maxUsers(packageType.getMaxUsers())
                .status(packageType.getStatus())
                .packages(packages)
                .createdAt(createdAtISO)
                .updatedAt(updatedAtISO)
                .build();
    }

    /**
     * Convert Package entity to PackageResponseDTO (full response)
     * 
     * @param packageEntity the package entity
     * @return the package response DTO
     */
    private PackageResponseDTO convertPackageToResponseDTO(Package packageEntity) {
        // Format the timestamps as ISO string
        String createdAtISO = packageEntity.getCreatedAt() != null ? packageEntity.getCreatedAt().toString() : null;
        String updatedAtISO = packageEntity.getUpdatedAt() != null ? packageEntity.getUpdatedAt().toString() : null;

        // Convert PackageType to DTO
        PackageTypeResponseDTO packageTypeDTO = null;
        if (packageEntity.getPackageType() != null) {
            PackageType packageType = packageEntity.getPackageType();
            packageTypeDTO = PackageTypeResponseDTO.builder()
                    .id(packageType.getId())
                    .packageName(packageType.getPackageName())
                    .maxUsers(packageType.getMaxUsers())
                    .status(packageType.getStatus())
                    .createdAt(packageType.getCreatedAt() != null ? packageType.getCreatedAt().toString() : null)
                    .updatedAt(packageType.getUpdatedAt() != null ? packageType.getUpdatedAt().toString() : null)
                    .build();
        }

        return PackageResponseDTO.builder()
                .id(packageEntity.getId())
                .packageType(packageTypeDTO)
                .durationMonths(packageEntity.getDurationMonths())
                .fee(packageEntity.getFee())
                .status(packageEntity.getStatus())
                .createdAt(createdAtISO)
                .updatedAt(updatedAtISO)
                .build();
    }

    /**
     * Get all package types with package count for statistics
     * Returns package types with count of how many packages use each type
     */
    @Override
    public List<PackageTypeWithCountDTO> getAllPackageTypesWithCount() {
        log.info("Getting all package types with package count");

        try {
            // Lấy tất cả PackageTypes
            List<PackageType> packageTypes = packageTypeRepository.findAll();

            // Chuyển đổi sang DTO kèm count
            List<PackageTypeWithCountDTO> result = packageTypes.stream()
                    .map(packageType -> {
                        // Đếm số packages thuộc PackageType này
                        long packageCount = packageRepository.countByPackageType(packageType);

                        // Tạo DTO
                        PackageTypeWithCountDTO dto = PackageTypeWithCountDTO.builder()
                                .packageTypeId(packageType.getId())
                                .packageName(packageType.getPackageName())
                                .maxUsers(packageType.getMaxUsers())
                                .maxFacesScansPerMonth(packageType.getMaxFacesScansPerMonth())
                                .status(packageType.getStatus())
                                .createdAt(packageType.getCreatedAt() != null ? packageType.getCreatedAt().toString()
                                        : null)
                                .updatedAt(packageType.getUpdatedAt() != null ? packageType.getUpdatedAt().toString()
                                        : null)
                                .packageCount(packageCount)
                                .build();

                        return dto;
                    })
                    .collect(Collectors.toList());

            log.info("Retrieved {} package types with count", result.size());
            return result;

        } catch (Exception e) {
            log.error("Error getting package types with count", e);
            throw new RuntimeException("Failed to get package types with count: " + e.getMessage());
        }
    }
}
