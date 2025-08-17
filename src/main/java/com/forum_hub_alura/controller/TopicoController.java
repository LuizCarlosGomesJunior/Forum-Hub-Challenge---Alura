package com.forum_hub_alura.controller;

import com.forum_hub_alura.dto.AtualizacaoTopicoDTO;
import com.forum_hub_alura.dto.DetalhesTopicoDTO;
import com.forum_hub_alura.model.Topico;
import com.forum_hub_alura.repository.TopicoRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/topicos")
public class TopicoController {

    private final TopicoRepository repository;

    public TopicoController(TopicoRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<DetalhesTopicoDTO> listar() {
        return repository.findAll()
                .stream()
                .map(DetalhesTopicoDTO::new)
                .toList();
    }

    @PostMapping
    public ResponseEntity<DetalhesTopicoDTO> criar(@RequestBody @Valid Topico topico, UriComponentsBuilder uriBuilder) {
        repository.save(topico);
        var uri = uriBuilder.path("/topicos/{id}").buildAndExpand(topico.getId()).toUri();
        return ResponseEntity.created(uri).body(new DetalhesTopicoDTO(topico));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Topico> atualizar(@PathVariable Long id,
                                            @RequestBody @Valid AtualizacaoTopicoDTO dados) {
        return repository.findById(id)
                .map(topico -> {
                    topico.setTitulo(dados.getTitulo());
                    topico.setMensagem(dados.getMensagem());
                    repository.save(topico);
                    return ResponseEntity.ok(topico);
                })
                .orElse(ResponseEntity.notFound().build());
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deletar(@PathVariable Long id) {
        return repository.findById(id)
                .map(topico -> {
                    repository.delete(topico);
                    return ResponseEntity.noContent().build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
