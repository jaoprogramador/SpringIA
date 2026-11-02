package com.jao.recetas.repository;

import com.jao.recetas.model.Restaurante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RestauranteRepository extends JpaRepository<Restaurante, Long> {

    // Derivated query method para el endpoint /restaurantes/buscar
    List<Restaurante> findByCiudadIgnoreCaseAndEstrellas(String ciudad, Integer estrellas);
}