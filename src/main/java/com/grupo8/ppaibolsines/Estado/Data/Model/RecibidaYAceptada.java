package com.grupo8.ppaibolsines.Estado.Data.Model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("RECIBIDA_Y_ACEPTADA")
public class RecibidaYAceptada extends Estado {

    public RecibidaYAceptada() {
        super("Documentacion", "Documentación recibida y aceptada en destino", "Recibida y Aceptada");
    }
}
