package com.grupo8.ppaibolsines.Estado.Data.Model;

import com.grupo8.ppaibolsines.CambioEstadoDoc.Data.Model.CambioEstadoDoc;
import com.grupo8.ppaibolsines.Documentacion.Data.Model.Documentacion;
import com.grupo8.ppaibolsines.Empleado.Data.Model.Empleado;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@DiscriminatorValue("EN_BOLSIN_ENVIADO_DOC")
public class EnBolsinEnviadoDoc extends Estado {

    public EnBolsinEnviadoDoc() {
        super("Documentacion", "Documentación incluida en un bolsín enviado", "En Bolsín Enviado");
    }

    @Override
    public void marcarRecibidaYAceptada(LocalDateTime fechaHoraActual,
                                        Empleado empleado,
                                        Documentacion doc,
                                        List<CambioEstadoDoc> cambioEstadoDoc) {
        CambioEstadoDoc actual = buscarCambioEstadoActual(cambioEstadoDoc);
        if (actual != null) {
            actual.setFechaHoraFin(fechaHoraActual);
        }

        RecibidaYAceptada nuevoEstado = crearEstado();
        CambioEstadoDoc nuevoCE = crearCambioEstado(fechaHoraActual, empleado, nuevoEstado);

        doc.setEstado(nuevoEstado);
        doc.setCambioEstado(nuevoCE);
    }

    private CambioEstadoDoc buscarCambioEstadoActual(List<CambioEstadoDoc> cambioEstadoDoc) {
        if (cambioEstadoDoc == null) {
            return null;
        }
        return cambioEstadoDoc.stream()
                .filter(CambioEstadoDoc::sosActual)
                .findFirst()
                .orElse(null);
    }

    private RecibidaYAceptada crearEstado() {
        return new RecibidaYAceptada();
    }

    private CambioEstadoDoc crearCambioEstado(LocalDateTime fechaHoraActual,
                                              Empleado empleado,
                                              RecibidaYAceptada nuevoEstado) {
        return new CambioEstadoDoc(fechaHoraActual, empleado, nuevoEstado);
    }
}
