package com.fracs.repositories;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.edu.fpt.model.entities.Device;

@Repository
public interface IDeviceRepository extends JpaRepository<Device, Integer> {
    void deleteByControlPointID_Id(Integer controlPointId);

    boolean existsByControlPointID_Id(Integer controlPointId);

    boolean existsByTuyaDeviceId(String tuyaDeviceId);

    boolean existsByControlPointID_IdAndTuyaDeviceId(Integer controlPointId, String tuyaDeviceId);

    boolean existsByControlPointID_IdAndIdNot(Integer controlPointId, Integer id);

    boolean existsByTuyaDeviceIdAndIdNot(String tuyaDeviceId, Integer id);

    boolean existsByIntegration_Id(Integer integrationConfigId);

    Optional<Device> findByControlPointID_Id(Integer controlPointId);

    // ==== AUTHORIZATION QUERIES - EAGER LOADING cho security checks ====

    /**
     * Find Device by ID with eager loading for authorization checks
     */
    @Query("SELECT d FROM Device d " +
            "LEFT JOIN FETCH d.controlPointID cp " +
            "LEFT JOIN FETCH cp.customerPackageID pkg " +
            "LEFT JOIN FETCH pkg.customerID customer " +
            "WHERE d.id = :id")
    Optional<Device> findByIdWithDetails(@Param("id") Integer id);

    List<Device> findAllByControlPointID_IdAndIsEnabledTrue(Integer controlPointId);

    List<Device> findAllByControlPointID_CustomerPackageID_Id(Integer customerPackageId);
}
