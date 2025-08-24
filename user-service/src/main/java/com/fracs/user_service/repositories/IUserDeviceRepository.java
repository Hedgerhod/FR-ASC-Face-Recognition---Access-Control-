package com.fracs.user_service.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.edu.fpt.model.entities.User;
import vn.edu.fpt.model.entities.UserDevice;


@Repository
public interface IUserDeviceRepository extends JpaRepository<UserDevice, Long> {
    List<UserDevice> findByUser(User user);

    Optional<UserDevice> findByDeviceIdentifier(String deviceIdentifier);

    Optional<UserDevice> findByUserAndDeviceIdentifier(User user, String deviceIdentifier);

    boolean existsByDeviceIdentifier(String deviceIdentifier);
}
