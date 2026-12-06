package com.caferoes.jdbc.entity;

/**
 * Tipo de molienda en que se vende el café.
 */
public enum GrindType {

    WHOLE_BEAN("En grano"),
    GROUND("Molido");

    private final String label;

    GrindType(String label) {
        this.label = label;
    }

    /**
     * Texto en español que se muestra al usuario.
     *
     * @return nombre legible del tipo de molienda
     */
    public String getLabel() {
        return label;
    }
}
