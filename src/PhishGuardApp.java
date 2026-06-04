import enums.EstadoAlerta;
import enums.EstadoIncidente;
import enums.NivelRiesgo;
import enums.Rol;
import model.*;
import security.DetectorPhishing;
import security.ModeloHeuristico;
import service.*;
import util.Validacion;

import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;
import java.util.Scanner;

public class PhishGuardApp {

    public static void main(String[] args) {
        // --- Inicialización del sistema (sin frameworks) ---
        GestorPrioridades gestor = new GestorPrioridades();
        CorreoService correoService = new CorreoService(gestor);
        AlertaService alertaService = new AlertaService(gestor);
        IncidenteService incidenteService = new IncidenteService();
        ReporteService reporteService = new ReporteService(alertaService, incidenteService);

        // DetectorPhishing (UML): patrones + modelo + dominios (LinkedList)
        LinkedList<String> dominios = new LinkedList<>();
        dominios.add("secure-login.example.com");
        dominios.add("micros0ft-login.com");
        dominios.add("paypal-verify.account-alerts.net");

        List<String> patrones = List.of(
                "verifica", "restablecer", "contraseña", "haz clic", "bloqueada", "suspendida", "urgente"
        );

        DetectorPhishing detector = new DetectorPhishing(patrones, new ModeloHeuristico(), dominios);

        // Usuarios ejemplo (herencia UML)
        Usuario user = new Usuario(1, "Usuario Demo", "user@demo.com", Rol.USUARIO);
        Analista analista = new Analista(2, "Analista SOC", "soc@demo.com", "SOC");
        Administrador admin = new Administrador(3, "Admin", "admin@demo.com");
        admin.agregarPermiso("CONFIGURAR_PATRONES");
        admin.agregarPermiso("GESTIONAR_USUARIOS");

        // --- UI consola ---
        Scanner sc = new Scanner(System.in);
        boolean run = true;

        while (run) {
            System.out.println("\n=== PHISHGUARD (Consola) ===");
            System.out.println("1) Módulo 1 - Mensajes sospechosos (CRUD + cola FIFO)");
            System.out.println("2) Módulo 2 - Alertas (CRUD + PriorityQueue)");
            System.out.println("3) Módulo 3 - Incidentes y Respuesta (CRUD + LinkedList)");
            System.out.println("4) Procesar análisis (tomar correo FIFO -> detectar -> generar alerta)");
            System.out.println("5) Procesar siguiente alerta priorizada -> convertir a incidente");
            System.out.println("6) Reporte / estadísticas");
            System.out.println("7) Configurar detector (dominios/patrones) [admin]");
            System.out.println("0) Salir");

            int op = Validacion.leerInt(sc, "Opción: ");
            switch (op) {
                case 1 -> menuCorreos(sc, user, correoService);
                case 2 -> menuAlertas(sc, alertaService);
                case 3 -> menuIncidentes(sc, incidenteService);
                case 4 -> procesarAnalisisFIFO(gestor, detector, alertaService);
                case 5 -> procesarAlertaPrioritaria(gestor, alertaService, incidenteService);
                case 6 -> menuReporte(sc, reporteService);
                case 7 -> menuConfiguracionAdmin(sc, admin, detector);
                case 0 -> run = false;
                default -> System.out.println("Opción inválida.");
            }
        }

        System.out.println("Fin.");
    }

    // ------------------ Módulo 1 ------------------
    private static void menuCorreos(Scanner sc, Usuario user, CorreoService correoService) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Módulo 1: Correos Sospechosos ---");
            System.out.println("Pendientes en cola FIFO: (se procesan en opción 4)");
            System.out.println("1) Crear correo sospechoso (encola FIFO)");
            System.out.println("2) Listar correos");
            System.out.println("3) Actualizar correo");
            System.out.println("4) Eliminar (falso positivo)");
            System.out.println("0) Volver");

            int op = Validacion.leerInt(sc, "Opción: ");
            switch (op) {
                case 1 -> {
                    String remitente = Validacion.leerNoVacio(sc, "Remitente: ");
                    String asunto = Validacion.leerNoVacio(sc, "Asunto: ");
                    String url = Validacion.leerOpcional(sc, "URL (opcional): ");
                    String contenido = Validacion.leerNoVacio(sc, "Contenido: ");

                    CorreoSospechoso c = new CorreoSospechoso(0, remitente, asunto, url, contenido, LocalDateTime.now());
                    user.registrarCorreo(c, correoService);
                    System.out.println("Creado y encolado FIFO: " + c);
                }
                case 2 -> correoService.listarTodos().forEach(System.out::println);
                case 3 -> {
                    int id = Validacion.leerInt(sc, "ID correo: ");
                    CorreoSospechoso c = correoService.buscarPorId(id);
                    if (c == null) {
                        System.out.println("No existe.");
                        break;
                    }
                    String remitente = Validacion.leerNoVacio(sc, "Nuevo remitente: ");
                    String asunto = Validacion.leerNoVacio(sc, "Nuevo asunto: ");
                    String url = Validacion.leerOpcional(sc, "Nueva URL (opcional): ");
                    String contenido = Validacion.leerNoVacio(sc, "Nuevo contenido: ");
                    boolean ok = correoService.actualizar(id, remitente, asunto, url, contenido);
                    System.out.println(ok ? "Actualizado." : "No se pudo actualizar.");
                }
                case 4 -> {
                    int id = Validacion.leerInt(sc, "ID correo a eliminar: ");
                    boolean ok = correoService.eliminar(id);
                    System.out.println(ok ? "Eliminado." : "No existe.");
                }
                case 0 -> back = true;
                default -> System.out.println("Opción inválida.");
            }
        }
    }

    // ------------------ Módulo 2 ------------------
    private static void menuAlertas(Scanner sc, AlertaService alertaService) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Módulo 2: Alertas ---");
            System.out.println("1) Listar alertas");
            System.out.println("2) Actualizar riesgo");
            System.out.println("3) Actualizar estado");
            System.out.println("4) Eliminar alerta (solo si RESUELTA)");
            System.out.println("0) Volver");

            int op = Validacion.leerInt(sc, "Opción: ");
            switch (op) {
                case 1 -> alertaService.listarTodas().forEach(System.out::println);
                case 2 -> {
                    int id = Validacion.leerInt(sc, "ID alerta: ");
                    NivelRiesgo nr = leerNivelRiesgo(sc);
                    boolean ok = alertaService.actualizarRiesgo(id, nr);
                    System.out.println(ok ? "Actualizado." : "No existe.");
                }
                case 3 -> {
                    int id = Validacion.leerInt(sc, "ID alerta: ");
                    EstadoAlerta ea = leerEstadoAlerta(sc);
                    boolean ok = alertaService.actualizarEstado(id, ea);
                    System.out.println(ok ? "Actualizado." : "No existe.");
                }
                case 4 -> {
                    int id = Validacion.leerInt(sc, "ID alerta: ");
                    boolean ok = alertaService.eliminarSiResuelta(id);
                    System.out.println(ok ? "Eliminada." : "No existe o no está RESUELTA.");
                }
                case 0 -> back = true;
                default -> System.out.println("Opción inválida.");
            }
        }
    }

    // ------------------ Módulo 3 ------------------
    private static void menuIncidentes(Scanner sc, IncidenteService incidenteService) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Módulo 3: Incidentes / Respuesta ---");
            System.out.println("1) Listar incidentes");
            System.out.println("2) Ver detalle (incluye respuestas)");
            System.out.println("3) Actualizar estado");
            System.out.println("4) Cerrar incidente");
            System.out.println("5) Agregar respuesta/mitigación");
            System.out.println("6) Eliminar registros más antiguos (cantidad)");
            System.out.println("0) Volver");

            int op = Validacion.leerInt(sc, "Opción: ");
            switch (op) {
                case 1 -> incidenteService.listarTodos().forEach(System.out::println);
                case 2 -> {
                    int id = Validacion.leerInt(sc, "ID incidente: ");
                    Incidente inc = incidenteService.buscarPorId(id);
                    if (inc == null) {
                        System.out.println("No existe.");
                        break;
                    }
                    System.out.println(inc);
                    System.out.println("Respuestas:");
                    inc.getRespuestas().forEach(r -> System.out.println("  - " + r));
                }
                case 3 -> {
                    int id = Validacion.leerInt(sc, "ID incidente: ");
                    EstadoIncidente ei = leerEstadoIncidente(sc);
                    boolean ok = incidenteService.actualizarEstado(id, ei);
                    System.out.println(ok ? "Actualizado." : "No existe.");
                }
                case 4 -> {
                    int id = Validacion.leerInt(sc, "ID incidente: ");
                    boolean ok = incidenteService.cerrar(id);
                    System.out.println(ok ? "Cerrado." : "No existe.");
                }
                case 5 -> {
                    int id = Validacion.leerInt(sc, "ID incidente: ");
                    String accion = Validacion.leerNoVacio(sc, "Acción (ej: BLOQUEAR_DOMINIO / NOTIFICAR): ");
                    String desc = Validacion.leerNoVacio(sc, "Descripción: ");
                    RespuestaIncidente r = incidenteService.agregarRespuesta(id, accion, desc);
                    System.out.println(r != null ? "Agregada: " + r : "No existe incidente.");
                }
                case 6 -> {
                    int n = Validacion.leerInt(sc, "Cantidad a eliminar: ");
                    int removed = incidenteService.eliminarMasAntiguos(n);
                    System.out.println("Eliminados: " + removed);
                }
                case 0 -> back = true;
                default -> System.out.println("Opción inválida.");
            }
        }
    }

    // ----------- Flujo principal: análisis FIFO -> alerta -----------
    private static void procesarAnalisisFIFO(GestorPrioridades gestor, DetectorPhishing detector, AlertaService alertaService) {
        System.out.println("\n--- Procesamiento FIFO (Correos) ---");
        System.out.println("Pendientes FIFO: " + gestor.pendientesCorreos());

        CorreoSospechoso correo = gestor.tomarSiguienteCorreoFIFO();
        if (correo == null) {
            System.out.println("No hay correos en cola.");
            return;
        }

        detector.analizarCorreo(correo);
        boolean esPhishing = detector.detectarPhishing();
        NivelRiesgo riesgo = detector.clasificarAmenaza();

        System.out.println("Analizado: " + correo);
        System.out.println("Detectado phishing: " + esPhishing + " | Riesgo: " + riesgo);
        System.out.println("Detalle: " + detector.getUltimaExplicacion());

        if (esPhishing) {
            Alerta a = detector.generarAlertaDesdeAnalisis(correo.getIdCorreo());
            alertaService.crear(a);
            System.out.println("Alerta creada y priorizada: " + a);
            System.out.println("Orden prioridad: " + GestorPrioridades.ordenRiesgo());
        } else {
            System.out.println("No se genera alerta (umbral no alcanzado).");
        }
    }

    // ----------- Flujo principal: prioridad -> incidente -----------
    private static void procesarAlertaPrioritaria(GestorPrioridades gestor, AlertaService alertaService, IncidenteService incidenteService) {
        System.out.println("\n--- Procesamiento PriorityQueue (Alertas) ---");
        System.out.println("Pendientes en PriorityQueue: " + gestor.pendientesAlertas());

        Alerta a = gestor.procesarSiguiente();
        if (a == null) {
            System.out.println("No hay alertas pendientes.");
            return;
        }

        // Marca como EN_PROCESO (simple).
        alertaService.actualizarEstado(a.getIdAlerta(), EstadoAlerta.EN_PROCESO);
        System.out.println("Procesando alerta: " + a);

        // Convertir a incidente (UML: puede convertirse en)
        Incidente inc = incidenteService.crearDesdeAlerta(a);
        System.out.println("Incidente creado: " + inc);

        // Para esta entrega, se deja el incidente ABIERTO hasta que el usuario lo gestione.
    }

    // ------------------ Reporte ------------------
    private static void menuReporte(Scanner sc, ReporteService reporteService) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Reporte / Estadísticas ---");
            System.out.println("1) Generar y mostrar reporte");
            System.out.println("2) Exportar reporte (simulado)");
            System.out.println("0) Volver");

            int op = Validacion.leerInt(sc, "Opción: ");
            switch (op) {
                case 1 -> {
                    Reporte r = reporteService.generarReporte();
                    System.out.println(r);
                }
                case 2 -> {
                    Reporte r = reporteService.generarReporte();
                    String formato = Validacion.leerNoVacio(sc, "Formato (TXT/JSON/CSV): ");
                    r.exportarReporte(formato);
                }
                case 0 -> back = true;
                default -> System.out.println("Opción inválida.");
            }
        }
    }

    // ------------------ Configuración admin ------------------
    private static void menuConfiguracionAdmin(Scanner sc, Administrador admin, DetectorPhishing detector) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Configuración (Admin) ---");
            System.out.println("Permisos: " + admin.getPermisos());
            System.out.println("1) Ver dominios sospechosos");
            System.out.println("2) Agregar dominio sospechoso");
            System.out.println("3) Eliminar dominio sospechoso");
            System.out.println("4) Ver patrones");
            System.out.println("0) Volver");

            int op = Validacion.leerInt(sc, "Opción: ");
            switch (op) {
                case 1 -> detector.getDominiosSospechosos().forEach(d -> System.out.println(" - " + d));
                case 2 -> {
                    String d = Validacion.leerNoVacio(sc, "Dominio a agregar (ej: example.com): ").toLowerCase();
                    detector.getDominiosSospechosos().add(d);
                    System.out.println("Agregado.");
                }
                case 3 -> {
                    String d = Validacion.leerNoVacio(sc, "Dominio a eliminar: ").toLowerCase();
                    boolean ok = detector.getDominiosSospechosos().removeIf(x -> x.equalsIgnoreCase(d));
                    System.out.println(ok ? "Eliminado." : "No existe.");
                }
                case 4 -> detector.getListaPatrones().forEach(p -> System.out.println(" - " + p));
                case 0 -> back = true;
                default -> System.out.println("Opción inválida.");
            }
        }
    }

    // ------------------ Helpers de enums ------------------
    private static NivelRiesgo leerNivelRiesgo(Scanner sc) {
        System.out.println("NivelRiesgo: 1) CRITICO  2) ALTO  3) MEDIO  4) BAJO");
        int n = Validacion.leerInt(sc, "Seleccione: ");
        return switch (n) {
            case 1 -> NivelRiesgo.CRITICO;
            case 2 -> NivelRiesgo.ALTO;
            case 3 -> NivelRiesgo.MEDIO;
            case 4 -> NivelRiesgo.BAJO;
            default -> NivelRiesgo.BAJO;
        };
    }

    private static EstadoAlerta leerEstadoAlerta(Scanner sc) {
        System.out.println("EstadoAlerta: 1) NUEVA  2) EN_PROCESO  3) RESUELTA");
        int n = Validacion.leerInt(sc, "Seleccione: ");
        return switch (n) {
            case 1 -> EstadoAlerta.NUEVA;
            case 2 -> EstadoAlerta.EN_PROCESO;
            case 3 -> EstadoAlerta.RESUELTA;
            default -> EstadoAlerta.NUEVA;
        };
    }

    private static EstadoIncidente leerEstadoIncidente(Scanner sc) {
        System.out.println("EstadoIncidente: 1) ABIERTO  2) EN_PROCESO  3) CERRADO");
        int n = Validacion.leerInt(sc, "Seleccione: ");
        return switch (n) {
            case 1 -> EstadoIncidente.ABIERTO;
            case 2 -> EstadoIncidente.EN_PROCESO;
            case 3 -> EstadoIncidente.CERRADO;
            default -> EstadoIncidente.ABIERTO;
        };
    }
}