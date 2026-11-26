package es.safareyes.schoolevents.servicios;

import es.safareyes.schoolevents.dto.response.LugarResponse;

import java.util.List;

public interface LugarService {
    List<LugarResponse> consultarLugaresConAforos();
}