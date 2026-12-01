package br.com.estudos.tarefas_api.repository;

import br.com.estudos.tarefas_api.entity.Prioridade;
import br.com.estudos.tarefas_api.entity.Tarefa;
import br.com.estudos.tarefas_api.entity.Usuario;
import jakarta.persistence.EntityManager;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.orm.jpa.EntityManagerFactoryInfo;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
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
    @Autowired
    private EntityManagerFactoryInfo entityManagerFactoryInfo;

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

    @Test
    void deveBuscarTarefasComUsuarios() {
        Usuario usuario = new Usuario(
                "João",
                "joao@email.com"
        );
        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        Tarefa tarefa1 = new Tarefa(
                "Estudar Java",
                true
        );
        Tarefa tarefa2 = new Tarefa(
                "Estudar Spring Boot",
                false
        );

        tarefa1.setUsuario(usuarioSalvo);
        tarefa2.setUsuario(usuarioSalvo);

        tarefaRepository.save(tarefa1);
        tarefaRepository.save(tarefa2);

        entityManager.flush();
        entityManager.clear();

        List<Tarefa> tarefaTest = tarefaRepository.buscarComUsuarios();

        assertEquals(
                2,
                tarefaTest.size()
        );
        assertTrue(entityManager
                .getEntityManagerFactory()
                .getPersistenceUnitUtil()
                .isLoaded(
                        tarefaTest.get(0),
                        "usuario")
        );
        assertTrue(entityManager
                .getEntityManagerFactory()
                .getPersistenceUnitUtil()
                .isLoaded(
                        tarefaTest.get(1),
                        "usuario")
        );
    }

    @Test
    void deveBuscarTarefasComEntityGraph() {
        Usuario usuario = new Usuario(
                "João",
                "joao@email.com"
        );
        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        Tarefa tarefa = new Tarefa(
                "Estudar Spring Boot",
                false
        );
        tarefa.setUsuario(usuarioSalvo);

        tarefaRepository.save(tarefa);

        entityManager.flush();
        entityManager.clear();

        List<Tarefa> tarefaTest = tarefaRepository.buscarComEntityGraph();

        assertEquals(
                1,
                tarefaTest.size()
        );
        assertTrue(
                entityManager
                        .getEntityManagerFactory()
                        .getPersistenceUnitUtil()
                        .isLoaded(
                                tarefaTest.getFirst(),
                                "usuario"
                        )
        );
        assertEquals(
                "João",
                tarefaTest
                        .getFirst()
                        .getUsuario()
                        .getNome()
        );

    }

    @Test
    void deveObservarCarregamentoLazy() {
        Usuario usuario1 = new Usuario(
                "João",
                "joao@email.com"
        );
        Usuario usuario2 = new Usuario(
                "Marcos",
                "marcos@email.com"
        );

        Usuario usuarioSalvo1 = usuarioRepository.save(usuario1);
        Usuario usuarioSalvo2 = usuarioRepository.save(usuario2);

        Tarefa tarefa1 = new Tarefa(
                "Estudar JPA",
                false
        );
        Tarefa tarefa2 = new Tarefa(
                "Estudar SpringBoot",
                false
        );

        tarefa1.setUsuario(usuarioSalvo1);
        tarefa2.setUsuario(usuarioSalvo2);

        tarefaRepository.save(tarefa1);
        tarefaRepository.save(tarefa2);

        entityManager.flush();
        entityManager.clear();

        SessionFactory sessionFactory = entityManager
                .getEntityManagerFactory()
                .unwrap(SessionFactory.class);

        Statistics statistics = sessionFactory.getStatistics();
        statistics.clear();

        List<Tarefa> tarefasTest = tarefaRepository.findAll();

        System.out.println(statistics.getPrepareStatementCount());

        assertEquals(
                1,
                statistics.getPrepareStatementCount()
        );

        assertEquals(
                2,
                tarefasTest.size()
        );
        assertFalse(
                entityManager
                        .getEntityManagerFactory()
                        .getPersistenceUnitUtil()
                        .isLoaded(
                                tarefasTest.getFirst(),
                                "usuario"
                        )
        );

        for (Tarefa t : tarefasTest) {
            System.out.println("Tarefa "
                    + t.getId()
                    + ": "
                    + t.getUsuario().getNome()
            );
        }

        System.out.println(statistics.getPrepareStatementCount());

        assertEquals(
                3,
                statistics.getPrepareStatementCount()
        );
    }

    @Test
    void deveEvitarConsultasAdicionaisComJoinFetch() {
        Usuario usuario1 = new Usuario(
                "João",
                "joao@email.com"
        );
        Usuario usuario2 = new Usuario(
                "Marcos",
                "marcos@email.com"
        );
        Usuario usuarioSalvo1 = usuarioRepository.save(usuario1);
        Usuario usuarioSalvo2 = usuarioRepository.save(usuario2);

        Tarefa tarefa1 = new Tarefa(
                "Estudar JPA",
                false
        );
        Tarefa tarefa2 = new Tarefa(
                "Estudar Mockito",
                true
        );

        tarefa1.setUsuario(usuarioSalvo1);
        tarefa2.setUsuario(usuarioSalvo2);

        tarefaRepository.save(tarefa1);
        tarefaRepository.save(tarefa2);

        entityManager.flush();
        entityManager.clear();

        SessionFactory sessionFactory = entityManager
                .getEntityManagerFactory()
                .unwrap(SessionFactory.class);

        Statistics statistics = sessionFactory.getStatistics();
        statistics.clear();

        List<Tarefa> tarefasTest = tarefaRepository.buscarComUsuarios();

        System.out.println("Número de select antes do for: " + statistics.getPrepareStatementCount());

        assertEquals(
                2,
                tarefasTest.size()
        );
        assertEquals(
                1,
                statistics.getPrepareStatementCount()
        );

        for (Tarefa t : tarefasTest) {
            System.out.println("Tarefa: " + t.getId() + " - Usuário: " + t.getUsuario().getNome());
        }

        System.out.println("Número de select após o for: " + statistics.getPrepareStatementCount());
        assertEquals(
                1,
                statistics.getPrepareStatementCount()
        );
    }

    @Test
    void deveEvitarConsultasAdicionaisComEntityGraph() {
        Usuario usuario1 = new Usuario(
                "João",
                "joao@email.com"
        );
        Usuario usuario2 = new Usuario(
                "José",
                "jose@email.com"
        );
        Usuario usuarioSalvo1 = usuarioRepository.save(usuario1);
        Usuario usuarioSalvo2 = usuarioRepository.save(usuario2);

        Tarefa tarefa1 = new Tarefa(
                "Estudar LEFT JOIN",
                true
        );
        Tarefa tarefa2 = new Tarefa(
                "Estudar EntityGraph",
                true
        );

        tarefa1.setUsuario(usuarioSalvo1);
        tarefa2.setUsuario(usuarioSalvo2);

        tarefaRepository.save(tarefa1);
        tarefaRepository.save(tarefa2);

        SessionFactory sessionFactory = entityManager
                .getEntityManagerFactory()
                .unwrap(SessionFactory.class);
        Statistics statistics = sessionFactory.getStatistics();
        statistics.clear();

        List<Tarefa> tarefasTest = tarefaRepository.buscarComEntityGraph();

        System.out.println("Número de select antes do for: " + statistics.getPrepareStatementCount());
        assertEquals(
                2,
                tarefasTest.size()
        );
        assertEquals(
                1,
                statistics.getPrepareStatementCount()
        );

        for(Tarefa t : tarefasTest) {
            System.out.println(
                    "Tarefa: " + t.getId() +
                    " - Usuário: " + t.getUsuario().getNome()
            );
        }

        System.out.println("Número de select após o for: " + statistics.getPrepareStatementCount());
        assertEquals(
                1,
                statistics.getPrepareStatementCount()
        );
    }

    @Test
    void deveSalvarTarefaComPrioridade() {
        Usuario usuario = new Usuario(
                "João",
                "joao@email.com"
        );

        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        Tarefa tarefa = new Tarefa(
                "Utilizando Enums..",
                true
        );

        tarefa.setUsuario(usuarioSalvo);
        tarefa.setPrioridade(Prioridade.ALTA);
        tarefaRepository.save(tarefa);

        entityManager.flush();
        entityManager.clear();

        Optional<Tarefa> tarefaOptional = tarefaRepository.findById(tarefa.getId());

        assertTrue(
                tarefaOptional.isPresent()
        );
        assertEquals(
                Prioridade.ALTA,
                tarefaOptional.get().getPrioridade()
        );
    }
}
