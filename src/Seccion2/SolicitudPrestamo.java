package Seccion2;

import java.util.Date;
import java.util.Objects;

// ── Objeto inmutable construido ───────────────────────────────────
public final class SolicitudPrestamo {

    // Campos obligatorios (final, sin setter)
    private final Estudiante estudiante;
    private final Libro      libro;
    private final Date       fechaDevolucion;

    // Campos opcionales
    private final String  notasEspeciales;
    private final boolean renovacionAutomatica;
    private final int     numRenovaciones;

    // Constructor privado: solo el Builder puede construir
    private SolicitudPrestamo(Builder b) {
        this.estudiante           = b.estudiante;
        this.libro                = b.libro;
        this.fechaDevolucion      = b.fechaDevolucion;
        this.notasEspeciales      = b.notasEspeciales;
        this.renovacionAutomatica = b.renovacionAutomatica;
        this.numRenovaciones      = b.numRenovaciones;
    }

    // Getters (sin setters: inmutabilidad garantizada)
    public Estudiante getEstudiante()        { return estudiante; }
    public Libro      getLibro()             { return libro; }
    public Date       getFechaDevolucion()   { return fechaDevolucion; }
    public String     getNotasEspeciales()   { return notasEspeciales; }
    public boolean    isRenovacionAutomatica(){ return renovacionAutomatica; }
    public int        getNumRenovaciones()   { return numRenovaciones; }

    // ── Builder interno ───────────────────────────────────────────
    public static class Builder {

        // Obligatorios (null = no proporcionado)
        private Estudiante estudiante;
        private Libro      libro;
        private Date       fechaDevolucion;

        // Opcionales con defaults
        private String  notasEspeciales      = null;
        private boolean renovacionAutomatica = false;
        private int     numRenovaciones      = 1;

        public Builder estudiante(Estudiante e) {
            this.estudiante = Objects.requireNonNull(e, "estudiante no puede ser null");
            return this;
        }

        public Builder libro(Libro l) {
            this.libro = Objects.requireNonNull(l, "libro no puede ser null");
            return this;
        }

        public Builder fechaDevolucion(Date f) {
            this.fechaDevolucion = Objects.requireNonNull(f, "fechaDevolucion no puede ser null");
            return this;
        }

        public Builder notasEspeciales(String notas) {
            this.notasEspeciales = notas;
            return this;
        }

        public Builder renovacionAutomatica(boolean r) {
            this.renovacionAutomatica = r;
            return this;
        }

        public Builder numRenovaciones(int n) {
            if (n < 1) throw new IllegalArgumentException("numRenovaciones debe ser >= 1");
            this.numRenovaciones = n;
            return this;
        }

        public SolicitudPrestamo construir() {
            // Validación centralizada de obligatorios
            if (estudiante == null || libro == null || fechaDevolucion == null) {
                throw new IllegalStateException(
                        "Faltan campos obligatorios: estudiante, libro y fechaDevolucion son requeridos.");
            }
            return new SolicitudPrestamo(this);
        }
    }
}

// ── Ejemplos de uso ───────────────────────────────────────────────
class EjemplosBuilder {
    public static void main(String[] args) {

        Estudiante juan = (Estudiante) FabricaDeUsuarios.crear("ESTUDIANTE", "Juan");
        Libro libro = new Libro("978-3-16-148410-0", "Clean Architecture", "Robert C. Martin");
        Date fecha = new Date();

        // Ejemplo 1: solo obligatorios
        SolicitudPrestamo s1 = new SolicitudPrestamo.Builder()
                .estudiante(juan)
                .libro(libro)
                .fechaDevolucion(fecha)
                .construir();

        // Ejemplo 2: con renovación automática
        SolicitudPrestamo s2 = new SolicitudPrestamo.Builder()
                .estudiante(juan)
                .libro(libro)
                .fechaDevolucion(fecha)
                .renovacionAutomatica(true)
                .numRenovaciones(3)
                .construir();

        // Ejemplo 3: con notas especiales y renovación
        SolicitudPrestamo s3 = new SolicitudPrestamo.Builder()
                .estudiante(juan)
                .libro(libro)
                .fechaDevolucion(fecha)
                .notasEspeciales("Reservar sala de lectura al recoger")
                .renovacionAutomatica(true)
                .construir();
    }
}