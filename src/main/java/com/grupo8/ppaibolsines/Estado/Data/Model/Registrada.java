package com.grupo8.ppaibolsines.Estado.Data.Model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("REGISTRADA")
public class Registrada extends Estado {

    public Registrada() {
        super("Documentacion", "Documentación registrada", "Registrada");
    }
}
