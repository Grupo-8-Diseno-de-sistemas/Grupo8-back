package com.grupo8.ppaibolsines.GestorRegBolsin.Service.implementations;

import com.grupo8.ppaibolsines.Bolsin.Data.Model.Bolsin;
import com.grupo8.ppaibolsines.Bolsin.Repository.IBolsinRepository;
import com.grupo8.ppaibolsines.ComisionMedica.Data.Model.ComisionMedica;
import com.grupo8.ppaibolsines.ComisionMedica.Repository.IComisionMedicaRepository;
import com.grupo8.ppaibolsines.DetalleRemito.Data.Model.DetalleRemito;
import com.grupo8.ppaibolsines.Empleado.Data.Model.Empleado;
import com.grupo8.ppaibolsines.GestorRegBolsin.Service.interfaces.IGestorRegBolsin;
import com.grupo8.ppaibolsines.Remito.Data.Model.Remito;
import com.grupo8.ppaibolsines.Sesion.Data.Model.Sesion;
import com.grupo8.ppaibolsines.Sesion.Repository.ISesionRepository;
import com.grupo8.ppaibolsines.Usuario.Data.Model.Usuario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class GestorRegBolsin implements IGestorRegBolsin {

    private static final Logger log = LoggerFactory.getLogger(GestorRegBolsin.class);

    private final IBolsinRepository bolsinRepository;
    private final ISesionRepository sesionRepository;
    private final IComisionMedicaRepository comisionMedicaRepository;

    @Autowired
    public GestorRegBolsin(IBolsinRepository bolsinRepository,
                           ISesionRepository sesionRepository,
                           IComisionMedicaRepository comisionMedicaRepository) {
        this.bolsinRepository = bolsinRepository;
        this.sesionRepository = sesionRepository;
        this.comisionMedicaRepository = comisionMedicaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Bolsin> registrarRecepcionBolsin(Long sesionId, String numeroPrecinto, Long cmOrigenId) {
        Sesion sesion = buscarSesionPorId(sesionId);
        ComisionMedica cmDestino = buscarCMDeUsuarioLogueado(sesion);
        ComisionMedica cmOrigen = cmOrigenId != null ? buscarComisionPorId(cmOrigenId) : null;
        return buscarBolsinesConEstadoEnviado(cmDestino, numeroPrecinto, cmOrigen);
    }

    @Override
    public ComisionMedica buscarCMDeUsuarioLogueado(Sesion sesion) {
        Usuario usuario = sesion.obtenerUsuarioLogueado();
        Empleado empleado = usuario.obtenerEmpleadoLogueado();
        return empleado.getCM();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Bolsin> buscarBolsinesConEstadoEnviado(Long cmDestinoId, String numeroPrecinto, Long cmOrigenId) {
        ComisionMedica cmDestino = buscarComisionPorId(cmDestinoId);
        ComisionMedica cmOrigen = cmOrigenId != null ? buscarComisionPorId(cmOrigenId) : null;
        return buscarBolsinesConEstadoEnviado(cmDestino, numeroPrecinto, cmOrigen);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Bolsin> buscarBolsinesConEstadoEnviado(ComisionMedica cmDestino, String numeroPrecinto, ComisionMedica cmOrigen) {
        String filtroPrecinto = numeroPrecinto != null ? numeroPrecinto.trim().toLowerCase() : null;

        List<Bolsin> bolsines = bolsinRepository.findByCmDestino(cmDestino).stream()
                .filter(Bolsin::sosEnviado)
                .filter(bolsin -> filtroPrecinto == null || filtroPrecinto.isBlank()
                        || (bolsin.getNumeroPrecinto() != null
                        && bolsin.getNumeroPrecinto().toLowerCase().contains(filtroPrecinto)))
                .filter(bolsin -> cmOrigen == null || bolsin.esTuCMOrigen(cmOrigen))
                .toList();

        bolsines.forEach(b -> b.getCambioEstado().size());
        return bolsines;
    }

    @Override
    @Transactional(readOnly = true)
    public Bolsin tomarSeleccionBolsin(Long bolsinId) {
        Bolsin bolsin = buscarBolsinPorId(bolsinId);
        inicializarDetalle(bolsin);
        return bolsin;
    }

    @Override
    public List<Remito> buscarRemitoBolsin(Bolsin bolsin) {
        return bolsin.obtenerInformacionRemito();
    }

    @Override
    public LocalDateTime buscarFechaYHoraActual() {
        return LocalDateTime.now();
    }

    @Override
    @Transactional
    public Bolsin tomarSeleccionConfirmacion(Long bolsinId, Long sesionId, int opcion) {
        if (opcion != 1) {
            throw new IllegalStateException(
                    "La opción " + opcion + " no está implementada en esta iteración del CU (solo opción 1)."
            );
        }

        Sesion sesion = buscarSesionPorId(sesionId);
        Empleado empleadoLogueado = sesion.obtenerUsuarioLogueado().obtenerEmpleadoLogueado();
        Bolsin bolsin = buscarBolsinPorId(bolsinId);

        LocalDateTime fechaHoraActual = buscarFechaYHoraActual();
        bolsin.recibirEnCMDestino(fechaHoraActual, empleadoLogueado);

        llamarCU29(bolsin);
        Bolsin guardado = finCU(bolsin);
        inicializarDetalle(guardado);
        return guardado;
    }

    @Override
    public String llamarCU29(Bolsin bolsin) {
        String cmOrigen = bolsin.obtenerCMOrigen() != null ? bolsin.obtenerCMOrigen().getNombre() : "CM Origen";
        String aviso = "CU 29 - Notificación enviada a " + cmOrigen
                + " informando la recepción del bolsín con precinto " + bolsin.getNroPrecinto() + ".";
        log.info(aviso);
        return aviso;
    }

    @Override
    public Bolsin finCU(Bolsin bolsin) {
        return bolsinRepository.saveAndFlush(bolsin);
    }

    private Bolsin buscarBolsinPorId(Long bolsinId) {
        return bolsinRepository.findById(bolsinId)
                .orElseThrow(() -> new IllegalArgumentException("No existe el bolsín con id " + bolsinId));
    }

    private Sesion buscarSesionPorId(Long sesionId) {
        return sesionRepository.findById(sesionId)
                .orElseThrow(() -> new IllegalArgumentException("No existe la sesión con id " + sesionId));
    }

    private ComisionMedica buscarComisionPorId(Long comisionId) {
        return comisionMedicaRepository.findById(comisionId)
                .orElseThrow(() -> new IllegalArgumentException("No existe la comisión médica con id " + comisionId));
    }

    private void inicializarDetalle(Bolsin bolsin) {
        bolsin.getCambioEstado().size();
        for (Remito remito : bolsin.obtenerInformacionRemito()) {
            for (DetalleRemito detalle : remito.getDetalleRemito()) {
                if (detalle.getDocumentacion() != null) {
                    detalle.getDocumentacion().getCambioEstadoDoc().size();
                }
            }
        }
    }
}
