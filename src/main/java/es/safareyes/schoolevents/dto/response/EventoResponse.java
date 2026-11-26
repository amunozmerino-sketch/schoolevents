package es.safareyes.schoolevents.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record EventoResponse(
        Integer id,

        String titulo,

        String descripcion,

        String foto,

        String lugar,

        LocalDate fechaIni,

        LocalTime horaIni,

        LocalTime horaFin,

        LocalDate fechaLimite,

        Integer aforoMax,

        List<String> cursos,

        String categoria,

        List<String> requisitos
) {}