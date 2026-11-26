package es.safareyes.schoolevents.servicios;

import es.safareyes.schoolevents.dto.response.LugarResponse;
import es.safareyes.schoolevents.mappers.LugarMapper;
import es.safareyes.schoolevents.repositorios.LugarRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class LugarServiceImpl implements LugarService {
    private final LugarRepository lugarRepository;
    private final LugarMapper lugarMapper;

    @Override
    public List<LugarResponse> consultarLugaresConAforos() {
        return lugarMapper.aListaResponse(lugarRepository.findAll());
    }
}