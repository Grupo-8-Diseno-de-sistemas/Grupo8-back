package com.grupo8.ppaibolsines.Estado.Data.Model;

import com.grupo8.ppaibolsines.Bolsin.Data.Model.Bolsin;
import com.grupo8.ppaibolsines.CambioEstadoBolsin.Data.Model.CambioEstadoBolsin;
import com.grupo8.ppaibolsines.CambioEstadoDoc.Data.Model.CambioEstadoDoc;
import com.grupo8.ppaibolsines.Documentacion.Data.Model.Documentacion;
import com.grupo8.ppaibolsines.Empleado.Data.Model.Empleado;
import com.grupo8.ppaibolsines.Remito.Data.Model.Remito;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "estado")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_estado", discriminatorType = DiscriminatorType.STRING)
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class Estado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ambito;
    private String descripcion;
    private String nombre;

    protected Estado(String ambito, String descripcion, String nombre) {
        this.ambito = ambito;
        this.descripcion = descripcion;
        this.nombre = nombre;
    }

    public void recibirEnCMDestino(LocalDateTime fechaHoraActual,
                                   Empleado empleado,
                                   Bolsin bolsin,
                                   List<CambioEstadoBolsin> cambioEstadoBolsin,
                                   List<Remito> remitos) {
        throw new UnsupportedOperationException(
                "El estado '" + this.nombre + "' no permite recibir el bolsín en CM destino."
        );
    }

    public void marcarRecibidoYAceptado(Remito remito) {
        throw new UnsupportedOperationException(
                "El estado '" + this.nombre + "' no permite marcar el remito como recibido y aceptado."
        );
    }

    public void marcarRecibidaYAceptada(LocalDateTime fechaHoraActual,
                                        Empleado empleado,
                                        Documentacion doc,
                                        List<CambioEstadoDoc> cambioEstadoDoc) {
        throw new UnsupportedOperationException(
                "El estado '" + this.nombre + "' no permite marcar la documentación como recibida y aceptada."
        );
    }

    public boolean esEnviado() {
        return false;
    }
}
