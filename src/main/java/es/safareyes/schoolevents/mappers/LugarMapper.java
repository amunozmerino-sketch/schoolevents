package es.safareyes.schoolevents.mappers;

import es.safareyes.schoolevents.dto.response.LugarResponse;
import es.safareyes.schoolevents.modelos.Lugar;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface LugarMapper {
    LugarResponse aResponse(Lugar lugar);
    List<LugarResponse> aListaResponse(List<Lugar> lugares);
}