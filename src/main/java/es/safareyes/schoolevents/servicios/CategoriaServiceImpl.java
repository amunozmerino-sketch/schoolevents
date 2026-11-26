package es.safareyes.schoolevents.servicios;

import es.safareyes.schoolevents.dto.response.CategoriaResponse;
import es.safareyes.schoolevents.mappers.CategoriaMapper;
import es.safareyes.schoolevents.repositorios.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class CategoriaServiceImpl {
    private final CategoriaRepository categoriaRepository;
    private final CategoriaMapper categoriaMapper;

    public List<CategoriaResponse> consultarCategorias() {
        return categoriaMapper.aListaResponse(categoriaRepository.findAll());
    }
}