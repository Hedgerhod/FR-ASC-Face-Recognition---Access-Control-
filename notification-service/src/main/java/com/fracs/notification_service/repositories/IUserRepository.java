package com.fracs.notification_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.fpt.model.entities.User;
import java.util.UUID;

public interface IUserRepository extends JpaRepository<User, UUID> {
} 