package com.grupo8.ppaibolsines.Estado.Data.Model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("NO_RECIBIDA")
public class NoRecibida extends Estado {

    public NoRecibida() {
        super("Documentacion", "Documentación no recibida en destino", "No Recibida");
    }
}
