package com.joaquintevez.gestormaterias;

public enum TipoActividad {
    TP("TP"),
    EXAMEN("Examen"),
    PARCIAL("Parcial");

    private final String valorBD;

    TipoActividad(String valorBD) {
        this.valorBD = valorBD;
    }

    public String getValorBD() {
        return valorBD;
    }

    public static TipoActividad desdeValorBD(String valor) {
        if (valor == null) {
            return null;
        }
        return switch (valor) {
            case "TP" -> TP;
            case "Examen" -> EXAMEN;
            case "Parcial" -> PARCIAL;
            default -> throw new IllegalArgumentException("Tipo de actividad desconocido en BD: " + valor);
        };
    }
}

