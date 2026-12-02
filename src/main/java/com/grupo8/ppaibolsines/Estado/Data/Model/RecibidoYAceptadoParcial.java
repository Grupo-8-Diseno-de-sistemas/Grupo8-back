package com.grupo8.ppaibolsines.Estado.Data.Model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("RECIBIDO_Y_ACEPTADO_PARCIAL")
public class RecibidoYAceptadoParcial extends Estado {

    public RecibidoYAceptadoParcial() {
        super("Remito", "Remito recibido y aceptado parcialmente", "Recibido y Aceptado Parcial");
    }
}
