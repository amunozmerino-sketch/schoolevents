package es.safareyes.schoolevents.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PublicarResultadoRequest(
        String texto,

        @NotNull(message = "Hay que indicar el autor")
        Integer idUsuario,

        List<@NotBlank(message = "Los enlaces de las fotos no pueden estar vacíos") String> fotos
) {}