package com.forum_hub_alura.controller;

import com.forum_hub_alura.model.Usuario;
import com.forum_hub_alura.repository.UsuarioRepository;
import com.forum_hub_alura.security.JwtService;
import com.forum_hub_alura.security.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authManager;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UsuarioService usuarioService;  // injetado aqui

    public AuthController(AuthenticationManager authManager,
                          UsuarioRepository usuarioRepository,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService,
                          UsuarioService usuarioService) {  // recebe no construtor
        this.authManager = authManager;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.usuarioService = usuarioService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginData) {
        try {
            String email = loginData.get("email");
            String senha = loginData.get("senha");

            authManager.authenticate(new UsernamePasswordAuthenticationToken(email, senha));

            UserDetails userDetails = usuarioService.loadUserByUsername(email);  // pega UserDetails
            String token = jwtService.gerarToken(userDetails);                   // gera token com UserDetails

            var usuario = usuarioRepository.findByEmail(email);

            return ResponseEntity.ok(Map.of("token", token, "nome", usuario.getNome()));
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Credenciais inválidas");
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> registrar(@RequestBody @Valid Usuario usuario) {
        if (usuarioRepository.findByEmail(usuario.getEmail()) != null) {
            return ResponseEntity.badRequest().body("Email já cadastrado");
        }
        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        usuario.setPapel("ROLE_USER"); // papel padrão
        usuarioRepository.save(usuario);
        return ResponseEntity.ok("Usuário registrado com sucesso");
    }
}
