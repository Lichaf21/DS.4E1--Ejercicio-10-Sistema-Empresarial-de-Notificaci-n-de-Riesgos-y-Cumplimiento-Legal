import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

// 1. Objeto Evento de Riesgo
class EventoRiesgo {
    private String idCliente;
    private String nivelRiesgoAnterior;
    private String nivelRiesgoNuevo;
    private String motivo;

    public EventoRiesgo(String idCliente, String nivelRiesgoAnterior, String nivelRiesgoNuevo, String motivo) {
        this.idCliente = idCliente;
        this.nivelRiesgoAnterior = nivelRiesgoAnterior;
        this.nivelRiesgoNuevo = nivelRiesgoNuevo;
        this.motivo = motivo;
    }

    public String getIdCliente() {
        return idCliente;
    }

    public String getNivelRiesgoAnterior() {
        return nivelRiesgoAnterior;
    }

    public String getNivelRiesgoNuevo() {
        return nivelRiesgoNuevo;
    }

    public String getMotivo() {
        return motivo;
    }
}

// 2. Interfaz del Observador
interface ObservadorRegulatorio {
    String getNombreSistema();
    void procesarEvaluacionRiesgo(EventoRiesgo evento) throws Exception;
}

// 3. Objeto Registro de Auditoria (Inmutable)
class RegistroAuditoria {
    private final String sistemaNotificado;
    private final boolean exitoso;
    private final String detalleRespuesta;

    public RegistroAuditoria(String sistemaNotificado, boolean exitoso, String detalleRespuesta) {
        this.sistemaNotificado = sistemaNotificado;
        this.exitoso = exitoso;
        this.detalleRespuesta = detalleRespuesta;
    }

    public String getSistemaNotificado() {
        return sistemaNotificado;
    }

    public boolean isExitoso() {
        return exitoso;
    }

    public String getDetalleRespuesta() {
        return detalleRespuesta;
    }

    @Override
    public String toString() {
        String estado = exitoso ? "EXITOSO" : "FALLIDO";
        return "[" + estado + "] Sistema: " + sistemaNotificado + " | Detalle: " + detalleRespuesta;
    }
}

// 4. Sujeto Concreto (Gestor de Riesgo Bancario)
class GestorRiesgoBancario {
    private List<ObservadorRegulatorio> observadores;

    public GestorRiesgoBancario() {
        // Uso de CopyOnWriteArrayList para garantizar seguridad multihilo
        this.observadores = new CopyOnWriteArrayList<>();
    }

    public void registrarObservador(ObservadorRegulatorio o) {
        observadores.add(o);
        System.out.println("[GESTOR RIESGO] Sistema regulatorio vinculado: " + o.getNombreSistema());
    }

    public void desvincularObservador(ObservadorRegulatorio o) {
        observadores.remove(o);
        System.out.println("[GESTOR RIESGO] Sistema regulatorio desvinculado: " + o.getNombreSistema());
    }

    public synchronized List<RegistroAuditoria> actualizarPerfilRiesgo(String idCliente, String riesgoAnterior, String riesgoNuevo, String motivo) {
        EventoRiesgo evento = new EventoRiesgo(idCliente, riesgoAnterior, riesgoNuevo, motivo);
        System.out.println("\n[EVALUACION RIESGO] Modificacion de perfil detectada para cliente: " + idCliente);
        System.out.println("Transicion: " + riesgoAnterior + " -> " + riesgoNuevo + " | Motivo: " + motivo);

        List<RegistroAuditoria> bitacoraLocal = new ArrayList<>();

        for (ObservadorRegulatorio o : observadores) {
            try {
                o.procesarEvaluacionRiesgo(evento);
                bitacoraLocal.add(new RegistroAuditoria(o.getNombreSistema(), true, "Notificacion procesada e inscripta en norma."));
            } catch (Exception e) {
                System.out.println("[AISLAMIENTO ERROR] Excepcion en " + o.getNombreSistema() + ": " + e.getMessage());
                bitacoraLocal.add(new RegistroAuditoria(o.getNombreSistema(), false, "Fallo: " + e.getMessage()));
            }
        }

        System.out.println("[GESTOR RIESGO] Proceso de notificacion completado. Generando reporte de auditoria inmutable...");
        return Collections.unmodifiableList(bitacoraLocal);
    }
}

// 5. Observadores Concretos
class SubsistemaCumplimientoLegal implements ObservadorRegulatorio {
    @Override
    public String getNombreSistema() {
        return "Cumplimiento Legal Internacional";
    }

    @Override
    public void procesarEvaluacionRiesgo(EventoRiesgo evento) {
        System.out.println("[" + getNombreSistema() + "] Verificando regulaciones bancarias para cliente: " + evento.getIdCliente());
    }
}

class SubsistemaPrevencionLavado implements ObservadorRegulatorio {
    @Override
    public String getNombreSistema() {
        return "Prevencion de Lavado de Dinero (AML)";
    }

    @Override
    public void procesarEvaluacionRiesgo(EventoRiesgo evento) throws Exception {
        if ("ALTO".equalsIgnoreCase(evento.getNivelRiesgoNuevo())) {
            System.out.println("[" + getNombreSistema() + "] ALERTA CRITICA: Bloqueo preventivo de transferencias internacionales para: " + evento.getIdCliente());
        } else {
            System.out.println("[" + getNombreSistema() + "] Monitoreo de rutina actualizado para: " + evento.getIdCliente());
        }
    }
}

class SubsistemaReportesRegulatorios implements ObservadorRegulatorio {
    @Override
    public String getNombreSistema() {
        return "Generador de Reportes Regulatorios (BCRA/FED)";
    }

    @Override
    public void procesarEvaluacionRiesgo(EventoRiesgo evento) throws Exception {
        if (evento.getMotivo().contains("ERROR_CONEXION")) {
            throw new Exception("Error de red al conectar con el servidor central de reportes gubernamentales.");
        }
        System.out.println("[" + getNombreSistema() + "] Declaracion jurada digital emitida para cliente: " + evento.getIdCliente());
    }
}

// 6. Clase Principal Ejecutable
public class Main {
    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("   SISTEMA DE NOTIFICACION DE RIESGOS BANCARIOS   ");
        System.out.println("==================================================\n");

        GestorRiesgoBancario gestor = new GestorRiesgoBancario();

        ObservadorRegulatorio legal = new SubsistemaCumplimientoLegal();
        ObservadorRegulatorio aml = new SubsistemaPrevencionLavado();
        ObservadorRegulatorio reportes = new SubsistemaReportesRegulatorios();

        System.out.println("--- Suscribiendo sistemas regulatorios obligatorios ---");
        gestor.registrarObservador(legal);
        gestor.registrarObservador(aml);
        gestor.registrarObservador(reportes);

        // Caso 1: Cambio de riesgo Bajo a Medio (Exito en todos)
        System.out.println("\n--- Caso 1: Actualizacion Normal de Riesgo ---");
        List<RegistroAuditoria> bitacora1 = gestor.actualizarPerfilRiesgo("CLI-99402", "BAJO", "MEDIO", "Incremento de transacciones mensuales");

        System.out.println("\n--- Registro Inmutable de Auditoria (Caso 1) ---");
        for (RegistroAuditoria r : bitacora1) {
            System.out.println(r);
        }

        // Caso 2: Cambio de riesgo Medio a Alto con falla simulada en servidor de reportes
        System.out.println("\n--- Caso 2: Cambio a Riesgo Alto con Falla de Red Simulada ---");
        List<RegistroAuditoria> bitacora2 = gestor.actualizarPerfilRiesgo("CLI-33019", "MEDIO", "ALTO", "Operacion sospechosa detectada - ERROR_CONEXION");

        System.out.println("\n--- Registro Inmutable de Auditoria (Caso 2) ---");
        for (RegistroAuditoria r : bitacora2) {
            System.out.println(r);
        }
    }
}
