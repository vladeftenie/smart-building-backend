package com.smartbuilding.service;

import com.smartbuilding.dto.request.FeedbackRequest;
import com.smartbuilding.dto.response.FeedbackResponse;
import com.smartbuilding.dto.response.PageResponse;
import com.smartbuilding.entity.Feedback;
import com.smartbuilding.entity.User;
import com.smartbuilding.exception.ResourceNotFoundException;
import com.smartbuilding.repository.FeedbackRepository;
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
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    public FeedbackResponse create(FeedbackRequest request) {
        UserPrincipal current = userService.getCurrentUser();
        User user = userRepository.findById(current.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", current.getId()));

        Feedback feedback = Feedback.builder()
                .rating(request.getRating())
                .category(request.getCategory())
                .anonymous(request.getAnonymous())
                .comment(request.getComment())
                .user(user)
                .build();

        return mapToResponse(feedbackRepository.save(feedback));
    }

    public FeedbackResponse getById(UUID id) {
        Feedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback", "id", id));
        return mapToResponse(feedback);
    }

    public PageResponse<FeedbackResponse> getAll(int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return toPageResponse(feedbackRepository.findAll(pageRequest));
    }

    public void delete(UUID id) {
        UserPrincipal current = userService.getCurrentUser();
        Feedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback", "id", id));

        if (!feedback.getUser().getId().equals(current.getId()) && !userService.hasRole(com.smartbuilding.enums.UserRole.ADMIN)) {
            throw new com.smartbuilding.exception.ForbiddenException("You can only delete your own feedback");
        }

        feedbackRepository.delete(feedback);
    }

    private FeedbackResponse mapToResponse(Feedback feedback) {
        FeedbackResponse response = new FeedbackResponse();
        response.setId(feedback.getId());
        response.setRating(feedback.getRating());
        response.setCategory(feedback.getCategory());
        response.setAnonymous(feedback.getAnonymous());
        response.setComment(feedback.getComment());
        response.setUserId(feedback.getUser().getId());
        response.setUserName(feedback.getAnonymous() ? "Anonymous" : feedback.getUser().getName());
        response.setCreatedAt(feedback.getCreatedAt());
        return response;
    }

    private PageResponse<FeedbackResponse> toPageResponse(Page<Feedback> page) {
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
