package com.fotoexpress;

import com.fotoexpress.enumeraciones.EstadoAlquiler;
import com.fotoexpress.modelo.*;
import com.fotoexpress.servicio.ResultadoDevolucion;
import com.fotoexpress.servicio.SistemaAlquiler;

import java.time.LocalDate;
import java.util.List;

/**
 * Suite de pruebas automatizadas para verificar el cumplimiento riguroso
 * de todos los requisitos funcionales y escenarios de validación exigidos.
 */
public class PruebasSistema {

    private static int pruebasExitosas = 0;
    private static int pruebasTotales = 0;

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("   EJECUTANDO SUITE DE PRUEBAS DE VALIDACIÓN      ");
        System.out.println("==================================================\n");

        probarEscenario1();
        probarEscenario2();
        probarEscenario3();
        probarEscenario4();
        probarEscenario5();
        probarEscenario6();
        probarEscenario7();
        probarEscenario8();
        probarEscenario9();
        probarConsultaServicioTecnico();

        System.out.println("\n==================================================");
        System.out.println("RESUMEN DE PRUEBAS: " + pruebasExitosas + "/" + pruebasTotales + " pasadas con éxito.");
        System.out.println("==================================================");
    }

    private static void afirmar(boolean condicion, String nombrePrueba, String detalle) {
        pruebasTotales++;
        if (condicion) {
            pruebasExitosas++;
            System.out.println("[PASS] " + nombrePrueba + " -> " + detalle);
        } else {
            System.err.println("[FAIL] " + nombrePrueba + " -> " + detalle);
        }
    }

    /**
     * Escenario 1: Un estudiante sin alquiler ni penalización puede alquilar una cámara disponible.
     */
    private static void probarEscenario1() {
        SistemaAlquiler sistema = new SistemaAlquiler();
        sistema.cargarDatosEjemplo();

        Estudiante estudiante = sistema.buscarEstudiantePorRut("19.876.543-2");
        Camara camara = sistema.buscarCamaraPorId(1);
        LocalDate fechaInicio = LocalDate.of(2026, 11, 1);

        Alquiler alq = sistema.registrarAlquiler(estudiante.getRut(), camara.getId(), fechaInicio);

        afirmar(alq != null && alq.getEstado() == EstadoAlquiler.ACTIVO,
                "Escenario 1", "Estudiante sin penalización ni alquiler activo alquiló exitosamente la cámara #1.");
        afirmar(!camara.isDisponible(),
                "Escenario 1", "La cámara #1 ahora figura como NO disponible.");
        afirmar(estudiante.tieneAlquilerActivo() && estudiante.getAlquilerActivo().getId() == alq.getId(),
                "Escenario 1", "El estudiante tiene asignado el alquiler activo #1.");
    }

    /**
     * Escenario 2: Un estudiante con un alquiler activo no puede alquilar otra cámara.
     */
    private static void probarEscenario2() {
        SistemaAlquiler sistema = new SistemaAlquiler();
        sistema.cargarDatosEjemplo();

        String rut = "19.876.543-2";
        sistema.registrarAlquiler(rut, 1, LocalDate.of(2026, 11, 1));

        boolean excepcionCapturada = false;
        try {
            // Intenta alquilar una segunda cámara teniendo un alquiler activo
            sistema.registrarAlquiler(rut, 2, LocalDate.of(2026, 11, 2));
        } catch (IllegalStateException e) {
            excepcionCapturada = true;
        }

        afirmar(excepcionCapturada, "Escenario 2",
                "Se impidió que el estudiante con alquiler activo solicitara una segunda cámara.");
    }

    /**
     * Escenario 3: Una cámara alquilada no puede prestarse nuevamente.
     */
    private static void probarEscenario3() {
        SistemaAlquiler sistema = new SistemaAlquiler();
        sistema.cargarDatosEjemplo();

        String rut1 = "19.876.543-2";
        String rut2 = "20.123.456-7";

        // Estudiante 1 alquila la cámara #1
        sistema.registrarAlquiler(rut1, 1, LocalDate.of(2026, 11, 1));

        boolean excepcionCapturada = false;
        try {
            // Estudiante 2 intenta alquilar la misma cámara #1
            sistema.registrarAlquiler(rut2, 1, LocalDate.of(2026, 11, 2));
        } catch (IllegalStateException e) {
            excepcionCapturada = true;
        }

        afirmar(excepcionCapturada, "Escenario 3",
                "Se impidió prestar la cámara #1 que ya se encontraba alquilada.");
    }

    /**
     * Escenario 4: Una devolución dentro de los 8 días no genera penalización.
     */
    private static void probarEscenario4() {
        SistemaAlquiler sistema = new SistemaAlquiler();
        sistema.cargarDatosEjemplo();

        String rut = "19.876.543-2";
        LocalDate fechaInicio = LocalDate.of(2026, 11, 1);
        LocalDate fechaDevolucion = LocalDate.of(2026, 11, 9); // Exactamente 8 días

        sistema.registrarAlquiler(rut, 1, fechaInicio);
        ResultadoDevolucion res = sistema.registrarDevolucion(rut, fechaDevolucion);

        afirmar(!res.isPenalizado(), "Escenario 4",
                "Devolución en 8 días no generó penalización (días = " + res.getDiasAlquiler() + ").");
        Estudiante est = sistema.buscarEstudiantePorRut(rut);
        afirmar(!est.tienePenalizacionVigente(fechaDevolucion), "Escenario 4",
                "El estudiante no tiene penalización registrada.");
    }

    /**
     * Escenario 5: Una devolución después de los 8 días genera una penalización de 3 meses.
     */
    private static void probarEscenario5() {
        SistemaAlquiler sistema = new SistemaAlquiler();
        sistema.cargarDatosEjemplo();

        String rut = "20.123.456-7";
        LocalDate fechaInicio = LocalDate.of(2026, 11, 1);
        LocalDate fechaDevolucion = LocalDate.of(2026, 11, 11); // 10 días (> 8 días)

        sistema.registrarAlquiler(rut, 2, fechaInicio);
        ResultadoDevolucion res = sistema.registrarDevolucion(rut, fechaDevolucion);

        LocalDate fechaEsperadaTermino = fechaDevolucion.plusMonths(3);

        afirmar(res.isPenalizado(), "Escenario 5",
                "Devolución tardía (10 días) generó penalización.");
        afirmar(res.getPenalizacion() != null && res.getPenalizacion().getFechaTermino().equals(fechaEsperadaTermino),
                "Escenario 5",
                "Penalización fijada en 3 meses exactos: término el " + fechaEsperadaTermino + ".");
    }

    /**
     * Escenario 6: Un estudiante penalizado no puede alquilar.
     */
    private static void probarEscenario6() {
        SistemaAlquiler sistema = new SistemaAlquiler();
        sistema.cargarDatosEjemplo();

        String rut = "20.123.456-7";
        LocalDate fechaInicio = LocalDate.of(2026, 11, 1);
        LocalDate fechaDevolucion = LocalDate.of(2026, 11, 12); // Tardío -> Penalizado

        sistema.registrarAlquiler(rut, 2, fechaInicio);
        sistema.registrarDevolucion(rut, fechaDevolucion);

        // Intento de nuevo alquiler durante la penalización
        LocalDate fechaNuevoIntento = LocalDate.of(2026, 12, 1);
        boolean excepcionCapturada = false;
        try {
            sistema.registrarAlquiler(rut, 3, fechaNuevoIntento);
        } catch (IllegalStateException e) {
            excepcionCapturada = true;
        }

        afirmar(excepcionCapturada, "Escenario 6",
                "Estudiante penalizado fue bloqueado para realizar un nuevo alquiler el 2026-12-01.");
    }

    /**
     * Escenario 7: Al finalizar la penalización, el estudiante vuelve a estar habilitado.
     */
    private static void probarEscenario7() {
        SistemaAlquiler sistema = new SistemaAlquiler();
        sistema.cargarDatosEjemplo();

        String rut = "20.123.456-7";
        LocalDate fechaInicio = LocalDate.of(2026, 11, 1);
        LocalDate fechaDevolucion = LocalDate.of(2026, 11, 15); // Penalizado por 3 meses (hasta 2027-02-15)

        sistema.registrarAlquiler(rut, 2, fechaInicio);
        ResultadoDevolucion res = sistema.registrarDevolucion(rut, fechaDevolucion);
        LocalDate terminoPenalizacion = res.getPenalizacion().getFechaTermino();

        // Intento 1 día después del término de la penalización
        LocalDate fechaDespuesPenalizacion = terminoPenalizacion.plusDays(1);
        Alquiler nuevoAlquiler = sistema.registrarAlquiler(rut, 3, fechaDespuesPenalizacion);

        afirmar(nuevoAlquiler != null && nuevoAlquiler.getEstado() == EstadoAlquiler.ACTIVO,
                "Escenario 7",
                "Estudiante volvió a estar habilitado y alquiló la cámara #3 tras expirar su penalización (" + fechaDespuesPenalizacion + ").");
    }

    /**
     * Escenario 8: Al devolver una cámara, se libera tanto la cámara como el alquiler activo del estudiante.
     */
    private static void probarEscenario8() {
        SistemaAlquiler sistema = new SistemaAlquiler();
        sistema.cargarDatosEjemplo();

        String rut = "21.345.678-9";
        Camara camara = sistema.buscarCamaraPorId(4);

        sistema.registrarAlquiler(rut, camara.getId(), LocalDate.of(2026, 11, 1));
        afirmar(!camara.isDisponible(), "Escenario 8", "Cámara no disponible durante el alquiler.");

        sistema.registrarDevolucion(rut, LocalDate.of(2026, 11, 5));
        Estudiante est = sistema.buscarEstudiantePorRut(rut);

        afirmar(camara.isDisponible(), "Escenario 8", "Cámara quedó liberada (disponible = true).");
        afirmar(!est.tieneAlquilerActivo() && est.getAlquilerActivo() == null,
                "Escenario 8", "Estudiante quedó libre de alquiler activo.");
    }

    /**
     * Escenario 9: El historial conserva los alquileres finalizados y activos.
     */
    private static void probarEscenario9() {
        SistemaAlquiler sistema = new SistemaAlquiler();
        sistema.cargarDatosEjemplo();

        sistema.registrarAlquiler("19.876.543-2", 1, LocalDate.of(2026, 11, 1));
        sistema.registrarDevolucion("19.876.543-2", LocalDate.of(2026, 11, 5));

        sistema.registrarAlquiler("21.345.678-9", 2, LocalDate.of(2026, 11, 6));

        List<Alquiler> historial = sistema.getHistorialAlquileres();
        afirmar(historial.size() == 2, "Escenario 9",
                "Historial conserva 2 alquileres registrados.");
        afirmar(historial.get(0).getEstado() == EstadoAlquiler.FINALIZADO, "Escenario 9",
                "El primer alquiler se conserva en estado FINALIZADO.");
        afirmar(historial.get(1).getEstado() == EstadoAlquiler.ACTIVO, "Escenario 9",
                "El segundo alquiler se conserva en estado ACTIVO.");
    }

    /**
     * Prueba adicional: Navegación de asociaciones entre clases
     * Camara -> Marca -> TiendaServicioTecnico -> Dirección.
     */
    private static void probarConsultaServicioTecnico() {
        SistemaAlquiler sistema = new SistemaAlquiler();
        sistema.cargarDatosEjemplo();

        Camara camaraCanon = sistema.buscarCamaraPorId(1);
        String direccion = camaraCanon.getDireccionServicioTecnico();

        afirmar(direccion.contains("Av. Providencia 1234"), "Asociación POO",
                "Dirección de servicio técnico consultada desde la cámara: " + direccion);
    }
}
