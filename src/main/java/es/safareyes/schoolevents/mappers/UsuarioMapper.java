package es.safareyes.schoolevents.mappers;

import es.safareyes.schoolevents.dto.response.UsuarioPublicacionResponse;
import es.safareyes.schoolevents.dto.response.UsuarioResponse;
import es.safareyes.schoolevents.dto.response.UsuarioResumenResponse;
import es.safareyes.schoolevents.modelos.Usuario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    @Mapping(target = "mensaje", constant = "¡Tu cuenta ha sido creada correctamente!")
    UsuarioResponse aRegistroResponse(Usuario usuario);

    @Mapping(target = "curso", source = "curso.nombre")
    UsuarioResumenResponse aResumen(Usuario usuario);

    List<UsuarioResumenResponse> aListaResumen(List<Usuario> usuarios);

    @Mapping(target = "rol", source = "rol.etiqueta")
    UsuarioPublicacionResponse aPublicacion(Usuario usuario);
}