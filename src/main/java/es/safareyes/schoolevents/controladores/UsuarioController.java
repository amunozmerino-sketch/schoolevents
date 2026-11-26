package es.safareyes.schoolevents.controladores;

import es.safareyes.schoolevents.dto.response.EventoCalendarioResponse;
import es.safareyes.schoolevents.servicios.UsuarioServiceImpl;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
@AllArgsConstructor
public class UsuarioController {
    private final UsuarioServiceImpl usuarioService;

    @GetMapping("/{id}/eventos/inscritos")
    public List<EventoCalendarioResponse> consultarAgendaInscritos(@PathVariable Integer id) {
        return usuarioService.consultarAgendaInscritos(id);
    }

    @GetMapping("/{id}/eventos/seguidos")
    public List<EventoCalendarioResponse> consultarAgendaSeguidos(@PathVariable Integer id) {
        return usuarioService.consultarAgendaSeguidos(id);
    }
}