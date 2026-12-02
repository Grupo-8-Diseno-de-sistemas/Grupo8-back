package com.grupo8.ppaibolsines.Estado.Data.Model;

import com.grupo8.ppaibolsines.Bolsin.Data.Model.Bolsin;
import com.grupo8.ppaibolsines.CambioEstadoBolsin.Data.Model.CambioEstadoBolsin;
import com.grupo8.ppaibolsines.Empleado.Data.Model.Empleado;
import com.grupo8.ppaibolsines.Remito.Data.Model.Remito;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@DiscriminatorValue("ENVIADO")
public class Enviado extends Estado {

    public Enviado() {
        super("Bolsin", "Bolsín enviado hacia la Comisión Médica destino", "Enviado");
    }

    @Override
    public boolean esEnviado() {
        return true;
    }

    @Override
    public void recibirEnCMDestino(LocalDateTime fechaHoraActual,
                                   Empleado empleado,
                                   Bolsin bolsin,
                                   List<CambioEstadoBolsin> cambioEstadoBolsin,
                                   List<Remito> remitos) {
        CambioEstadoBolsin actual = buscarCambioEstadoActual(cambioEstadoBolsin);
        if (actual != null) {
            actual.setFechaHoraFin(fechaHoraActual);
        }

        RecibidoEnCMDestino nuevoEstado = crearEstado();
        CambioEstadoBolsin nuevoCE = crearCambioEstado(fechaHoraActual, empleado, nuevoEstado);

        asignarEstadoRemito(remitos);
        asignarEstadoDocumentacion(remitos, fechaHoraActual, empleado);

        bolsin.setEstado(nuevoEstado);
        bolsin.setCambioEstado(nuevoCE);
    }

    private CambioEstadoBolsin buscarCambioEstadoActual(List<CambioEstadoBolsin> cambioEstadoBolsin) {
        if (cambioEstadoBolsin == null) {
            return null;
        }
        return cambioEstadoBolsin.stream()
                .filter(CambioEstadoBolsin::sosActual)
                .findFirst()
                .orElse(null);
    }

    private RecibidoEnCMDestino crearEstado() {
        return new RecibidoEnCMDestino();
    }

    private CambioEstadoBolsin crearCambioEstado(LocalDateTime fechaHoraActual,
                                                 Empleado empleado,
                                                 RecibidoEnCMDestino nuevoEstado) {
        return new CambioEstadoBolsin(fechaHoraActual, empleado, nuevoEstado);
    }

    private void asignarEstadoRemito(List<Remito> remitos) {
        if (remitos == null) {
            return;
        }
        for (Remito remito : remitos) {
            remito.marcarRecibidoYAceptado();
        }
    }

    private void asignarEstadoDocumentacion(List<Remito> remitos,
                                            LocalDateTime fechaHoraActual,
                                            Empleado empleado) {
        if (remitos == null) {
            return;
        }
        for (Remito remito : remitos) {
            remito.actualizarEstadoDoc(fechaHoraActual, empleado);
        }
    }
}
