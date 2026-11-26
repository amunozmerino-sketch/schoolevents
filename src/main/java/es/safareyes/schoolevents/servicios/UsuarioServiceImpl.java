package es.safareyes.schoolevents.servicios;

import es.safareyes.schoolevents.dto.response.EventoCalendarioResponse;
import es.safareyes.schoolevents.excepciones.RecursoNoEncontradoException;
import es.safareyes.schoolevents.excepciones.ReglaNegocioException;
import es.safareyes.schoolevents.mappers.EventoMapper;
import es.safareyes.schoolevents.modelos.Evento;
import es.safareyes.schoolevents.modelos.Notificacion;
import es.safareyes.schoolevents.modelos.Usuario;
import es.safareyes.schoolevents.modelos.UsuarioInscrito;
import es.safareyes.schoolevents.modelos.enums.EstadoEvento;
import es.safareyes.schoolevents.repositorios.EventoRepository;
import es.safareyes.schoolevents.repositorios.NotificacionRepository;
import es.safareyes.schoolevents.repositorios.UsuarioInscritoRepository;
import es.safareyes.schoolevents.repositorios.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class UsuarioServiceImpl {
    private final UsuarioRepository usuarioRepository;
    private final EventoRepository eventoRepository;
    private final UsuarioInscritoRepository usuarioInscritoRepository;
    private final NotificacionRepository notificacionRepository;
    private final EventoMapper eventoMapper;

    public List<EventoCalendarioResponse> consultarAgendaInscritos(Integer id) {
        if (!usuarioRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Usuario no encontrado");
        }

        return eventoMapper.aListaAgenda(usuarioInscritoRepository.buscarEventosInscritos(id));
    }

    public List<EventoCalendarioResponse> consultarAgendaSeguidos(Integer id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        return eventoMapper.aListaAgenda(usuario.getEventosInteresados());
    }
}