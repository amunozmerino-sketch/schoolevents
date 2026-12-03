package es.safareyes.schoolevents.servicios;

import es.safareyes.schoolevents.dto.request.RegistroRequest;
import es.safareyes.schoolevents.dto.response.EventoCalendarioResponse;
import es.safareyes.schoolevents.dto.response.UsuarioResponse;
import es.safareyes.schoolevents.excepciones.ConflictoException;
import es.safareyes.schoolevents.excepciones.RecursoNoEncontradoException;
import es.safareyes.schoolevents.mappers.EventoMapper;
import es.safareyes.schoolevents.mappers.UsuarioMapper;
import es.safareyes.schoolevents.modelos.Usuario;
import es.safareyes.schoolevents.modelos.enums.RolUsuario;
import es.safareyes.schoolevents.repositorios.UsuarioInscritoRepository;
import es.safareyes.schoolevents.repositorios.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class UsuarioServiceImpl {
    private final PasswordEncoder passwordEncoder;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioInscritoRepository usuarioInscritoRepository;
    private final EventoMapper eventoMapper;
    private final UsuarioMapper usuarioMapper;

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

    public UsuarioResponse registrar(RegistroRequest peticion) {
        if (usuarioRepository.existsByEmailIgnoreCase(peticion.email())) {
            throw new ConflictoException("Ya hay una cuenta con el email " + peticion.email());
        }

        Usuario usuario = Usuario.builder()
                .email(peticion.email())
                .contrasena(passwordEncoder.encode(peticion.contrasena()))
                .nombre(peticion.nombre())
                .rol(RolUsuario.ESTUDIANTE)
                .activo(true)
                .build();

        return usuarioMapper.aRegistroResponse(usuarioRepository.save(usuario));
    }
}