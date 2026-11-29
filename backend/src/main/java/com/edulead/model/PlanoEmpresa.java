package com.edulead.model;

public enum PlanoEmpresa {
    ESSENCIAL,
    PROFISSIONAL;

    public static PlanoEmpresa from(String value) {
        if (value == null || value.isBlank()) {
            return ESSENCIAL;
        }
        return PlanoEmpresa.valueOf(value.trim().toUpperCase());
    }
}
