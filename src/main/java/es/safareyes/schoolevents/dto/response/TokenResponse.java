package es.safareyes.schoolevents.dto.response;

public record TokenResponse(
        String token,
        String tipo,
        String nombre,
        String rol
) {}