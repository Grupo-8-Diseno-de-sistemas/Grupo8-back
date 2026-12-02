package com.grupo8.ppaibolsines.Estado.Data.Model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("CANCELADO")
public class Cancelado extends Estado {

    public Cancelado() {
        super("Remito", "Remito cancelado", "Cancelado");
    }
}
