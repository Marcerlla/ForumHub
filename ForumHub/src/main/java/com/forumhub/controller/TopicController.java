package com.example.forumhub.controller;

import com.example.forumhub.domain.topic.Topic;
import com.example.forumhub.domain.topic.TopicRepository;
import com.example.forumhub.dto.TopicRequest;
import com.example.forumhub.dto.TopicResponse;
import com.example.forumhub.dto.TopicUpdateRequest;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Optional;

@RestController
@RequestMapping("/topicos")
public class TopicController {

    private final TopicRepository repository;

    public TopicController(TopicRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<?> criar(@RequestBody @Valid TopicRequest req) {
        if (repository.existsByTituloAndMensagem(req.titulo(), req.mensagem())) {
            return ResponseEntity.unprocessableEntity().body("Tópico duplicado (título + mensagem já existentes).");
        }
        Topic saved = repository.save(Topic.builder()
                .titulo(req.titulo())
                .mensagem(req.mensagem())
                .autor(req.autor())
                .curso(req.curso())
                .build());
        return ResponseEntity.created(URI.create("/topicos/" + saved.getId()))
                .body(TopicResponse.from(saved));
    }

    @GetMapping
    public ResponseEntity<Page<TopicResponse>> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "dataCriacao,asc") String sort,
            @RequestParam(required = false) String curso,
            @RequestParam(required = false) Integer ano
    ) {
        String[] sortParts = sort.split(",");
        Sort s = Sort.by(Sort.Direction.fromString(sortParts.length > 1 ? sortParts[1] : "asc"),
                sortParts[0]);
        Pageable pageable = PageRequest.of(page, size, s);

        Page<TopicResponse> result;
        if (curso != null && ano != null) {
            result = repository.findAllByCursoAndAno(curso, ano, pageable).map(TopicResponse::from);
        } else if (curso != null) {
            result = repository.findAllByCursoIgnoreCase(curso, pageable).map(TopicResponse::from);
        } else if (ano != null) {
            result = repository.findAllByAno(ano, pageable).map(TopicResponse::from);
        } else {
            result = repository.findAll(pageable).map(TopicResponse::from);
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> detalhar(@PathVariable Long id) {
        Optional<Topic> opt = repository.findById(id);
        return opt.<ResponseEntity<?>>map(topic -> ResponseEntity.ok(TopicResponse.from(topic)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody @Valid TopicUpdateRequest req) {
        Optional<Topic> opt = repository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();

        Topic t = opt.get();

        // Se o título + mensagem foram alterados, verifica duplicidade
        if ((!t.getTitulo().equals(req.titulo()) || !t.getMensagem().equals(req.mensagem()))
                && repository.existsByTituloAndMensagem(req.titulo(), req.mensagem())) {
            return ResponseEntity.unprocessableEntity().body("Tópico duplicado (título + mensagem já existentes).");
        }

        t.setTitulo(req.titulo());
        t.setMensagem(req.mensagem());
        t.setStatus(req.status());
        t.setAutor(req.autor());
        t.setCurso(req.curso());

        return ResponseEntity.ok(TopicResponse.from(t));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}