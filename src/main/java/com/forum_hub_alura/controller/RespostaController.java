package com.forum_hub_alura.controller;

import com.forum_hub_alura.model.Resposta;
import com.forum_hub_alura.repository.RespostaRepository;
import com.forum_hub_alura.repository.TopicoRepository;
import com.forum_hub_alura.repository.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/respostas")
public class RespostaController {

    private final RespostaRepository respostaRepository;
    private final TopicoRepository topicoRepository;
    private final UsuarioRepository usuarioRepository;

    public RespostaController(RespostaRepository respostaRepository,
                              TopicoRepository topicoRepository,
                              UsuarioRepository usuarioRepository) {
        this.respostaRepository = respostaRepository;
        this.topicoRepository = topicoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping
    public List<Resposta> listar() {
        return respostaRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> criar(@RequestBody @Valid Resposta resposta, UriComponentsBuilder uriBuilder) {
        // Verifica se Topico existe
        if (resposta.getTopico() == null || resposta.getTopico().getId() == null) {
            return ResponseEntity.badRequest().body("Topico não informado");
        }
        var topicoOpt = topicoRepository.findById(resposta.getTopico().getId());
        if (topicoOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Topico não encontrado");
        }

        // Verifica se Usuario existe
        if (resposta.getAutor() == null || resposta.getAutor().getId() == null) {
            return ResponseEntity.badRequest().body("Autor não informado");
        }
        var usuarioOpt = usuarioRepository.findById(resposta.getAutor().getId());
        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Autor não encontrado");
        }

        resposta.setTopico(topicoOpt.get());
        resposta.setAutor(usuarioOpt.get());

        respostaRepository.save(resposta);

        URI uri = uriBuilder.path("/respostas/{id}").buildAndExpand(resposta.getId()).toUri();
        return ResponseEntity.created(uri).body(resposta);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resposta> buscarPorId(@PathVariable Long id) {
        return respostaRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody @Valid Resposta dados) {
        return respostaRepository.findById(id)
                .map(existing -> {
                    existing.setMensagem(dados.getMensagem());

                    // Atualizar tópico se informado
                    if (dados.getTopico() != null && dados.getTopico().getId() != null) {
                        topicoRepository.findById(dados.getTopico().getId())
                                .ifPresent(existing::setTopico);
                    }

                    // Atualizar autor se informado
                    if (dados.getAutor() != null && dados.getAutor().getId() != null) {
                        usuarioRepository.findById(dados.getAutor().getId())
                                .ifPresent(existing::setAutor);
                    }

                    respostaRepository.save(existing);
                    return ResponseEntity.ok(existing);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deletar(@PathVariable Long id) {
        return respostaRepository.findById(id)
                .map(resposta -> {
                    respostaRepository.delete(resposta);
                    return ResponseEntity.noContent().build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
