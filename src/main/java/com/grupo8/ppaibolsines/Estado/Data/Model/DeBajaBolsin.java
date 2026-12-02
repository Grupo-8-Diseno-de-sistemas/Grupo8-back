package com.grupo8.ppaibolsines.Estado.Data.Model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("DE_BAJA_BOLSIN")
public class DeBajaBolsin extends Estado {

    public DeBajaBolsin() {
        super("Bolsin", "Bolsín dado de baja", "De Baja");
    }
}
