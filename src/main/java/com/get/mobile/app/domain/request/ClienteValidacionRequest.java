package com.get.mobile.app.domain.request;

import lombok.Data;

@Data
public class ClienteValidacionRequest {
    private String dniCliente;
    private String primerNombre;
    private String segundoNombre;
    private String primerApellido;
    private String segundoApellido;
    private String correoElectronico;
    private String genero;
    private String telefono;
    private String fechaNacimiento;
    private String departamento;
    private String actividadEconomica;
    private String departamentoResidencia;
    private String ciudadResidencia;
    private String ciudad;

}
