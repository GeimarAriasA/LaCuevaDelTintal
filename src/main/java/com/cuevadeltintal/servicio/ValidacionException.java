package com.cuevadeltintal.servicio;

/**
 * Excepcion lanzada cuando los datos ingresados no cumplen las reglas de negocio.
 */
public class ValidacionException extends Exception {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }

    public ValidacionException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
