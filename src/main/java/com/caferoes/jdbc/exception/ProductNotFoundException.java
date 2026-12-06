package com.caferoes.jdbc.exception;

/**
 * Se lanza cuando se busca un producto por id y no existe.
 */
public class ProductNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ProductNotFoundException(Long productId) {
        super("No existe un producto con id " + productId);
    }
}
