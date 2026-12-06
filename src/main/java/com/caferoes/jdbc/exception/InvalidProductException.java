package com.caferoes.jdbc.exception;

/**
 * Se lanza cuando los datos de un producto no cumplen las reglas del negocio
 * (nombre vacío, precio negativo, presentación diferente de 250 o 500 g, etc.).
 */
public class InvalidProductException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InvalidProductException(String message) {
        super(message);
    }
}
