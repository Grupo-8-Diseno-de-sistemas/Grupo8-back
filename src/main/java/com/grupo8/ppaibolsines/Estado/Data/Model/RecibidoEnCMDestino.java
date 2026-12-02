package com.grupo8.ppaibolsines.Estado.Data.Model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("RECIBIDO_EN_CM_DESTINO")
public class RecibidoEnCMDestino extends Estado {

    public RecibidoEnCMDestino() {
        super("Bolsin", "Bolsín recibido en la Comisión Médica destino", "Recibido en CM Destino");
    }
}
