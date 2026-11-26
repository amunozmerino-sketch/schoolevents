package es.safareyes.schoolevents.controladores;

import es.safareyes.schoolevents.dto.request.EditarEventoPublicadoRequest;
import es.safareyes.schoolevents.dto.request.EditarEventoRequest;
import es.safareyes.schoolevents.dto.request.EventoBorradorRequest;
import es.safareyes.schoolevents.dto.request.EventoEstadoRequest;
import es.safareyes.schoolevents.dto.response.*;
import es.safareyes.schoolevents.servicios.EventoServiceImpl;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.data.web.SortDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/eventos")
@AllArgsConstructor
public class EventoController {
    private EventoServiceImpl eventoServiceImpl;

    @GetMapping
    public PagedModel<EventoResumenResponse> consultarConFiltros(@RequestParam(required = false) String titulo,
                                                                 @RequestParam(required = false) Integer categoria,
                                                                 @RequestParam(required = false) List<Integer> cursos,
                                                                 @RequestParam(required = false) String fechaIni,
                                                                 @RequestParam(required = false) String fechaFin,
                                                                 @PageableDefault(size = 20)
                                                                 @SortDefault(sort = "fechaHoraIni", direction = Sort.Direction.DESC)
                                                                 @SortDefault(sort = "id", direction = Sort.Direction.ASC)
                                                                 Pageable pageable) {
        return new PagedModel<>(eventoServiceImpl.consultarEventosConFiltros(titulo, categoria, cursos, fechaIni, fechaFin, pageable));
    }

    @GetMapping("/{id}")
    public EventoDetalleResponse consultarDetalles(@PathVariable Integer id) {
        return eventoServiceImpl.consultarDetallesEvento(id);
    }

    @GetMapping("/calendario")
    public List<EventoCalendarioResponse> consultarCalendario(@RequestParam Integer mes,
                                                              @RequestParam Integer ano) {
        return eventoServiceImpl.consultarEventosDelMesPorDia(mes, ano);
    }

    @GetMapping("/categoria/{id}")
    public List<EventoResumenResponse> consultarPorCategoria(@PathVariable Integer id) {
        return eventoServiceImpl.consultarListaEventosporCategoria(id);
    }

    @GetMapping("/proximos")
    public List<EventoResumenResponse> consultarEventosProximos() {
        return eventoServiceImpl.consultarEventosProximos();
    }

    @PostMapping
    public ResponseEntity<EventoResponse> crearEvento(@Valid @RequestBody EventoBorradorRequest json) {
        EventoResponse creado = eventoServiceImpl.crearEvento(json);

        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creado.id())
                .toUri();

        return ResponseEntity.created(ubicacion).body(creado);
    }

    @PatchMapping("/{id}/estado")
    public EventoEstadoResponse cambiarEstadoEvento(@PathVariable Integer id, @Valid @RequestBody EventoEstadoRequest json) {
        return eventoServiceImpl.cambiarEstado(id, json);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarEvento(@PathVariable Integer id) {
        eventoServiceImpl.eliminarEvento(id);
    }

    @PutMapping("/{id}")
    public EventoResponse editarEventoBorrador(@PathVariable Integer id, @Valid @RequestBody EditarEventoRequest json) {
        return eventoServiceImpl.editarBorrador(id, json);
    }

    @PutMapping("/{id}/publicado")
    public EventoResponse editarEventoPublicado(@PathVariable Integer id, @Valid @RequestBody EditarEventoPublicadoRequest json) {
        return eventoServiceImpl.editarPublicado(id, json);
    }

    @PostMapping("/{id}/inscripciones")
    public void inscribirse(@PathVariable Integer id, @RequestParam Integer idUsuario) {
        eventoServiceImpl.inscribirse(idUsuario, id);
    }

    @PostMapping("/{id}/seguidos")
    public void seguir(@PathVariable Integer id, @RequestParam Integer idUsuario) {
        eventoServiceImpl.seguir(idUsuario, id);
    }

    @DeleteMapping("/{id}/inscripciones/{idInscripcion}")
    public void borrarInscripcion(@PathVariable Integer id, @PathVariable Integer idInscripcion) {
        eventoServiceImpl.borrarInscripcion(id, idInscripcion);
    }

    @GetMapping("/{id}/inscripciones")
    public PagedModel<UsuarioResumenResponse> consultarInscritos(
            @PathVariable Integer id,
            @RequestParam boolean enEspera,
            @PageableDefault(size = 15, sort = "fechaHora", direction = Sort.Direction.ASC) Pageable pageable) {
        return new PagedModel<>(eventoServiceImpl.inscripciones(id, enEspera, pageable));
    }

    @GetMapping("/{id}/publicaciones")
    public List<PublicacionConFotosResponse> consultarPublicaciones(@PathVariable Integer id) {
        return eventoServiceImpl.publicacionesConFotos(id);
    }
}