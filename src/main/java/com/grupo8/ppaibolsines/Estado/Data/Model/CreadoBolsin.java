package com.grupo8.ppaibolsines.Estado.Data.Model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("CREADO_BOLSIN")
public class CreadoBolsin extends Estado {

    public CreadoBolsin() {
        super("Bolsin", "Bolsín creado", "Creado");
    }
}
