package com.teamflow.service;

import com.teamflow.dto.request.UpdateProfileRequest;
import com.teamflow.dto.response.UserResponse;
import com.teamflow.entity.User;
import com.teamflow.enums.Role;
import com.teamflow.exception.AccessDeniedException;
import com.teamflow.exception.BadRequestException;
import com.teamflow.exception.ResourceNotFoundException;
import com.teamflow.repository.UserRepository;
import com.teamflow.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository; this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(UserPrincipal principal) {
        return UserResponse.from(userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", principal.getId())));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers(UserPrincipal principal) {
        return userRepository.findAllActiveUsers().stream().map(UserResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return UserResponse.from(userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id)));
    }

    @Transactional
    public UserResponse updateProfile(Long userId, UpdateProfileRequest request, UserPrincipal principal) {
        if (!userId.equals(principal.getId())) throw new AccessDeniedException("You can only update your own profile");
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        if (request.getFullName() != null) user.setFullName(request.getFullName());
        if (request.getBio() != null) user.setBio(request.getBio());
        if (request.getAvatarUrl() != null) user.setAvatarUrl(request.getAvatarUrl());
        if (request.getNewPassword() != null && !request.getNewPassword().isBlank()) {
            if (request.getCurrentPassword() == null || !passwordEncoder.matches(request.getCurrentPassword(), user.getPassword()))
                throw new BadRequestException("Current password is incorrect");
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        }
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public void updateUserRole(Long userId, Role role, UserPrincipal principal) {
        User admin = userRepository.findById(principal.getId()).orElseThrow(() -> new ResourceNotFoundException("User","id",principal.getId()));
        if (admin.getRole() != Role.ADMIN) throw new AccessDeniedException("Only admins can change user roles");
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User","id",userId));
        user.setRole(role); userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getUsersNotInProject(Long projectId) {
        return userRepository.findUsersNotInProject(projectId).stream().map(UserResponse::from).toList();
    }
}
