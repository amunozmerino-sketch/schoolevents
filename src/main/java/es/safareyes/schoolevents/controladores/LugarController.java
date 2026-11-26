package es.safareyes.schoolevents.controladores;

import es.safareyes.schoolevents.dto.response.LugarResponse;
import es.safareyes.schoolevents.servicios.LugarServiceImpl;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/lugares")
@AllArgsConstructor
public class LugarController {
    private LugarServiceImpl lugarServiceImpl;

    @GetMapping
    public List<LugarResponse> consultarLugaresConAforos() {
        return lugarServiceImpl.consultarLugaresConAforos();
    }
}