package com.jao.recetas.services;

import com.jao.dto.RestauranteRequest;
import com.jao.dto.RestauranteResponse;
import com.jao.recetas.model.Restaurante;
import com.jao.recetas.repository.RestauranteRepository;
import com.jao.recetas.services.RestauranteService;
import com.jao.recetas.util.exception.DatabaseException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RestauranteServiceImpl implements RestauranteService {

    private final RestauranteRepository restauranteRepository;

    @Override
    public List<RestauranteResponse> findAll() {
        try {
            List <Restaurante> restaurantes =  this.restauranteRepository.findAll();
            return restaurantes.stream()
                    .map(this::createRestauranteResponse)
                    .toList();
        } catch (Exception e) {
            throw new DatabaseException("Error generando la lista de empleados",e);
        }


    }

    @Override
    public RestauranteResponse createEmpleado(RestauranteRequest request) {
        try{
            Restaurante restaurante = new Restaurante(request);
            Restaurante restauranteNuevo = this.restauranteRepository.save(restaurante);
            return this.createRestauranteResponse(restauranteNuevo);
        } catch (Exception e) {
            throw new DatabaseException("Error al crear restaurante",e);
        }

    }

    @Transactional(readOnly = true)
    public List<RestauranteResponse> buscarPorCiudadYEstrellas(String ciudad, Integer estrellas) {
        return restauranteRepository.findByCiudadIgnoreCaseAndEstrellas(ciudad, estrellas)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private RestauranteResponse mapToResponse(com.jao.recetas.model.Restaurante entity) {
        RestauranteResponse response = new RestauranteResponse();

        response.setNombre(entity.getNombre());
        response.setChef(entity.getChef());
        response.setCiudad(entity.getCiudad());
        response.setFechaInauguracion(entity.getFechaInauguracion());
        response.setPrecioMedio(entity.getPrecioMedio());
        response.setEstrellas(entity.getEstrellas());
        return response;
    }

    private RestauranteResponse createRestauranteResponse(Restaurante restaurante){
       return new RestauranteResponse(restaurante.getNombre(),restaurante.getChef(),restaurante.getCiudad(),
               restaurante.getFechaInauguracion(),  restaurante.getPrecioMedio(),restaurante.getEstrellas());
    }
}
