package com.grupo8.ppaibolsines.Documentacion.Data.Model;

import com.grupo8.ppaibolsines.CambioEstadoDoc.Data.Model.CambioEstadoDoc;
import com.grupo8.ppaibolsines.Empleado.Data.Model.Empleado;
import com.grupo8.ppaibolsines.Estado.Data.Model.Estado;
import com.grupo8.ppaibolsines.TipoDocumento.Data.Model.TipoDocumento;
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
@Table(name = "documentacion")
@Getter
@Setter
@NoArgsConstructor
public class Documentacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String asunto;
    private LocalDate fechaPase;
    private String numero;

    @ManyToOne
    private TipoDocumento tipoDocumento;

    @ManyToOne(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "estado_id")
    private Estado estado;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "documentacion_id")
    private List<CambioEstadoDoc> cambioEstadoDoc = new ArrayList<>();

    public Documentacion(String asunto, LocalDate fechaPase, String numero, TipoDocumento tipoDocumento) {
        this.asunto = asunto;
        this.fechaPase = fechaPase;
        this.numero = numero;
        this.tipoDocumento = tipoDocumento;
    }

    public Documentacion(String asunto, LocalDate fechaPase, String numero, TipoDocumento tipoDocumento, Estado estado) {
        this.asunto = asunto;
        this.fechaPase = fechaPase;
        this.numero = numero;
        this.tipoDocumento = tipoDocumento;
        this.estado = estado;
    }

    public void marcarRecibidaYAceptada(LocalDateTime fechaHoraActual, Empleado empleado) {
        if (this.estado == null) {
            throw new IllegalStateException("La documentación no tiene un estado actual asignado.");
        }
        this.estado.marcarRecibidaYAceptada(fechaHoraActual, empleado, this, this.cambioEstadoDoc);
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public void setCambioEstado(CambioEstadoDoc cambio) {
        if (cambio != null) {
            this.cambioEstadoDoc.add(cambio);
        }
    }

    public Estado getEstadoActual() {
        return this.estado;
    }

    public String getDatosDocumentacion() {
        return this.numero + " - " + this.asunto;
    }

    public String mostrarTipoDocumentacion() {
        return this.tipoDocumento != null ? this.tipoDocumento.getNombre() : null;
    }
}
