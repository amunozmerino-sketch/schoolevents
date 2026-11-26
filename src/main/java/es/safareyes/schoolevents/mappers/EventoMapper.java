package es.safareyes.schoolevents.mappers;

import es.safareyes.schoolevents.dto.request.EditarEventoRequest;
import es.safareyes.schoolevents.dto.request.EventoBorradorRequest;
import es.safareyes.schoolevents.dto.response.*;
import es.safareyes.schoolevents.modelos.Evento;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Mapper(componentModel = "spring",
        imports = LocalTime.class,
        uses = { CategoriaMapper.class, CursoMapper.class, RequisitoMapper.class })
public interface EventoMapper {
    String FORMATO_FECHA = "dd/MM/yyyy";
    String FORMATO_HORA = "HH:mm";

    @Mapping(target = "fechaIni", source = "fechaHoraIni", dateFormat = FORMATO_FECHA)
    @Mapping(target = "fechaLimite", source = "fechaHoraLimite", dateFormat = FORMATO_FECHA)
    @Mapping(target = "horaIni", source = "fechaHoraIni", dateFormat = FORMATO_HORA)
    @Mapping(target = "horaFin", source = "fechaHoraFin", dateFormat = FORMATO_HORA)
    @Mapping(target = "lugar", source = "lugar.nombre")
    @Mapping(target = "categoria", source = "categoria.nombre")
    EventoResponse aResponse(Evento evento);

    EventoEstadoResponse aEstadoResponse(Evento evento);

    @Mapping(target = "fechaIni", source = "fechaHoraIni", dateFormat = FORMATO_FECHA)
    @Mapping(target = "fechaLimite", source = "fechaHoraLimite", dateFormat = FORMATO_FECHA)
    @Mapping(target = "horaIni", source = "fechaHoraIni", dateFormat = FORMATO_HORA)
    @Mapping(target = "horaFin", source = "fechaHoraFin", dateFormat = FORMATO_HORA)
    @Mapping(target = "lugar", source = "lugar.nombre")
    @Mapping(target = "aforoActual", ignore = true)
    @Mapping(target = "enEspera", ignore = true)
    EventoDetalleResponse aDetalle(Evento evento);

    @Mapping(target = "colorCategoria", source = "categoria.color.codHex")
    @Mapping(target = "fechaIni", source = "fechaHoraIni", dateFormat = FORMATO_FECHA)
    @Mapping(target = "fechaLimite", source = "fechaHoraLimite", dateFormat = FORMATO_FECHA)
    @Mapping(target = "horaIni", source = "fechaHoraIni", dateFormat = FORMATO_HORA)
    @Mapping(target = "horaFin", source = "fechaHoraFin", dateFormat = FORMATO_HORA)
    @Mapping(target = "aforoActual", ignore = true)
    @Mapping(target = "enEspera", ignore = true)
    EventoResumenResponse aResumen(Evento evento);

    List<EventoResumenResponse> aListaResumen(List<Evento> eventos);

    @Mapping(target = "colorCategoria", source = "colorCategoria", qualifiedByName = "colorNativoACodHex")
    @Mapping(target = "fechaIni", source = "fechaHoraIni", dateFormat = FORMATO_FECHA)
    @Mapping(target = "horaIni", source = "fechaHoraIni", dateFormat = FORMATO_HORA)
    @Mapping(target = "horaFin", source = "fechaHoraFin", dateFormat = FORMATO_HORA)
    EventoCalendarioResponse aCalendario(EventoCalendarioNativoResponse eventoNativo);

    List<EventoCalendarioResponse> aListaCalendario(List<EventoCalendarioNativoResponse> eventosNativos);

    @Mapping(target = "lugar", source = "lugar.nombre")
    @Mapping(target = "iconoCategoria", source = "categoria.icono")
    @Mapping(target = "colorCategoria", source = "categoria.color.codHex")
    @Mapping(target = "fechaIni", source = "fechaHoraIni", dateFormat = FORMATO_FECHA)
    @Mapping(target = "horaIni", source = "fechaHoraIni", dateFormat = FORMATO_HORA)
    @Mapping(target = "horaFin", source = "fechaHoraFin", dateFormat = FORMATO_HORA)
    EventoCalendarioResponse aAgenda(Evento evento);

    List<EventoCalendarioResponse> aListaAgenda(List<Evento> eventos);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "fechaHoraIni",
            expression = "java(completarFechas(borrador.fechaIni(), borrador.horaIni()))")
    @Mapping(target = "fechaHoraFin",
            expression = "java(completarFechas(borrador.fechaIni(), borrador.horaFin()))")
    @Mapping(target = "fechaHoraLimite",
            expression = "java(completarFechas(borrador.fechaLimite(), LocalTime.MIN))")
    @Mapping(target = "lugar", ignore = true)
    @Mapping(target = "estado", ignore = true)
    @Mapping(target = "cursos", ignore = true)
    @Mapping(target = "categoria", ignore = true)
    @Mapping(target = "requisitos", ignore = true)
    @Mapping(target = "usuarioAutor", ignore = true)
    Evento aEntidad(EventoBorradorRequest borrador);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "fechaHoraIni",
            expression = "java(completarFechas(dto.fechaIni(), dto.horaIni()))")
    @Mapping(target = "fechaHoraFin",
            expression = "java(completarFechas(dto.fechaIni(), dto.horaFin()))")
    @Mapping(target = "fechaHoraLimite",
            expression = "java(completarFechas(dto.fechaLimite(), LocalTime.MIN))")
    @Mapping(target = "estado", ignore = true)
    @Mapping(target = "lugar", ignore = true)
    @Mapping(target = "cursos", ignore = true)
    @Mapping(target = "categoria", ignore = true)
    @Mapping(target = "requisitos", ignore = true)
    @Mapping(target = "usuarioAutor", ignore = true)
    void actualizarEvento(EditarEventoRequest dto, @MappingTarget Evento evento);

    default LocalDateTime completarFechas(LocalDate fecha, LocalTime hora) {
        return (fecha == null || hora == null) ? null : LocalDateTime.of(fecha, hora);
    }
}