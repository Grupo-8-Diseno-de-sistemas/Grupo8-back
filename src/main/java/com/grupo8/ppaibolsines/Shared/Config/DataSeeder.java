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
import com.grupo8.ppaibolsines.Estado.Data.Model.Cancelado;
import com.grupo8.ppaibolsines.Estado.Data.Model.Cerrado;
import com.grupo8.ppaibolsines.Estado.Data.Model.CreadoBolsin;
import com.grupo8.ppaibolsines.Estado.Data.Model.CreadoRemito;
import com.grupo8.ppaibolsines.Estado.Data.Model.DeBajaBolsin;
import com.grupo8.ppaibolsines.Estado.Data.Model.DeBajaDoc;
import com.grupo8.ppaibolsines.Estado.Data.Model.EnBolsinEnviadoDoc;
import com.grupo8.ppaibolsines.Estado.Data.Model.EnBolsinEnviadoRemito;
import com.grupo8.ppaibolsines.Estado.Data.Model.EnBolsinSalienteDoc;
import com.grupo8.ppaibolsines.Estado.Data.Model.EnBolsinSalienteRemito;
import com.grupo8.ppaibolsines.Estado.Data.Model.EnRemito;
import com.grupo8.ppaibolsines.Estado.Data.Model.Enviado;
import com.grupo8.ppaibolsines.Estado.Data.Model.Estado;
import com.grupo8.ppaibolsines.Estado.Data.Model.RecibidaYAceptada;
import com.grupo8.ppaibolsines.Estado.Data.Model.RecibidoEnCMDestino;
import com.grupo8.ppaibolsines.Estado.Data.Model.RecibidoYAceptado;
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

        // 1. Comisiones Médicas (5)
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
        ComisionMedica cmMendoza = comisionMedicaRepository.save(
                new ComisionMedica("CMJ-MZA", "Av. San Martín 1140, Mendoza", "cmjmza@srt.gob.ar",
                        "Comisión Médica Jurisdiccional Mendoza", "0261-423-8800")
        );
        ComisionMedica cmTucuman = comisionMedicaRepository.save(
                new ComisionMedica("CMJ-TUC", "25 de Mayo 410, San Miguel de Tucumán", "cmjtuc@srt.gob.ar",
                        "Comisión Médica Jurisdiccional Tucumán", "0381-430-2200")
        );

        // 2. Empleados y Usuarios (5)
        Empleado empDestino = crearEmpleado("Pérez", "jperez@srt.gob.ar", "Juan", cmCentral);
        Empleado empOrigenCba = crearEmpleado("Gómez", "mgomez@srt.gob.ar", "María", cmCordoba);
        Empleado empOrigenRos = crearEmpleado("López", "clopez@srt.gob.ar", "Carlos", cmRosario);
        Empleado empOrigenMza = crearEmpleado("Martínez", "lmartinez@srt.gob.ar", "Lucía", cmMendoza);
        Empleado empOrigenTuc = crearEmpleado("Fernández", "rfernandez@srt.gob.ar", "Roberto", cmTucuman);

        Usuario usuarioDestino = usuarioRepository.save(new Usuario("jperez", "1234", empDestino));
        usuarioRepository.save(new Usuario("mgomez", "1234", empOrigenCba));
        usuarioRepository.save(new Usuario("clopez", "1234", empOrigenRos));
        usuarioRepository.save(new Usuario("lmartinez", "1234", empOrigenMza));
        usuarioRepository.save(new Usuario("rfernandez", "1234", empOrigenTuc));

        sesionRepository.save(new Sesion(usuarioDestino, LocalDateTime.now().minusHours(1)));

        // 3. Tipos de Documento (5)
        TipoDocumento tipoDictamen = tipoDocumentoRepository.save(
                new TipoDocumento("Dictamen emitido por comisión médica", "Dictamen Médico")
        );
        TipoDocumento tipoEstudio = tipoDocumentoRepository.save(
                new TipoDocumento("Estudio médico complementario", "Estudio Complementario")
        );
        TipoDocumento tipoCartaDoc = tipoDocumentoRepository.save(
                new TipoDocumento("Notificación fehaciente por carta documento", "Carta Documento")
        );
        TipoDocumento tipoHistoria = tipoDocumentoRepository.save(
                new TipoDocumento("Historia clínica certificada por prestador", "Historia Clínica")
        );
        TipoDocumento tipoPericial = tipoDocumentoRepository.save(
                new TipoDocumento("Informe pericial técnico o médico", "Informe Pericial")
        );

        LocalDateTime ahora = LocalDateTime.now();

        // =========================================================================
        // 7 BOLSINES EN ESTADO "ENVIADO" HACIA CM CENTRAL (CMC-01)
        // =========================================================================

        // Bolsín 1: Córdoba -> Central (2 remitos, 4 docs)
        guardarBolsinEnviado(
                "PREC-001-2026", "BOL-2026-001", 1250.0,
                cmCordoba, cmCentral, empOrigenCba,
                ahora.minusDays(3), ahora.minusDays(2),
                List.of(
                        crearRemitoEnviado("REM-2026-001", LocalDate.now().minusDays(2), cmCordoba, cmCentral, List.of(
                                crearDocEnviada("Dictamen Incapacidad Laboral - Exp. 45120", LocalDate.now().minusDays(4), "DOC-2026-101", tipoDictamen, ahora.minusDays(3), ahora.minusDays(2), empOrigenCba),
                                crearDocEnviada("Resonancia Magnética Columna - Exp. 45120", LocalDate.now().minusDays(4), "DOC-2026-102", tipoEstudio, ahora.minusDays(3), ahora.minusDays(2), empOrigenCba)
                        )),
                        crearRemitoEnviado("REM-2026-002", LocalDate.now().minusDays(2), cmCordoba, cmCentral, List.of(
                                crearDocEnviada("Notificación Audiencia Médica - Exp. 45189", LocalDate.now().minusDays(3), "DOC-2026-103", tipoCartaDoc, ahora.minusDays(3), ahora.minusDays(2), empOrigenCba),
                                crearDocEnviada("Historia Clínica Traumatología - Exp. 45189", LocalDate.now().minusDays(3), "DOC-2026-104", tipoHistoria, ahora.minusDays(3), ahora.minusDays(2), empOrigenCba)
                        ))
                )
        );

        // Bolsín 2: Rosario -> Central (2 remitos, 3 docs)
        guardarBolsinEnviado(
                "PREC-002-2026", "BOL-2026-002", 840.0,
                cmRosario, cmCentral, empOrigenRos,
                ahora.minusDays(2), ahora.minusHours(20),
                List.of(
                        crearRemitoEnviado("REM-2026-003", LocalDate.now().minusDays(1), cmRosario, cmCentral, List.of(
                                crearDocEnviada("Dictamen Revisión Médica - Exp. 48201", LocalDate.now().minusDays(3), "DOC-2026-201", tipoDictamen, ahora.minusDays(2), ahora.minusHours(20), empOrigenRos),
                                crearDocEnviada("Electromiografía Miembro Superior - Exp. 48201", LocalDate.now().minusDays(3), "DOC-2026-202", tipoEstudio, ahora.minusDays(2), ahora.minusHours(20), empOrigenRos)
                        )),
                        crearRemitoEnviado("REM-2026-004", LocalDate.now().minusDays(1), cmRosario, cmCentral, List.of(
                                crearDocEnviada("Informe Pericial Hipoacusia - Exp. 48244", LocalDate.now().minusDays(2), "DOC-2026-203", tipoPericial, ahora.minusDays(2), ahora.minusHours(20), empOrigenRos)
                        ))
                )
        );

        // Bolsín 3: Mendoza -> Central (2 remitos, 4 docs)
        guardarBolsinEnviado(
                "PREC-003-2026", "BOL-2026-003", 1580.0,
                cmMendoza, cmCentral, empOrigenMza,
                ahora.minusDays(4), ahora.minusDays(1),
                List.of(
                        crearRemitoEnviado("REM-2026-005", LocalDate.now().minusDays(1), cmMendoza, cmCentral, List.of(
                                crearDocEnviada("Dictamen Divergencia en Alta - Exp. 51012", LocalDate.now().minusDays(5), "DOC-2026-301", tipoDictamen, ahora.minusDays(4), ahora.minusDays(1), empOrigenMza),
                                crearDocEnviada("Tomografía Computada Cráneo - Exp. 51012", LocalDate.now().minusDays(5), "DOC-2026-302", tipoEstudio, ahora.minusDays(4), ahora.minusDays(1), empOrigenMza)
                        )),
                        crearRemitoEnviado("REM-2026-006", LocalDate.now().minusDays(1), cmMendoza, cmCentral, List.of(
                                crearDocEnviada("Historia Clínica Hospital Central - Exp. 51077", LocalDate.now().minusDays(4), "DOC-2026-303", tipoHistoria, ahora.minusDays(4), ahora.minusDays(1), empOrigenMza),
                                crearDocEnviada("Carta Documento Citación Junta - Exp. 51077", LocalDate.now().minusDays(4), "DOC-2026-304", tipoCartaDoc, ahora.minusDays(4), ahora.minusDays(1), empOrigenMza)
                        ))
                )
        );

        // Bolsín 4: Córdoba -> Central (1 remito, 3 docs)
        guardarBolsinEnviado(
                "PREC-004-2026", "BOL-2026-004", 970.0,
                cmCordoba, cmCentral, empOrigenCba,
                ahora.minusDays(2), ahora.minusHours(16),
                List.of(
                        crearRemitoEnviado("REM-2026-007", LocalDate.now().minusDays(1), cmCordoba, cmCentral, List.of(
                                crearDocEnviada("Dictamen Enfermedad Profesional - Exp. 46005", LocalDate.now().minusDays(3), "DOC-2026-401", tipoDictamen, ahora.minusDays(2), ahora.minusHours(16), empOrigenCba),
                                crearDocEnviada("Audiometría Tonal Bilateral - Exp. 46005", LocalDate.now().minusDays(3), "DOC-2026-402", tipoEstudio, ahora.minusDays(2), ahora.minusHours(16), empOrigenCba),
                                crearDocEnviada("Informe Pericial Ergonomía - Exp. 46005", LocalDate.now().minusDays(2), "DOC-2026-403", tipoPericial, ahora.minusDays(2), ahora.minusHours(16), empOrigenCba)
                        ))
                )
        );

        // Bolsín 5: Rosario -> Central (2 remitos, 4 docs)
        guardarBolsinEnviado(
                "PREC-005-2026", "BOL-2026-005", 1420.0,
                cmRosario, cmCentral, empOrigenRos,
                ahora.minusDays(3), ahora.minusHours(10),
                List.of(
                        crearRemitoEnviado("REM-2026-008", LocalDate.now().minusDays(1), cmRosario, cmCentral, List.of(
                                crearDocEnviada("Dictamen Secuelas Rodilla Derecha - Exp. 49110", LocalDate.now().minusDays(4), "DOC-2026-501", tipoDictamen, ahora.minusDays(3), ahora.minusHours(10), empOrigenRos),
                                crearDocEnviada("Ecografía Partes Blandas - Exp. 49110", LocalDate.now().minusDays(4), "DOC-2026-502", tipoEstudio, ahora.minusDays(3), ahora.minusHours(10), empOrigenRos)
                        )),
                        crearRemitoEnviado("REM-2026-009", LocalDate.now().minusDays(1), cmRosario, cmCentral, List.of(
                                crearDocEnviada("Historia Clínica Sanatorio Parque - Exp. 49188", LocalDate.now().minusDays(3), "DOC-2026-503", tipoHistoria, ahora.minusDays(3), ahora.minusHours(10), empOrigenRos),
                                crearDocEnviada("Notificación Recurso de Apelación - Exp. 49188", LocalDate.now().minusDays(2), "DOC-2026-504", tipoCartaDoc, ahora.minusDays(3), ahora.minusHours(10), empOrigenRos)
                        ))
                )
        );

        // Bolsín 6: Mendoza -> Central (1 remito, 2 docs)
        guardarBolsinEnviado(
                "PREC-006-2026", "BOL-2026-006", 620.0,
                cmMendoza, cmCentral, empOrigenMza,
                ahora.minusDays(2), ahora.minusHours(8),
                List.of(
                        crearRemitoEnviado("REM-2026-010", LocalDate.now(), cmMendoza, cmCentral, List.of(
                                crearDocEnviada("Dictamen Reingreso Tratamiento - Exp. 51902", LocalDate.now().minusDays(2), "DOC-2026-601", tipoDictamen, ahora.minusDays(2), ahora.minusHours(8), empOrigenMza),
                                crearDocEnviada("Radiografía Hombro Izquierdo - Exp. 51902", LocalDate.now().minusDays(2), "DOC-2026-602", tipoEstudio, ahora.minusDays(2), ahora.minusHours(8), empOrigenMza)
                        ))
                )
        );

        // Bolsín 7: Córdoba -> Central (2 remitos, 3 docs)
        guardarBolsinEnviado(
                "PREC-007-2026", "BOL-2026-007", 1110.0,
                cmCordoba, cmCentral, empOrigenCba,
                ahora.minusDays(1), ahora.minusHours(4),
                List.of(
                        crearRemitoEnviado("REM-2026-011", LocalDate.now(), cmCordoba, cmCentral, List.of(
                                crearDocEnviada("Informe Pericial Psicológico - Exp. 46890", LocalDate.now().minusDays(2), "DOC-2026-701", tipoPericial, ahora.minusDays(1), ahora.minusHours(4), empOrigenCba),
                                crearDocEnviada("Historia Clínica Salud Mental - Exp. 46890", LocalDate.now().minusDays(2), "DOC-2026-702", tipoHistoria, ahora.minusDays(1), ahora.minusHours(4), empOrigenCba)
                        )),
                        crearRemitoEnviado("REM-2026-012", LocalDate.now(), cmCordoba, cmCentral, List.of(
                                crearDocEnviada("Carta Documento Traslado Pericia - Exp. 46915", LocalDate.now().minusDays(1), "DOC-2026-703", tipoCartaDoc, ahora.minusDays(1), ahora.minusHours(4), empOrigenCba)
                        ))
                )
        );

        // =========================================================================
        // 1 BOLSÍN EN ESTADO "ENVIADO" HACIA OTRA CM DESTINO (CMJ-CBA)
        // =========================================================================

        // Bolsín 8: Rosario -> Córdoba (no debe aparecer en la bandeja de jperez / CMC-01)
        guardarBolsinEnviado(
                "PREC-008-2026", "BOL-2026-008", 730.0,
                cmRosario, cmCordoba, empOrigenRos,
                ahora.minusDays(2), ahora.minusHours(14),
                List.of(
                        crearRemitoEnviado("REM-2026-013", LocalDate.now().minusDays(1), cmRosario, cmCordoba, List.of(
                                crearDocEnviada("Dictamen Jurisdiccional - Exp. 49500", LocalDate.now().minusDays(2), "DOC-2026-801", tipoDictamen, ahora.minusDays(2), ahora.minusHours(14), empOrigenRos),
                                crearDocEnviada("Estudio Espirometría - Exp. 49500", LocalDate.now().minusDays(2), "DOC-2026-802", tipoEstudio, ahora.minusDays(2), ahora.minusHours(14), empOrigenRos)
                        ))
                )
        );

        // =========================================================================
        // 4 BOLSINES EN OTROS ESTADOS DEL CICLO DE VIDA HACIA CM CENTRAL (CMC-01)
        // (Demuestran polimorfismo de Bolsin::sosEnviado y tabla SINGLE_TABLE)
        // =========================================================================

        // Bolsín 9: RECIBIDO_EN_CM_DESTINO (Córdoba -> Central, ya recepcionado)
        {
            Documentacion doc9a = crearDocRecibida("Dictamen Homologado - Exp. 44100", LocalDate.now().minusDays(8), "DOC-2026-901", tipoDictamen, ahora.minusDays(7), ahora.minusDays(6), ahora.minusDays(5), empOrigenCba, empDestino);
            Documentacion doc9b = crearDocRecibida("Resonancia Tobillo - Exp. 44100", LocalDate.now().minusDays(8), "DOC-2026-902", tipoEstudio, ahora.minusDays(7), ahora.minusDays(6), ahora.minusDays(5), empOrigenCba, empDestino);
            Documentacion doc9c = crearDocRecibida("Carta Documento Resolución - Exp. 44150", LocalDate.now().minusDays(7), "DOC-2026-903", tipoCartaDoc, ahora.minusDays(7), ahora.minusDays(6), ahora.minusDays(5), empOrigenCba, empDestino);

            Remito rem14 = new Remito("REM-2026-014", LocalDate.now().minusDays(6), cmCordoba, new RecibidoYAceptado());
            rem14.tomarDocumentacion(new DetalleRemito(cmCentral, doc9a));
            rem14.tomarDocumentacion(new DetalleRemito(cmCentral, doc9b));

            Remito rem15 = new Remito("REM-2026-015", LocalDate.now().minusDays(6), cmCordoba, new RecibidoYAceptado());
            rem15.tomarDocumentacion(new DetalleRemito(cmCentral, doc9c));

            RecibidoEnCMDestino estadoRecibido = new RecibidoEnCMDestino();
            Bolsin bolsin9 = new Bolsin("PREC-009-2026", "BOL-2026-009", 1050.0, LocalDate.now().minusDays(6), cmCordoba, cmCentral, estadoRecibido);

            CambioEstadoBolsin ce9a = new CambioEstadoBolsin(ahora.minusDays(7), empOrigenCba, new CreadoBolsin());
            ce9a.setFechaHoraFin(ahora.minusDays(6));
            CambioEstadoBolsin ce9b = new CambioEstadoBolsin(ahora.minusDays(6), empOrigenCba, new Enviado());
            ce9b.setFechaHoraFin(ahora.minusDays(5));
            CambioEstadoBolsin ce9c = new CambioEstadoBolsin(ahora.minusDays(5), empDestino, estadoRecibido);

            bolsin9.setCambioEstado(ce9a);
            bolsin9.setCambioEstado(ce9b);
            bolsin9.setCambioEstado(ce9c);
            bolsin9.asociarRemito(rem14);
            bolsin9.asociarRemito(rem15);
            bolsinRepository.save(bolsin9);
        }

        // Bolsín 10: CREADO_BOLSIN (Tucumán -> Central, aún en armado)
        {
            Documentacion doc10a = crearDocConEstado("Dictamen Pendiente de Envío - Exp. 53010", LocalDate.now().minusDays(1), "DOC-2026-1001", tipoDictamen, new EnRemito(), ahora.minusDays(1), ahora.minusHours(6), empOrigenTuc);
            Documentacion doc10b = crearDocConEstado("Historia Clínica Hospital Padilla - Exp. 53010", LocalDate.now().minusDays(1), "DOC-2026-1002", tipoHistoria, new EnRemito(), ahora.minusDays(1), ahora.minusHours(6), empOrigenTuc);

            Remito rem16 = new Remito("REM-2026-016", LocalDate.now(), cmTucuman, new CreadoRemito());
            rem16.tomarDocumentacion(new DetalleRemito(cmCentral, doc10a));
            rem16.tomarDocumentacion(new DetalleRemito(cmCentral, doc10b));

            CreadoBolsin estadoCreado = new CreadoBolsin();
            Bolsin bolsin10 = new Bolsin("PREC-010-2026", "BOL-2026-010", 510.0, LocalDate.now(), cmTucuman, cmCentral, estadoCreado);
            bolsin10.setCambioEstado(new CambioEstadoBolsin(ahora.minusHours(6), empOrigenTuc, estadoCreado));
            bolsin10.asociarRemito(rem16);
            bolsinRepository.save(bolsin10);
        }

        // Bolsín 11: CERRADO (Tucumán -> Central, listo para despacho pero no enviado aún)
        {
            Documentacion doc11a = crearDocConEstado("Informe Pericial Oftalmológico - Exp. 53200", LocalDate.now().minusDays(2), "DOC-2026-1101", tipoPericial, new EnBolsinSalienteDoc(), ahora.minusDays(2), ahora.minusHours(3), empOrigenTuc);
            Documentacion doc11b = crearDocConEstado("Campo Visual Computarizado - Exp. 53200", LocalDate.now().minusDays(2), "DOC-2026-1102", tipoEstudio, new EnBolsinSalienteDoc(), ahora.minusDays(2), ahora.minusHours(3), empOrigenTuc);

            Remito rem17 = new Remito("REM-2026-017", LocalDate.now(), cmTucuman, new EnBolsinSalienteRemito());
            rem17.tomarDocumentacion(new DetalleRemito(cmCentral, doc11a));
            rem17.tomarDocumentacion(new DetalleRemito(cmCentral, doc11b));

            Cerrado estadoCerrado = new Cerrado();
            Bolsin bolsin11 = new Bolsin("PREC-011-2026", "BOL-2026-011", 680.0, LocalDate.now(), cmTucuman, cmCentral, estadoCerrado);

            CambioEstadoBolsin ce11a = new CambioEstadoBolsin(ahora.minusDays(1), empOrigenTuc, new CreadoBolsin());
            ce11a.setFechaHoraFin(ahora.minusHours(3));
            CambioEstadoBolsin ce11b = new CambioEstadoBolsin(ahora.minusHours(3), empOrigenTuc, estadoCerrado);

            bolsin11.setCambioEstado(ce11a);
            bolsin11.setCambioEstado(ce11b);
            bolsin11.asociarRemito(rem17);
            bolsinRepository.save(bolsin11);
        }

        // Bolsín 12: DE_BAJA_BOLSIN (Mendoza -> Central, dado de baja)
        {
            Documentacion doc12a = crearDocConEstado("Expediente Duplicado Anulado - Exp. 50001", LocalDate.now().minusDays(10), "DOC-2026-1201", tipoCartaDoc, new DeBajaDoc(), ahora.minusDays(10), ahora.minusDays(9), empOrigenMza);
            Documentacion doc12b = crearDocConEstado("Informe Pericial Anulado - Exp. 50001", LocalDate.now().minusDays(10), "DOC-2026-1202", tipoPericial, new DeBajaDoc(), ahora.minusDays(10), ahora.minusDays(9), empOrigenMza);

            Remito rem18 = new Remito("REM-2026-018", LocalDate.now().minusDays(9), cmMendoza, new Cancelado());
            rem18.tomarDocumentacion(new DetalleRemito(cmCentral, doc12a));
            rem18.tomarDocumentacion(new DetalleRemito(cmCentral, doc12b));

            DeBajaBolsin estadoBaja = new DeBajaBolsin();
            Bolsin bolsin12 = new Bolsin("PREC-012-2026", "BOL-2026-012", 430.0, LocalDate.now().minusDays(9), cmMendoza, cmCentral, estadoBaja);

            CambioEstadoBolsin ce12a = new CambioEstadoBolsin(ahora.minusDays(10), empOrigenMza, new CreadoBolsin());
            ce12a.setFechaHoraFin(ahora.minusDays(9));
            CambioEstadoBolsin ce12b = new CambioEstadoBolsin(ahora.minusDays(9), empOrigenMza, estadoBaja);

            bolsin12.setCambioEstado(ce12a);
            bolsin12.setCambioEstado(ce12b);
            bolsin12.asociarRemito(rem18);
            bolsinRepository.save(bolsin12);
        }

        log.info("DataSeeder: se cargaron 12 bolsines (7 Enviado hacia {}, 1 Enviado hacia {}, 1 RecibidoEnCMDestino, 1 CreadoBolsin, 1 Cerrado, 1 DeBajaBolsin), 18 remitos y 34 documentos.",
                cmCentral.getNombre(), cmCordoba.getNombre());
    }

    private Empleado crearEmpleado(String apellido, String email, String nombre, ComisionMedica cm) {
        Empleado empleado = new Empleado(apellido, email, nombre, cm);
        empleado.setPerfiles(List.of("EB"));
        return empleadoRepository.save(empleado);
    }

    private void guardarBolsinEnviado(String nroPrecinto,
                                      String nroBolsin,
                                      Double peso,
                                      ComisionMedica cmOrigen,
                                      ComisionMedica cmDestino,
                                      Empleado responsableOrigen,
                                      LocalDateTime fechaCreacion,
                                      LocalDateTime fechaEnvio,
                                      List<Remito> remitos) {
        Enviado estadoEnviado = new Enviado();
        Bolsin bolsin = new Bolsin(
                nroPrecinto,
                nroBolsin,
                peso,
                fechaEnvio.toLocalDate(),
                cmOrigen,
                cmDestino,
                estadoEnviado
        );

        CambioEstadoBolsin ceCreado = new CambioEstadoBolsin(fechaCreacion, responsableOrigen, new CreadoBolsin());
        ceCreado.setFechaHoraFin(fechaEnvio);
        CambioEstadoBolsin ceEnviado = new CambioEstadoBolsin(fechaEnvio, responsableOrigen, estadoEnviado);

        bolsin.setCambioEstado(ceCreado);
        bolsin.setCambioEstado(ceEnviado);
        for (Remito remito : remitos) {
            bolsin.asociarRemito(remito);
        }
        bolsinRepository.save(bolsin);
    }

    private Remito crearRemitoEnviado(String numero,
                                      LocalDate fecha,
                                      ComisionMedica cmOrigen,
                                      ComisionMedica cmDestino,
                                      List<Documentacion> documentos) {
        Remito remito = new Remito(numero, fecha, cmOrigen, new EnBolsinEnviadoRemito());
        for (Documentacion doc : documentos) {
            remito.tomarDocumentacion(new DetalleRemito(cmDestino, doc));
        }
        return remito;
    }

    private Documentacion crearDocEnviada(String asunto,
                                          LocalDate fechaPase,
                                          String numero,
                                          TipoDocumento tipoDocumento,
                                          LocalDateTime fechaRegistro,
                                          LocalDateTime fechaEnvio,
                                          Empleado responsable) {
        return crearDocConEstado(asunto, fechaPase, numero, tipoDocumento, new EnBolsinEnviadoDoc(), fechaRegistro, fechaEnvio, responsable);
    }

    private Documentacion crearDocConEstado(String asunto,
                                            LocalDate fechaPase,
                                            String numero,
                                            TipoDocumento tipoDocumento,
                                            Estado estadoActual,
                                            LocalDateTime fechaRegistro,
                                            LocalDateTime fechaCambio,
                                            Empleado responsable) {
        Documentacion doc = new Documentacion(asunto, fechaPase, numero, tipoDocumento, estadoActual);

        CambioEstadoDoc ceRegistrada = new CambioEstadoDoc(fechaRegistro, responsable, new Registrada());
        ceRegistrada.setFechaHoraFin(fechaCambio);
        CambioEstadoDoc ceActual = new CambioEstadoDoc(fechaCambio, responsable, estadoActual);

        doc.setCambioEstado(ceRegistrada);
        doc.setCambioEstado(ceActual);
        return doc;
    }

    private Documentacion crearDocRecibida(String asunto,
                                           LocalDate fechaPase,
                                           String numero,
                                           TipoDocumento tipoDocumento,
                                           LocalDateTime fechaRegistro,
                                           LocalDateTime fechaEnvio,
                                           LocalDateTime fechaRecepcion,
                                           Empleado responsableOrigen,
                                           Empleado responsableDestino) {
        RecibidaYAceptada estadoFinal = new RecibidaYAceptada();
        Documentacion doc = new Documentacion(asunto, fechaPase, numero, tipoDocumento, estadoFinal);

        CambioEstadoDoc ceRegistrada = new CambioEstadoDoc(fechaRegistro, responsableOrigen, new Registrada());
        ceRegistrada.setFechaHoraFin(fechaEnvio);
        CambioEstadoDoc ceEnviada = new CambioEstadoDoc(fechaEnvio, responsableOrigen, new EnBolsinEnviadoDoc());
        ceEnviada.setFechaHoraFin(fechaRecepcion);
        CambioEstadoDoc ceRecibida = new CambioEstadoDoc(fechaRecepcion, responsableDestino, estadoFinal);

        doc.setCambioEstado(ceRegistrada);
        doc.setCambioEstado(ceEnviada);
        doc.setCambioEstado(ceRecibida);
        return doc;
    }
}
