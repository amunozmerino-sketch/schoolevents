package es.safareyes.schoolevents.dto.response;

public record UsuarioPublicacionResponse(
        Integer id,

        String nombre,

        String apellidos,

        String rol
) {}