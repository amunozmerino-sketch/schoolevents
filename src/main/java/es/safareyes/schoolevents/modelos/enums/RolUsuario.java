package es.safareyes.schoolevents.modelos.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum RolUsuario {
    ADMINISTRADOR("Administrador"),
    ORGANIZADOR("Organizador"),
    ESTUDIANTE("Estudiante");

    private final String etiqueta;
}