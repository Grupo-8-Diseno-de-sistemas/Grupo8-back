package com.grupo8.ppaibolsines.Estado.Data.Model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("EN_BOLSIN_SALIENTE_DOC")
public class EnBolsinSalienteDoc extends Estado {

    public EnBolsinSalienteDoc() {
        super("Documentacion", "Documentación incluida en un bolsín saliente", "En Bolsín Saliente");
    }
}
