package Seccion2;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AuditoriaLogger {

    // volatile garantiza visibilidad entre hilos
    private static volatile AuditoriaLogger instancia;

    // Constructor privado: ninguna clase externa puede instanciarla
    private AuditoriaLogger() {
        System.out.println("[Seccion2.AuditoriaLogger] Instancia única creada.");
    }

    // Double-checked locking para thread-safety sin sincronizar siempre
    public static AuditoriaLogger getInstancia() {
        if (instancia == null) {
            synchronized (AuditoriaLogger.class) {
                if (instancia == null) {
                    instancia = new AuditoriaLogger();
                }
            }
        }
        return instancia;
    }

    public void registrar(String evento, String usuario) {
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String entrada = String.format("[%s] USUARIO: %s | EVENTO: %s",
                timestamp, usuario, evento);
        System.out.println(entrada);
        // En producción: persistir en DB vía Repository
    }
}