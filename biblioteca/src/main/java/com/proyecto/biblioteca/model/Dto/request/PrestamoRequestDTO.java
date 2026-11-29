package com.proyecto.biblioteca.model.Dto.request;

import java.time.LocalDate;
import java.util.List;

public class PrestamoRequestDTO {

    private LocalDate fecha;
    private LocalDate fini;
    private LocalDate ffin;
    private Integer tipopres;
    private Integer ci;
    private List<Integer> ejemplares;

    public PrestamoRequestDTO() {
    }

    public PrestamoRequestDTO(
            LocalDate fecha,
            LocalDate fini,
            LocalDate ffin,
            Integer tipopres,
            Integer ci,
            List<Integer> ejemplares) {

        this.fecha = fecha;
        this.fini = fini;
        this.ffin = ffin;
        this.tipopres = tipopres;
        this.ci = ci;
        this.ejemplares = ejemplares;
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

    public Integer getCi() {
        return ci;
    }

    public void setCi(Integer ci) {
        this.ci = ci;
    }

    public List<Integer> getEjemplares() {
        return ejemplares;
    }

    public void setEjemplares(
            List<Integer> ejemplares) {

        this.ejemplares = ejemplares;
    }
}