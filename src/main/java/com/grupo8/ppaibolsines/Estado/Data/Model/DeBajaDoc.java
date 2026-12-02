package com.grupo8.ppaibolsines.Estado.Data.Model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("DE_BAJA_DOC")
public class DeBajaDoc extends Estado {

    public DeBajaDoc() {
        super("Documentacion", "Documentación dada de baja", "De Baja");
    }
}
