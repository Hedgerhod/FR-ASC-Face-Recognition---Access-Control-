package com.fracs.user_service.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.fracs.user_service.repositories.IUserRoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.user_service.repositories.IUserRepository;

import vn.edu.fpt.model.entities.User;
import vn.edu.fpt.model.entities.UserRole;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    @Autowired
    IUserRepository userRepository;

    @Autowired
    IUserRoleRepository userRoleRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<User> userOpt = userRepository.findByUsername(username);

        if (!userOpt.isPresent()) {
            throw new UsernameNotFoundException("User Not Found with username: " + username);
        }

        User user = userOpt.get();

        // Check if user is active
        if (user.getIsActive() != null && !user.getIsActive()) {
            throw new UsernameNotFoundException("User is inactive: " + username);
        }

        // Get user roles
        List<UserRole> userRoles = userRoleRepository.findByUserID(user);
        List<String> roles = new ArrayList<>();

        if (userRoles != null && !userRoles.isEmpty()) {
            roles = userRoles.stream()
                    .map(ur -> "ROLE_" + ur.getRoleID().getRoleName().toUpperCase())
                    .collect(Collectors.toList());
        }

        return UserDetailsImpl.build(user, roles);
    }
}
