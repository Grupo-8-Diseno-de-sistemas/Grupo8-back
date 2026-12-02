package com.grupo8.ppaibolsines.CambioEstadoDoc.Mappers;

import com.grupo8.ppaibolsines.CambioEstadoDoc.Data.Model.CambioEstadoDoc;
import com.grupo8.ppaibolsines.Empleado.Data.Model.Empleado;
import com.grupo8.ppaibolsines.Shared.Controllers.response.CambioEstadoResponse;

public class CambioEstadoDocMapper {

    public CambioEstadoResponse toResponse(CambioEstadoDoc cambioEstadoDoc) {
        Empleado empleado = cambioEstadoDoc.getResponsableCE();
        String nombreCompleto = empleado != null ? empleado.getNombre() + " " + empleado.getApellido() : null;

        return new CambioEstadoResponse(
                cambioEstadoDoc.getFechaHoraInicio(),
                cambioEstadoDoc.getEstado() != null ? cambioEstadoDoc.getEstado().getNombre() : null,
                nombreCompleto
        );
    }
}
