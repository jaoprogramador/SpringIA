package com.jao.recetas.services;

import com.jao.dto.RestauranteRequest;
import com.jao.dto.RestauranteResponse;
import com.jao.recetas.model.Restaurante;

import java.util.List;

public interface RestauranteService {
    List<RestauranteResponse> findAll();
    RestauranteResponse createEmpleado(RestauranteRequest request);
    List<RestauranteResponse> buscarPorCiudadYEstrellas(String ciudad, Integer estrellas);
}
