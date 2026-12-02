package com.grupo8.ppaibolsines.Estado.Data.Model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("RECIBIDO_Y_ACEPTADO")
public class RecibidoYAceptado extends Estado {

    public RecibidoYAceptado() {
        super("Remito", "Remito recibido y aceptado en destino", "Recibido y Aceptado");
    }
}
