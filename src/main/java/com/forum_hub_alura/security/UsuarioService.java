package com.forum_hub_alura.security;

import com.forum_hub_alura.model.Usuario;
import com.forum_hub_alura.repository.UsuarioRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

@Service
public class UsuarioService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmail(email);
        if (usuario == null) {
            throw new UsernameNotFoundException("Usuário não encontrado com email: " + email);
        }

        // Retorna um User do Spring Security com username, password e authorities
        return new User(
                usuario.getEmail(),
                usuario.getSenha(),
                getAuthorities(usuario.getPapel())
        );
    }

    // Converte o papel do usuário para uma lista de authorities (pode ser extendido para múltiplos papéis)
    private Collection<? extends GrantedAuthority> getAuthorities(String papel) {
        return List.of(new SimpleGrantedAuthority(papel));
    }
}
