package es.safareyes.schoolevents.mappers;

import es.safareyes.schoolevents.dto.response.PublicacionConFotosResponse;
import es.safareyes.schoolevents.modelos.Publicacion;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring",
        uses = { UsuarioMapper.class, FotoPublicacionMapper.class })
public interface PublicacionMapper {
    PublicacionConFotosResponse aGaleria(Publicacion publicacion);

    List<PublicacionConFotosResponse> aListaGaleria(List<Publicacion> publicacion);
}