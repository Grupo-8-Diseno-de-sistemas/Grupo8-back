package com.grupo8.ppaibolsines.Bolsin.Data.Model;

import com.grupo8.ppaibolsines.CambioEstadoBolsin.Data.Model.CambioEstadoBolsin;
import com.grupo8.ppaibolsines.ComisionMedica.Data.Model.ComisionMedica;
import com.grupo8.ppaibolsines.Empleado.Data.Model.Empleado;
import com.grupo8.ppaibolsines.Estado.Data.Model.Estado;
import com.grupo8.ppaibolsines.Remito.Data.Model.Remito;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bolsin")
@Getter
@Setter
@NoArgsConstructor
public class Bolsin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String numeroPrecinto;
    private String numeroBolsin;
    private Double peso;
    private LocalDate fecha;

    @ManyToOne
    private ComisionMedica cmOrigen;

    @ManyToOne
    private ComisionMedica cmDestino;

    @ManyToOne(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "estado_id")
    private Estado estado;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "bolsin_id")
    private List<Remito> remito = new ArrayList<>();

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "bolsin_id")
    private List<CambioEstadoBolsin> cambioEstado = new ArrayList<>();

    public Bolsin(String numeroPrecinto, String numeroBolsin, Double peso, ComisionMedica cmOrigen, ComisionMedica cmDestino) {
        this.numeroPrecinto = numeroPrecinto;
        this.numeroBolsin = numeroBolsin;
        this.peso = peso;
        this.cmOrigen = cmOrigen;
        this.cmDestino = cmDestino;
    }

    public Bolsin(String numeroPrecinto, String numeroBolsin, Double peso, LocalDate fecha, ComisionMedica cmOrigen, ComisionMedica cmDestino, Estado estado) {
        this.numeroPrecinto = numeroPrecinto;
        this.numeroBolsin = numeroBolsin;
        this.peso = peso;
        this.fecha = fecha;
        this.cmOrigen = cmOrigen;
        this.cmDestino = cmDestino;
        this.estado = estado;
    }

    public void recibirEnCMDestino(LocalDateTime fechaHoraActual, Empleado empleado) {
        if (this.estado == null) {
            throw new IllegalStateException("El bolsín no tiene un estado actual asignado.");
        }
        this.estado.recibirEnCMDestino(fechaHoraActual, empleado, this, this.cambioEstado, this.remito);
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public void setCambioEstado(CambioEstadoBolsin cambio) {
        if (cambio != null) {
            this.cambioEstado.add(cambio);
        }
    }

    public boolean sosEnviado() {
        return this.estado != null && this.estado.esEnviado();
    }

    public Estado getEstadoActual() {
        return this.estado;
    }

    public void asociarRemito(Remito remito) {
        this.remito.add(remito);
    }

    public ComisionMedica obtenerCMOrigen() {
        return this.cmOrigen;
    }

    public boolean esTuCMOrigen(ComisionMedica comisionMedica) {
        return this.cmOrigen != null && comisionMedica != null
                && this.cmOrigen.getId().equals(comisionMedica.getId());
    }

    public String getNroPrecinto() {
        return this.numeroPrecinto;
    }

    public String mostrarDatos() {
        return this.numeroPrecinto + " - " + this.numeroBolsin;
    }

    public ComisionMedica obtenerCMDestino() {
        return this.cmDestino;
    }

    public List<Remito> obtenerInformacionRemito() {
        return this.remito;
    }

    public void setDetalleBolsin(List<Remito> remitos) {
        this.remito = remitos;
    }

    public boolean esTuCMDestino(ComisionMedica comisionMedica) {
        return this.cmDestino != null && comisionMedica != null
                && this.cmDestino.getId().equals(comisionMedica.getId());
    }
}
