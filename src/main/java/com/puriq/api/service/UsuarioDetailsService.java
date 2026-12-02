
package com.puriq.api.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.puriq.api.entity.Usuario;
import com.puriq.api.repository.UsuarioRepository;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(
            UsuarioRepository usuarioRepository) {

        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String correo)
            throws UsernameNotFoundException {

        Usuario usuario = usuarioRepository
                .findByCorreo(correo)
                .orElseThrow(() ->
                    new UsernameNotFoundException(
                        "Usuario no encontrado"));

        if (!"ADMIN".equals(usuario.getRol())
                && !"CLIENTE".equals(usuario.getRol())) {

            throw new UsernameNotFoundException(
                    "Rol de usuario no valido");
        }

        return User.builder()
                .username(usuario.getCorreo())
                .password(usuario.getPasswordHash())
                .roles(usuario.getRol())
                .disabled(!Boolean.TRUE.equals(usuario.getEstado()))
                .build();
    }
}
