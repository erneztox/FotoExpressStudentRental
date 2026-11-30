package com.fotoexpress.servicio;

import com.fotoexpress.enumeraciones.FormatoPelicula;
import com.fotoexpress.enumeraciones.SensibilidadISO;
import com.fotoexpress.modelo.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Servicio central que gestiona la lógica del negocio de alquiler de cámaras.
 * Mantiene las colecciones en memoria, aplica validaciones y reglas de negocio,
 * y coordina las operaciones entre estudiantes, cámaras, marcas, alquileres y penalizaciones.
 */
public class SistemaAlquiler {
    public static final int DURACION_MAXIMA_DIAS = 8;
    public static final int MESES_PENALIZACION = 3;

    private final List<Estudiante> estudiantes;
    private final List<TiendaServicioTecnico> tiendas;
    private final List<Marca> marcas;
    private final List<Camara> camaras;
    private final List<Pelicula> peliculas;
    private final List<Alquiler> historialAlquileres;

    private int siguienteIdCamara = 1;
    private int siguienteIdAlquiler = 1;

    public SistemaAlquiler() {
        this.estudiantes = new ArrayList<>();
        this.tiendas = new ArrayList<>();
        this.marcas = new ArrayList<>();
        this.camaras = new ArrayList<>();
        this.peliculas = new ArrayList<>();
        this.historialAlquileres = new ArrayList<>();
    }

    // ==========================================
    // MÉTODOS DE REGISTRO Y BÚSQUEDA
    // ==========================================

    /**
     * Registra un nuevo estudiante en el sistema validando que el RUT sea único.
     */
    public Estudiante registrarEstudiante(String nombre, String rut, String universidad) {
        if (buscarEstudiantePorRut(rut) != null) {
            throw new IllegalArgumentException("Ya existe un estudiante registrado con el RUT: " + rut);
        }
        Estudiante nuevo = new Estudiante(nombre, rut, universidad);
        estudiantes.add(nuevo);
        return nuevo;
    }

    /**
     * Busca un estudiante registrado por su RUT.
     */
    public Estudiante buscarEstudiantePorRut(String rut) {
        if (rut == null) return null;
        String rutLimpio = rut.trim().toLowerCase();
        for (Estudiante est : estudiantes) {
            if (est.getRut().trim().toLowerCase().equals(rutLimpio)) {
                return est;
            }
        }
        return null;
    }

    /**
     * Registra una nueva tienda de servicio técnico.
     */
    public TiendaServicioTecnico registrarTienda(String nombre, String direccion) {
        for (TiendaServicioTecnico tienda : tiendas) {
            if (tienda.getNombre().equalsIgnoreCase(nombre.trim())) {
                throw new IllegalArgumentException("Ya existe una tienda con el nombre: " + nombre);
            }
        }
        TiendaServicioTecnico tienda = new TiendaServicioTecnico(nombre, direccion);
        tiendas.add(tienda);
        return tienda;
    }

    /**
     * Busca una tienda por su nombre.
     */
    public TiendaServicioTecnico buscarTiendaPorNombre(String nombre) {
        if (nombre == null) return null;
        for (TiendaServicioTecnico tienda : tiendas) {
            if (tienda.getNombre().equalsIgnoreCase(nombre.trim())) {
                return tienda;
            }
        }
        return null;
    }

    /**
     * Registra una nueva marca asignándole una tienda de servicio técnico.
     */
    public Marca registrarMarca(String nombre, TiendaServicioTecnico tienda) {
        if (buscarMarcaPorNombre(nombre) != null) {
            throw new IllegalArgumentException("Ya existe una marca registrada con el nombre: " + nombre);
        }
        Marca marca = new Marca(nombre, tienda);
        marcas.add(marca);
        return marca;
    }

    /**
     * Busca una marca por su nombre.
     */
    public Marca buscarMarcaPorNombre(String nombre) {
        if (nombre == null) return null;
        for (Marca marca : marcas) {
            if (marca.getNombre().equalsIgnoreCase(nombre.trim())) {
                return marca;
            }
        }
        return null;
    }

    /**
     * Registra una nueva cámara analógica en el sistema con un identificador único correlativo.
     */
    public Camara registrarCamara(Marca marca, String modelo, boolean soporteFlash) {
        Camara camara = new Camara(siguienteIdCamara++, marca, modelo, soporteFlash);
        camaras.add(camara);
        return camara;
    }

    /**
     * Busca una cámara por su identificador numérico.
     */
    public Camara buscarCamaraPorId(int id) {
        for (Camara cam : camaras) {
            if (cam.getId() == id) {
                return cam;
            }
        }
        return null;
    }

    /**
     * Registra una nueva película fotográfica en el sistema.
     */
    public Pelicula registrarPelicula(Marca marca, String nombre, SensibilidadISO iso, FormatoPelicula formato) {
        Pelicula nueva = new Pelicula(marca, nombre, iso, formato);
        for (Pelicula p : peliculas) {
            if (p.equals(nueva)) {
                throw new IllegalArgumentException("La película " + nueva + " ya se encuentra registrada.");
            }
        }
        peliculas.add(nueva);
        return nueva;
    }

    /**
     * Asocia una película compatible a una cámara específica.
     */
    public boolean asociarPeliculaACamara(int idCamara, Pelicula pelicula) {
        Camara camara = buscarCamaraPorId(idCamara);
        if (camara == null) {
            throw new IllegalArgumentException("No se encontró ninguna cámara con el ID " + idCamara);
        }
        if (pelicula == null) {
            throw new IllegalArgumentException("La película a asociar no puede ser nula.");
        }
        return camara.agregarPeliculaCompatible(pelicula);
    }

    /**
     * Obtiene la lista de cámaras que actualmente se encuentran disponibles para alquiler.
     */
    public List<Camara> obtenerCamarasDisponibles() {
        List<Camara> disponibles = new ArrayList<>();
        for (Camara cam : camaras) {
            if (cam.isDisponible()) {
                disponibles.add(cam);
            }
        }
        return disponibles;
    }

    // ==========================================
    // REGLAS DE NEGOCIO: ALQUILER Y DEVOLUCIÓN
    // ==========================================

    /**
     * Registra el alquiler de una cámara por parte de un estudiante.
     * Valida que:
     * 1. El estudiante exista.
     * 2. El estudiante no tenga otro alquiler activo.
     * 3. El estudiante no tenga una penalización vigente a la fecha de inicio.
     * 4. La cámara exista y se encuentre disponible.
     *
     * @param rutEstudiante RUT del estudiante.
     * @param idCamara ID de la cámara solicitada.
     * @param fechaInicio Fecha de inicio del alquiler.
     * @return El Alquiler creado exitosamente.
     */
    public Alquiler registrarAlquiler(String rutEstudiante, int idCamara, LocalDate fechaInicio) {
        if (fechaInicio == null) {
            throw new IllegalArgumentException("La fecha de inicio del alquiler no puede ser nula.");
        }

        Estudiante estudiante = buscarEstudiantePorRut(rutEstudiante);
        if (estudiante == null) {
            throw new IllegalArgumentException("No se encontró ningún estudiante con el RUT: " + rutEstudiante);
        }

        if (estudiante.tieneAlquilerActivo()) {
            throw new IllegalStateException("El estudiante " + estudiante.getNombre() +
                    " ya posee un alquiler activo (Alquiler #" + estudiante.getAlquilerActivo().getId() +
                    "). Debe devolver la cámara antes de solicitar otra.");
        }

        if (estudiante.tienePenalizacionVigente(fechaInicio)) {
            Penalizacion penalizacion = estudiante.getPenalizacionVigente();
            throw new IllegalStateException("El estudiante " + estudiante.getNombre() +
                    " se encuentra PENALIZADO hasta el " + penalizacion.getFechaTermino() +
                    ". Motivo: " + penalizacion.getMotivo());
        }

        Camara camara = buscarCamaraPorId(idCamara);
        if (camara == null) {
            throw new IllegalArgumentException("No se encontró ninguna cámara con el ID: " + idCamara);
        }

        if (!camara.isDisponible()) {
            throw new IllegalStateException("La cámara " + camara.getModelo() +
                    " (ID: " + camara.getId() + ") no está disponible actualmente.");
        }

        // Crear el alquiler y actualizar estados
        Alquiler nuevoAlquiler = new Alquiler(siguienteIdAlquiler++, estudiante, camara, fechaInicio);
        camara.setDisponible(false);
        estudiante.setAlquilerActivo(nuevoAlquiler);
        historialAlquileres.add(nuevoAlquiler);

        return nuevoAlquiler;
    }

    /**
     * Registra la devolución de la cámara que tiene en alquiler un estudiante.
     * Aplica las siguientes reglas:
     * 1. Valida que el estudiante tenga un alquiler activo.
     * 2. Valida que la fecha de devolución no sea anterior a la fecha de inicio.
     * 3. Finaliza el alquiler y actualiza la fecha real de devolución.
     * 4. Actualiza la disponibilidad de la cámara (queda disponible).
     * 5. Libera el alquiler activo del estudiante.
     * 6. Si los días transcurridos superan los 8 días, genera una penalización de 3 meses.
     *
     * @param rutEstudiante RUT del estudiante.
     * @param fechaDevolucion Fecha real en que se efectúa la devolución.
     * @return Objeto ResultadoDevolucion con todos los detalles de la operación.
     */
    public ResultadoDevolucion registrarDevolucion(String rutEstudiante, LocalDate fechaDevolucion) {
        if (fechaDevolucion == null) {
            throw new IllegalArgumentException("La fecha de devolución no puede ser nula.");
        }

        Estudiante estudiante = buscarEstudiantePorRut(rutEstudiante);
        if (estudiante == null) {
            throw new IllegalArgumentException("No se encontró ningún estudiante con el RUT: " + rutEstudiante);
        }

        Alquiler alquiler = estudiante.getAlquilerActivo();
        if (alquiler == null) {
            throw new IllegalStateException("El estudiante " + estudiante.getNombre() + " no posee ningún alquiler activo.");
        }

        if (fechaDevolucion.isBefore(alquiler.getFechaInicio())) {
            throw new IllegalArgumentException("La fecha de devolución (" + fechaDevolucion +
                    ") no puede ser anterior a la fecha de inicio (" + alquiler.getFechaInicio() + ").");
        }

        // Cálculo de días transcurridos mediante ChronoUnit
        long dias = ChronoUnit.DAYS.between(alquiler.getFechaInicio(), fechaDevolucion);

        // Finalizar alquiler y liberar recursos
        alquiler.finalizar(fechaDevolucion);
        Camara camara = alquiler.getCamara();
        camara.setDisponible(true);
        estudiante.setAlquilerActivo(null);

        boolean superoPlazo = dias > DURACION_MAXIMA_DIAS;
        Penalizacion penalizacion = null;
        String mensaje;

        if (superoPlazo) {
            LocalDate fechaTerminoPenalizacion = fechaDevolucion.plusMonths(MESES_PENALIZACION);
            penalizacion = new Penalizacion(fechaDevolucion, fechaTerminoPenalizacion,
                    "Devolución fuera de plazo (" + dias + " días de alquiler, máximo permitido: " + DURACION_MAXIMA_DIAS + " días).");
            estudiante.setPenalizacionVigente(penalizacion);

            mensaje = "Devolución registrada con retraso. Días transcurridos: " + dias + " (máximo: " + DURACION_MAXIMA_DIAS +
                      " días). Se ha aplicado una PENALIZACIÓN de " + MESES_PENALIZACION + " meses, desde " +
                      fechaDevolucion + " hasta el " + fechaTerminoPenalizacion + ".";
        } else {
            mensaje = "Devolución registrada a tiempo. Días transcurridos: " + dias +
                      " (dentro del plazo de " + DURACION_MAXIMA_DIAS + " días). No se aplican penalizaciones.";
        }

        return new ResultadoDevolucion(alquiler, dias, superoPlazo, penalizacion, mensaje);
    }

    /**
     * Consulta el estado de penalizaciones de un estudiante a una fecha de referencia.
     */
    public String consultarPenalizacionesEstudiante(String rut, LocalDate fechaConsulta) {
        Estudiante estudiante = buscarEstudiantePorRut(rut);
        if (estudiante == null) {
            throw new IllegalArgumentException("No se encontró ningún estudiante con el RUT: " + rut);
        }

        if (estudiante.tienePenalizacionVigente(fechaConsulta)) {
            Penalizacion p = estudiante.getPenalizacionVigente();
            long diasRestantes = p.calcularDiasRestantes(fechaConsulta);
            return "El estudiante " + estudiante.getNombre() + " se encuentra PENALIZADO.\n" +
                   "  - Fecha inicio: " + p.getFechaInicio() + "\n" +
                   "  - Fecha término: " + p.getFechaTermino() + "\n" +
                   "  - Días restantes: " + diasRestantes + "\n" +
                   "  - Motivo: " + p.getMotivo();
        } else {
            return "El estudiante " + estudiante.getNombre() + " NO tiene penalizaciones vigentes a la fecha " + fechaConsulta + ".";
        }
    }

    // ==========================================
    // GETTERS DE COLECCIONES
    // ==========================================

    public List<Estudiante> getEstudiantes() {
        return Collections.unmodifiableList(estudiantes);
    }

    public List<TiendaServicioTecnico> getTiendas() {
        return Collections.unmodifiableList(tiendas);
    }

    public List<Marca> getMarcas() {
        return Collections.unmodifiableList(marcas);
    }

    public List<Camara> getCamaras() {
        return Collections.unmodifiableList(camaras);
    }

    public List<Pelicula> getPeliculas() {
        return Collections.unmodifiableList(peliculas);
    }

    public List<Alquiler> getHistorialAlquileres() {
        return Collections.unmodifiableList(historialAlquileres);
    }

    // ==========================================
    // CARGA DE DATOS DE EJEMPLO
    // ==========================================

    /**
     * Inicializa datos de prueba para facilitar la evaluación y uso inmediato del sistema.
     */
    public void cargarDatosEjemplo() {
        // Tiendas de servicio técnico
        TiendaServicioTecnico tiendaCentral = registrarTienda("Taller Óptico Central", "Av. Providencia 1234, Santiago");
        TiendaServicioTecnico tiendaCosta = registrarTienda("Servicio Fotográfico Costa", "Calle Prat 567, Valparaíso");

        // Marcas
        Marca canon = registrarMarca("Canon", tiendaCentral);
        Marca nikon = registrarMarca("Nikon", tiendaCentral);
        Marca pentax = registrarMarca("Pentax", tiendaCosta);
        Marca olympus = registrarMarca("Olympus", tiendaCosta);
        Marca kodak = registrarMarca("Kodak", tiendaCentral);
        Marca fujifilm = registrarMarca("Fujifilm", tiendaCosta);

        // Películas
        Pelicula triX = registrarPelicula(kodak, "Tri-X 400", SensibilidadISO.ISO_400, FormatoPelicula.FORMATO_35MM);
        Pelicula gold = registrarPelicula(kodak, "Gold 200", SensibilidadISO.ISO_200, FormatoPelicula.FORMATO_35MM);
        Pelicula superia = registrarPelicula(fujifilm, "Superia X-TRA 400", SensibilidadISO.ISO_400, FormatoPelicula.FORMATO_35MM);
        Pelicula tiger = registrarPelicula(fujifilm, "Tiger Color 200", SensibilidadISO.ISO_200, FormatoPelicula.FORMATO_110MM);

        // Cámaras
        Camara camCanon = registrarCamara(canon, "AE-1 Program", true);
        Camara camNikon = registrarCamara(nikon, "FM2", true);
        Camara camPentax = registrarCamara(pentax, "Auto 110", false);
        Camara camOlympus = registrarCamara(olympus, "OM-10", true);

        // Asociar películas compatibles a las cámaras
        camCanon.agregarPeliculaCompatible(triX);
        camCanon.agregarPeliculaCompatible(gold);
        camCanon.agregarPeliculaCompatible(superia);

        camNikon.agregarPeliculaCompatible(triX);
        camNikon.agregarPeliculaCompatible(gold);
        camNikon.agregarPeliculaCompatible(superia);

        camPentax.agregarPeliculaCompatible(tiger);

        camOlympus.agregarPeliculaCompatible(triX);
        camOlympus.agregarPeliculaCompatible(gold);

        // Estudiantes
        registrarEstudiante("Camila Soto", "19.876.543-2", "Universidad de Chile");
        registrarEstudiante("Ignacio Rojas", "20.123.456-7", "Pontificia Universidad Católica de Chile");
        registrarEstudiante("Valentina Silva", "21.345.678-9", "Universidad de Santiago de Chile");
    }
}
