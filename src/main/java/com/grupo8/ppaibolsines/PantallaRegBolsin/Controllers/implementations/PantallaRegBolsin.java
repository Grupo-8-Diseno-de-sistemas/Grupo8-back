package com.grupo8.ppaibolsines.PantallaRegBolsin.Controllers.implementations;

import com.grupo8.ppaibolsines.Bolsin.Controllers.response.BolsinDetalleResponse;
import com.grupo8.ppaibolsines.Bolsin.Controllers.response.BolsinResponse;
import com.grupo8.ppaibolsines.Bolsin.Data.Model.Bolsin;
import com.grupo8.ppaibolsines.Bolsin.Mappers.BolsinMapper;
import com.grupo8.ppaibolsines.GestorRegBolsin.Service.interfaces.IGestorRegBolsin;
import com.grupo8.ppaibolsines.PantallaRegBolsin.Controllers.interfaces.IPantallaRegBolsin;
import com.grupo8.ppaibolsines.PantallaRegBolsin.Controllers.request.RegistrarRecepcionRequest;
import com.grupo8.ppaibolsines.PantallaRegBolsin.Controllers.response.RecepcionResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/bolsines")
public class PantallaRegBolsin implements IPantallaRegBolsin {

    private final IGestorRegBolsin gestorRegBolsin;
    private final BolsinMapper bolsinMapper;

    @Autowired
    public PantallaRegBolsin(IGestorRegBolsin gestorRegBolsin) {
        this.gestorRegBolsin = gestorRegBolsin;
        this.bolsinMapper = new BolsinMapper();
    }

    @Override
    @GetMapping
    public ResponseEntity<List<BolsinResponse>> listarBolsinesEnviados(
            @RequestParam(value = "sesionId", required = false) Long sesionId,
            @RequestParam(value = "cmDestino", required = false) Long cmDestinoId,
            @RequestParam(value = "nroPrecinto", required = false) String nroPrecinto,
            @RequestParam(value = "precinto", required = false) String precinto,
            @RequestParam(value = "cmOrigenId", required = false) Long cmOrigenId,
            @RequestParam(value = "cmOrigen", required = false) Long cmOrigen) {

        String precintoFiltro = nroPrecinto != null ? nroPrecinto : precinto;
        Long cmOrigenFiltro = cmOrigenId != null ? cmOrigenId : cmOrigen;

        List<Bolsin> bolsines;
        if (sesionId != null) {
            bolsines = gestorRegBolsin.registrarRecepcionBolsin(sesionId, precintoFiltro, cmOrigenFiltro);
        } else if (cmDestinoId != null) {
            bolsines = gestorRegBolsin.buscarBolsinesConEstadoEnviado(cmDestinoId, precintoFiltro, cmOrigenFiltro);
        } else {
            throw new IllegalStateException("Debe especificar el parámetro 'sesionId' o 'cmDestino'.");
        }

        return ResponseEntity.ok(bolsines.stream().map(bolsinMapper::toResponse).toList());
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<BolsinDetalleResponse> obtenerDetalleBolsin(@PathVariable Long id) {
        Bolsin bolsin = gestorRegBolsin.tomarSeleccionBolsin(id);
        gestorRegBolsin.buscarRemitoBolsin(bolsin);
        return ResponseEntity.ok(bolsinMapper.toDetalleResponse(bolsin));
    }

    @Override
    @PutMapping("/{id}/recepcion")
    public ResponseEntity<RecepcionResponse> registrarRecepcionBolsin(
            @PathVariable Long id,
            @RequestBody RegistrarRecepcionRequest request) {

        if (request == null || request.sesionId() == null) {
            throw new IllegalStateException("Debe informar la sesión activa del empleado.");
        }

        Bolsin bolsin = gestorRegBolsin.tomarSeleccionConfirmacion(id, request.sesionId(), request.opcion());
        String cmOrigen = bolsin.obtenerCMOrigen() != null ? bolsin.obtenerCMOrigen().getNombre() : "CM Origen";
        String notificacionCU29 = "CU 29 - Notificación enviada a " + cmOrigen
                + " informando la recepción del bolsín con precinto " + bolsin.getNroPrecinto() + ".";

        RecepcionResponse response = new RecepcionResponse(
                true,
                "Recepción de bolsín registrada exitosamente.",
                notificacionCU29,
                bolsinMapper.toDetalleResponse(bolsin)
        );
        return ResponseEntity.ok(response);
    }
}
