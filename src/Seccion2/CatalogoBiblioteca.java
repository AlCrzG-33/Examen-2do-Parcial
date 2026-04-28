package Seccion2;

// ── Modelo interno ────────────────────────────────────────────────
public class Libro {
    private final String isbn;
    private final String titulo;
    private final String autor;

    public Libro(String isbn, String titulo, String autor) {
        this.isbn   = isbn;
        this.titulo = titulo;
        this.autor  = autor;
    }
    public String getIsbn()   { return isbn; }
    public String getTitulo() { return titulo; }
    public String getAutor()  { return autor; }
}

// ── Interfaz objetivo (interna del sistema) ───────────────────────
public interface CatalogoBiblioteca {
    Libro buscarLibro(String isbn);
}

// ── Adaptee: clase externa CETYS (no se modifica) ─────────────────
public class CatalogoCETYS {
    // Simula llamada SOAP
    public ResultadoSOAP consultarObra(String codigoCETYS, String formato) {
        System.out.println("SOAP call -> código: " + codigoCETYS + " formato: " + formato);
        return new ResultadoSOAP(codigoCETYS, "Arquitectura de Software", "Bass et al.", "DISPONIBLE");
    }
}

// ── DTO del sistema externo ───────────────────────────────────────
public class ResultadoSOAP {
    private final String codigoCETYS;
    private final String titulo;
    private final String autor;
    private final String estado;

    public ResultadoSOAP(String codigoCETYS, String titulo, String autor, String estado) {
        this.codigoCETYS = codigoCETYS;
        this.titulo      = titulo;
        this.autor       = autor;
        this.estado      = estado;
    }
    public String getCodigoCETYS() { return codigoCETYS; }
    public String getTitulo()      { return titulo; }
    public String getAutor()       { return autor; }
    public String getEstado()      { return estado; }
}

// ── Adapter ───────────────────────────────────────────────────────
public class CatalogoCETYSAdapter implements CatalogoBiblioteca {

    private final CatalogoCETYS catalogoCETYS;

    public CatalogoCETYSAdapter(CatalogoCETYS catalogoCETYS) {
        this.catalogoCETYS = catalogoCETYS;
    }

    @Override
    public Libro buscarLibro(String isbn) {
        // Traduce la firma interna a la firma SOAP externa
        ResultadoSOAP resultado = catalogoCETYS.consultarObra(isbn, "JSON");
        return convertir(resultado);
    }

    private Libro convertir(ResultadoSOAP r) {
        return new Libro(r.getCodigoCETYS(), r.getTitulo(), r.getAutor());
    }
}