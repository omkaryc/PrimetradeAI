package com.primetrade.api.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public class NoteDtos {
    public record NoteRequest(@NotBlank @Size(max = 120) String title, @NotBlank @Size(max = 1000) String content) {}
    public record NoteResponse(Long id, String title, String content, LocalDateTime createdAt, LocalDateTime updatedAt, String ownerEmail) {}
}
