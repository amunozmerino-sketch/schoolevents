package es.safareyes.schoolevents.dto.response;

public record UsuarioInscritoResponse(Integer id, UsuarioResumenResponse usuario, boolean enEspera) {}