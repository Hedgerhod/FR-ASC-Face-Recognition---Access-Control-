package com.fracs.repositories;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.edu.fpt.model.entities.AccessLog;

@Repository
public interface IAccessLogRepository extends JpaRepository<AccessLog, Integer> {
    @Transactional
    void deleteByControlPointID_Id(Integer controlPointId);
} 