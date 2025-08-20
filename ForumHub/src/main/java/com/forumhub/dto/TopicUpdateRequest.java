package com.example.forumhub.dto;

import com.example.forumhub.domain.topic.TopicStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TopicUpdateRequest(
        @NotBlank String titulo,
        @NotBlank String mensagem,
        @NotNull TopicStatus status,
        @NotBlank String autor,
        @NotBlank String curso
) {}
