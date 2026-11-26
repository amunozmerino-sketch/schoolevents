package es.safareyes.schoolevents.servicios;

import es.safareyes.schoolevents.dto.response.ParticipacionDto;
import es.safareyes.schoolevents.repositorios.UsuarioInscritoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class InformeServiceImpl {
    private final UsuarioInscritoRepository usuarioInscritoRepository;

    public List<ParticipacionDto> informeParticipacion(LocalDateTime desde, LocalDateTime hasta) {
        return usuarioInscritoRepository.informeParticipacion(desde, hasta);
    }
}