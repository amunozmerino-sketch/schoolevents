package es.safareyes.schoolevents.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record EditarEventoPublicadoRequest(
        @NotNull(message = "El lugar es obligatorio")
        Integer idLugar,

        @NotNull(message = "El aforo máximo es obligatorio")
        Integer aforoMax,

        @NotNull(message = "La fecha es obligatoria")
        @JsonFormat(pattern = "dd/MM/yyyy")
        LocalDate fechaIni,

        @NotNull(message = "La hora de inicio es obligatoria")
        LocalTime horaIni,

        @NotNull(message = "La hora fin es obligatoria")
        LocalTime horaFin,

        @NotNull(message = "La fecha límite es obligatoria")
        @JsonFormat(pattern = "dd/MM/yyyy")
        LocalDate fechaLimite
) {}