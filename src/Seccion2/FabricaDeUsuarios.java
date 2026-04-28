package Seccion2;

// ── Interfaz común ────────────────────────────────────────────────
public interface Usuario {
    String getNombre();
    String getRol();
    int getLimitePrestamos();
    void realizarAccion();
}

// ── Implementaciones concretas ────────────────────────────────────
public class Estudiante implements Usuario {
    private final String nombre;

    public Estudiante(String nombre) { this.nombre = nombre; }

    @Override public String getNombre() { return nombre; }
    @Override public String getRol() { return "ESTUDIANTE"; }
    @Override public int getLimitePrestamos() { return 3; }
    @Override public void realizarAccion() {
        System.out.println(nombre + " solicita un préstamo.");
    }
}

public class Bibliotecario implements Usuario {
    private final String nombre;

    public Bibliotecario(String nombre) { this.nombre = nombre; }

    @Override public String getNombre() { return nombre; }
    @Override public String getRol() { return "BIBLIOTECARIO"; }
    @Override public int getLimitePrestamos() { return 10; }
    @Override public void realizarAccion() {
        System.out.println(nombre + " gestiona el catálogo.");
    }
}

public class Admin implements Usuario {
    private final String nombre;

    public Admin(String nombre) { this.nombre = nombre; }

    @Override public String getNombre() { return nombre; }
    @Override public String getRol() { return "ADMIN"; }
    @Override public int getLimitePrestamos() { return 0; }
    @Override public void realizarAccion() {
        System.out.println(nombre + " accede al panel de administración.");
    }
}

// ── Tipo futuro: no modifica nada existente ───────────────────────
public class Posgrado implements Usuario {
    private final String nombre;

    public Posgrado(String nombre) { this.nombre = nombre; }

    @Override public String getNombre() { return nombre; }
    @Override public String getRol() { return "POSGRADO"; }
    @Override public int getLimitePrestamos() { return 5; }
    @Override public void realizarAccion() {
        System.out.println(nombre + " accede a material de investigación.");
    }
}

// ── Fábrica ───────────────────────────────────────────────────────
public class FabricaDeUsuarios {

    public static Usuario crear(String tipo, String nombre) {
        return switch (tipo.toUpperCase()) {
            case "ESTUDIANTE"    -> new Estudiante(nombre);
            case "BIBLIOTECARIO" -> new Bibliotecario(nombre);
            case "ADMIN"         -> new Admin(nombre);
            case "POSGRADO"      -> new Posgrado(nombre);
            default -> throw new IllegalArgumentException(
                    "Tipo de usuario desconocido: " + tipo);
        };
    }
}