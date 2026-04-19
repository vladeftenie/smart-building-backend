package com.smartbuilding.controller;

import com.smartbuilding.dto.request.FeedbackRequest;
import com.smartbuilding.dto.response.FeedbackResponse;
import com.smartbuilding.dto.response.PageResponse;
import com.smartbuilding.service.FeedbackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
@Tag(name = "Feedback", description = "User feedback endpoints")
public class FeedbackController {

    private final FeedbackService feedbackService;

    @PostMapping
    @Operation(summary = "Submit feedback")
    public ResponseEntity<FeedbackResponse> create(@Valid @RequestBody FeedbackRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(feedbackService.create(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get feedback by ID")
    public ResponseEntity<FeedbackResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(feedbackService.getById(id));
    }

    @GetMapping
    @Operation(summary = "Get all feedback (paginated)")
    public ResponseEntity<PageResponse<FeedbackResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(feedbackService.getAll(page, size));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete feedback (own or admin)")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        feedbackService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
