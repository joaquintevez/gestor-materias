package com.joaquintevez.gestormaterias;

public enum EstadoActividad {
    PENDIENTE("Pendiente"),
    EN_PROGRESO("En progreso"),
    HECHO("Hecho");

    private final String valorBD;

    EstadoActividad(String valorBD) {
        this.valorBD = valorBD;
    }

    public String getValorBD() {
        return valorBD;
    }

    public static EstadoActividad desdeValorBD(String valor) {
        if (valor == null) {
            return null;
        }
        return switch (valor) {
            case "Pendiente" -> PENDIENTE;
            case "En progreso" -> EN_PROGRESO;
            case "Hecho" -> HECHO;
            default -> throw new IllegalArgumentException("Estado de actividad desconocido en BD: " + valor);
        };
    }
}
