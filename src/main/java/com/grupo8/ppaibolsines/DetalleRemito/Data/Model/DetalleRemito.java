package com.grupo8.ppaibolsines.DetalleRemito.Data.Model;

import com.grupo8.ppaibolsines.ComisionMedica.Data.Model.ComisionMedica;
import com.grupo8.ppaibolsines.Documentacion.Data.Model.Documentacion;
import com.grupo8.ppaibolsines.Empleado.Data.Model.Empleado;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "detalle_remito")
@Getter
@Setter
@NoArgsConstructor
public class DetalleRemito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private ComisionMedica areaCMCDestino;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Documentacion documentacion;

    public DetalleRemito(ComisionMedica areaCMCDestino, Documentacion documentacion) {
        this.areaCMCDestino = areaCMCDestino;
        this.documentacion = documentacion;
    }

    public void actualizarEstadoDoc(LocalDateTime fechaHoraActual, Empleado empleado) {
        if (this.documentacion != null) {
            this.documentacion.marcarRecibidaYAceptada(fechaHoraActual, empleado);
        }
    }

    public String mostrarDocumentacion() {
        return this.documentacion.getDatosDocumentacion();
    }
}
