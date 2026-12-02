package com.grupo8.ppaibolsines.GestorRegBolsin.Service.interfaces;

import com.grupo8.ppaibolsines.Bolsin.Data.Model.Bolsin;
import com.grupo8.ppaibolsines.ComisionMedica.Data.Model.ComisionMedica;
import com.grupo8.ppaibolsines.Remito.Data.Model.Remito;
import com.grupo8.ppaibolsines.Sesion.Data.Model.Sesion;

import java.time.LocalDateTime;
import java.util.List;

public interface IGestorRegBolsin {

    List<Bolsin> registrarRecepcionBolsin(Long sesionId, String numeroPrecinto, Long cmOrigenId);

    ComisionMedica buscarCMDeUsuarioLogueado(Sesion sesion);

    List<Bolsin> buscarBolsinesConEstadoEnviado(Long cmDestinoId, String numeroPrecinto, Long cmOrigenId);

    List<Bolsin> buscarBolsinesConEstadoEnviado(ComisionMedica cmDestino, String numeroPrecinto, ComisionMedica cmOrigen);

    Bolsin tomarSeleccionBolsin(Long bolsinId);

    List<Remito> buscarRemitoBolsin(Bolsin bolsin);

    LocalDateTime buscarFechaYHoraActual();

    Bolsin tomarSeleccionConfirmacion(Long bolsinId, Long sesionId, int opcion);

    String llamarCU29(Bolsin bolsin);

    Bolsin finCU(Bolsin bolsin);
}
