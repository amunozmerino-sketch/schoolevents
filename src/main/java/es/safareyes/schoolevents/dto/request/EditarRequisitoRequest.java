package es.safareyes.schoolevents.dto.request;

import jakarta.validation.constraints.NotBlank;

public record EditarRequisitoRequest(
        Integer id,

        @NotBlank(message = "La descripción es obligatoria")
        String descripcion
) {}