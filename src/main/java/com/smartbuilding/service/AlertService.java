package com.smartbuilding.service;

import com.smartbuilding.dto.request.AlertRequest;
import com.smartbuilding.dto.response.AlertResponse;
import com.smartbuilding.dto.response.PageResponse;
import com.smartbuilding.entity.Alert;
import com.smartbuilding.entity.Device;
import com.smartbuilding.entity.User;
import com.smartbuilding.exception.ResourceNotFoundException;
import com.smartbuilding.repository.AlertRepository;
import com.smartbuilding.repository.DeviceRepository;
import com.smartbuilding.repository.UserRepository;
import com.smartbuilding.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AlertService {

    private final AlertRepository alertRepository;
    private final DeviceRepository deviceRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final EmailService emailService;

    public AlertResponse create(AlertRequest request) {
        UserPrincipal current = userService.getCurrentUser();
        User user = userRepository.findById(current.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", current.getId()));

        Device device = deviceRepository.findById(request.getDeviceId())
                .orElseThrow(() -> new ResourceNotFoundException("Device", "id", request.getDeviceId()));

        Alert alert = Alert.builder()
                .message(request.getMessage())
                .severity(request.getSeverity())
                .resolved(false)
                .device(device)
                .user(user)
                .build();

        Alert saved = alertRepository.save(alert);

        // Send email notification via MailTrap
        emailService.sendAlertNotification(
                user.getEmail(),
                user.getName(),
                alert.getMessage(),
                alert.getSeverity().name(),
                device.getName()
        );

        return mapToResponse(saved);
    }

    public AlertResponse getById(UUID id) {
        Alert alert = alertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alert", "id", id));
        return mapToResponse(alert);
    }

    public PageResponse<AlertResponse> getAll(int page, int size, String search) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Alert> alertsPage;

        if (search != null && !search.isBlank()) {
            alertsPage = alertRepository.searchByMessage(search, pageRequest);
        } else {
            alertsPage = alertRepository.findAll(pageRequest);
        }

        return toPageResponse(alertsPage);
    }

    public PageResponse<AlertResponse> getByUserId(UUID userId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return toPageResponse(alertRepository.findByUserId(userId, pageRequest));
    }

    public AlertResponse resolve(UUID id) {
        Alert alert = alertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alert", "id", id));
        alert.setResolved(true);
        return mapToResponse(alertRepository.save(alert));
    }

    public void delete(UUID id) {
        if (!alertRepository.existsById(id)) {
            throw new ResourceNotFoundException("Alert", "id", id);
        }
        alertRepository.deleteById(id);
    }

    private AlertResponse mapToResponse(Alert alert) {
        AlertResponse response = new AlertResponse();
        response.setId(alert.getId());
        response.setMessage(alert.getMessage());
        response.setSeverity(alert.getSeverity());
        response.setResolved(alert.getResolved());
        response.setDeviceId(alert.getDevice().getId());
        response.setDeviceName(alert.getDevice().getName());
        response.setUserId(alert.getUser().getId());
        response.setUserName(alert.getUser().getName());
        response.setCreatedAt(alert.getCreatedAt());
        response.setUpdatedAt(alert.getUpdatedAt());
        return response;
    }

    private PageResponse<AlertResponse> toPageResponse(Page<Alert> page) {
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
