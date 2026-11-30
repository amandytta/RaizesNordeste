package br.com.raizesnordeste.raizesnordeste.service;

import br.com.raizesnordeste.raizesnordeste.entity.Usuario;
import br.com.raizesnordeste.raizesnordeste.repository.UsuarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// componente Spring responsável pelas operações de UsuarioDetails e pela aplicação das regras de negócio
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    // construtor utilizado para receber as dependências pelo Spring
    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    // delimita uma transação de consulta, sinalizada como somente leitura
    @Transactional(readOnly = true)
    // carrega o usuário pelo e-mail e adapta seus dados ao contrato UserDetails do Spring Security
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Usuário não encontrado"
                        )
                );

        // converte os perfis persistidos em autoridades com prefixo ROLE_
        List<SimpleGrantedAuthority> autoridades =
                usuario.getPerfis()
                        .stream()
                        .map(perfil -> new SimpleGrantedAuthority(
                                "ROLE_" + perfil.getNome()
                        ))
                        .toList();

        // monta o usuário de segurança com hash, autoridades e estado da conta
        return User.builder()
                .username(usuario.getEmail())
                .password(usuario.getSenhaHash())
                .disabled(!Boolean.TRUE.equals(usuario.getAtivo()))
                .authorities(autoridades)
                .build();
    }
}