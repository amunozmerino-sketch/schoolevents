package es.safareyes.schoolevents.mappers;

import es.safareyes.schoolevents.dto.response.CategoriaResponse;
import es.safareyes.schoolevents.dto.response.CategoriaSimplificadaResponse;
import es.safareyes.schoolevents.modelos.Categoria;
import es.safareyes.schoolevents.modelos.enums.ColorCategoria;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoriaMapper {

    @Mapping(target = "color", source = "color.codHex")
    CategoriaResponse aResponse(Categoria categoria);

    List<CategoriaResponse> aListaResponse(List<Categoria> categorias);

    @Named("colorNativoACodHex")
    default String colorNumACodHex(Integer colorNum) {
        ColorCategoria color = ColorCategoria.posicionAColor(colorNum);
        return color.getCodHex();
    }
}