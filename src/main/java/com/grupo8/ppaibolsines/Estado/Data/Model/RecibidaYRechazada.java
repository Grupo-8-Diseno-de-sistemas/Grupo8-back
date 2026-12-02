package com.grupo8.ppaibolsines.Estado.Data.Model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("RECIBIDA_Y_RECHAZADA")
public class RecibidaYRechazada extends Estado {

    public RecibidaYRechazada() {
        super("Documentacion", "Documentación recibida y rechazada", "Recibida y Rechazada");
    }
}
