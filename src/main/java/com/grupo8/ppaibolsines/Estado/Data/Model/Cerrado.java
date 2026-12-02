package com.grupo8.ppaibolsines.Estado.Data.Model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("CERRADO")
public class Cerrado extends Estado {

    public Cerrado() {
        super("Bolsin", "Bolsín cerrado", "Cerrado");
    }
}
