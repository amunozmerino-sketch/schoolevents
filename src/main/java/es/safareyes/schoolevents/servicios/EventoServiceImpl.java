package es.safareyes.schoolevents.servicios;

import es.safareyes.schoolevents.dto.request.*;
import es.safareyes.schoolevents.dto.response.*;
import es.safareyes.schoolevents.excepciones.RecursoNoEncontradoException;
import es.safareyes.schoolevents.excepciones.ReglaNegocioException;
import es.safareyes.schoolevents.excepciones.RelacionNoEncontradaException;
import es.safareyes.schoolevents.mappers.EventoMapper;
import es.safareyes.schoolevents.mappers.PublicacionMapper;
import es.safareyes.schoolevents.mappers.UsuarioMapper;
import es.safareyes.schoolevents.modelos.*;
import es.safareyes.schoolevents.modelos.enums.EstadoEvento;
import es.safareyes.schoolevents.repositorios.*;
import es.safareyes.schoolevents.specifications.EventoSpecs;
import es.safareyes.schoolevents.validaciones.EventoPublicado;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class EventoServiceImpl implements EventoService {
    private final EventoRepository eventoRepository;

    private final CursoRepository cursoRepository;
    private final CategoriaRepository categoriaRepository;
    private final UsuarioInscritoRepository usuarioInscritoRepository;
    private final LugarRepository lugarRepository;
    private final UsuarioRepository usuarioRepository;
    private final NotificacionRepository notificacionRepository;
    private final PublicacionRepository publicacionRepository;

    private final EventoMapper eventoMapper;
    private final Validator validator;
    private final UsuarioMapper usuarioMapper;
    private final PublicacionMapper publicacionMapper;

    private void comprobarEstado(Evento evento, EstadoEvento estadoEsperado) {
        if (evento.getEstado() == EstadoEvento.FINALIZADO
                || evento.getEstado() == EstadoEvento.CANCELADO) {
            throw new ReglaNegocioException("No se puede editar un evento finalizado o cancelado");
        }

        if (evento.getEstado() != estadoEsperado) {
            throw new ReglaNegocioException("El estado del evento no permite esta operación");
        }
    }

    private Evento buscarEvento(Integer id) {
        return eventoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado"));
    }

    private Lugar buscarLugar(Integer id) {
        return lugarRepository.findById(id)
                .orElseThrow(() -> new RelacionNoEncontradaException("Lugar no encontrado"));
    }

    private Categoria buscarCategoria(Integer id) {
        return categoriaRepository.findById(id).orElseThrow(() -> new RelacionNoEncontradaException("Categoría no encontrada"));
    }

    private List<Curso> buscarCursos(List<Integer> idCursos) {
        return idCursos
                .stream()
                .map(c -> cursoRepository.findById(c).orElseThrow(() -> new RelacionNoEncontradaException("Curso no encontrado")))
                .toList();
    }

    private Usuario buscarUsuario(Integer id) {
        return usuarioRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    private void validarFechas(LocalDateTime ini, LocalDateTime fin, LocalDateTime limite) {
        if (ini != null && fin != null && ini.isAfter(fin)) {
            throw new ReglaNegocioException("La fecha de inicio no puede ser posterior a la fecha fin");
        }
        if (ini != null && limite != null && limite.isAfter(ini)) {
            throw new ReglaNegocioException("La fecha de inicio no puede ser anterior a la fecha límite");
        }
        if (fin != null && limite != null && limite.isAfter(fin)) {
            throw new ReglaNegocioException("La fecha fin no puede ser anterior a la fecha límite");
        }
    }

    private void validarLugar(Lugar lugar, Integer aforo, LocalDateTime ini, LocalDateTime fin, Integer idEvento) {
        if (lugar == null) return;

        if (aforo != null && aforo > lugar.getAforoMax()) {
            throw new ReglaNegocioException("El aforo máximo del evento no puede ser mayor que el del lugar");
        }

        if (ini == null || fin == null) return;

        if (eventoRepository.existeSolapamiento(lugar, fin, ini, idEvento)) {
            throw new ReglaNegocioException("No pueden solapar las fechas de dos eventos en el mismo lugar");
        }
    }

    private void actualizarRequisitos(Evento evento, List<EditarRequisitoRequest> recibidos) {
        if (recibidos == null) recibidos = List.of();

        Map<Integer, Requisito> existentes = evento.getRequisitos()
                .stream()
                .collect(Collectors.toMap(Requisito::getId, Function.identity()));

        Set<Integer> idsRecibidos = recibidos
                .stream()
                .map(EditarRequisitoRequest::id)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        evento.getRequisitos().removeIf(r -> !idsRecibidos.contains(r.getId()));

        for (EditarRequisitoRequest dto : recibidos) {
            if (dto.id() == null) {
                evento.getRequisitos().add(Requisito.builder()
                        .descripcion(dto.descripcion())
                        .evento(evento)
                        .build());
            } else {
                Requisito requisito = existentes.get(dto.id());

                if (requisito == null) {
                    throw new RelacionNoEncontradaException("Requisito no encontrado");
                }

                requisito.setDescripcion(dto.descripcion());
            }
        }
    }

    private void guardarNotificacion(Evento evento, String mensaje) {
        Notificacion notificacion = Notificacion.builder()
                .fechaHora(LocalDateTime.now())
                .mensaje(mensaje)
                .leida(false)
                .evento(evento)
                .build();

        Notificacion guardada = notificacionRepository.save(notificacion);

        notificarUsuarios(guardada, evento.getId());
    }

    private void notificarUsuarios(Notificacion notificacion, Integer idEvento) {
        Set<Usuario> destinatarios = new HashSet<>(usuarioInscritoRepository.buscarUsuariosInscritos(idEvento));

        destinatarios.addAll(usuarioRepository.buscarInteresados(idEvento));

        destinatarios.forEach(usuario -> usuario.getNotificaciones().add(notificacion));
    }

    private void notificarCambioLugar(Evento evento, Lugar lugarNuevo) {
        if (evento.getLugar().getId().equals(lugarNuevo.getId())) return;

        guardarNotificacion(evento, String.format("El lugar de '%s' ha cambiado de %s a %s",
                evento.getTitulo(), evento.getLugar().getNombre(), lugarNuevo.getNombre()));
    }

    private void notificarCambioHorario(Evento evento, LocalDateTime ini, LocalDateTime fin) {
        LocalDateTime iniAntes = evento.getFechaHoraIni();
        LocalDateTime finAntes = evento.getFechaHoraFin();

        boolean cambiaFecha = !iniAntes.toLocalDate().equals(ini.toLocalDate());
        boolean cambiaHora = !iniAntes.toLocalTime().equals(ini.toLocalTime())
                || !finAntes.toLocalTime().equals(fin.toLocalTime());

        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter h = DateTimeFormatter.ofPattern("HH:mm");

        String fechaAntes = iniAntes.format(f);
        String fechaNueva = ini.format(f);
        String horaAntes = iniAntes.format(h) + "-" + finAntes.format(h);
        String horaNueva = ini.format(h) + "-" + fin.format(h);

        if (cambiaFecha && cambiaHora) {
            guardarNotificacion(evento, String.format(
                    "La fecha y la hora de '%s' han cambiado del %s (%s) al %s (%s)",
                    evento.getTitulo(), fechaAntes, horaAntes, fechaNueva, horaNueva));
        } else if (cambiaFecha) {
            guardarNotificacion(evento, String.format("La fecha de '%s' ha cambiado del %s al %s",
                    evento.getTitulo(), fechaAntes, fechaNueva));
        } else if (cambiaHora) {
            guardarNotificacion(evento, String.format("La hora de '%s' ha cambiado de %s a %s",
                    evento.getTitulo(), horaAntes, horaNueva));
        }
    }

    private void ponerInscritos(List<EventoResumenResponse> eventosResumidos) {
        eventosResumidos.forEach(e -> e.setEnEspera(usuarioInscritoRepository.countUsuarioInscritoByEnEsperaAndEvento_Id(true, e.getId())));
        eventosResumidos.forEach(e -> e.setAforoActual(usuarioInscritoRepository.countUsuarioInscritoByEnEsperaAndEvento_Id(false, e.getId())));
    }

    @Override
    public Page<EventoResumenResponse> consultarEventosConFiltros(String titulo, Integer categoria, List<Integer> cursos, String fechaIni, String fechaFin, Pageable pageable) {
        LocalDateTime ini = eventoMapper.completarFechas(fechaIni != null && !fechaIni.isBlank() ? LocalDate.parse(fechaIni) : null, LocalTime.MIN);
        LocalDateTime fin = eventoMapper.completarFechas(fechaFin != null && !fechaFin.isBlank() ? LocalDate.parse(fechaFin) : null, LocalTime.MAX);

        Specification<Evento> spec = Specification.allOf(
                EventoSpecs.estaPublicado(),
                EventoSpecs.tituloContiene(titulo),
                EventoSpecs.categoriaEquals(categoria),
                EventoSpecs.cursosIn(cursos),
                EventoSpecs.entreFechaHoraIniYFechaHoraFin(ini, fin)
        );

        Page<EventoResumenResponse> pagina = eventoRepository.findAll(spec, pageable)
                .map(eventoMapper::aResumen);

        ponerInscritos(pagina.getContent());

        return pagina;
    }

    @Override
    public EventoDetalleResponse consultarDetallesEvento(Integer id) {
        Evento evento = buscarEvento(id);

        if (evento.getEstado() != EstadoEvento.PUBLICADO) {
            throw new ReglaNegocioException("Solo se pueden mostrar eventos publicados");
        }

        EventoDetalleResponse eventoDetalle = eventoMapper.aDetalle(evento);

        eventoDetalle.setAforoActual(usuarioInscritoRepository.countUsuarioInscritoByEnEsperaAndEvento_Id(false, eventoDetalle.getId()));
        eventoDetalle.setEnEspera(usuarioInscritoRepository.countUsuarioInscritoByEnEsperaAndEvento_Id(true, eventoDetalle.getId()));

        return eventoDetalle;
    }

    @Override
    public List<EventoCalendarioResponse> consultarEventosDelMesPorDia(Integer mes, Integer ano) {
        return eventoMapper.aListaCalendario(eventoRepository.eventosDelMesPorDia(mes, ano));
    }

    @Override
    public List<EventoResumenResponse> consultarListaEventosporCategoria(Integer idCategoria) {
        List<EventoResumenResponse> eventosResumidos = eventoMapper.aListaResumen(
                eventoRepository.findAllByCategoria_IdOrderByFechaHoraIniDesc(idCategoria)
                        .stream()
                        .filter(evento -> evento.getEstado() == EstadoEvento.PUBLICADO)
                        .toList()
        );

        ponerInscritos(eventosResumidos);

        return eventosResumidos;
    }

    @Override
    public List<EventoResumenResponse> consultarEventosProximos() {
        List<EventoResumenResponse> eventosResumidos = eventoMapper.aListaResumen(
                eventoRepository.findAllByOrderByFechaHoraIniDesc()
                        .stream()
                        .filter(evento -> evento.getEstado() == EstadoEvento.PUBLICADO)
                        .toList()
        );

        ponerInscritos(eventosResumidos);

        return eventosResumidos;
    }

    @Transactional
    @Override
    public EventoResponse crearEvento(EventoBorradorRequest dto) {
        LocalDateTime ini = eventoMapper.completarFechas(dto.fechaIni(), dto.horaIni());
        LocalDateTime fin = eventoMapper.completarFechas(dto.fechaIni(), dto.horaFin());
        LocalDateTime limite = eventoMapper.completarFechas(dto.fechaLimite(), LocalTime.MIN);

        validarFechas(ini, fin, limite);

        Lugar lugar = dto.idLugar() != null ? buscarLugar(dto.idLugar()) : null;

        if (lugar != null && dto.aforoMax() != null && dto.aforoMax() > lugar.getAforoMax()) {
            throw new ReglaNegocioException("El aforo máximo del evento no puede ser mayor que el del lugar");
        }

        Categoria categoria = dto.idCategoria() != null ? buscarCategoria(dto.idCategoria()) : null;

        List<Curso> cursos = dto.idCursos() != null ? buscarCursos(dto.idCursos()) : null;

        Evento nuevoEvento = eventoMapper.aEntidad(dto);

        List<Requisito> requisitos = new ArrayList<>();

        if (dto.requisitos() != null) {
            requisitos = dto.requisitos()
                    .stream()
                    .map(d -> Requisito.builder().descripcion(d).evento(nuevoEvento).build())
                    .toList();
        }

        nuevoEvento.setLugar(lugar);
        nuevoEvento.setCategoria(categoria);
        nuevoEvento.setCursos(cursos);
        nuevoEvento.setRequisitos(requisitos);
        nuevoEvento.setUsuarioAutor(buscarUsuario(dto.idUsuarioAutor()));
        nuevoEvento.setEstado(EstadoEvento.EN_BORRADOR);
        eventoRepository.save(nuevoEvento);
        return eventoMapper.aResponse(nuevoEvento);
    }

    @Transactional
    @Override
    public EventoEstadoResponse cambiarEstado(Integer id, EventoEstadoRequest dto) {
        Evento evento = buscarEvento(id);

        try {
            switch (EstadoEvento.valueOf(dto.estado().strip())) {
                case PUBLICADO -> {
                    if (evento.getEstado() == EstadoEvento.PUBLICADO) {
                        throw new ReglaNegocioException("El evento ya está publicado");
                    }

                    Set<ConstraintViolation<Evento>> errores =
                            validator.validate(evento, EventoPublicado.class);

                    if (!errores.isEmpty()) {
                        throw new ConstraintViolationException(errores);
                    }

                    evento.setEstado(EstadoEvento.PUBLICADO);
                    eventoRepository.save(evento);
                }

                case CANCELADO -> {
                    if (evento.getEstado() != EstadoEvento.CANCELADO) {
                        throw new ReglaNegocioException("El evento ya está cancelado");
                    }

                    evento.setEstado(EstadoEvento.CANCELADO);
                    eventoRepository.save(evento);
                }

                default -> throw new ReglaNegocioException("No se puede finalizar ni poner en borrador manualmente");
            }

            return eventoMapper.aEstadoResponse(evento);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("El valor del estado no es válido");
        }
    }

    @Transactional
    @Override
    public void eliminarEvento(Integer id) {
        Evento evento = buscarEvento(id);

        if (evento.getEstado() != EstadoEvento.CANCELADO && evento.getEstado() != EstadoEvento.EN_BORRADOR) {
            throw new ReglaNegocioException("No se puede eliminar un evento publicado o finalizado");
        }

        eventoRepository.delete(evento);
    }

    @Transactional
    @Override
    public EventoResponse editarBorrador(Integer id, EditarEventoRequest dto) {
        Evento evento = buscarEvento(id);
        comprobarEstado(evento, EstadoEvento.EN_BORRADOR);

        Lugar lugar = dto.idLugar() != null ? buscarLugar(dto.idLugar()) : null;

        Categoria categoria = dto.idCategoria() != null ? buscarCategoria(dto.idCategoria()) : null;

        List<Curso> cursos = dto.idCursos() != null ? buscarCursos(dto.idCursos()) : null;

        LocalDateTime ini = eventoMapper.completarFechas(dto.fechaIni(), dto.horaIni());
        LocalDateTime fin = eventoMapper.completarFechas(dto.fechaIni(), dto.horaFin());
        LocalDateTime limite = eventoMapper.completarFechas(dto.fechaLimite(), LocalTime.MIN);

        validarFechas(ini, fin, limite);
        validarLugar(lugar, dto.aforoMax(), ini, fin, id);

        eventoMapper.actualizarEvento(dto, evento);
        evento.setLugar(lugar);
        evento.setCursos(cursos);
        evento.setCategoria(categoria);
        actualizarRequisitos(evento, dto.requisitos());

        eventoRepository.flush();
        return eventoMapper.aResponse(evento);
    }

    @Transactional
    @Override
    public EventoResponse editarPublicado(Integer id, EditarEventoPublicadoRequest dto) {
        Evento evento = buscarEvento(id);
        comprobarEstado(evento, EstadoEvento.PUBLICADO);

        Lugar lugarNuevo = buscarLugar(dto.idLugar());
        LocalDateTime ini = LocalDateTime.of(dto.fechaIni(), dto.horaIni());
        LocalDateTime fin = LocalDateTime.of(dto.fechaIni(), dto.horaFin());
        LocalDateTime limite = LocalDateTime.of(dto.fechaLimite(), LocalTime.MIN);

        validarFechas(ini, fin, limite);
        validarLugar(lugarNuevo, dto.aforoMax(), ini, fin, id);

        notificarCambioLugar(evento, lugarNuevo);
        notificarCambioHorario(evento, ini, fin);

        evento.setLugar(lugarNuevo);
        evento.setFechaHoraIni(ini);
        evento.setFechaHoraFin(fin);
        evento.setFechaHoraLimite(limite);
        evento.setAforoMax(dto.aforoMax());

        return eventoMapper.aResponse(evento);
    }

    @Transactional
    public void inscribirse(Integer idUsuario, Integer idEvento) {
        Evento evento = buscarEvento(idEvento);

        Usuario usuario = buscarUsuario(idUsuario);

        if (usuarioInscritoRepository.existsByUsuario_IdAndEvento_Id(idUsuario, idEvento)) {
            throw new ReglaNegocioException("Ya estás inscrito en el evento");
        }

        if (evento.getEstado() != EstadoEvento.PUBLICADO){
            throw new ReglaNegocioException("Solo puedes inscribirte en eventos publicados");
        }

        Integer inscritos = usuarioInscritoRepository.countUsuarioInscritoByEnEsperaAndEvento_Id(false, idEvento);

        if (inscritos < evento.getAforoMax()) {
            usuarioInscritoRepository.save(
                    UsuarioInscrito.builder()
                            .evento(evento)
                            .usuario(usuario)
                            .fechaHora(LocalDateTime.now())
                            .enEspera(false)
                            .build()
            );
        } else {
            usuarioInscritoRepository.save(
                    UsuarioInscrito.builder()
                            .evento(evento)
                            .usuario(usuario)
                            .fechaHora(LocalDateTime.now())
                            .enEspera(true)
                            .build()
            );
        }
    }

    @Transactional
    public void seguir(Integer idUsuario, Integer idEvento) {
        Evento evento = buscarEvento(idEvento);

        Usuario usuario = buscarUsuario(idUsuario);

        if (usuario.getEventosInteresados().contains(evento)) {
            throw new ReglaNegocioException("Ya estás siguiendo el evento");
        }

        if (evento.getEstado() != EstadoEvento.PUBLICADO){
            throw new ReglaNegocioException("Solo puedes seguir eventos publicados");
        }

        usuario.getEventosInteresados().add(evento);
    }

    @Transactional
    public void borrarInscripcion(Integer idEvento, Integer idInscripcion) {
        Evento evento = buscarEvento(idEvento);

        if (!usuarioInscritoRepository.existsById(idInscripcion)) {
            throw new RecursoNoEncontradoException("Inscripción no encontrada");
        }

        usuarioInscritoRepository.deleteById(idInscripcion);

        List<UsuarioInscrito> enEspera = usuarioInscritoRepository.findAllByEvento_IdAndEnEsperaOrderByFechaHoraDesc(idEvento, true);

        if (enEspera != null && !enEspera.isEmpty()) {
            enEspera.getFirst().setEnEspera(false);

            guardarNotificacion(evento, String.format("¡Plaza obtenida para '%s'!", evento.getTitulo()));
        }
    }

    public Page<UsuarioResumenResponse> inscripciones(Integer idEvento, Boolean enEspera, Pageable pageable) {
        if (!eventoRepository.existsById(idEvento)) {
            throw new RecursoNoEncontradoException("Evento no encontrado");
        }

        return usuarioInscritoRepository.findAllByEvento_IdAndEnEspera(idEvento, enEspera, pageable)
                .map(UsuarioInscrito::getUsuario)
                .map(usuarioMapper::aResumen);
    }

    @Transactional
    public void pasarLista(Integer idEvento) {
        if (!eventoRepository.existsById(idEvento)) {
            throw new RecursoNoEncontradoException("Evento no encontrado");
        }

        usuarioInscritoRepository.buscarUsuariosConPlaza(idEvento);
    }

    @Transactional
    public void publicarResultados(Integer idEvento, PublicarResultadoRequest dto) {
        Evento evento = eventoRepository.findById(idEvento)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado"));

        Usuario usuario = usuarioRepository.findById(dto.idUsuario())
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        if (evento.getEstado() != EstadoEvento.FINALIZADO) {
            throw new ReglaNegocioException("Solo se puede publicar resultados en eventos finalizados");
        }

        boolean sinTexto = dto.texto() == null || dto.texto().isBlank();
        boolean sinFotos = dto.fotos() == null || dto.fotos().isEmpty();

        if (sinTexto && sinFotos) {
            throw new ReglaNegocioException("La publicación tiene que tener texto o fotos");
        }

        Publicacion publicacion = Publicacion.builder()
                .texto(dto.texto())
                .fechaHora(LocalDateTime.now())
                .evento(evento)
                .usuario(usuario)
                .build();

        List<FotoPublicacion> fotos =
                dto.fotos() == null
                        ? null
                        : dto.fotos()
                        .stream()
                        .map(f -> FotoPublicacion.builder().enlace(f).publicacion(publicacion).build())
                        .toList();

        publicacion.setFotos(fotos);

        publicacionRepository.save(publicacion);
    }

    public List<PublicacionConFotosResponse> publicacionesConFotos(Integer idEvento) {
        return publicacionMapper.aListaGaleria(publicacionRepository.buscarPublicacionesPorEvento(idEvento));
    }
}