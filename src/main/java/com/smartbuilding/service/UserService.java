package com.smartbuilding.service;

import com.smartbuilding.dto.response.PageResponse;
import com.smartbuilding.dto.response.UserResponse;
import com.smartbuilding.entity.User;
import com.smartbuilding.enums.UserRole;
import com.smartbuilding.exception.ForbiddenException;
import com.smartbuilding.exception.ResourceNotFoundException;
import com.smartbuilding.repository.UserRepository;
import com.smartbuilding.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserResponse getUserById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return mapToResponse(user);
    }

    public PageResponse<UserResponse> getAllUsers(int page, int size) {
        Page<User> usersPage = userRepository.findAll(PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return toPageResponse(usersPage);
    }

    public void deleteUser(UUID id) {
        UserPrincipal current = getCurrentUser();
        if (!current.getId().equals(id) && !hasRole(UserRole.ADMIN)) {
            throw new ForbiddenException("You can only delete your own account");
        }
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User", "id", id);
        }
        userRepository.deleteById(id);
    }

    public UserResponse getCurrentUserProfile() {
        UserPrincipal principal = getCurrentUser();
        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", principal.getId()));
        return mapToResponse(user);
    }

    public UserPrincipal getCurrentUser() {
        return (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    public boolean hasRole(UserRole role) {
        UserPrincipal principal = getCurrentUser();
        return principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_" + role.name()));
    }

    private UserResponse mapToResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setCreatedAt(user.getCreatedAt());
        return response;
    }

    private PageResponse<UserResponse> toPageResponse(Page<User> page) {
        return new PageResponse<>(
                page.getContent().stream().map(this::mapToResponse).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }
}
