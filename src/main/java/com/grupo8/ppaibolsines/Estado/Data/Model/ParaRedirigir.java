package com.grupo8.ppaibolsines.Estado.Data.Model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("PARA_REDIRIGIR")
public class ParaRedirigir extends Estado {

    public ParaRedirigir() {
        super("Documentacion", "Documentación pendiente de redirección", "Para Redirigir");
    }
}
