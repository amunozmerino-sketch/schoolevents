package es.safareyes.schoolevents.mappers;

import es.safareyes.schoolevents.dto.response.FotoPublicacionResumenResponse;
import es.safareyes.schoolevents.modelos.FotoPublicacion;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface FotoPublicacionMapper {
    FotoPublicacionResumenResponse aResumen(FotoPublicacion foto);

    List<FotoPublicacionResumenResponse> aResumenLista(List<FotoPublicacion> fotos);
}