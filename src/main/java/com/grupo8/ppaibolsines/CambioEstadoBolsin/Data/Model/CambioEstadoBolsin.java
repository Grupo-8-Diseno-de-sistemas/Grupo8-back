package com.grupo8.ppaibolsines.CambioEstadoBolsin.Data.Model;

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
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "cambio_estado_bolsin")
@Getter
@Setter
@NoArgsConstructor
public class CambioEstadoBolsin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime fechaHoraInicio;
    private LocalDateTime fechaHoraFin;

    @ManyToOne(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "estado_id")
    private Estado estado;

    @ManyToOne
    @JoinColumn(name = "responsable_ce_id")
    private Empleado responsableCE;

    public CambioEstadoBolsin(LocalDateTime fechaHoraActual, Empleado empleado, Estado estado) {
        this.fechaHoraInicio = fechaHoraActual;
        this.fechaHoraFin = null;
        this.responsableCE = empleado;
        this.estado = estado;
    }

    public boolean sosActual() {
        return this.fechaHoraFin == null;
    }

    public void setFechaHoraFin(LocalDateTime fechaHoraFin) {
        this.fechaHoraFin = fechaHoraFin;
    }

    public boolean sosEnviado() {
        return this.estado != null && this.estado.esEnviado();
    }
}
