package com.grupo8.ppaibolsines.Estado.Data.Model;

import com.grupo8.ppaibolsines.Remito.Data.Model.Remito;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("EN_BOLSIN_ENVIADO_REMITO")
public class EnBolsinEnviadoRemito extends Estado {

    public EnBolsinEnviadoRemito() {
        super("Remito", "Remito incluido en un bolsín enviado", "En Bolsín Enviado");
    }

    @Override
    public void marcarRecibidoYAceptado(Remito remito) {
        RecibidoYAceptado nuevoEstado = crearEstado();
        remito.setEstado(nuevoEstado);
    }

    private RecibidoYAceptado crearEstado() {
        return new RecibidoYAceptado();
    }
}
