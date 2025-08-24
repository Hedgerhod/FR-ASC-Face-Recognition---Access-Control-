package com.fracs.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.edu.fpt.model.entities.RegionMapping;

@Repository
public interface IRegionMappingRepository extends JpaRepository<RegionMapping, String> {
}

