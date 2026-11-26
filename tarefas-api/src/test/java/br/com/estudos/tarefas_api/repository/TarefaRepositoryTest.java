package br.com.estudos.tarefas_api.repository;
import br.com.estudos.tarefas_api.entity.Tarefa;
import br.com.estudos.tarefas_api.entity.Usuario;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
public class TarefaRepositoryTest {
    @Autowired
    private TarefaRepository tarefaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void deveSalvarEBuscarUsuario() {
        Usuario usuario = new Usuario(
                "João",
                "joao@email.com"
        );
        Usuario salvo = usuarioRepository.save(usuario);

        entityManager.flush();
        entityManager.clear();

        Optional<Usuario> usuarioOptional = usuarioRepository.findById(salvo.getId());

        assertTrue(
                usuarioOptional.isPresent()
        );
        assertEquals(
                "João",
                usuarioOptional.get().getNome()
        );
        assertEquals(
                "joao@email.com",
                usuarioOptional.get().getEmail()
        );
    }

    @Test
    void deveSalvarTarefaComUsuario() {
        Usuario usuario = new Usuario(
                "João",
                "joao@email.com"
        );
        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        Tarefa tarefa = new Tarefa(
                "Estudar relacionamentos JPA",
                false
        );

        tarefa.setUsuario(usuarioSalvo);
        tarefaRepository.save(tarefa);

        entityManager.flush();
        entityManager.clear();

        Optional<Tarefa> tarefaOptional = tarefaRepository.findById(tarefa.getId());

        assertTrue(
                tarefaOptional.isPresent()
        );
        assertEquals(
                "João",
                tarefaOptional.get().getUsuario().getNome()
        );
        assertEquals(
                usuario.getId(),
                tarefaOptional.get().getUsuario().getId()
        );
        assertEquals(
                "Estudar relacionamentos JPA",
                tarefaOptional.get().getDescricao()
        );
        assertFalse(
                tarefaOptional.get().isConcluida()
        );
    }
}
