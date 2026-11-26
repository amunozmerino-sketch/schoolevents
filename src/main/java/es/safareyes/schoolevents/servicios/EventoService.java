package es.safareyes.schoolevents.servicios;

import es.safareyes.schoolevents.dto.request.EditarEventoPublicadoRequest;
import es.safareyes.schoolevents.dto.request.EditarEventoRequest;
import es.safareyes.schoolevents.dto.request.EventoBorradorRequest;
import es.safareyes.schoolevents.dto.request.EventoEstadoRequest;
import es.safareyes.schoolevents.dto.response.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface EventoService {
    Page<EventoResumenResponse> consultarEventosConFiltros(String titulo, Integer categoria, List<Integer> cursos, String fechaIni, String fechaFin, Pageable pageable);
    List<EventoCalendarioResponse> consultarEventosDelMesPorDia(Integer mes, Integer ano);
    List<EventoResumenResponse> consultarListaEventosporCategoria(Integer idCategoria);
    List<EventoResumenResponse> consultarEventosProximos();
    EventoDetalleResponse consultarDetallesEvento(Integer id);
    EventoEstadoResponse cambiarEstado(Integer id, EventoEstadoRequest dto);
    void eliminarEvento(Integer id);
    EventoResponse crearEvento(EventoBorradorRequest dto);
    EventoResponse editarBorrador(Integer id, EditarEventoRequest dto);
    EventoResponse editarPublicado(Integer id, EditarEventoPublicadoRequest dto);
}