package com.proyecto.biblioteca.util;


public final class Constantes {

    /*
     * =====================================
     * ESTADO DE PERSONA
     * =====================================
     */

    public static final Integer ESTADO_ACTIVO = 1;

    public static final Integer ESTADO_ANULADO = 0;


    /*
     * =====================================
     * TIPO DE PERSONA
     * =====================================
     */

    public static final String TIPO_ADMINISTRATIVO = "A";

    public static final String TIPO_PUBLICO = "P";


    /*
     * Evitamos crear objetos de esta clase.
     */
    private Constantes() {
    }
}