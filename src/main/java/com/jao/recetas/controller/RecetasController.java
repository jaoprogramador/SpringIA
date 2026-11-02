package com.jao.recetas.controller;

import com.jao.api.RestauranteApi;
import com.jao.dto.RestauranteRequest;
import com.jao.dto.RestauranteResponse;
import com.jao.recetas.services.RestauranteService;
import com.jao.recetas.services.RestauranteServiceImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController

public class RecetasController implements RestauranteApi {

    private final RestauranteService restauranteService;

    public RecetasController(RestauranteService restauranteService) {
        this.restauranteService = restauranteService;
    }


    @Override
    public ResponseEntity<List<RestauranteResponse>> getAllRestaurantes() {
        List<RestauranteResponse> restaurantes= this.restauranteService.findAll();
        if(restaurantes.isEmpty()){
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(restaurantes);
    }

    @Override
    public ResponseEntity<RestauranteResponse> saveRestaurante(RestauranteRequest restauranteRequest) {

        return ResponseEntity.status(HttpStatus.CREATED).body(this.restauranteService.createEmpleado(restauranteRequest));
    }

    @Override
    public ResponseEntity<List<RestauranteResponse>> searchRestaurante(String ciudad, Integer estrellas) {
        // 1. Llamada a la capa de servicio

        List<RestauranteResponse> restaurantes = restauranteService.buscarPorCiudadYEstrellas(ciudad, estrellas);

        // 2. Control de respuestas según el contrato (200 OK o 204 No Content)
        if (restaurantes.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).body(restaurantes);
        }

        return ResponseEntity.ok(restaurantes);    }
}
