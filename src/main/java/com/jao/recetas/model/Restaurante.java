package com.jao.recetas.model;

import com.jao.dto.RestauranteRequest;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.Period;

@Entity
@Table(name = "restaurantes")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Restaurante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String nombre;

    @Column(nullable = false, length = 40)
    private String chef;

    @Column(nullable = false, length = 50)
    private String ciudad;

    @Column(name = "fecha_inauguracion", nullable = false)
    private LocalDate fechaInauguracion;

    @Column(name = "precio_medio", nullable = false)
    private Double precioMedio;

    @Column(nullable = false)
    private Integer estrellas;

    @Transient
    int antiguedad;

    public int getAntiguedad(){
        if( fechaInauguracion == null ){
            return 0;
        }
        return this.antiguedad = Period.between(this.fechaInauguracion, LocalDate.now()).getYears();

    }

    public Restaurante(RestauranteRequest request) {
        this.nombre = request.getNombre();
        this.chef = request.getChef();
        this.ciudad = request.getCiudad();
        this.fechaInauguracion = request.getFechaInauguracion();
        this.precioMedio = request.getPrecioMedio();
        this.estrellas = request.getEstrellas();
    }
}
