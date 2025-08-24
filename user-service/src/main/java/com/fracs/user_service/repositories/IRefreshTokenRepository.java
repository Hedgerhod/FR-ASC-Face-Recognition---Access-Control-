package com.fracs.user_service.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import vn.edu.fpt.model.entities.RefreshToken;
import vn.edu.fpt.model.entities.User;
import vn.edu.fpt.model.entities.UserDevice;


@Repository
public interface IRefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);

    List<RefreshToken> findByUser(User user);

    Optional<RefreshToken> findByUserAndUserDevice(User user, UserDevice userDevice);

    @Modifying
    void deleteByUser(User user);

    @Modifying
    void deleteByUserDevice(UserDevice userDevice);
}
