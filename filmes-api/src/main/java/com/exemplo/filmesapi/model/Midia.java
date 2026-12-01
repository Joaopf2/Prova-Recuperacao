package com.exemplo.filmesapi.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Tipo de mídia física onde o filme está armazenado")
public enum Midia {
    CD,
    DVD,
    FITA_MAGNETICA
}
