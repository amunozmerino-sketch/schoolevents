package es.safareyes.schoolevents.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record EditarEventoRequest(
        @NotBlank(message = "El título es obligatorio")
        String titulo,

        String descripcion,

        String foto,

        Integer idLugar,

        @JsonFormat(pattern = "dd/MM/yyyy")
        LocalDate fechaIni,

        LocalTime horaIni,

        LocalTime horaFin,

        @JsonFormat(pattern = "dd/MM/yyyy")
        LocalDate fechaLimite,

        Integer aforoMax,

        List<Integer> idCursos,

        Integer idCategoria,

        List<@Valid EditarRequisitoRequest> requisitos
) {
        @AssertTrue(message = "La fecha y la hora deben ir juntas")
        public boolean isFechaYHoraValidas() {
                boolean hayFecha = fechaIni != null;
                boolean hayHora = horaIni != null || horaFin != null;
                return hayFecha == hayHora;
        }
}