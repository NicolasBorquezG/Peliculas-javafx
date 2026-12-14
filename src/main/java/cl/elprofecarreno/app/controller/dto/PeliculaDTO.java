package cl.elprofecarreno.app.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class PeliculaDTO {
    private int id;
    private String codigo;
    private String tipo;
    private String titulo;
    private int anio;
    private int duracionMinutos;
    private String genero;
    private String estado;
    private int clienteId;
    private String clienteRut;
    private String clienteNombre;
    private String clienteTelefono;
    private double costoAlquiler;
    private boolean descuentoAplicado;
}