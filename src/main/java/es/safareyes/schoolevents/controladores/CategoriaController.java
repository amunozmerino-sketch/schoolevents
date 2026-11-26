package es.safareyes.schoolevents.controladores;

import es.safareyes.schoolevents.dto.response.CategoriaResponse;
import es.safareyes.schoolevents.servicios.CategoriaServiceImpl;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categorias")
@AllArgsConstructor
public class CategoriaController {
    private final CategoriaServiceImpl categoriaServiceImpl;

    @GetMapping
    public List<CategoriaResponse> consultarCategorias() {
        return categoriaServiceImpl.consultarCategorias();
    }
}