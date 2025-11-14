package com.TVP.Turismo.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum StatusTransaccion {
    @JsonProperty("exitosa")   EXITOSA,
    @JsonProperty("rechazada") RECHAZADA,
    @JsonProperty("anulada")   ANULADA,
    @JsonProperty("pendiente") PENDIENTE
}
