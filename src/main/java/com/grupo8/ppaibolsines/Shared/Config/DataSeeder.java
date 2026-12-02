package com.grupo8.ppaibolsines.Shared.Config;

import com.grupo8.ppaibolsines.Bolsin.Data.Model.Bolsin;
import com.grupo8.ppaibolsines.Bolsin.Repository.IBolsinRepository;
import com.grupo8.ppaibolsines.CambioEstadoBolsin.Data.Model.CambioEstadoBolsin;
import com.grupo8.ppaibolsines.CambioEstadoDoc.Data.Model.CambioEstadoDoc;
import com.grupo8.ppaibolsines.ComisionMedica.Data.Model.ComisionMedica;
import com.grupo8.ppaibolsines.ComisionMedica.Repository.IComisionMedicaRepository;
import com.grupo8.ppaibolsines.DetalleRemito.Data.Model.DetalleRemito;
import com.grupo8.ppaibolsines.Documentacion.Data.Model.Documentacion;
import com.grupo8.ppaibolsines.Empleado.Data.Model.Empleado;
import com.grupo8.ppaibolsines.Empleado.Repository.IEmpleadoRepository;
import com.grupo8.ppaibolsines.Estado.Data.Model.CreadoBolsin;
import com.grupo8.ppaibolsines.Estado.Data.Model.EnBolsinEnviadoDoc;
import com.grupo8.ppaibolsines.Estado.Data.Model.EnBolsinEnviadoRemito;
import com.grupo8.ppaibolsines.Estado.Data.Model.Enviado;
import com.grupo8.ppaibolsines.Estado.Data.Model.Registrada;
import com.grupo8.ppaibolsines.Remito.Data.Model.Remito;
import com.grupo8.ppaibolsines.Sesion.Data.Model.Sesion;
import com.grupo8.ppaibolsines.Sesion.Repository.ISesionRepository;
import com.grupo8.ppaibolsines.TipoDocumento.Data.Model.TipoDocumento;
import com.grupo8.ppaibolsines.TipoDocumento.Repository.ITipoDocumentoRepository;
import com.grupo8.ppaibolsines.Usuario.Data.Model.Usuario;
import com.grupo8.ppaibolsines.Usuario.Repository.IUsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final IComisionMedicaRepository comisionMedicaRepository;
    private final IEmpleadoRepository empleadoRepository;
    private final IUsuarioRepository usuarioRepository;
    private final ISesionRepository sesionRepository;
    private final ITipoDocumentoRepository tipoDocumentoRepository;
    private final IBolsinRepository bolsinRepository;

    public DataSeeder(IComisionMedicaRepository comisionMedicaRepository,
                      IEmpleadoRepository empleadoRepository,
                      IUsuarioRepository usuarioRepository,
                      ISesionRepository sesionRepository,
                      ITipoDocumentoRepository tipoDocumentoRepository,
                      IBolsinRepository bolsinRepository) {
        this.comisionMedicaRepository = comisionMedicaRepository;
        this.empleadoRepository = empleadoRepository;
        this.usuarioRepository = usuarioRepository;
        this.sesionRepository = sesionRepository;
        this.tipoDocumentoRepository = tipoDocumentoRepository;
        this.bolsinRepository = bolsinRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (bolsinRepository.count() > 0) {
            log.info("DataSeeder: datos ya existentes en PostgreSQL, se omite la carga inicial.");
            return;
        }

        // 1. Comisiones Médicas
        ComisionMedica cmCentral = comisionMedicaRepository.save(
                new ComisionMedica("CMC-01", "Av. Belgrano 1245, CABA", "cmc01@srt.gob.ar",
                        "Comisión Médica Central (CABA)", "011-4321-1000")
        );
        ComisionMedica cmCordoba = comisionMedicaRepository.save(
                new ComisionMedica("CMJ-CBA", "Av. Colón 520, Córdoba", "cmjcba@srt.gob.ar",
                        "Comisión Médica Jurisdiccional Córdoba", "0351-422-3300")
        );
        ComisionMedica cmRosario = comisionMedicaRepository.save(
                new ComisionMedica("CMJ-ROS", "Bv. Oroño 890, Rosario", "cmjros@srt.gob.ar",
                        "Comisión Médica Jurisdiccional Rosario", "0341-440-5500")
        );

        // 2. Empleados y Usuarios
        Empleado empDestino = new Empleado("Pérez", "jperez@srt.gob.ar", "Juan", cmCentral);
        empDestino.setPerfiles(List.of("EB"));
        empDestino = empleadoRepository.save(empDestino);

        Empleado empOrigenCba = new Empleado("Gómez", "mgomez@srt.gob.ar", "María", cmCordoba);
        empOrigenCba.setPerfiles(List.of("EB"));
        empOrigenCba = empleadoRepository.save(empOrigenCba);

        Empleado empOrigenRos = new Empleado("López", "clopez@srt.gob.ar", "Carlos", cmRosario);
        empOrigenRos.setPerfiles(List.of("EB"));
        empOrigenRos = empleadoRepository.save(empOrigenRos);

        Usuario usuarioDestino = usuarioRepository.save(new Usuario("jperez", "1234", empDestino));
        usuarioRepository.save(new Usuario("mgomez", "1234", empOrigenCba));
        usuarioRepository.save(new Usuario("clopez", "1234", empOrigenRos));

        sesionRepository.save(new Sesion(usuarioDestino, LocalDateTime.now().minusHours(1)));

        // 3. Tipos de Documento
        TipoDocumento tipoDictamen = tipoDocumentoRepository.save(
                new TipoDocumento("Dictamen emitido por comisión médica", "Dictamen Médico")
        );
        TipoDocumento tipoEstudio = tipoDocumentoRepository.save(
                new TipoDocumento("Estudio médico complementario", "Estudio Complementario")
        );
        TipoDocumento tipoCartaDoc = tipoDocumentoRepository.save(
                new TipoDocumento("Notificación fehaciente por carta documento", "Carta Documento")
        );

        LocalDateTime haceDosDias = LocalDateTime.now().minusDays(2);
        LocalDateTime haceUnDia = LocalDateTime.now().minusDays(1);
        LocalDateTime haceDoceHoras = LocalDateTime.now().minusHours(12);

        // 4. Bolsín 1 (Enviado desde CMJ Córdoba hacia CM Central)
        Documentacion doc1 = crearDocumentacionEnviada(
                "Dictamen Incapacidad Laboral - Exp. 45120",
                LocalDate.now().minusDays(3),
                "DOC-2026-101",
                tipoDictamen,
                haceDosDias,
                haceUnDia,
                empOrigenCba
        );
        Documentacion doc2 = crearDocumentacionEnviada(
                "Resonancia Magnética Columna - Exp. 45120",
                LocalDate.now().minusDays(3),
                "DOC-2026-102",
                tipoEstudio,
                haceDosDias,
                haceUnDia,
                empOrigenCba
        );
        Documentacion doc3 = crearDocumentacionEnviada(
                "Notificación Audiencia Médica - Exp. 45189",
                LocalDate.now().minusDays(2),
                "DOC-2026-103",
                tipoCartaDoc,
                haceDosDias,
                haceUnDia,
                empOrigenCba
        );

        Remito remito1 = new Remito("REM-2026-001", LocalDate.now().minusDays(1), cmCordoba, new EnBolsinEnviadoRemito());
        remito1.tomarDocumentacion(new DetalleRemito(cmCentral, doc1));
        remito1.tomarDocumentacion(new DetalleRemito(cmCentral, doc2));

        Remito remito2 = new Remito("REM-2026-002", LocalDate.now().minusDays(1), cmCordoba, new EnBolsinEnviadoRemito());
        remito2.tomarDocumentacion(new DetalleRemito(cmCentral, doc3));

        Enviado estadoEnviadoBolsin1 = new Enviado();
        Bolsin bolsin1 = new Bolsin(
                "PREC-001-2026",
                "BOL-2026-001",
                1250.0,
                LocalDate.now().minusDays(1),
                cmCordoba,
                cmCentral,
                estadoEnviadoBolsin1
        );
        CambioEstadoBolsin ceCreado1 = new CambioEstadoBolsin(haceDosDias, empOrigenCba, new CreadoBolsin());
        ceCreado1.setFechaHoraFin(haceUnDia);
        CambioEstadoBolsin ceEnviado1 = new CambioEstadoBolsin(haceUnDia, empOrigenCba, estadoEnviadoBolsin1);
        bolsin1.setCambioEstado(ceCreado1);
        bolsin1.setCambioEstado(ceEnviado1);
        bolsin1.asociarRemito(remito1);
        bolsin1.asociarRemito(remito2);
        bolsinRepository.save(bolsin1);

        // 5. Bolsín 2 (Enviado desde CMJ Rosario hacia CM Central)
        Documentacion doc4 = crearDocumentacionEnviada(
                "Dictamen Revisión Médica - Exp. 48201",
                LocalDate.now().minusDays(2),
                "DOC-2026-201",
                tipoDictamen,
                haceDosDias,
                haceDoceHoras,
                empOrigenRos
        );
        Documentacion doc5 = crearDocumentacionEnviada(
                "Electromiografía Miembro Superior - Exp. 48201",
                LocalDate.now().minusDays(2),
                "DOC-2026-202",
                tipoEstudio,
                haceDosDias,
                haceDoceHoras,
                empOrigenRos
        );

        Remito remito3 = new Remito("REM-2026-003", LocalDate.now().minusDays(1), cmRosario, new EnBolsinEnviadoRemito());
        remito3.tomarDocumentacion(new DetalleRemito(cmCentral, doc4));
        remito3.tomarDocumentacion(new DetalleRemito(cmCentral, doc5));

        Enviado estadoEnviadoBolsin2 = new Enviado();
        Bolsin bolsin2 = new Bolsin(
                "PREC-002-2026",
                "BOL-2026-002",
                840.0,
                LocalDate.now().minusDays(1),
                cmRosario,
                cmCentral,
                estadoEnviadoBolsin2
        );
        CambioEstadoBolsin ceCreado2 = new CambioEstadoBolsin(haceDosDias, empOrigenRos, new CreadoBolsin());
        ceCreado2.setFechaHoraFin(haceDoceHoras);
        CambioEstadoBolsin ceEnviado2 = new CambioEstadoBolsin(haceDoceHoras, empOrigenRos, estadoEnviadoBolsin2);
        bolsin2.setCambioEstado(ceCreado2);
        bolsin2.setCambioEstado(ceEnviado2);
        bolsin2.asociarRemito(remito3);
        bolsinRepository.save(bolsin2);

        log.info("DataSeeder: se cargaron 2 bolsines en estado Enviado hacia {} (usuario demo: jperez / 1234).",
                cmCentral.getNombre());
    }

    private Documentacion crearDocumentacionEnviada(String asunto,
                                                    LocalDate fechaPase,
                                                    String numero,
                                                    TipoDocumento tipoDocumento,
                                                    LocalDateTime fechaRegistro,
                                                    LocalDateTime fechaEnvio,
                                                    Empleado responsable) {
        EnBolsinEnviadoDoc estadoDoc = new EnBolsinEnviadoDoc();
        Documentacion doc = new Documentacion(asunto, fechaPase, numero, tipoDocumento, estadoDoc);

        CambioEstadoDoc ceRegistrada = new CambioEstadoDoc(fechaRegistro, responsable, new Registrada());
        ceRegistrada.setFechaHoraFin(fechaEnvio);
        CambioEstadoDoc ceEnviada = new CambioEstadoDoc(fechaEnvio, responsable, estadoDoc);

        doc.setCambioEstado(ceRegistrada);
        doc.setCambioEstado(ceEnviada);
        return doc;
    }
}
