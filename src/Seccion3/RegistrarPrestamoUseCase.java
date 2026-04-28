import java.util.List;
import java.util.Optional;

// ── Entidad de dominio ────────────────────────────────────────────
public class Prestamo {
    private final String     id;
    private final Estudiante estudiante;
    private final Libro      libro;
    private final java.util.Date fechaDevolucion;
    private final String     estado;

    public Prestamo(String id, Estudiante estudiante, Libro libro,
                    java.util.Date fechaDevolucion) {
        this.id              = id;
        this.estudiante      = estudiante;
        this.libro           = libro;
        this.fechaDevolucion = fechaDevolucion;
        this.estado          = "ACTIVO";
    }
    public String     getId()             { return id; }
    public Estudiante getEstudiante()     { return estudiante; }
    public Libro      getLibro()          { return libro; }
    public String     getEstado()         { return estado; }
}

// ── Interfaz del repositorio (capa Dominio / Entities) ────────────
// Vive en: com.cetys.biblioteca.domain.ports.out
public interface RepositorioPrestamos {
    void              guardar(Prestamo prestamo);
    Optional<Prestamo> buscarPorId(String id);
    List<Prestamo>    buscarPorEstudiante(String estudianteId);
}

// ── Use Case (capa Application / Use Cases) ───────────────────────
// Vive en: com.cetys.biblioteca.application.usecases
public class RegistrarPrestamoUseCase {

    private final RepositorioPrestamos repositorio;
    private final AuditoriaLogger      logger;

    // Inyección de dependencia: recibe la abstracción, no MySQL
    public RegistrarPrestamoUseCase(RepositorioPrestamos repositorio) {
        this.repositorio = repositorio;
        this.logger      = AuditoriaLogger.getInstancia(); // Singleton
    }

    public Prestamo ejecutar(SolicitudPrestamo solicitud) {
        // Lógica de negocio pura, sin framework ni DB
        validarDisponibilidad(solicitud.getLibro());

        Prestamo prestamo = new Prestamo(
                generarId(),
                solicitud.getEstudiante(),
                solicitud.getLibro(),
                solicitud.getFechaDevolucion()
        );

        repositorio.guardar(prestamo);

        logger.registrar(
                "PRESTAMO_REGISTRADO: " + prestamo.getId(),
                solicitud.getEstudiante().getNombre()
        );

        return prestamo;
    }

    private void validarDisponibilidad(Libro libro) {
        // Regla de negocio: lanza excepción si no disponible
    }

    private String generarId() {
        return "PRE-" + System.currentTimeMillis();
    }
}

// ── Implementación concreta (capa Infraestructura) ────────────────
// Vive en: com.cetys.biblioteca.infrastructure.persistence
public class RepositorioPrestamosMysql implements RepositorioPrestamos {

    // Aquí vive el ORM / JDBC — detalles técnicos aislados
    @Override
    public void guardar(Prestamo prestamo) {
        System.out.println("INSERT INTO prestamos ... id=" + prestamo.getId());
    }

    @Override
    public Optional<Prestamo> buscarPorId(String id) {
        return Optional.empty(); // implementación real con JDBC
    }

    @Override
    public List<Prestamo> buscarPorEstudiante(String estudianteId) {
        return List.of();
    }
}