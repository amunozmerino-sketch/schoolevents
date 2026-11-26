package es.safareyes.schoolevents.controladores;

import es.safareyes.schoolevents.dto.response.ParticipacionDto;
import es.safareyes.schoolevents.servicios.InformeServiceImpl;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/informes")
@AllArgsConstructor
public class InformeController {
    private final InformeServiceImpl informeServiceImpl;

    @GetMapping("/participacion")
    public List<ParticipacionDto> informeParticipacion(@RequestParam LocalDateTime desde,
                                                       @RequestParam LocalDateTime hasta) {
        return informeServiceImpl.informeParticipacion(desde, hasta);
    }
}