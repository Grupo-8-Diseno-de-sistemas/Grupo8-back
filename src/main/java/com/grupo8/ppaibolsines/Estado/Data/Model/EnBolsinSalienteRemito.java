package com.grupo8.ppaibolsines.Estado.Data.Model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("EN_BOLSIN_SALIENTE_REMITO")
public class EnBolsinSalienteRemito extends Estado {

    public EnBolsinSalienteRemito() {
        super("Remito", "Remito incluido en un bolsín saliente", "En Bolsín Saliente");
    }
}
