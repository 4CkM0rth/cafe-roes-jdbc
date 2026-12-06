package com.caferoes.jdbc.exception;

/**
 * Error al acceder a la base de datos. Envuelve la SQLException original
 * para que las capas superiores no dependan de JDBC.
 */
public class DataAccessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
