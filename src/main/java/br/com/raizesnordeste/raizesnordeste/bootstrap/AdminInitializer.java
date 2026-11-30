package br.com.raizesnordeste.raizesnordeste.bootstrap;

import br.com.raizesnordeste.raizesnordeste.entity.Perfil;
import br.com.raizesnordeste.raizesnordeste.entity.Usuario;
import br.com.raizesnordeste.raizesnordeste.repository.PerfilRepository;
import br.com.raizesnordeste.raizesnordeste.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// registra o inicializador como componente Spring; a propriedade abaixo controla sua ativação
@Component
@ConditionalOnProperty(
        name = "app.bootstrap.admin.enabled",
        havingValue = "true"
)
public class AdminInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;

    // obtém o nome do administrador da configuração externa
    @Value("${app.bootstrap.admin.nome}")
    private String nome;

    // obtém o e-mail do administrador da configuração externa
    @Value("${app.bootstrap.admin.email}")
    private String email;

    // obtém a senha inicial da configuração externa, sem fixá-la no código
    @Value("${app.bootstrap.admin.senha}")
    private String senha;

    // construtor utilizado para receber as dependências pelo Spring
    public AdminInitializer(
            UsuarioRepository usuarioRepository,
            PerfilRepository perfilRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.perfilRepository = perfilRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    // delimita a transação; falhas não verificadas provocam rollback por padrão
    @Transactional
    // executa a inicialização do administrador quando habilitada
    public void run(String... args) {

        // verifica duplicidade antes de criar o registro
        if (usuarioRepository.existsByEmail(email)) {
            System.out.println(
                    "Bootstrap ADMIN: usuário já existe. Nenhuma alteração realizada."
            );
            return;
        }

        // recupera o perfil administrativo previamente inserido pelas migrations
        Perfil perfilAdmin = perfilRepository.findByNome("ADMIN")
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Perfil ADMIN não encontrado no banco."
                        )
                );

        // instancia a entidade que receberá os dados do cadastro
        Usuario usuario = new Usuario();

        usuario.setNome(nome);
        usuario.setEmail(email);
        // aplica o codificador de senha antes de armazenar a credencial
        usuario.setSenhaHash(passwordEncoder.encode(senha));
        usuario.setAtivo(true);
        usuario.getPerfis().add(perfilAdmin);

        usuarioRepository.save(usuario);

        System.out.println(
                "Bootstrap ADMIN: usuário criado com sucesso."
        );
    }
}