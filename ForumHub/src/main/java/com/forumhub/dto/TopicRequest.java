package com.example.forumhub.dto;

import jakarta.validation.constraints.NotBlank;

public record TopicRequest(
        @NotBlank String titulo,
        @NotBlank String mensagem,
        @NotBlank String autor,
        @NotBlank String curso
) {}