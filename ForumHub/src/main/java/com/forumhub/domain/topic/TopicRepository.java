package com.example.forumhub.domain.topic;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;

public interface TopicRepository extends JpaRepository<Topic, Long> {
    boolean existsByTituloAndMensagem(String titulo, String mensagem);

    Page<Topic> findAllByCursoIgnoreCase(String curso, Pageable pageable);

    @Query("select t from Topic t where year(t.dataCriacao) = :ano")
    Page<Topic> findAllByAno(int ano, Pageable pageable);

    @Query("select t from Topic t where lower(t.curso) = lower(:curso) and year(t.dataCriacao) = :ano")
    Page<Topic> findAllByCursoAndAno(String curso, int ano, Pageable pageable);
}
