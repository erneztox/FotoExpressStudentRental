package com.fotoexpress;

import com.fotoexpress.enumeraciones.FormatoPelicula;
import com.fotoexpress.enumeraciones.SensibilidadISO;
import com.fotoexpress.modelo.*;
import com.fotoexpress.servicio.ResultadoDevolucion;
import com.fotoexpress.servicio.SistemaAlquiler;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * Clase principal que contiene la interfaz de consola e interacción con el usuario.
 * Maneja el menú interactivo, validaciones de entrada por teclado y delegación
 * de operaciones al servicio SistemaAlquiler.
 */
public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final SistemaAlquiler sistema = new SistemaAlquiler();

    public static void main(String[] args) {
        // Carga inicial de datos de ejemplo
        sistema.cargarDatosEjemplo();

        boolean salir = false;
        while (!salir) {
            mostrarMenu();
            int opcion = leerEntero("Seleccione una opción: ", 0, 10);
            System.out.println();

            switch (opcion) {
                case 1 -> registrarEstudiante();
                case 2 -> registrarMarcasYTiendas();
                case 3 -> registrarCamara();
                case 4 -> registrarPelicula();
                case 5 -> asociarPeliculaACamara();
                case 6 -> consultarCamarasDisponibles();
                case 7 -> registrarAlquiler();
                case 8 -> registrarDevolucion();
                case 9 -> consultarHistorialAlquileres();
                case 10 -> consultarPenalizaciones();
                case 0 -> {
                    System.out.println("==================================================");
                    System.out.println(" Gracias por utilizar FotoExpress Student Rental. ");
                    System.out.println("==================================================");
                    salir = true;
                }
                default -> System.out.println("Opción no válida.");
            }
            if (!salir) {
                pausar();
            }
        }
    }

    private static void mostrarMenu() {
        System.out.println();
        System.out.println("==================================================");
        System.out.println("       FOTOEXPRESS STUDENT RENTAL - MENÚ          ");
        System.out.println("==================================================");
        System.out.println(" 1. Registrar estudiantes");
        System.out.println(" 2. Registrar marcas y tiendas de servicio técnico");
        System.out.println(" 3. Registrar cámaras");
        System.out.println(" 4. Registrar películas");
        System.out.println(" 5. Asociar películas compatibles a cámaras");
        System.out.println(" 6. Consultar cámaras disponibles");
        System.out.println(" 7. Registrar un alquiler");
        System.out.println(" 8. Registrar una devolución");
        System.out.println(" 9. Consultar historial de alquileres");
        System.out.println(" 10. Consultar penalizaciones de un estudiante");
        System.out.println(" 0. Salir");
        System.out.println("==================================================");
    }

    // ==========================================
    // ACCIONES DEL MENÚ
    // ==========================================

    private static void registrarEstudiante() {
        System.out.println("--- REGISTRO DE ESTUDIANTE ---");
        String nombre = leerTextoNoVacio("Nombre completo: ");
        String rut = leerTextoNoVacio("RUT (ej. 19.876.543-2): ");
        String universidad = leerTextoNoVacio("Universidad: ");

        try {
            Estudiante estudiante = sistema.registrarEstudiante(nombre, rut, universidad);
            System.out.println("\n[OK] Estudiante registrado exitosamente: " + estudiante);
        } catch (IllegalArgumentException e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }
    }

    private static void registrarMarcasYTiendas() {
        System.out.println("--- REGISTRO DE MARCAS Y TIENDAS DE SERVICIO TÉCNICO ---");
        System.out.println("1. Registrar nueva tienda de servicio técnico");
        System.out.println("2. Registrar nueva marca (asociada a una tienda)");
        System.out.println("3. Listar marcas y tiendas existentes");
        int subOpcion = leerEntero("Seleccione una opción: ", 1, 3);
        System.out.println();

        if (subOpcion == 1) {
            String nombre = leerTextoNoVacio("Nombre de la tienda: ");
            String direccion = leerTextoNoVacio("Dirección de la tienda: ");
            try {
                TiendaServicioTecnico tienda = sistema.registrarTienda(nombre, direccion);
                System.out.println("\n[OK] Tienda registrada con éxito: " + tienda);
            } catch (IllegalArgumentException e) {
                System.out.println("\n[ERROR] " + e.getMessage());
            }
        } else if (subOpcion == 2) {
            List<TiendaServicioTecnico> tiendas = sistema.getTiendas();
            if (tiendas.isEmpty()) {
                System.out.println("[AVISO] No hay tiendas registradas. Primero debe registrar una tienda técnica.");
                return;
            }

            String nombreMarca = leerTextoNoVacio("Nombre de la marca: ");
            System.out.println("\nSeleccione la tienda técnica para esta marca:");
            for (int i = 0; i < tiendas.size(); i++) {
                System.out.println("  " + (i + 1) + ". " + tiendas.get(i).getNombre() + " (" + tiendas.get(i).getDireccion() + ")");
            }
            int indexTienda = leerEntero("Número de tienda: ", 1, tiendas.size()) - 1;
            TiendaServicioTecnico tiendaSeleccionada = tiendas.get(indexTienda);

            try {
                Marca marca = sistema.registrarMarca(nombreMarca, tiendaSeleccionada);
                System.out.println("\n[OK] Marca registrada con éxito: " + marca);
            } catch (IllegalArgumentException e) {
                System.out.println("\n[ERROR] " + e.getMessage());
            }
        } else {
            System.out.println("--- MARCAS REGISTRADAS ---");
            if (sistema.getMarcas().isEmpty()) {
                System.out.println("No hay marcas registradas.");
            } else {
                for (Marca m : sistema.getMarcas()) {
                    System.out.println("• Marca: " + m.getNombre() + " | Servicio Técnico: " + m.getTiendaServicioTecnico().getNombre() +
                                       " | Dirección: " + m.getDireccionTienda());
                }
            }
        }
    }

    private static void registrarCamara() {
        System.out.println("--- REGISTRO DE CÁMARA ---");
        List<Marca> marcas = sistema.getMarcas();
        if (marcas.isEmpty()) {
            System.out.println("[AVISO] No hay marcas registradas. Registre una marca primero.");
            return;
        }

        System.out.println("Marcas disponibles:");
        for (int i = 0; i < marcas.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + marcas.get(i).getNombre());
        }
        int indexMarca = leerEntero("Seleccione el número de la marca: ", 1, marcas.size()) - 1;
        Marca marca = marcas.get(indexMarca);

        String modelo = leerTextoNoVacio("Modelo de la cámara: ");
        boolean soporteFlash = leerBooleano("¿Tiene soporte para flash? (s/n): ");

        try {
            Camara camara = sistema.registrarCamara(marca, modelo, soporteFlash);
            System.out.println("\n[OK] Cámara registrada exitosamente con ID #" + camara.getId() + ": " + camara);
            System.out.println("     Servicio técnico: " + camara.getDireccionServicioTecnico());
        } catch (IllegalArgumentException e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }
    }

    private static void registrarPelicula() {
        System.out.println("--- REGISTRO DE PELÍCULA ---");
        List<Marca> marcas = sistema.getMarcas();
        if (marcas.isEmpty()) {
            System.out.println("[AVISO] No hay marcas registradas. Registre una marca primero.");
            return;
        }

        System.out.println("Marcas disponibles:");
        for (int i = 0; i < marcas.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + marcas.get(i).getNombre());
        }
        int indexMarca = leerEntero("Seleccione la marca de la película: ", 1, marcas.size()) - 1;
        Marca marca = marcas.get(indexMarca);

        String nombre = leerTextoNoVacio("Nombre de la película: ");

        System.out.println("Sensibilidades ISO permitidas:");
        SensibilidadISO[] isos = SensibilidadISO.values();
        for (int i = 0; i < isos.length; i++) {
            System.out.println("  " + (i + 1) + ". " + isos[i]);
        }
        int indexIso = leerEntero("Seleccione la sensibilidad ISO: ", 1, isos.length) - 1;
        SensibilidadISO iso = isos[indexIso];

        System.out.println("Formatos permitidos:");
        FormatoPelicula[] formatos = FormatoPelicula.values();
        for (int i = 0; i < formatos.length; i++) {
            System.out.println("  " + (i + 1) + ". " + formatos[i]);
        }
        int indexFormato = leerEntero("Seleccione el formato: ", 1, formatos.length) - 1;
        FormatoPelicula formato = formatos[indexFormato];

        try {
            Pelicula pelicula = sistema.registrarPelicula(marca, nombre, iso, formato);
            System.out.println("\n[OK] Película registrada con éxito: " + pelicula);
        } catch (IllegalArgumentException e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }
    }

    private static void asociarPeliculaACamara() {
        System.out.println("--- ASOCIAR PELÍCULA COMPATIBLE A CÁMARA ---");
        List<Camara> camaras = sistema.getCamaras();
        List<Pelicula> peliculas = sistema.getPeliculas();

        if (camaras.isEmpty()) {
            System.out.println("[AVISO] No hay cámaras registradas.");
            return;
        }
        if (peliculas.isEmpty()) {
            System.out.println("[AVISO] No hay películas registradas.");
            return;
        }

        System.out.println("Cámaras en el sistema:");
        for (Camara c : camaras) {
            System.out.println("  [ID: " + c.getId() + "] " + c.getMarca().getNombre() + " " + c.getModelo() +
                               " (Películas compatibles actuales: " + c.getPeliculasCompatibles().size() + ")");
        }
        int idCamara = leerEntero("Ingrese el ID de la cámara: ");

        Camara camara = sistema.buscarCamaraPorId(idCamara);
        if (camara == null) {
            System.out.println("[ERROR] No existe cámara con el ID " + idCamara);
            return;
        }

        System.out.println("\nPelículas disponibles:");
        for (int i = 0; i < peliculas.size(); i++) {
            Pelicula p = peliculas.get(i);
            String compatible = camara.esCompatible(p) ? " [YA ASOCIADA]" : "";
            System.out.println("  " + (i + 1) + ". " + p + compatible);
        }
        int indexPeli = leerEntero("Seleccione el número de la película a asociar: ", 1, peliculas.size()) - 1;
        Pelicula pelicula = peliculas.get(indexPeli);

        boolean agregada = sistema.asociarPeliculaACamara(idCamara, pelicula);
        if (agregada) {
            System.out.println("\n[OK] Película '" + pelicula.getNombre() + "' asociada exitosamente a la cámara " + camara.getModelo());
        } else {
            System.out.println("\n[AVISO] La película ya estaba asociada a esta cámara.");
        }
    }

    private static void consultarCamarasDisponibles() {
        System.out.println("--- CÁMARAS DISPONIBLES PARA ALQUILER ---");
        List<Camara> disponibles = sistema.obtenerCamarasDisponibles();

        if (disponibles.isEmpty()) {
            System.out.println("Actualmente no hay cámaras disponibles para alquiler.");
            return;
        }

        for (Camara c : disponibles) {
            System.out.println("--------------------------------------------------");
            System.out.println("• ID: " + c.getId());
            System.out.println("  Marca: " + c.getMarca().getNombre());
            System.out.println("  Modelo: " + c.getModelo());
            System.out.println("  Soporte Flash: " + (c.isSoporteFlash() ? "Sí" : "No"));
            System.out.println("  Servicio Técnico: " + c.getMarca().getTiendaServicioTecnico().getNombre());
            System.out.println("  Dirección Servicio Técnico: " + c.getDireccionServicioTecnico());
            System.out.println("  Películas compatibles:");
            if (c.getPeliculasCompatibles().isEmpty()) {
                System.out.println("    (Sin películas compatibles asociadas aún)");
            } else {
                for (Pelicula p : c.getPeliculasCompatibles()) {
                    System.out.println("    - " + p);
                }
            }
        }
        System.out.println("--------------------------------------------------");
        System.out.println("Total cámaras disponibles: " + disponibles.size());
    }

    private static void registrarAlquiler() {
        System.out.println("--- REGISTRAR ALQUILER DE CÁMARA ---");
        List<Estudiante> estudiantes = sistema.getEstudiantes();
        if (estudiantes.isEmpty()) {
            System.out.println("[AVISO] No hay estudiantes registrados.");
            return;
        }

        List<Camara> disponibles = sistema.obtenerCamarasDisponibles();
        if (disponibles.isEmpty()) {
            System.out.println("[AVISO] No hay cámaras disponibles para alquilar en este momento.");
            return;
        }

        System.out.println("Estudiantes registrados:");
        for (Estudiante est : estudiantes) {
            String estado = est.tieneAlquilerActivo() ? "[ALQUILER ACTIVO]" :
                    (est.tienePenalizacionVigente(LocalDate.now()) ? "[PENALIZADO]" : "[HABILITADO]");
            System.out.println("  • " + est.getNombre() + " | RUT: " + est.getRut() + " " + estado);
        }

        String rut = leerTextoNoVacio("Ingrese el RUT del estudiante: ");

        System.out.println("\nCámaras disponibles:");
        for (Camara c : disponibles) {
            System.out.println("  • ID [" + c.getId() + "] " + c.getMarca().getNombre() + " " + c.getModelo());
        }
        int idCamara = leerEntero("Ingrese el ID de la cámara: ");

        LocalDate fechaInicio = leerFechaConOpcionHoy("Fecha de inicio del alquiler");

        try {
            Alquiler alquiler = sistema.registrarAlquiler(rut, idCamara, fechaInicio);
            System.out.println("\n[OK] ¡Alquiler registrado exitosamente!");
            System.out.println("     Alquiler ID: #" + alquiler.getId());
            System.out.println("     Estudiante: " + alquiler.getEstudiante().getNombre());
            System.out.println("     Cámara: " + alquiler.getCamara().getModelo());
            System.out.println("     Fecha inicio: " + alquiler.getFechaInicio());
            System.out.println("     Plazo máximo de devolución: 8 días (hasta " + alquiler.getFechaInicio().plusDays(8) + ")");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("\n[ERROR ALQUILER] " + e.getMessage());
        }
    }

    private static void registrarDevolucion() {
        System.out.println("--- REGISTRAR DEVOLUCIÓN DE CÁMARA ---");
        List<Estudiante> estudiantes = sistema.getEstudiantes();

        boolean hayAlquileresActivos = false;
        System.out.println("Estudiantes con alquiler activo:");
        for (Estudiante est : estudiantes) {
            if (est.tieneAlquilerActivo()) {
                hayAlquileresActivos = true;
                Alquiler alq = est.getAlquilerActivo();
                System.out.println("  • " + est.getNombre() + " (RUT: " + est.getRut() + ") -> Cámara: " +
                                   alq.getCamara().getModelo() + " | Alquilada desde: " + alq.getFechaInicio());
            }
        }

        if (!hayAlquileresActivos) {
            System.out.println("  (No hay alquileres activos actualmente en el sistema)");
            return;
        }

        String rut = leerTextoNoVacio("Ingrese el RUT del estudiante que devuelve la cámara: ");
        LocalDate fechaDevolucion = leerFechaConOpcionHoy("Fecha de devolución");

        try {
            ResultadoDevolucion res = sistema.registrarDevolucion(rut, fechaDevolucion);
            System.out.println("\n==================================================");
            System.out.println("             RESULTADO DE DEVOLUCIÓN              ");
            System.out.println("==================================================");
            System.out.println(res.getMensaje());
            System.out.println("Cámara devuelta: " + res.getAlquiler().getCamara().getModelo() + " (ID: " + res.getAlquiler().getCamara().getId() + ")");
            System.out.println("Estado de disponibilidad de la cámara: Disponible");
            System.out.println("Estado de alquiler del estudiante: Sin alquiler activo");
            if (res.isPenalizado()) {
                System.out.println("\n[!] ADVERTENCIA: El estudiante no podrá realizar nuevos préstamos hasta: " +
                                   res.getPenalizacion().getFechaTermino());
            }
            System.out.println("==================================================");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("\n[ERROR DEVOLUCIÓN] " + e.getMessage());
        }
    }

    private static void consultarHistorialAlquileres() {
        System.out.println("--- HISTORIAL DE ALQUILERES ---");
        List<Alquiler> historial = sistema.getHistorialAlquileres();

        if (historial.isEmpty()) {
            System.out.println("No hay alquileres registrados en el historial.");
            return;
        }

        for (Alquiler alq : historial) {
            System.out.println("--------------------------------------------------");
            System.out.println("Alquiler #" + alq.getId() + " [" + alq.getEstado() + "]");
            System.out.println("  Estudiante: " + alq.getEstudiante().getNombre() + " (RUT: " + alq.getEstudiante().getRut() + ")");
            System.out.println("  Cámara: " + alq.getCamara().getMarca().getNombre() + " " + alq.getCamara().getModelo() + " (ID: " + alq.getCamara().getId() + ")");
            System.out.println("  Fecha inicio: " + alq.getFechaInicio());
            if (alq.getFechaDevolucion() != null) {
                System.out.println("  Fecha devolución: " + alq.getFechaDevolucion());
                System.out.println("  Duración total: " + alq.calcularDias(alq.getFechaDevolucion()) + " días");
            } else {
                System.out.println("  Fecha devolución: En curso");
                System.out.println("  Días transcurridos hasta hoy: " + alq.calcularDiasTranscurridos() + " días");
            }
        }
        System.out.println("--------------------------------------------------");
        System.out.println("Total de registros en historial: " + historial.size());
    }

    private static void consultarPenalizaciones() {
        System.out.println("--- CONSULTA DE PENALIZACIONES DE UN ESTUDIANTE ---");
        String rut = leerTextoNoVacio("Ingrese el RUT del estudiante: ");
        LocalDate fechaConsulta = leerFechaConOpcionHoy("Fecha de consulta de vigencia");

        try {
            String informe = sistema.consultarPenalizacionesEstudiante(rut, fechaConsulta);
            System.out.println("\n" + informe);
        } catch (IllegalArgumentException e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }
    }

    // ==========================================
    // MÉTODOS AUXILIARES DE ENTRADA Y VALIDACIÓN
    // ==========================================

    private static int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("[Error] Debe ingresar un número entero válido.");
            }
        }
    }

    private static int leerEntero(String mensaje, int min, int max) {
        while (true) {
            int valor = leerEntero(mensaje);
            if (valor >= min && valor <= max) {
                return valor;
            }
            System.out.println("[Error] Por favor seleccione un número entre " + min + " y " + max + ".");
        }
    }

    private static String leerTextoNoVacio(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("[Error] El texto ingresado no puede estar vacío.");
        }
    }

    private static boolean leerBooleano(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("s") || input.equals("si") || input.equals("sí") || input.equals("true") || input.equals("1")) {
                return true;
            }
            if (input.equals("n") || input.equals("no") || input.equals("false") || input.equals("0")) {
                return false;
            }
            System.out.println("[Error] Responda con 's' (sí) o 'n' (no).");
        }
    }

    private static LocalDate leerFechaConOpcionHoy(String etiqueta) {
        LocalDate hoy = LocalDate.now();
        System.out.print(etiqueta + " (formato AAAA-MM-DD o presione ENTER para usar hoy: " + hoy + "): ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return hoy;
        }
        while (true) {
            try {
                return LocalDate.parse(input, FORMATO_FECHA);
            } catch (DateTimeParseException e) {
                System.out.print("[Error] Formato de fecha inválido. Ingrese en formato AAAA-MM-DD (ej. 2026-11-30): ");
                input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    return hoy;
                }
            }
        }
    }

    private static void pausar() {
        System.out.print("\nPresione ENTER para continuar...");
        scanner.nextLine();
    }
}
