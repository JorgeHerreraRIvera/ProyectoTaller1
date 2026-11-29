package com.proyecto.biblioteca.model.Dto.response;

import java.time.LocalDate;
import java.util.List;

public class DevolucionResponseDTO {

    private Integer codd;
    private LocalDate fecha;
    private Integer codp;
    private Integer ci;
    private String estudiante;
    private String login;
    private Integer estado;

    private List<DevolucionDetalleDTO> detalles;

    public DevolucionResponseDTO() {
    }

    public DevolucionResponseDTO(
            Integer codd,
            LocalDate fecha,
            Integer codp,
            Integer ci,
            String estudiante,
            String login,
            Integer estado,
            List<DevolucionDetalleDTO> detalles) {

        this.codd = codd;
        this.fecha = fecha;
        this.codp = codp;
        this.ci = ci;
        this.estudiante = estudiante;
        this.login = login;
        this.estado = estado;
        this.detalles = detalles;
    }

    public Integer getCodd() {
        return codd;
    }

    public void setCodd(Integer codd) {
        this.codd = codd;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public Integer getCodp() {
        return codp;
    }

    public void setCodp(Integer codp) {
        this.codp = codp;
    }

    public Integer getCi() {
        return ci;
    }

    public void setCi(Integer ci) {
        this.ci = ci;
    }

    public String getEstudiante() {
        return estudiante;
    }

    public void setEstudiante(String estudiante) {
        this.estudiante = estudiante;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public Integer getEstado() {
        return estado;
    }

    public void setEstado(Integer estado) {
        this.estado = estado;
    }

    public List<DevolucionDetalleDTO> getDetalles() {
        return detalles;
    }

    public void setDetalles(
            List<DevolucionDetalleDTO> detalles) {

        this.detalles = detalles;
    }
}