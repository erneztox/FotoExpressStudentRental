package com.fotoexpress.enumeraciones;

/**
 * Representa las sensibilidades ISO estándar permitidas en el sistema.
 * Valores permitidos: 50, 100, 200, 400, 800 y 1600.
 */
public enum SensibilidadISO {
    ISO_50(50),
    ISO_100(100),
    ISO_200(200),
    ISO_400(400),
    ISO_800(800),
    ISO_1600(1600);

    private final int valor;

    SensibilidadISO(int valor) {
        this.valor = valor;
    }

    public int getValor() {
        return valor;
    }

    /**
     * Busca la sensibilidad ISO a partir de su valor numérico.
     * @param valor Valor entero de la sensibilidad ISO.
     * @return Constante de SensibilidadISO correspondiente, o null si no existe.
     */
    public static SensibilidadISO desdeValor(int valor) {
        for (SensibilidadISO iso : values()) {
            if (iso.valor == valor) {
                return iso;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return "ISO " + valor;
    }
}
