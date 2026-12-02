package com.grupo8.ppaibolsines.Remito.Data.Model;

import com.grupo8.ppaibolsines.ComisionMedica.Data.Model.ComisionMedica;
import com.grupo8.ppaibolsines.DetalleRemito.Data.Model.DetalleRemito;
import com.grupo8.ppaibolsines.Documentacion.Data.Model.Documentacion;
import com.grupo8.ppaibolsines.Empleado.Data.Model.Empleado;
import com.grupo8.ppaibolsines.Estado.Data.Model.Estado;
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
@Table(name = "remito")
@Getter
@Setter
@NoArgsConstructor
public class Remito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String numero;
    private LocalDate fecha;

    @ManyToOne
    private ComisionMedica cmOrigen;

    @ManyToOne(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "estado_id")
    private Estado estado;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "remito_id")
    private List<DetalleRemito> detalleRemito = new ArrayList<>();

    public Remito(String numero, LocalDate fecha, ComisionMedica cmOrigen) {
        this.numero = numero;
        this.fecha = fecha;
        this.cmOrigen = cmOrigen;
    }

    public Remito(String numero, LocalDate fecha, ComisionMedica cmOrigen, Estado estado) {
        this.numero = numero;
        this.fecha = fecha;
        this.cmOrigen = cmOrigen;
        this.estado = estado;
    }

    public void marcarRecibidoYAceptado() {
        if (this.estado == null) {
            throw new IllegalStateException("El remito no tiene un estado actual asignado.");
        }
        this.estado.marcarRecibidoYAceptado(this);
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public void actualizarEstadoDoc(LocalDateTime fechaHoraActual, Empleado empleado) {
        for (DetalleRemito detalle : this.detalleRemito) {
            detalle.actualizarEstadoDoc(fechaHoraActual, empleado);
        }
    }

    public List<Documentacion> buscarDocumentacionIncluida() {
        return this.detalleRemito.stream()
                .map(DetalleRemito::getDocumentacion)
                .toList();
    }

    public boolean estasGenerado() {
        return this.estado != null;
    }

    public String getDatosRemito() {
        return this.numero + " - " + this.fecha;
    }

    public void modificarDocumentacionIncluida(List<DetalleRemito> detalleRemitos) {
        this.detalleRemito = detalleRemitos;
    }

    public String mostrarInformacionRemito() {
        return getDatosRemito();
    }

    public boolean tenesEstaCMDestino(ComisionMedica comisionMedica) {
        return this.detalleRemito.stream()
                .map(DetalleRemito::getAreaCMCDestino)
                .filter(cm -> cm != null)
                .anyMatch(cm -> cm.getId().equals(comisionMedica.getId()));
    }

    public boolean tenesEstaCMOrigen(ComisionMedica comisionMedica) {
        return this.cmOrigen != null && comisionMedica != null
                && this.cmOrigen.getId().equals(comisionMedica.getId());
    }

    public void tomarDocumentacion(DetalleRemito detalleRemito) {
        this.detalleRemito.add(detalleRemito);
    }
}
