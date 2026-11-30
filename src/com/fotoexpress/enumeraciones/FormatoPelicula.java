package com.fotoexpress.enumeraciones;

/**
 * Representa los formatos de película fotográfica permitidos en el sistema.
 * Formatos permitidos: 35mm y 110mm.
 */
public enum FormatoPelicula {
    FORMATO_35MM("35mm"),
    FORMATO_110MM("110mm");

    private final String descripcion;

    FormatoPelicula(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Obtiene el formato a partir de una cadena de texto (ej. "35mm", "110mm").
     * @param texto Cadena con el formato.
     * @return FormatoPelicula coincidente o null si no existe.
     */
    public static FormatoPelicula desdeTexto(String texto) {
        if (texto == null) return null;
        String normalizado = texto.trim().toLowerCase();
        for (FormatoPelicula formato : values()) {
            if (formato.descripcion.equalsIgnoreCase(normalizado) || formato.name().equalsIgnoreCase(normalizado)) {
                return formato;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
