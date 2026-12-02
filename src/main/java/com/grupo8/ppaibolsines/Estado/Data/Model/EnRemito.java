package com.grupo8.ppaibolsines.Estado.Data.Model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("EN_REMITO")
public class EnRemito extends Estado {

    public EnRemito() {
        super("Documentacion", "Documentación asociada a un remito", "En Remito");
    }
}
