package com.example.forumhub.dto;

import com.example.forumhub.domain.topic.Topic;
import com.example.forumhub.domain.topic.TopicStatus;

import java.time.LocalDateTime;

public record TopicResponse(
        Long id,
        String titulo,
        String mensagem,
        LocalDateTime dataCriacao,
        TopicStatus status,
        String autor,
        String curso
) {
    public static TopicResponse from(Topic t) {
        return new TopicResponse(t.getId(), t.getTitulo(), t.getMensagem(), t.getDataCriacao(), t.getStatus(), t.getAutor(), t.getCurso());
    }
}
