package com.exemplo.filmesweb.dto;

public enum Midia {
    CD("CD"),
    DVD("DVD"),
    FITA_MAGNETICA("Fita Magnética");

    private final String rotulo;

    Midia(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
