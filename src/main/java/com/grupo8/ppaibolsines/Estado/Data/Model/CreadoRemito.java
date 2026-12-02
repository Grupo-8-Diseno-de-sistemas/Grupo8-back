package com.grupo8.ppaibolsines.Estado.Data.Model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("CREADO_REMITO")
public class CreadoRemito extends Estado {

    public CreadoRemito() {
        super("Remito", "Remito creado", "Creado");
    }
}
