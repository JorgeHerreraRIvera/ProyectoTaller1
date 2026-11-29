package com.proyecto.biblioteca.model.Dto.response;

import java.time.LocalDate;
import java.util.List;

public class PrestamoResponseDTO {

    private Integer codp;
    private LocalDate fecha;
    private LocalDate fini;
    private LocalDate ffin;
    private Integer tipopres;
    private Integer estado;
    private Integer ci;
    private String estudiante;
    private String login;
    private List<PrestamoDetalleDTO> detalles;

    public PrestamoResponseDTO() {
    }

    public PrestamoResponseDTO(
            Integer codp,
            LocalDate fecha,
            LocalDate fini,
            LocalDate ffin,
            Integer tipopres,
            Integer estado,
            Integer ci,
            String estudiante,
            String login,
            List<PrestamoDetalleDTO> detalles) {

        this.codp = codp;
        this.fecha = fecha;
        this.fini = fini;
        this.ffin = ffin;
        this.tipopres = tipopres;
        this.estado = estado;
        this.ci = ci;
        this.estudiante = estudiante;
        this.login = login;
        this.detalles = detalles;
    }

    public Integer getCodp() {
        return codp;
    }

    public void setCodp(Integer codp) {
        this.codp = codp;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalDate getFini() {
        return fini;
    }

    public void setFini(LocalDate fini) {
        this.fini = fini;
    }

    public LocalDate getFfin() {
        return ffin;
    }

    public void setFfin(LocalDate ffin) {
        this.ffin = ffin;
    }

    public Integer getTipopres() {
        return tipopres;
    }

    public void setTipopres(Integer tipopres) {
        this.tipopres = tipopres;
    }

    public Integer getEstado() {
        return estado;
    }

    public void setEstado(Integer estado) {
        this.estado = estado;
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

    public List<PrestamoDetalleDTO> getDetalles() {
        return detalles;
    }

    public void setDetalles(
            List<PrestamoDetalleDTO> detalles) {

        this.detalles = detalles;
    }
}