package es.safareyes.schoolevents.repositorios;

import es.safareyes.schoolevents.dto.response.ParticipacionDto;
import es.safareyes.schoolevents.modelos.Evento;
import es.safareyes.schoolevents.modelos.Usuario;
import es.safareyes.schoolevents.modelos.UsuarioInscrito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UsuarioInscritoRepository extends JpaRepository<UsuarioInscrito, Integer> {
    @Query("""
    SELECT e
    FROM UsuarioInscrito ui JOIN FETCH ui.evento e
    WHERE ui.usuario.id = :idUsuario
    """)
    List<Evento> buscarEventosInscritos(@Param("idUsuario") Integer idUsuario);

    @Query("""
    SELECT u
    FROM UsuarioInscrito ui JOIN FETCH ui.usuario u
    WHERE ui.evento.id = :idEvento
    """)
    List<Usuario> buscarUsuariosInscritos(@Param("idEvento") Integer idEvento);

    @Query("""
    SELECT u
    FROM UsuarioInscrito ui JOIN FETCH ui.usuario u
    WHERE ui.evento.id = :idEvento AND ui.enEspera = false
    """)
    List<Usuario> buscarUsuariosConPlaza(@Param("idEvento") Integer idEvento);

    @EntityGraph(attributePaths = "evento")
    List<UsuarioInscrito> findAllByEvento_IdAndEnEsperaOrderByFechaHoraDesc(Integer idEvento, Boolean enEspera);

    @EntityGraph(attributePaths = "usuario")
    Page<UsuarioInscrito> findAllByEvento_IdAndEnEspera(Integer idEvento, Boolean enEspera, Pageable pageable);

    @Query(value = """
    SELECT c.nombre as categoria, cu.nombre as curso, count(uie.id_usuario)
    FROM usuario_inscrito_evento uie
        JOIN evento e ON e.id = uie.id_evento
        JOIN usuario u ON u.id = uie.id_usuario
        JOIN categoria c ON e.id_categoria = c.id
        JOIN curso cu ON u.id_curso = cu.id
    WHERE uie.fecha_hora BETWEEN :desde AND :hasta
    GROUP BY categoria, curso
    ORDER BY categoria;
    """, nativeQuery = true)
    List<ParticipacionDto> informeParticipacion(@Param("desde")LocalDateTime desde,
                                                @Param("hasta") LocalDateTime hasta);

    Integer countUsuarioInscritoByEnEsperaAndEvento_Id(Boolean enEspera, Integer idEvento);

    boolean existsByUsuario_IdAndEvento_Id(Integer idUsuario, Integer idEvento);
}