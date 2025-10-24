package com.projetopoow.service;

import com.projetopoow.model.usuario.CriarUsuarioRequest;
import com.projetopoow.model.usuario.Usuario;
import com.projetopoow.model.usuario.UsuarioRepository;
import com.projetopoow.model.usuario.UsuarioResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.projetopoow.exception.EmailJaCadastradoException;
import com.projetopoow.exception.RecursoNaoEncontradoException;

@Service
@RequiredArgsConstructor 
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public Usuario registrarUsuario(CriarUsuarioRequest request) {
        
        if (usuarioRepository.findByEmail(request.email()).isPresent()) {
            throw new EmailJaCadastradoException("E-mail já está em uso.");
        }
        Usuario novoUsuario = new Usuario();
        novoUsuario.setNome(request.nome());
        novoUsuario.setEmail(request.email());
        novoUsuario.setSenha(passwordEncoder.encode(request.senha()));
        novoUsuario.setTipo(request.tipo());
        return usuarioRepository.save(novoUsuario);
    }

    
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO getMeuPerfil(Long id) {
        Usuario usuario = buscarPorId(id);
        return new UsuarioResponseDTO(
                usuario.getIdUsuario(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getTipo(),
                usuario.getDataCriacao()
        );
    }

}
